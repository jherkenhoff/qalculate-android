package com.jherkenhoff.qalculate.domain.model

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class UndoState<T> (
    val undoStack: ArrayDeque<T> = ArrayDeque<T>(),
    val redoStack: ArrayDeque<T> = ArrayDeque<T>(),
) {
    val canUndo get() = undoStack.isNotEmpty()
    val canRedo get() = redoStack.isNotEmpty()
}

class UndoManager<T : Any>(
    private val groupingWindowMs: Long = 400L,
    private val nowMs: () -> Long = { System.currentTimeMillis() }
) {

    private val _state = MutableStateFlow(UndoState<T>())
    val state: StateFlow<UndoState<T>> = _state

    private var pendingSnapshot: T? = null
    private var lastSnapshotTime = 0L

    /**
     * Publishes a new [UndoState] wrapping fresh deque copies so that every
     * effective mutation is `!=` the previous value and [StateFlow] re-emits.
     */
    private fun updateState(block: (UndoState<T>) -> UndoState<T>) {
        _state.value = block(_state.value).let {
            it.copy(
                undoStack = ArrayDeque(it.undoStack),
                redoStack = ArrayDeque(it.redoStack)
            )
        }
    }

    /** Must be called before applying the actual state change */
    fun snapshot(beforeChange: T) {
        val now = nowMs()

        // If this starts a new group
        if (now - lastSnapshotTime > groupingWindowMs) {
            // push previous pending snapshot
            val previous = pendingSnapshot
            if (previous != null) {
                updateState { s -> s.copy(undoStack = ArrayDeque(s.undoStack).also { it.addLast(previous) }) }
            }
            pendingSnapshot = beforeChange
        }

        // If still within grouping, keep earliest snapshot in the group
        if (pendingSnapshot == null) {
            pendingSnapshot = beforeChange
        }

        lastSnapshotTime = now
        updateState { s -> s.copy(redoStack = ArrayDeque()) } // new edits kill redo history
    }

    fun undo(currentState: T): T? {
        // Finalize pending snapshot into undo history
        val pending = pendingSnapshot
        pendingSnapshot = null
        if (pending != null) {
            updateState { s -> s.copy(undoStack = ArrayDeque(s.undoStack).also { it.addLast(pending) }) }
        }

        if (!_state.value.canUndo) return null

        val restored = ArrayDeque(_state.value.undoStack).removeLast()
        updateState { s ->
            s.copy(
                undoStack = ArrayDeque(s.undoStack).also { it.removeLast() },
                redoStack = ArrayDeque(s.redoStack).also { it.addLast(currentState) }
            )
        }
        return restored
    }

    fun redo(currentState: T): T? {
        if (!_state.value.canRedo) return null

        val restored = ArrayDeque(_state.value.redoStack).removeLast()
        updateState { s ->
            s.copy(
                undoStack = ArrayDeque(s.undoStack).also { it.addLast(currentState) },
                redoStack = ArrayDeque(s.redoStack).also { it.removeLast() }
            )
        }
        return restored
    }

    fun clear() {
        pendingSnapshot = null
        lastSnapshotTime = 0L
        updateState { s -> s.copy(undoStack = ArrayDeque(), redoStack = ArrayDeque()) }
    }
}
