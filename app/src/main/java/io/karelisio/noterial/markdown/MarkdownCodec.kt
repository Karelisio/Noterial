package io.karelisio.noterial.markdown

import io.karelisio.noterial.audio.isYouTube
import io.karelisio.noterial.data.BlockEntity
import io.karelisio.noterial.data.BlockType
import io.karelisio.noterial.data.TextEntity
import io.karelisio.noterial.data.blockLabel
import java.time.Instant
import java.util.UUID

/**
 * Texte ⇄ Markdown : front matter puis un titre `## Libellé <!-- id -->` par bloc.
 * Drapeaux du bloc après l'id : `collapsed`, `cue=<ms>` (repère dans l'instru).
 * Une ligne de contenu qui commence par `##` ou `\` est préfixée par `\` pour ne pas être lue comme un titre.
 */
object MarkdownCodec {
    private val heading = Regex("""^## (.+?)(?: <!-- (\S+)((?: [a-z]+(?:=\S+)?)*) -->)?$""")

    fun encode(text: TextEntity, blocks: List<BlockEntity>): String = buildString {
        append("---\n")
        append("id: ${text.id}\n")
        append("title: ${quote(text.title)}\n")
        append("folder: ${quote(text.folder)}\n")
        append("color: ${text.color}\n")
        append("pinned: ${text.pinned}\n")
        append("created: ${Instant.ofEpochMilli(text.createdAt)}\n")
        append("updated: ${Instant.ofEpochMilli(text.updatedAt)}\n")
        text.archivedAt?.let { append("archived: ${Instant.ofEpochMilli(it)}\n") }
        text.bpm?.let { append("bpm: $it\n") }
        if (text.colorNoteKey != null) append("colornote: ${text.colorNoteKey}\n") // garde l'anti-doublon de l'import après restauration
        if (isYouTube(text.instruUri)) append("instru: ${quote(text.instruUri!!)}\n") // un fichier (content://) ne survit pas à une restauration
        append("---\n\n")
        append(blocks.sortedBy { it.position }.joinToString("\n\n") { b ->
            val flag = (if (b.collapsed) " collapsed" else "") + (b.cueMs?.let { " cue=$it" } ?: "")
            "## ${blockLabel(b.type)} <!-- ${b.id}$flag -->\n" +
                b.content.lines().joinToString("\n") { if (it.startsWith("##") || it.startsWith("\\")) "\\$it" else it }
        })
        append("\n")
    }

    fun decode(md: String): Pair<TextEntity, List<BlockEntity>> {
        val lines = md.replace("\r\n", "\n").split("\n")
        require(lines.firstOrNull() == "---") { "Front matter manquant" }
        val end = lines.drop(1).indexOf("---") + 1
        require(end > 0) { "Front matter non fermé" }
        val meta = lines.subList(1, end).associate { it.substringBefore(":").trim() to unquote(it.substringAfter(":").trim()) }
        val now = System.currentTimeMillis()
        val id = meta["id"]?.takeIf { it.isNotEmpty() } ?: UUID.randomUUID().toString()
        val text = TextEntity(
            id = id,
            title = meta["title"].orEmpty(),
            folder = meta["folder"].orEmpty(),
            color = meta["color"]?.toIntOrNull()?.coerceIn(0, 8) ?: 0,
            pinned = meta["pinned"] == "true",
            createdAt = meta["created"]?.let(::instant) ?: now,
            updatedAt = meta["updated"]?.let(::instant) ?: now,
            archivedAt = meta["archived"]?.let(::instant),
            colorNoteKey = meta["colornote"]?.takeIf { it.isNotEmpty() },
            instruUri = meta["instru"]?.takeIf(::isYouTube),
            bpm = meta["bpm"]?.toIntOrNull(),
        )

        var body = lines.drop(end + 1)
        if (body.lastOrNull() == "") body = body.dropLast(1) // saut de ligne final
        val starts = body.indices.filter { heading.matches(body[it]) }
        // Lignes écrites à la main avant le premier titre de bloc (ou sans aucun titre) : gardées dans un bloc Vrac.
        val loose = body.take(starts.firstOrNull() ?: body.size).joinToString("\n").trim('\n')
            .takeIf { it.isNotBlank() }?.let { BlockEntity(UUID.randomUUID().toString(), id, BlockType.VRAC.name, 0, it) }
        val blocks = starts.mapIndexed { n, start ->
            val m = heading.find(body[start])!!.groupValues
            val flags = m[3].split(' ')
            val last = n == starts.lastIndex
            var content = body.subList(start + 1, if (last) body.size else starts[n + 1])
            if (!last) content = content.dropLast(1) // ligne vide qui sépare deux blocs
            BlockEntity(
                id = m[2].ifEmpty { UUID.randomUUID().toString() },
                textId = id,
                type = BlockType.entries.firstOrNull { it.label.equals(m[1].trim(), ignoreCase = true) }?.name ?: BlockType.VRAC.name,
                position = n,
                content = content.joinToString("\n") { if (it.startsWith("\\")) it.drop(1) else it },
                collapsed = "collapsed" in flags,
                cueMs = flags.firstNotNullOfOrNull { it.removePrefix("cue=").takeIf { v -> v != it }?.toLongOrNull() },
            )
        }
        return text to if (loose == null) blocks else (listOf(loose) + blocks).mapIndexed { i, b -> b.copy(position = i) }
    }

    /** Export .txt : titre, puis chaque bloc sous son libellé entre crochets. */
    fun toPlainText(text: TextEntity, blocks: List<BlockEntity>): String = buildString {
        if (text.title.isNotBlank()) append(text.title.trim()).append("\n\n")
        append(blocks.sortedBy { it.position }.joinToString("\n\n") { "[${blockLabel(it.type)}]\n${it.content.trimEnd()}" })
        append("\n")
    }

    private fun instant(s: String) = runCatching { Instant.parse(s).toEpochMilli() }.getOrNull()

    private fun quote(s: String) = "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r") + "\""

    private fun unquote(s: String): String {
        if (s.length < 2 || !s.startsWith("\"") || !s.endsWith("\"")) return s
        val out = StringBuilder()
        var i = 1
        while (i < s.length - 1) {
            val c = s[i]
            if (c == '\\' && i + 1 < s.length - 1) {
                i++
                out.append(when (val e = s[i]) { 'n' -> '\n'; 'r' -> '\r'; 't' -> '\t'; else -> e })
            } else out.append(c)
            i++
        }
        return out.toString()
    }
}
