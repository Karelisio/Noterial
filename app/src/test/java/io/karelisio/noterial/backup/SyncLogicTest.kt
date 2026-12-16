package io.karelisio.noterial.backup

import io.karelisio.noterial.data.BlockEntity
import io.karelisio.noterial.data.TextEntity
import io.karelisio.noterial.markdown.MarkdownCodec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneOffset

class SyncLogicTest {
    private val text = TextEntity(id = "3f2a9c1e-0000-4000-8000-000000000001", title = "Néons à l'aube", createdAt = 1_700_000_000_000, updatedAt = 1_700_000_000_000)

    // --- chemins ---

    @Test
    fun slugs() {
        assertEquals("neons-a-l-aube", slug("Néons à l'aube"))
        assertEquals("coeur-de-beton-2", slug("  Cœur de béton #2 !"))
        assertEquals("sans-titre", slug("  ?! "))
        assertTrue(slug("x".repeat(200)).length <= 60)
    }

    @Test
    fun paths() {
        assertEquals("neons-a-l-aube-3f2a9c1e.md", textPath(text))
        assertEquals("Vrac/neons-a-l-aube-3f2a9c1e.md", textPath(text.copy(folder = "Vrac")))
        assertEquals("a_b/neons-a-l-aube-3f2a9c1e.md", textPath(text.copy(folder = "a/b")))
        assertEquals("Vrac/neons-a-l-aube-3f2a9c1e.memos/", memosDir("Vrac/neons-a-l-aube-3f2a9c1e.md"))
    }

    @Test
    fun renameChangesPathAndDeletesOld() {
        val old = textPath(text)
        val new = textPath(text.copy(title = "Minuit sur le quai"))
        assertEquals("minuit-sur-le-quai-3f2a9c1e.md", new)
        val p = plan(new, "sha-new", old, "sha-old", mapOf(old to "sha-old"))
        assertTrue(p.upload)
        assertEquals(old, p.delete)
        assertTrue(p.conflicts.isEmpty())
    }

    @Test
    fun gitBlobShaMatchesGit() {
        // git hash-object sur "hello\n"
        assertEquals("ce013625030ba8dba906f756967f9e9ca394464a", gitBlobSha("hello\n".toByteArray()))
    }

    // --- envoi et conflits ---

    @Test
    fun unchangedTextIsNotSent() {
        val p = plan("a.md", "s1", "a.md", "s1", mapOf("a.md" to "s1"))
        assertEquals(Plan(upload = false, delete = null, conflicts = emptyList()), p)
    }

    @Test
    fun localChangeIsSent() {
        val p = plan("a.md", "s2", "a.md", "s1", mapOf("a.md" to "s1"))
        assertEquals(Plan(upload = true, delete = null, conflicts = emptyList()), p)
    }

    @Test
    fun remoteChangedSinceLastSendKeepsBothVersions() {
        // Le fichier distant n'est plus celui envoyé : il est importé (conflit) avant d'envoyer la version locale.
        val p = plan("a.md", "s2", "a.md", "s1", mapOf("a.md" to "s-github"))
        assertEquals(listOf("a.md"), p.conflicts)
        assertTrue(p.upload)
    }

    @Test
    fun trashedTextIsRemovedUnlessChangedOnGitHub() {
        assertEquals(Plan(false, "a.md", emptyList()), plan(null, null, "a.md", "s1", mapOf("a.md" to "s1")))
        assertEquals(Plan(false, "a.md", listOf("a.md")), plan(null, null, "a.md", "s1", mapOf("a.md" to "s-github")))
        assertEquals(Plan(false, null, emptyList()), plan(null, null, "a.md", "s1", emptyMap()))
    }

    @Test
    fun neverSentTextOverAnUnknownFileIsAConflict() {
        assertEquals(listOf("a.md"), plan("a.md", "s1", null, null, mapOf("a.md" to "other")).conflicts)
        assertEquals(Plan(false, null, emptyList()), plan("a.md", "s1", null, null, mapOf("a.md" to "s1")))
        assertEquals(Plan(true, null, emptyList()), plan("a.md", "s1", null, null, emptyMap()))
    }

    @Test
    fun sentButUnrecordedIsNotAConflict() {
        // Appli tuée entre l'avancée de la branche et le suivi : GitHub a déjà le texte local.
        assertEquals(Plan(false, null, emptyList()), plan("a.md", "s2", "a.md", "s1", mapOf("a.md" to "s2")))
    }

    @Test
    fun fileDeletedOnGitHubIsSentAgain() {
        assertEquals(Plan(true, null, emptyList()), plan("a.md", "s1", "a.md", "s1", emptyMap()))
    }

    // --- fusion à la connexion d'un dépôt ---

    @Test
    fun mergeWithExistingRepo() {
        val blocks = listOf(BlockEntity("b1", text.id, "COUPLET", 0, "Je trace ma route entre deux lampadaires"))
        val md = MarkdownCodec.encode(text, blocks)
        val edited = MarkdownCodec.encode(text, blocks.map { it.copy(content = it.content + "\nLe bitume répond à chaque pas") })
        assertEquals(Merge.IMPORT, merge(null, md))
        assertEquals(Merge.SAME, merge(md, md))
        assertEquals(Merge.COPY, merge(md, edited))
    }

    @Test
    fun githubCopyIsANewTextWithNewIds() {
        val blocks = listOf(BlockEntity("b1", text.id, "REFRAIN", 0, "On compte les étoiles sur les toits"))
        val (copy, copyBlocks) = githubCopy(text, blocks, now = 1_800_000_000_000, zone = ZoneOffset.UTC)
        assertNotEquals(text.id, copy.id)
        assertEquals("Néons à l'aube (version GitHub du 14 nov. 2023 à 22:13)", copy.title)
        assertNull(copy.deletedAt)
        assertEquals(1, copyBlocks.size)
        assertNotEquals("b1", copyBlocks[0].id)
        assertEquals(copy.id, copyBlocks[0].textId)
        assertEquals(blocks[0].content, copyBlocks[0].content)
        assertFalse(textPath(copy) == textPath(text))
    }

    // --- arbre envoyé ---

    @Test
    fun entreesArbre() {
        val upload = GitHub.treeEntry("textes/neons.md", null, "Des néons plein la tête")
        assertEquals("Des néons plein la tête", upload.getString("content"))
        assertFalse(upload.has("sha"))
        assertEquals("abc", GitHub.treeEntry("m.m4a", "abc", null).getString("sha"))
        assertTrue(GitHub.treeEntry("vieux.md", null, null).isNull("sha")) // suppression
    }
}
