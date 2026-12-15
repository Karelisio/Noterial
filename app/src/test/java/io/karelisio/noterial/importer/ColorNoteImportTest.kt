package io.karelisio.noterial.importer

import io.karelisio.noterial.importer.ColorNoteImport.Failure
import io.karelisio.noterial.importer.ColorNoteImport.Reason
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.util.Base64
import java.util.zip.Deflater
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

/** Sauvegardes FICTIVES construites ici (paroles inventées), au format de docs/FORMAT.md. */
class ColorNoteImportTest {
    private fun hex(b: ByteArray) = b.joinToString("") { "%02x".format(it) }

    private fun encrypt(key: ByteArray, data: ByteArray): ByteArray = Cipher.getInstance("AES/CBC/PKCS5Padding").run {
        init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), IvParameterSpec(ByteArray(16)))
        doFinal(data)
    }

    private fun u32(n: Int) = ByteBuffer.allocate(4).putInt(n).array()

    private fun section(kind: Int, vararg records: Map<String, Any>): ByteArray {
        val out = ByteArrayOutputStream()
        out.write(u32(kind))
        out.write(u32(records.size))
        records.forEach {
            val json = JSONObject(it).toString().toByteArray()
            out.write(u32(json.size))
            out.write(json)
        }
        return out.toByteArray()
    }

    private fun zlib(data: ByteArray): ByteArray {
        val d = Deflater().apply { setInput(data); finish() }
        val out = ByteArrayOutputStream()
        val buf = ByteArray(1024)
        while (!d.finished()) out.write(buf, 0, d.deflate(buf))
        return out.toByteArray()
    }

    private fun backup(major: Int, passwordBytes: ByteArray, layout: ByteArray, compress: Boolean = major == 9): ByteArray {
        val header = "NOTE".toByteArray(Charsets.UTF_16BE) + u32(major) + u32(1) +
            ByteBuffer.allocate(8).putLong(1_790_000_000_000).array() + u32(3)
        return header + encrypt(ColorNoteImport.backupKey(passwordBytes), if (compress) zlib(layout) else layout)
    }

    private val locked = Base64.getEncoder().encodeToString(
        encrypt(ColorNoteImport.lockedKey, "Couplet secret\r\nsous la pluie d'acier".toByteArray()),
    )

    private val layout =
        section(1, mapOf("auth_token" to "faux-jeton", "email" to "personne@exemple.invalid")) +
            section(
                2,
                mapOf(
                    "_id" to 1, "uuid" to "u-texte", "title" to "Métro de nuit", "type" to 0, "active_state" to 0,
                    "color_index" to 5, "encrypted" to 0, "created_date" to 1_000L, "modified_date" to 2_000L,
                    "note" to "Le béton chante\r\nles néons dansent\rla ville s'endort",
                ),
                mapOf(
                    "_id" to 2, "uuid" to "u-liste", "title" to "À faire", "type" to 16, "active_state" to 0,
                    "color_index" to 9, "created_date" to "3000", "modified_date" to 4_000L,
                    "note" to "[ ] trouver une rime\n[V] caler le refrain\n[v] poser la voix\nidée libre",
                ),
                mapOf(
                    "_id" to 3, "uuid" to "u-verrou", "title" to "Secret", "type" to 0, "active_state" to 0,
                    "color_index" to 3, "encrypted" to 1, "created_date" to 5_000L, "modified_date" to 6_000L, "note" to locked,
                ),
                mapOf("_id" to 4, "uuid" to "u-reglages", "title" to "syncable_settings", "type" to 256, "active_state" to 256, "note" to "{}"),
                mapOf("_id" to 5, "uuid" to "u-maitre", "title" to "name_master_password", "type" to 0, "active_state" to 0, "note" to "clé"),
                mapOf("_id" to 6, "uuid" to "u-corbeille", "title" to "Vieux texte", "type" to 0, "active_state" to 16, "note" to "rime oubliée"),
                mapOf("_id" to 7, "uuid" to "u-suppr", "title" to "Effacé", "type" to 0, "active_state" to 32, "note" to "rien"),
            )

    private fun checkNotes(notes: List<ColorNoteImport.Note>) {
        assertEquals(listOf("u-texte", "u-liste", "u-verrou"), notes.map { it.uuid })
        val (text, list, secret) = notes
        assertEquals(ColorNoteImport.Note("u-texte", "Métro de nuit", "Le béton chante\nles néons dansent\nla ville s'endort", 6, 1_000, 2_000), text)
        assertEquals("☐ trouver une rime\n☑ caler le refrain\n☑ poser la voix\nidée libre", list.body)
        assertEquals(0, list.color) // blanc : aucune couleur
        assertEquals(3_000L, list.created) // nombre écrit en texte
        assertEquals("Couplet secret\nsous la pluie d'acier", secret.body)
        assertEquals(3, secret.color)
    }

    private fun assertFails(reason: Reason, block: () -> Unit) {
        try {
            block()
            fail("$reason attendu")
        } catch (e: Failure) {
            assertEquals(reason, e.reason)
        }
    }

    @Test
    fun testVectors() {
        assertEquals("298b599af054ad5d0c7d80680419378b", hex(ColorNoteImport.backupKey("0000".toByteArray())))
        assertEquals("703b84c1fdc301cc5eb97fa793b8c03e5f3b0ae4207d40f6ad7d21e511938b35", hex(ColorNoteImport.lockedKey))
    }

    @Test
    fun v9CompressedDefaultPassword() = checkNotes(ColorNoteImport.decode(backup(9, "0000".toByteArray(), layout)))

    @Test
    fun v7CustomPasswordUsesLowBytes() {
        val data = backup(7, byteArrayOf('r'.code.toByte(), 0xE6.toByte(), 'p'.code.toByte()), layout) // « ræp », æ = E6
        assertFails(Reason.WRONG_PASSWORD) { ColorNoteImport.decode(data) }
        assertFails(Reason.WRONG_PASSWORD) { ColorNoteImport.decode(data, "rap") }
        checkNotes(ColorNoteImport.decode(data, "ræp"))
    }

    @Test
    fun utf8PasswordFallback() = checkNotes(ColorNoteImport.decode(backup(9, "ræp".toByteArray(), layout), "ræp"))

    @Test
    fun unknownVersionDetectsCompression() {
        checkNotes(ColorNoteImport.decode(backup(10, "0000".toByteArray(), layout, compress = true)))
        checkNotes(ColorNoteImport.decode(backup(10, "0000".toByteArray(), layout, compress = false)))
    }

    @Test
    fun lenientFallbackOnTrailingGarbage() =
        checkNotes(ColorNoteImport.decode(backup(7, "0000".toByteArray(), layout + byteArrayOf(0, 0, 9))))

    @Test
    fun notAColorNoteBackup() {
        assertFails(Reason.NOT_COLORNOTE) { ColorNoteImport.decode("bonjour tout le monde, ceci n'est pas une note".toByteArray()) }
        assertFails(Reason.NOT_COLORNOTE) { ColorNoteImport.read("PK\u0003\u0004".byteInputStream()) }
        assertFails(Reason.NOT_COLORNOTE) { ColorNoteImport.read(ByteArray(3).inputStream()) }
    }

    @Test
    fun damagedBackup() {
        val good = backup(9, "0000".toByteArray(), layout)
        assertFails(Reason.DAMAGED) { ColorNoteImport.decode(good.copyOf(good.size - 5)) } // tronqué
        val broken = zlib(layout).also { it[it.size - 1] = (it[it.size - 1] + 1).toByte() } // somme Adler-32 fausse
        val header = good.copyOf(28)
        assertFails(Reason.DAMAGED) { ColorNoteImport.decode(header + encrypt(ColorNoteImport.backupKey("0000".toByteArray()), broken)) }
    }

    @Test
    fun readKeepsWholeFile() {
        val data = backup(9, "0000".toByteArray(), layout)
        assertEquals(data.toList(), ColorNoteImport.read(data.inputStream()).toList())
    }

    @Test
    fun summary() {
        assertEquals("42 textes importés, 3 déjà présents", ColorNoteImport.Result(42, 3, 0).summary())
        assertEquals("1 texte importé, 1 déjà présent, 1 note verrouillée illisible", ColorNoteImport.Result(1, 1, 1).summary())
        assertEquals("0 texte importé", ColorNoteImport.Result(0, 0, 0).summary())
    }

    @Test
    fun brokenLockedNoteIsUnreadable() {
        val bad = section(2, mapOf("uuid" to "u-x", "title" to "", "type" to 0, "active_state" to 0, "encrypted" to 1, "note" to "pas du base64 !"))
        assertNull(ColorNoteImport.decode(backup(9, "0000".toByteArray(), bad)).single().body)
    }
}
