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

/**
 * Ce que l'envoi fait d'un texte. [conflicts] : fichiers distants modifiés ailleurs depuis le dernier envoi,
 * à importer comme d'autres textes avant d'écrire par-dessus ou de les retirer.
 */
data class Plan(val upload: Boolean, val delete: String?, val conflicts: List<String>)

/**
 * @param desired chemin voulu, null si le texte est à la corbeille ou supprimé
 * @param localSha sha du Markdown actuel, null si supprimé
 * @param storedPath / [storedSha] dernier envoi connu (colonnes de `sync`)
 * @param remote arbre distant actuel : chemin → sha
 */
fun plan(desired: String?, localSha: String?, storedPath: String?, storedSha: String?, remote: Map<String, String>): Plan {
    val atStored = storedPath?.let(remote::get)
    val atDesired = desired?.let(remote::get)
    return Plan(
        upload = desired != null && atDesired != localSha,
        delete = storedPath?.takeIf { it != desired && atStored != null },
        conflicts = listOfNotNull(
            // Modifié ailleurs : le fichier existe encore mais n'est plus celui qu'on a envoyé
            // (sauf s'il est déjà le texte local : envoi abouti dont le suivi n'a pas été noté).
            storedPath.takeIf { atStored != null && atStored != storedSha && atStored != localSha },
            // Un autre contenu occupe déjà le chemin voulu (dépôt non fusionné, autre téléphone…).
            desired.takeIf { desired != storedPath && atDesired != null && atDesired != localSha },
        ),
    )
}

enum class Merge { IMPORT, COPY, SAME }

/** Fusion d'un texte trouvé dans un dépôt : id inconnu → importé, identique → rien, différent → les deux gardés. */
fun merge(localMarkdown: String?, remoteMarkdown: String) = when (localMarkdown) {
    null -> Merge.IMPORT
    remoteMarkdown -> Merge.SAME
    else -> Merge.COPY
}

private val copyDate = DateTimeFormatter.ofPattern("d MMM yyyy 'à' HH:mm", Locale.FRENCH)

/** La version GitHub devient un nouveau texte « Titre (version GitHub du …) » avec de nouveaux id. */
fun githubCopy(text: TextEntity, blocks: List<BlockEntity>, now: Long, zone: ZoneId = ZoneId.systemDefault()): Pair<TextEntity, List<BlockEntity>> {
    val id = UUID.randomUUID().toString()
    val date = copyDate.format(Instant.ofEpochMilli(text.updatedAt).atZone(zone))
    val title = "${text.title.ifBlank { "Sans titre" }} (version GitHub du $date)"
    return text.copy(id = id, title = title, updatedAt = now, deletedAt = null) to
        blocks.map { it.copy(id = UUID.randomUUID().toString(), textId = id) }
}
