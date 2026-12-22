package io.karelisio.noterial.widget

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import io.karelisio.noterial.AppGraph
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class QuickIdeaTest {
    private fun ideas() = runBlocking { AppGraph.backup.texts().map { AppGraph.dao.blocks(it.id).single().content } }

    @Test
    fun leavingWithoutAButtonKeepsTheIdeaOnce() {
        val activity = Robolectric.buildActivity(QuickIdeaActivity::class.java).setup()
        activity.get().field!!.setTextAndPlaceCursorAtEnd("Une punchline")
        activity.pause().stop()
        assertTrue(activity.get().isFinishing)
        activity.destroy()
        val end = System.nanoTime() + 5_000_000_000
        while (ideas().isEmpty() && System.nanoTime() < end) Thread.sleep(10)
        assertEquals(listOf("Une punchline"), ideas())
    }
}
