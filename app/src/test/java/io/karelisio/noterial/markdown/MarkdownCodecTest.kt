package io.karelisio.noterial.markdown

import io.karelisio.noterial.data.BlockEntity
import io.karelisio.noterial.data.TextEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkdownCodecTest {
    private val text = TextEntity(
        id = "t-1", title = "Minuit : \"le retour\"\nsuite \\ fin", folder = "Vrac", color = 3, pinned = true,
        createdAt = 1_700_000_000_123, updatedAt = 1_700_000_500_456,
    )
    private val blocks = listOf(
        BlockEntity("b-1", "t-1", "COUPLET", 0, "Le bitume chante sous mes semelles\nJe compte les néons comme des étincelles"),
        BlockEntity("b-2", "t-1", "REFRAIN", 1, "", collapsed = true),
        BlockEntity("b-3", "t-1", "PONT", 2, "## pas un titre <!-- x -->\n\\ antislash\n---\n\nligne après un vide\n"),
        BlockEntity("b-4", "t-1", "OUTRO", 3, ""),
    )

    @Test
    fun roundTrip() {
        val (t, b) = MarkdownCodec.decode(MarkdownCodec.encode(text, blocks))
        assertEquals(text, t)
        assertEquals(blocks, b)
        val imported = text.copy(colorNoteKey = "0f1e2d3c-uuid-colornote")
        assertEquals(imported, MarkdownCodec.decode(MarkdownCodec.encode(imported, blocks)).first)
        val archived = text.copy(archivedAt = 1_700_000_900_789)
        assertEquals(archived, MarkdownCodec.decode(MarkdownCodec.encode(archived, blocks)).first)
    }

    @Test
    fun exactFormat() {
        val md = MarkdownCodec.encode(text.copy(title = "Nuit", folder = ""), blocks.take(2))
        assertEquals(
            """
            ---
            id: t-1
            title: "Nuit"
            folder: ""
            color: 3
            pinned: true
            created: 2023-11-14T22:13:20.123Z
            updated: 2023-11-14T22:21:40.456Z
            ---

            ## Couplet <!-- b-1 -->
            Le bitume chante sous mes semelles
            Je compte les néons comme des étincelles

            ## Refrain <!-- b-2 collapsed -->


            """.trimIndent(),
            md,
        )
    }

    @Test
    fun youTubeInstru() {
        val yt = text.copy(instruUri = "https://youtu.be/dQw4w9WgXcQ?si=abc")
        val md = MarkdownCodec.encode(yt, blocks)
        assertTrue("instru: \"https://youtu.be/dQw4w9WgXcQ?si=abc\"" in md)
        assertEquals(yt, MarkdownCodec.decode(md).first)
        // Un fichier local n'est pas écrit ; un lien qui n'est pas YouTube n'est pas relu.
        assertFalse("instru:" in MarkdownCodec.encode(text.copy(instruUri = "content://media/audio/42"), blocks))
        assertNull(MarkdownCodec.decode(md.replace("youtu.be/dQw4w9WgXcQ", "example.com/x")).first.instruUri)
    }

    @Test
    fun cuesAndTempo() {
        val timed = blocks.mapIndexed { i, b -> if (i < 2) b.copy(cueMs = 32_000L * (i + 1)) else b }
        val withBpm = text.copy(bpm = 92)
        val md = MarkdownCodec.encode(withBpm, timed)
        assertTrue("bpm: 92\n" in md)
        assertTrue("## Couplet <!-- b-1 cue=32000 -->" in md)
        assertTrue("## Refrain <!-- b-2 collapsed cue=64000 -->" in md)
        assertEquals(withBpm to timed, MarkdownCodec.decode(md))
        // Ancien format (1.3) : pas de repère, repli toujours lu.
        val old = MarkdownCodec.decode("---\nid: t-1\n---\n\n## Refrain <!-- b-2 collapsed -->\nla la\n").second.single()
        assertTrue(old.collapsed)
        assertNull(old.cueMs)
    }

    @Test
    fun linesOutsideABlockAreKept() {
        val (_, b) = MarkdownCodec.decode("---\nid: t-1\ncreated: hier\n---\n\nUne rime oubliée\n\n## Refrain\nla la\n")
        assertEquals(listOf("VRAC" to "Une rime oubliée", "REFRAIN" to "la la"), b.map { it.type to it.content })
        assertEquals(listOf(0, 1), b.map { it.position })
        assertEquals("Juste du texte", MarkdownCodec.decode("---\nid: t-1\n---\nJuste du texte\n").second.single().content)
    }

    @Test
    fun handWrittenAndCrlf() {
        val (t, b) = MarkdownCodec.decode("---\r\ntitle: Brouillon\r\n---\r\n\r\n## refrain\r\nla la\r\n")
        assertEquals("Brouillon", t.title)
        assertEquals("REFRAIN", b.single().type)
        assertEquals("la la", b.single().content)
    }

    @Test
    fun plainText() {
        assertEquals(
            "Nuit\n\n[Couplet]\nLe bitume chante sous mes semelles\nJe compte les néons comme des étincelles\n\n[Refrain]\n\n",
            MarkdownCodec.toPlainText(text.copy(title = "Nuit"), blocks.take(2)),
        )
    }
}
