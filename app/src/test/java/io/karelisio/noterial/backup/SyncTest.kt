package io.karelisio.noterial.backup

import androidx.work.Configuration
import androidx.work.WorkManager
import io.karelisio.noterial.AppGraph
import io.karelisio.noterial.audio.memoDir
import io.karelisio.noterial.data.BlockEntity
import io.karelisio.noterial.data.TextEntity
import io.karelisio.noterial.markdown.MarkdownCodec
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.io.File
import java.io.IOException

/** Synchro complète (vraie base Room, GitHub en mémoire) : aucun mot ne doit disparaître. */
@RunWith(RobolectricTestRunner::class)
class SyncTest {
    private val gh = FakeGitHub()
    private val dao get() = AppGraph.dao

    @Before
    fun workManager() {
        if (!WorkManager.isInitialized()) WorkManager.initialize(RuntimeEnvironment.getApplication(), Configuration.Builder().build())
    }

    private fun sync() = runBlocking { Backup.sync(gh, "moi/textes") }
    private fun text(id: String, title: String = "Néons") = TextEntity(id, title, createdAt = 1_000, updatedAt = 1_000)
    private fun save(id: String, words: String, title: String = "Néons") = runBlocking {
        dao.save(text(id, title), listOf(BlockEntity("bloc-$id", id, "COUPLET", 0, words)))
    }
    private fun words(id: String) = runBlocking { dao.blocks(id).joinToString("\n") { it.content } }
    private fun live() = runBlocking { AppGraph.backup.texts().filter { it.deletedAt == null } }

    /** L'autre téléphone réécrit le fichier de [id]. */
    private fun remoteWords(id: String, words: String, title: String = "Néons") =
        gh.write(textPath(text(id, title)), MarkdownCodec.encode(text(id, title), listOf(BlockEntity("bloc-$id", id, "COUPLET", 0, words))))

    @Test
    fun sendsThenStaysQuiet() {
        save("texte-1", "La ville dort encore")
        sync()
        assertTrue("La ville dort encore" in gh.read(gh.texts.single()))
        sync()
        sync()
        assertEquals(1, gh.commitCount)
    }

    @Test
    fun newTextFromTheOtherPhoneArrives() {
        remoteWords("texte-2", "Écrit ailleurs")
        gh.write(memosDir(gh.texts.single()) + "bloc-texte-2_5.m4a", byteArrayOf(1, 2, 3))
        sync()
        assertEquals("Écrit ailleurs", words("texte-2"))
        assertEquals(3, File(memoDir("texte-2"), "bloc-texte-2_5.m4a").length())
        assertEquals(0, gh.commitCount)
    }

    @Test
    fun remoteChangeReplacesAndKeepsAVersion() = runBlocking {
        save("texte-1", "Premier jet")
        sync()
        remoteWords("texte-1", "Deuxième jet")
        sync()
        assertEquals("Deuxième jet", words("texte-1"))
        assertEquals(1, live().size)
        assertTrue(AppGraph.backup.hasVersions("texte-1"))
        assertEquals(1, gh.commitCount) // rien à renvoyer
    }

    @Test
    fun changedOnBothSidesKeepsBoth() {
        save("texte-1", "Premier jet")
        sync()
        save("texte-1", "Version du téléphone")
        remoteWords("texte-1", "Version d'ailleurs")
        sync()
        assertEquals("Version du téléphone", words("texte-1"))
        assertEquals(setOf("Version du téléphone", "Version d'ailleurs"), live().map { words(it.id) }.toSet())
        sync()
        assertEquals(2, live().size) // pas de copie en plus
        assertEquals(2, gh.texts.size)
        // Second conflit, même date : l'autre version est encore gardée.
        save("texte-1", "Téléphone, encore")
        remoteWords("texte-1", "Ailleurs, encore")
        sync()
        assertTrue(live().any { words(it.id) == "Ailleurs, encore" })
    }

    @Test
    fun deletionsTravelButNeverOverAChange() = runBlocking {
        save("texte-1", "À supprimer ailleurs", "Un")
        save("texte-2", "Changé ici", "Deux")
        save("texte-3", "Supprimé ici", "Trois")
        sync()
        gh.files.remove(textPath(text("texte-1", "Un")))
        gh.files.remove(textPath(text("texte-2", "Deux")))
        save("texte-2", "Changé ici, encore", "Deux")
        dao.update(dao.text("texte-3")!!.copy(deletedAt = 5))
        sync()
        assertNotNull(dao.text("texte-1")!!.deletedAt)
        assertEquals("À supprimer ailleurs", words("texte-1"))
        assertNull(dao.text("texte-2")!!.deletedAt)
        assertTrue("encore" in gh.read(gh.texts.single()))
    }

    @Test
    fun emptiedRepoDeletesNothing() {
        repeat(3) { save("texte-$it", "Paroles $it", "Titre $it") }
        sync()
        gh.files.clear()
        sync()
        assertEquals(3, live().size)
        assertEquals(3, gh.texts.size)
    }

    @Test
    fun publicRepoReceivesNothing() {
        save("texte-1", "Privé")
        gh.private = false
        try {
            sync()
            fail("dépôt public accepté")
        } catch (_: GitHubError) {
        }
        assertTrue(gh.files.isEmpty())
    }

    @Test
    fun cutDuringTheSendIsRetriedWithoutConflict() {
        save("texte-1", "Premier jet")
        gh.failNextPush = true
        try {
            sync()
            fail("coupure ignorée")
        } catch (_: IOException) {
        }
        assertEquals("Premier jet", words("texte-1"))
        sync()
        assertEquals(1, live().size)
        assertEquals(1, gh.texts.size)
    }

    @Test
    fun renamedRepoIsFollowed() {
        save("texte-1", "Premier jet")
        gh.name = "moi/carnet"
        sync()
        assertEquals(1, gh.texts.size)
        assertEquals("moi/carnet", Backup.state.value.repo)
    }

    @Test
    fun memosGoBothWays() {
        save("texte-1", "Avec la voix")
        val dir = memoDir("texte-1").apply { mkdirs() }
        File(dir, "bloc-texte-1_1.m4a").writeBytes(byteArrayOf(1))
        File(dir, "bloc-texte-1_2.m4a").writeBytes(byteArrayOf(2))
        sync()
        assertEquals(2, gh.memos.size)
        File(dir, "bloc-texte-1_1.m4a").delete() // effacé ici
        gh.files.remove(gh.memos.single { it.endsWith("_2.m4a") }) // effacé ailleurs
        sync()
        assertTrue(gh.memos.isEmpty())
        assertTrue(dir.list()!!.isEmpty())
    }

    @Test
    fun memosFollowARename() {
        save("texte-1", "Avec la voix")
        File(memoDir("texte-1").apply { mkdirs() }, "bloc-texte-1_1.m4a").writeBytes(byteArrayOf(1))
        sync()
        save("texte-1", "Avec la voix", title = "Nouveau titre")
        sync()
        assertEquals(memosDir(gh.texts.single()) + "bloc-texte-1_1.m4a", gh.memos.single())
        assertTrue(gh.texts.single().startsWith("nouveau-titre"))
    }

    @Test
    fun filesEditedByHandLoseNothing() {
        gh.write("README.md", "# Mon dépôt")
        gh.write("a.md", "---\nid: main-1\ntitle: \"Écrit sur GitHub\"\n---\nUne ligne hors bloc\n")
        gh.write("evil.md", "---\nid: ../../databases\n---\n## Couplet\nx\n")
        sync()
        assertEquals("Une ligne hors bloc", words("main-1"))
        assertEquals(1, live().size)
        assertTrue("README.md" in gh.files)
        val commits = gh.commitCount
        sync() // fichier remis au propre une seule fois
        assertEquals(commits, gh.commitCount)
        assertFalse(File(AppGraph.memosRoot, "../../databases/x").exists())
    }

    @Test
    fun unreadableRemoteFileIsKeptBeforeBeingReplaced() {
        save("texte-1", "Version du téléphone")
        sync()
        gh.write(gh.texts.single(), "plus de front matter\nmais des paroles")
        sync()
        assertEquals("Version du téléphone", words("texte-1"))
        assertTrue(live().any { "mais des paroles" in words(it.id) })
    }
}
