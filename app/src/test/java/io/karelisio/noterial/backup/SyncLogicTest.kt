package io.karelisio.noterial.backup

import io.karelisio.noterial.data.BlockEntity
import io.karelisio.noterial.data.TextEntity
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
        val p = plan(new, "sha-new", old, mapOf(old to "sha-old"))
        assertTrue(p.upload)
        assertEquals(old, p.delete)
    }

    @Test
    fun gitBlobShaMatchesGit() {
        // git hash-object sur "hello\n"
        assertEquals("ce013625030ba8dba906f756967f9e9ca394464a", gitBlobSha("hello\n".toByteArray()))
    }

    // --- réception ---

    @Test
    fun whoChangedDecides() {
        assertEquals(Incoming.NONE, incoming("s1", "s1", "s1"))
        assertEquals(Incoming.NONE, incoming("s2", "s1", "s1")) // changé ici : à envoyer
        assertEquals(Incoming.PULL, incoming("s1", "s1", "s2")) // changé ailleurs
        assertEquals(Incoming.PULL, incoming(null, null, "s1")) // nouveau texte
        assertEquals(Incoming.CONFLICT, incoming("s2", "s1", "s3"))
        assertEquals(Incoming.NONE, incoming("s2", "s1", "s2")) // envoyé, mais appli tuée avant de le noter
    }

    @Test
    fun aChangeBeatsADeletion() {
        assertEquals(Incoming.TRASH, incoming("s1", "s1", null))
        assertEquals(Incoming.NONE, incoming("s2", "s1", null)) // changé ici, supprimé ailleurs : renvoyé
        assertEquals(Incoming.PULL, incoming(null, "s1", "s2")) // supprimé ici, changé ailleurs : revient
        assertEquals(Incoming.NONE, incoming(null, "s1", "s1")) // supprimé ici : à retirer
    }

    @Test
    fun emptiedRepoIsNotADeletion() {
        assertTrue(wiped(missing = 3, known = 3, remoteTexts = 0))
        assertTrue(wiped(missing = 40, known = 50, remoteTexts = 10))
        assertFalse(wiped(missing = 2, known = 10, remoteTexts = 8))
        assertFalse(wiped(missing = 0, known = 0, remoteTexts = 0))
    }

    @Test
    fun onlyWordsMakeAConflict() {
        val base = text to listOf(BlockEntity("b1", text.id, "COUPLET", 0, "Je trace ma route entre deux lampadaires"))
        val pinned = base.copy(first = text.copy(pinned = true))
        fun words(s: String) = base.copy(second = base.second.map { it.copy(content = s) })
        assertEquals(Winner.LOCAL, winner(null, base, pinned))
        assertEquals(Winner.REMOTE, winner(base, pinned, words("Le bitume répond")))
        assertEquals(Winner.LOCAL, winner(base, words("Le bitume répond"), pinned))
        assertEquals(Winner.BOTH, winner(base, words("Le bitume répond"), words("À chaque pas")))
        assertEquals(Winner.BOTH, winner(null, base, words("À chaque pas")))
    }

    // --- envoi ---

    @Test
    fun plans() {
        assertEquals(Plan(false, null), plan("a.md", "s1", "a.md", mapOf("a.md" to "s1")))
        assertEquals(Plan(true, null), plan("a.md", "s2", "a.md", mapOf("a.md" to "s1")))
        assertEquals(Plan(true, null), plan("a.md", "s1", null, emptyMap()))
        assertEquals(Plan(false, "a.md"), plan(null, null, "a.md", mapOf("a.md" to "s1")))
        assertEquals(Plan(false, null), plan(null, null, "a.md", emptyMap()))
    }

    @Test
    fun memoPlans() {
        val blocks = setOf("b1")
        assertEquals(MemoPlan(setOf("b1_1"), setOf("b1_2"), emptySet(), emptySet()), memoPlan(setOf("b1_1"), setOf("b1_2"), emptySet(), blocks))
        assertEquals(MemoPlan(emptySet(), emptySet(), setOf("b1_1"), setOf("b1_2")), memoPlan(setOf("b1_1"), setOf("b1_2"), setOf("b1_1", "b1_2"), blocks))
        assertEquals(MemoPlan(emptySet(), emptySet(), emptySet(), emptySet()), memoPlan(emptySet(), setOf("disparu_1"), emptySet(), blocks))
    }

    @Test
    fun otherVersionIsANewTextWithNewIds() {
        val blocks = listOf(BlockEntity("b1", text.id, "REFRAIN", 0, "On compte les étoiles sur les toits"))
        val (copy, copyBlocks) = otherVersion(text, blocks, now = 1_800_000_000_000, zone = ZoneOffset.UTC)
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
