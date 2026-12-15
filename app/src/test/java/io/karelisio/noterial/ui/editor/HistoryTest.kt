package io.karelisio.noterial.ui.editor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class HistoryTest {
    @Test
    fun typingIsGroupedUntilPause() {
        val h = History<String>(pauseMs = 1000)
        h.record("", 0, false) // "a"
        h.record("a", 300, false) // "ab"
        h.record("ab", 600, false) // "abc"
        h.record("abc", 2000, false) // pause puis "abcd"
        assertEquals("abc", h.undo("abcd"))
        assertEquals("", h.undo("abc"))
        assertNull(h.undo(""))
        assertEquals("abc", h.redo(""))
        assertEquals("abcd", h.redo("abc"))
        assertFalse(h.canRedo)
    }

    @Test
    fun structuralAlwaysSnapshotsAndClearsRedo() {
        val h = History<String>()
        h.record("a", 0, false) // "ab"
        h.record("ab", 10, true) // bloc ajouté → "ab+"
        h.record("ab+", 20, false) // frappe juste après : nouvel instantané
        assertEquals("ab+", h.undo("ab+c"))
        assertEquals("ab", h.undo("ab+"))
        h.record("ab", 30, true)
        assertFalse(h.canRedo)
    }
}
