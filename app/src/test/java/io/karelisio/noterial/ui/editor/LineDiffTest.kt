package io.karelisio.noterial.ui.editor

import org.junit.Assert.assertEquals
import org.junit.Test

class LineDiffTest {
    @Test
    fun addsAndRemoves() {
        val old = listOf("[Couplet]", "La ville dort", "Moi j'écris")
        val new = listOf("[Couplet]", "La ville veille", "Moi j'écris", "Jusqu'à l'aube")
        assertEquals(
            listOf(
                DiffLine(DiffKind.SAME, "[Couplet]"),
                DiffLine(DiffKind.REMOVED, "La ville dort"),
                DiffLine(DiffKind.ADDED, "La ville veille"),
                DiffLine(DiffKind.SAME, "Moi j'écris"),
                DiffLine(DiffKind.ADDED, "Jusqu'à l'aube"),
            ),
            lineDiff(old, new),
        )
    }

    @Test
    fun emptySides() {
        assertEquals(listOf(DiffLine(DiffKind.ADDED, "a")), lineDiff(emptyList(), listOf("a")))
        assertEquals(listOf(DiffLine(DiffKind.REMOVED, "a")), lineDiff(listOf("a"), emptyList()))
    }
}
