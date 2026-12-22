package io.karelisio.noterial.ui.editor

import android.os.Looper
import androidx.lifecycle.ViewModelStore
import io.karelisio.noterial.AppGraph
import io.karelisio.noterial.backup.Backup
import io.karelisio.noterial.data.BlockEntity
import io.karelisio.noterial.data.BlockType
import io.karelisio.noterial.data.NoterialDb
import io.karelisio.noterial.data.TextEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class EditorViewModelTest {
    private val store = ViewModelStore()

    private fun waitFor(what: String, check: suspend () -> Boolean) {
        val end = System.nanoTime() + 10_000_000_000
        while (System.nanoTime() < end) {
            shadowOf(Looper.getMainLooper()).idle()
            if (runBlocking { check() }) return
            Thread.sleep(10)
        }
        throw AssertionError("jamais arrivé : $what")
    }

    private fun open(id: String) = EditorViewModel(id).also { vm ->
        store.put(id, vm)
        waitFor("texte chargé") { vm.doc != null }
    }

    private fun words(id: String) = runBlocking { AppGraph.dao.blocks(id).joinToString("\n") { it.content } }

    @Test
    fun emptiedTextGoesToTheTrashWithItsWords() {
        val vm = open("t")
        val block = vm.doc!!.blocks.single().id
        vm.setContent(block, "Un couplet entier")
        waitFor("écrit") { words("t") == "Un couplet entier" }
        for (n in 16 downTo 0) vm.setContent(block, "Un couplet entier".take(n))
        store.clear()
        waitFor("à la corbeille") { AppGraph.dao.text("t")?.deletedAt != null }
        assertEquals("Un couplet entier", words("t"))
    }

    @Test
    fun textNeverFilledIsRemoved() {
        val vm = open("t")
        vm.toggleCollapsed(vm.doc!!.blocks.single().id)
        waitFor("écrit") { AppGraph.dao.text("t") != null }
        store.clear()
        waitFor("supprimé") { AppGraph.dao.text("t") == null }
    }

    @Test
    fun receivedVersionShowsInTheOpenEditorAndCanBeUndone() {
        runBlocking { AppGraph.dao.save(TextEntity("t", "Néons", createdAt = 1, updatedAt = 1), listOf(BlockEntity("b", "t", "COUPLET", 0, "Ici"))) }
        val vm = open("t")
        val field = vm.field(vm.doc!!.blocks.single())
        val received = Thread { runBlocking { EditorViewModel.receive("t", vm.doc!!.text, listOf(BlockEntity("b", "t", "COUPLET", 0, "Ailleurs"))) } }.apply { start() }
        waitFor("reçu") { !received.isAlive }
        assertEquals("Ailleurs", field.text.toString())
        vm.undo()
        assertEquals("Ici", field.text.toString())
    }

    @Test
    fun undoPutsTheCursorWhereTheTextChanged() {
        val vm = open("t")
        val block = vm.doc!!.blocks.single()
        val field = vm.field(block)
        vm.setContent(block.id, "un deux trois")
        vm.setType(block.id, BlockType.PONT) // coupe le groupe de frappe
        vm.setContent(block.id, "un trois")
        vm.undo()
        assertEquals("un deux trois", field.text.toString())
        vm.redo()
        assertEquals("un trois", field.text.toString())
        assertEquals(3, field.selection.start)
    }

    @Test
    fun foldingABlockKeepsTheLastChangeDate() {
        runBlocking { AppGraph.dao.save(TextEntity("t", "Néons", createdAt = 1, updatedAt = 1), listOf(BlockEntity("b", "t", "COUPLET", 0, "Ici"))) }
        val vm = open("t")
        vm.setContent("b", "Ici et là")
        waitFor("écrit") { words("t") == "Ici et là" }
        val changed = runBlocking { AppGraph.dao.text("t")!!.updatedAt }
        vm.toggleCollapsed("b")
        waitFor("replié") { AppGraph.dao.blocks("t").single().collapsed }
        assertEquals(changed, runBlocking { AppGraph.dao.text("t")!!.updatedAt })
    }

    @Test
    fun splitAtBlankLines() {
        val vm = open("t")
        val block = vm.doc!!.blocks.single()
        val field = vm.field(block)
        vm.setContent(block.id, "a\nb\n\n \nc")
        vm.split(block.id)
        assertEquals(listOf("a\nb", "c"), vm.doc!!.blocks.map { it.content })
        assertEquals("a\nb", field.text.toString())
        vm.undo()
        assertEquals(1, vm.doc!!.blocks.size)
    }

    @Test
    fun fullPhoneWarnsThenWritesWhenThereIsRoom() {
        val vm = open("t")
        val block = vm.doc!!.blocks.single().id
        vm.setContent(block, "Avant")
        waitFor("écrit") { words("t") == "Avant" }
        val db = Backup::class.java.getDeclaredField("db").apply { isAccessible = true }.get(Backup) as NoterialDb
        val sqlite = db.openHelper.writableDatabase
        sqlite.execSQL("CREATE TRIGGER plein BEFORE INSERT ON blocks BEGIN SELECT RAISE(ABORT, 'plein'); END") // toute écriture refusée
        val long = "Des paroles ".repeat(20_000)
        vm.setContent(block, long)
        waitFor("alerte") { vm.saveFailed }
        assertEquals("Avant", words("t"))
        sqlite.execSQL("DROP TRIGGER plein")
        waitFor("écrit après coup") { !vm.saveFailed }
        assertEquals(long, words("t"))
    }

}
