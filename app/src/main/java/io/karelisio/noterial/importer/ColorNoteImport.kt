package io.karelisio.noterial.importer

import io.karelisio.noterial.data.BlockEntity
import io.karelisio.noterial.data.BlockType
import io.karelisio.noterial.data.TextDao
import io.karelisio.noterial.data.TextEntity
import org.json.JSONException
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.EOFException
import java.io.InputStream
import java.security.GeneralSecurityException
import java.security.MessageDigest
import java.util.Base64
import java.util.UUID
import java.util.zip.DataFormatException
import java.util.zip.Inflater
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Lecture des sauvegardes ColorNote (.backup/.doc), d'après docs/FORMAT.md de
 * obsidian_colornote_importer (MIT, Vladislav Dashtu). L'enregistrement de compte (section 1)
 * n'est jamais décodé ; `name_master_password` est écarté sans être lu au-delà de son titre.
 */
object ColorNoteImport {
    const val DEFAULT_PASSWORD = "0000"

    enum class Reason(val message: String) {
        NOT_COLORNOTE("Ce fichier n'est pas une sauvegarde ColorNote."),
        WRONG_PASSWORD("Mot de passe incorrect."),
        DAMAGED("La sauvegarde est endommagée ou incomplète : impossible de la lire."),
    }

    class Failure(val reason: Reason) : Exception(reason.message)

    /** Note prête à importer ; [body] null = note verrouillée illisible. [color] : index de la palette de l'appli. */
    data class Note(
        val uuid: String,
        val title: String,
        val body: String?,
        val color: Int,
        val created: Long,
        val modified: Long,
    )

    data class Result(val imported: Int, val present: Int, val unreadable: Int) {
        /** « 42 textes importés, 3 déjà présents ». */
        fun summary(): String = buildList {
            add(if (imported > 1) "$imported textes importés" else "$imported texte importé")
            if (present > 0) add(if (present > 1) "$present déjà présents" else "$present déjà présent")
            if (unreadable > 0) add(if (unreadable > 1) "$unreadable notes verrouillées illisibles" else "1 note verrouillée illisible")
        }.joinToString(", ")
    }

    private val MAGIC = "NOTE".toByteArray(Charsets.UTF_16BE)
    private val SALT = "ColorNote Fixed Salt".toByteArray(Charsets.US_ASCII)
    private val ZERO_IV = IvParameterSpec(ByteArray(16))

    // ColorNote : 1 rouge, 2 orange, 3 jaune, 4 vert, 5 bleu, 6 violet, 7 noir, 8 gris, 9 blanc.
    private val COLORS = intArrayOf(0, 1, 2, 3, 4, 6, 7, 0, 0, 0)

    /** Clé AES-128 de la sauvegarde : MD5(mot de passe || sel fixe). */
    fun backupKey(passwordBytes: ByteArray): ByteArray = MessageDigest.getInstance("MD5").digest(passwordBytes + SALT)

    /** Clé AES-256 fixe des notes verrouillées : PKCS#12 (RFC 7292 B.2), SHA-256, 20 tours ; 32 octets = un seul bloc. */
    val lockedKey: ByteArray by lazy {
        val password = "ColorNote Password".toByteArray(Charsets.UTF_16BE) + byteArrayOf(0, 0)
        val sha = MessageDigest.getInstance("SHA-256")
        var a = ByteArray(64) { 1 } + stretch(SALT) + stretch(password)
        repeat(20) { a = sha.digest(a) }
        a
    }

    private fun stretch(b: ByteArray) = ByteArray((b.size + 63) / 64 * 64) { b[it % b.size] }

    /** Lit le flux ; refuse tôt (sans tout charger) ce qui ne commence pas par la signature ColorNote. */
    fun read(input: InputStream): ByteArray {
        val head = ByteArray(MAGIC.size)
        try {
            DataInputStream(input).readFully(head)
        } catch (_: EOFException) {
            throw Failure(Reason.NOT_COLORNOTE)
        }
        if (!head.contentEquals(MAGIC)) throw Failure(Reason.NOT_COLORNOTE)
        return head + input.readBytes()
    }

    /** Déchiffre et décode la sauvegarde. Lève [Failure]. */
    fun decode(data: ByteArray, password: String = DEFAULT_PASSWORD): List<Note> {
        if (data.size < MAGIC.size || !data.copyOf(MAGIC.size).contentEquals(MAGIC)) throw Failure(Reason.NOT_COLORNOTE)
        if (data.size < 28) throw Failure(Reason.DAMAGED)
        val major = u32(data, 8)
        val cipher = data.copyOfRange(28, data.size)
        if (cipher.isEmpty() || cipher.size % 16 != 0) throw Failure(Reason.DAMAGED)
        // Un octet par unité UTF-16 (vérifié avec « æ »), puis UTF-8 en repli.
        val candidates = listOf(ByteArray(password.length) { password[it].code.toByte() }, password.toByteArray())
        var damaged = false
        for (pw in candidates.distinctBy { it.toList() }) {
            val plain = try {
                aes(backupKey(pw), cipher)
            } catch (_: GeneralSecurityException) {
                continue // remplissage invalide : mauvais mot de passe
            }
            val zlib = when (major) {
                9L -> true
                8L -> false
                else -> plain.isNotEmpty() && plain[0] != 0.toByte()
            }
            val layout = if (!zlib) plain else {
                if (!isZlibHeader(plain)) continue // comme un remplissage invalide
                val inflated = inflate(plain)
                if (inflated == null) {
                    damaged = true // en-tête zlib valide mais flux tronqué ou somme fausse
                    continue
                }
                inflated
            }
            val records = parseStrict(layout) ?: parseLenient(layout).ifEmpty { null }
            if (records == null) {
                if (zlib) damaged = true // somme de contrôle zlib bonne : le mot de passe l'était
                continue
            }
            return records.mapNotNull(::toNote)
        }
        throw Failure(if (damaged) Reason.DAMAGED else Reason.WRONG_PASSWORD)
    }

    /** Écrit les notes absentes (clé = uuid ColorNote) ; un import relancé ne crée pas de doublon. */
    suspend fun import(dao: TextDao, notes: List<Note>, onProgress: (Float) -> Unit = {}): Result {
        val known = dao.colorNoteKeys().toHashSet()
        var imported = 0
        var present = 0
        var unreadable = 0
        notes.forEachIndexed { i, n ->
            when {
                n.uuid.isNotEmpty() && n.uuid in known -> present++
                n.body == null -> unreadable++
                else -> {
                    val id = UUID.randomUUID().toString()
                    dao.save(
                        TextEntity(id, n.title, color = n.color, createdAt = n.created, updatedAt = n.modified, colorNoteKey = n.uuid.ifEmpty { null }),
                        listOf(BlockEntity(UUID.randomUUID().toString(), id, BlockType.VRAC.name, 0, n.body)),
                    )
                    known += n.uuid
                    imported++
                }
            }
            onProgress((i + 1f) / notes.size)
        }
        return Result(imported, present, unreadable)
    }

    private fun aes(key: ByteArray, data: ByteArray): ByteArray =
        Cipher.getInstance("AES/CBC/PKCS5Padding").run {
            init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), ZERO_IV)
            doFinal(data)
        }

    private fun u32(b: ByteArray, p: Int): Long =
        ((b[p].toLong() and 0xff) shl 24) or ((b[p + 1].toLong() and 0xff) shl 16) or ((b[p + 2].toLong() and 0xff) shl 8) or (b[p + 3].toLong() and 0xff)

    private fun isZlibHeader(b: ByteArray) =
        b.size >= 2 && (b[0].toInt() and 0x0f) == 8 && (((b[0].toInt() and 0xff) shl 8) or (b[1].toInt() and 0xff)) % 31 == 0

    /** Flux zlib complet (somme Adler-32 vérifiée), ou null s'il est tronqué ou corrompu. */
    private fun inflate(data: ByteArray): ByteArray? {
        val inflater = Inflater()
        return try {
            inflater.setInput(data)
            val out = ByteArrayOutputStream(data.size * 3)
            val buf = ByteArray(64 * 1024)
            while (!inflater.finished()) {
                val n = inflater.inflate(buf)
                if (n == 0 && (inflater.needsInput() || inflater.needsDictionary())) return null
                out.write(buf, 0, n)
            }
            out.toByteArray()
        } catch (_: DataFormatException) {
            null
        } finally {
            inflater.end()
        }
    }

    private fun json(b: ByteArray, from: Int, len: Int): JSONObject? = try {
        JSONObject(String(b, from, len, Charsets.UTF_8))
    } catch (_: JSONException) {
        null
    }

    /** Sections jusqu'à la fin exacte des données ; ne décode que les notes (section 2). */
    private fun parseStrict(b: ByteArray): List<JSONObject>? {
        if (b.isEmpty()) return null
        val notes = mutableListOf<JSONObject>()
        var p = 0
        while (p < b.size) {
            if (b.size - p < 8) return null
            val kind = u32(b, p)
            val count = u32(b, p + 4)
            p += 8
            for (i in 0L until count) {
                if (b.size - p < 4) return null
                val len = u32(b, p)
                p += 4
                if (len < 2 || len > b.size - p || b[p] != '{'.code.toByte()) return null
                if (kind == 2L) notes += json(b, p, len.toInt()) ?: return null
                p += len.toInt()
            }
        }
        return notes
    }

    /** Repli tolérant : objets JSON préfixés par leur longueur, gardés s'ils ont l'air de notes. */
    private fun parseLenient(b: ByteArray): List<JSONObject> {
        val notes = mutableListOf<JSONObject>()
        var p = 0
        while (b.size - p >= 4) {
            val len = u32(b, p)
            val o = if (len >= 2 && len <= b.size - p - 4 && b[p + 4] == '{'.code.toByte()) json(b, p + 4, len.toInt()) else null
            if (o == null) {
                p++
                continue
            }
            if (o.opt("type") is Number && o.opt("note") is String) notes += o
            p += 4 + len.toInt()
        }
        return notes
    }

    /** Nombre lu avec indulgence : nombre, texte numérique ou booléen. */
    private fun JSONObject.num(key: String): Long = when (val v = opt(key)) {
        is Number -> v.toLong()
        is Boolean -> if (v) 1 else 0
        is String -> v.trim().toDoubleOrNull()?.toLong() ?: 0
        else -> 0
    }

    private fun JSONObject.str(key: String): String = opt(key) as? String ?: ""

    private fun toNote(o: JSONObject): Note? {
        if (!o.has("note") || !o.has("type")) return null
        val type = o.num("type")
        // Non importées : records internes (256), corbeille (16), supprimées (32).
        if (type == 256L || o.num("active_state") != 0L) return null
        val title = o.str("title").trim()
        if (title == "syncable_settings" || title == "name_master_password") return null
        var body: String? = o.str("note")
        if (o.num("encrypted") != 0L) body = unlock(body!!)
        body = body?.replace("\r\n", "\n")?.replace('\r', '\n')
        if (type == 16L) body = body?.let(::checklist)
        val modified = o.num("modified_date").takeIf { it > 0 }
        val created = o.num("created_date").takeIf { it > 0 } ?: modified ?: System.currentTimeMillis()
        return Note(o.str("uuid").trim(), title, body, COLORS.getOrElse(o.num("color_index").toInt()) { 0 }, created, modified ?: created)
    }

    private fun checklist(body: String) = body.lines().joinToString("\n") {
        it.replace(Regex("^\\[ ] ?"), "☐ ").replace(Regex("^\\[[Vv]] ?"), "☑ ")
    }

    private fun unlock(note: String): String? {
        if (note.isBlank()) return ""
        return try {
            String(aes(lockedKey, Base64.getDecoder().decode(note.trim())), Charsets.UTF_8)
        } catch (_: IllegalArgumentException) {
            null
        } catch (_: GeneralSecurityException) {
            null
        }
    }
}
