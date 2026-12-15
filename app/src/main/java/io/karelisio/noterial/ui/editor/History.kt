package io.karelisio.noterial.ui.editor

/**
 * Pile annuler/rétablir d'instantanés. La frappe est regroupée : un instantané n'est pris
 * qu'après [pauseMs] sans modification ; une opération structurelle en prend toujours un.
 */
class History<T>(private val pauseMs: Long = 1000, private val limit: Int = 200) {
    private val undo = ArrayDeque<T>()
    private val redo = ArrayDeque<T>()
    private var lastTyping = Long.MIN_VALUE

    val canUndo get() = undo.isNotEmpty()
    val canRedo get() = redo.isNotEmpty()

    /** À appeler avec l'état d'avant la modification. */
    fun record(before: T, now: Long, structural: Boolean) {
        if (structural || lastTyping == Long.MIN_VALUE || now - lastTyping > pauseMs) {
            undo.addLast(before)
            if (undo.size > limit) undo.removeFirst()
        }
        lastTyping = if (structural) Long.MIN_VALUE else now
        redo.clear()
    }

    fun undo(current: T): T? = undo.removeLastOrNull()?.also { redo.addLast(current); lastTyping = Long.MIN_VALUE }

    fun redo(current: T): T? = redo.removeLastOrNull()?.also { undo.addLast(current); lastTyping = Long.MIN_VALUE }
}
