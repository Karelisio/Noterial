package io.karelisio.noterial.backup

import io.karelisio.noterial.data.BlockEntity
import io.karelisio.noterial.data.TextEntity
import java.security.MessageDigest
import java.text.Normalizer
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

// Logique de décision de la sauvegarde, sans Android ni JSON : testée en JVM.

/** `titre-du-texte` : minuscules sans accents, tirets, 60 caractères au plus. */
fun slug(title: String): String =
    Normalizer.normalize(title.lowercase(Locale.FRENCH), Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .replace("œ", "oe").replace("æ", "ae")
        .replace(Regex("[^a-z0-9]+"), "-")
        .trim('-').take(60).trimEnd('-')
        .ifEmpty { "sans-titre" }

/** Dossier lisible tel quel, sans les caractères interdits dans un chemin. */
private fun folderName(folder: String) = folder.replace(Regex("""[\\/:*?"<>|\p{Cntrl}]"""), "_").trim().trimStart('.')

/** `<dossier>/<slug>-<8 premiers caractères de l'id>.md`, à la racine sans dossier. */
fun textPath(text: TextEntity): String {
    val dir = folderName(text.folder)
    val name = "${slug(text.title)}-${text.id.take(8)}.md"
    return if (dir.isEmpty()) name else "$dir/$name"
}

/** Dossier des mémos d'un texte, à côté de son fichier : `<…>.memos/`. */
fun memosDir(mdPath: String) = mdPath.removeSuffix(".md") + ".memos/"

/** Sha d'un blob git (`git hash-object`) : permet de savoir sans réseau si un fichier a changé. */
fun gitBlobSha(bytes: ByteArray): String {
    val md = MessageDigest.getInstance("SHA-1")
    md.update("blob ${bytes.size}\u0000".toByteArray())
    return md.digest(bytes).joinToString("") { "%02x".format(it) }
}

/** Ce qu'il faut faire du fichier GitHub d'un texte avant d'envoyer. */
enum class Incoming {
    /** Rien de neuf sur GitHub : la version du téléphone peut partir. */
    NONE,
    /** Changé seulement ailleurs : la version GitHub remplace celle du téléphone. */
    PULL,
    /** Supprimé ailleurs, pas touché ici : corbeille. */
    TRASH,
    /** Changé des deux côtés (voir [winner]). */
    CONFLICT,
}

/**
 * @param local sha du Markdown actuel, null si le texte est à la corbeille, supprimé ou inconnu ici
 * @param base sha au dernier échange avec GitHub, null s'il n'y en a pas eu
 * @param remote sha du fichier GitHub, null s'il n'existe plus
 */
fun incoming(local: String?, base: String?, remote: String?): Incoming = when {
    remote == base || remote == local -> Incoming.NONE
    remote == null -> if (local == base) Incoming.TRASH else Incoming.NONE // changé ici : renvoyé
    local == null || local == base -> Incoming.PULL // une modification l'emporte sur une suppression
    else -> Incoming.CONFLICT
}

/** Trop de fichiers disparus d'un coup (dépôt vidé ou recréé) : ce ne sont pas des suppressions faites dans Noterial, on renvoie tout. */
fun wiped(missing: Int, known: Int, remoteTexts: Int) = missing > 0 && (remoteTexts == 0 || missing > 5 && missing * 2 > known)

enum class Winner { LOCAL, REMOTE, BOTH }

/** Conflit : seuls le titre et les paroles comptent (pas l'épingle ni un bloc replié). [base] null : ancienne version introuvable. */
fun winner(base: Pair<TextEntity, List<BlockEntity>>?, local: Pair<TextEntity, List<BlockEntity>>, remote: Pair<TextEntity, List<BlockEntity>>): Winner {
    fun writing(p: Pair<TextEntity, List<BlockEntity>>) = p.first.title to p.second.map { it.type to it.content }
    val (l, r) = writing(local) to writing(remote)
    val b = base?.let(::writing)
    return when {
        l == r || r == b -> Winner.LOCAL
        l == b -> Winner.REMOTE
        else -> Winner.BOTH
    }
}

/** Envoi d'un texte : [upload] écrit le chemin voulu, [delete] retire l'ancien. */
data class Plan(val upload: Boolean, val delete: String?)

/**
 * @param desired chemin voulu, null si le texte est à la corbeille ou supprimé
 * @param localSha sha du Markdown actuel, null si supprimé
 * @param storedPath fichier actuel du texte sur GitHub, s'il est connu
 * @param remote arbre distant actuel : chemin → sha
 */
fun plan(desired: String?, localSha: String?, storedPath: String?, remote: Map<String, String>) = Plan(
    upload = desired != null && remote[desired] != localSha,
    delete = storedPath?.takeIf { it != desired && it in remote },
)

/** Échange des mémos d'un texte, par nom de fichier (un mémo ne change jamais). */
data class MemoPlan(val upload: Set<String>, val download: Set<String>, val deleteLocal: Set<String>, val deleteRemote: Set<String>)

/** @param here mémos du téléphone dont le bloc existe, @param there ceux de GitHub, @param known présents des deux côtés au dernier échange */
fun memoPlan(here: Set<String>, there: Set<String>, known: Set<String>, blockIds: Set<String>) = MemoPlan(
    upload = here - there - known,
    download = (there - here - known).filterTo(HashSet()) { it.substringBeforeLast('_') in blockIds },
    deleteLocal = (here intersect known) - there,
    deleteRemote = (there intersect known) - here,
)

private val copyDate = DateTimeFormatter.ofPattern("d MMM yyyy 'à' HH:mm", Locale.FRENCH)

/** L'autre version ([origin] : d'où elle vient) devient un nouveau texte « Titre (version GitHub du …) » avec de nouveaux id. */
fun otherVersion(text: TextEntity, blocks: List<BlockEntity>, now: Long, zone: ZoneId = ZoneId.systemDefault(), origin: String = "GitHub"): Pair<TextEntity, List<BlockEntity>> {
    val id = UUID.randomUUID().toString()
    val date = copyDate.format(Instant.ofEpochMilli(text.updatedAt).atZone(zone))
    val title = "${text.title.ifBlank { "Sans titre" }} (version $origin du $date)"
    return text.copy(id = id, title = title, updatedAt = now, deletedAt = null) to
        blocks.map { it.copy(id = UUID.randomUUID().toString(), textId = id) }
}
