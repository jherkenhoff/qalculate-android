package com.jherkenhoff.qalculate.model

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UndoManagerTest {

    private class FakeClock(var now: Long = 0L) {
        fun advance(ms: Long) {
            now += ms
        }
    }

    private fun newManager(windowMs: Long = 400L, clock: FakeClock) =
        UndoManager<String>(groupingWindowMs = windowMs, nowMs = { clock.now })

    // Basic lifecycle

    @Test
    fun `Should report no undo and no redo in the initial state`() {
        val manager = newManager(clock = FakeClock())
        val state = manager.state.value

        assertFalse(state.canUndo)
        assertFalse(state.canRedo)
        assertTrue(state.undoStack.isEmpty())
        assertTrue(state.redoStack.isEmpty())
    }

    @Test
    fun `Undo should return the pre-change snapshot and enable redo`() {
        val manager = newManager(clock = FakeClock())
        manager.snapshot("A")

        assertEquals("A", manager.undo("B"))
        assertTrue(manager.state.value.canRedo)

        // Nothing left to undo
        assertNull(manager.undo("C"))
    }

    @Test
    fun `Redo should restore the state that was undone`() {
        val manager = newManager(clock = FakeClock())
        manager.snapshot("A")
        assertEquals("A", manager.undo("B"))

        assertEquals("B", manager.redo("A"))
        assertFalse(manager.state.value.canRedo)
        assertNull(manager.redo("B"))
    }

    @Test
    fun `Multi-level undo should pop snapshots in LIFO order`() {
        val clock = FakeClock()
        val manager = newManager(clock = clock)
        manager.snapshot("A")
        clock.advance(1000)
        manager.snapshot("B")

        assertEquals("B", manager.undo("C"))
        assertEquals("A", manager.undo("B"))
        assertNull(manager.undo("A"))
    }

    @Test
    fun `Pending snapshot should only be pushed lazily on undo`() {
        val manager = newManager(clock = FakeClock())
        manager.snapshot("A")

        // Snapshot alone must not create undo history
        assertFalse(manager.state.value.canUndo)
        assertTrue(manager.state.value.undoStack.isEmpty())

        assertEquals("A", manager.undo("B"))
    }

    // Grouping

    @Test
    fun `Snapshots within the window should collapse to the earliest snapshot`() {
        val clock = FakeClock()
        val manager = newManager(clock = clock)
        manager.snapshot("A")
        clock.advance(100)
        manager.snapshot("B")
        clock.advance(100)
        manager.snapshot("C")

        // One undo jumps back before the whole group
        assertEquals("A", manager.undo("D"))
    }

    @Test
    fun `Snapshot after the window should start a new group`() {
        val clock = FakeClock()
        val manager = newManager(clock = clock)
        manager.snapshot("A")
        clock.advance(100)
        manager.snapshot("B")
        clock.advance(4900)
        manager.snapshot("C")

        assertEquals("C", manager.undo("D"))
        assertEquals("A", manager.undo("C"))
    }

    @Test
    fun `Snapshot at exactly groupingWindowMs should stay in the same group`() {
        val clock = FakeClock()
        val manager = newManager(clock = clock)
        manager.snapshot("A")
        clock.advance(400)
        manager.snapshot("B")

        // Code checks `>`, not `>=`: exactly the window stays in the group
        assertEquals("A", manager.undo("C"))
    }

    @Test
    fun `Zero grouping window should make every snapshot its own group`() {
        val clock = FakeClock()
        val manager = newManager(windowMs = 0, clock = clock)
        manager.snapshot("A")
        clock.advance(1)
        manager.snapshot("B")

        assertEquals("B", manager.undo("C"))
        assertEquals("A", manager.undo("B"))
    }

    // Redo invalidation & clear

    @Test
    fun `New snapshot should kill redo history`() {
        val manager = newManager(clock = FakeClock())
        manager.snapshot("A")
        assertEquals("A", manager.undo("B"))
        assertTrue(manager.state.value.canRedo)

        manager.snapshot("A")

        assertFalse(manager.state.value.canRedo)
        assertNull(manager.redo("A"))
    }

    @Test
    fun `Redo history should be preserved across undo after redo`() {
        val clock = FakeClock()
        val manager = newManager(clock = clock)
        manager.snapshot("s0")
        clock.advance(1000)
        manager.snapshot("s1")
        clock.advance(1000)
        manager.snapshot("s2")

        assertEquals("s2", manager.undo("s3"))
        assertEquals("s1", manager.undo("s2"))
        assertEquals("s2", manager.redo("s1"))
        assertEquals("s1", manager.undo("s2"))

        // The redone states must still be reachable
        assertTrue(manager.state.value.canRedo)
        assertEquals("s2", manager.redo("s1"))
        assertEquals("s3", manager.redo("s2"))
        assertFalse(manager.state.value.canRedo)
    }

    @Test
    fun `Clear should reset undo redo and pending snapshots`() {
        val clock = FakeClock()
        val manager = newManager(clock = clock)
        manager.snapshot("A")
        assertEquals("A", manager.undo("S1"))
        assertEquals("S1", manager.redo("A"))
        clock.advance(1000)
        manager.snapshot("S1")

        assertTrue(manager.state.value.canUndo)

        manager.clear()

        assertFalse(manager.state.value.canUndo)
        assertFalse(manager.state.value.canRedo)
        assertNull(manager.undo("X"))
        assertNull(manager.redo("X"))

        // A subsequent snapshot starts fresh
        manager.snapshot("Z")
        assertEquals("Z", manager.undo("X"))
    }

    // StateFlow emission

    @Test
    fun `State should re-emit on every mutation`() = runBlocking {
        val manager = newManager(clock = FakeClock())
        val emissions = mutableListOf<UndoState<String>>()
        val collector = launch(Dispatchers.Default) {
            manager.state.collect { emissions.add(it) }
        }
        delay(100) // ensure the collector is registered

        manager.snapshot("A")
        manager.undo("B")
        delay(100)
        manager.redo("A")
        delay(100)
        collector.cancel()

        // Initial emission + one each for undo and redo.
        // (A snapshot alone does not change canUndo/canRedo, so no emission is
        // expected for it.) The undo/redo emissions require each mutation to
        // publish a new UndoState value, not an in-place deque mutation.
        assertEquals(3, emissions.size)
        assertFalse(emissions[0].canUndo)
        assertFalse(emissions[0].canRedo)
        // After undo: the single snapshot was popped, so only redo is available
        assertFalse(emissions[1].canUndo)
        assertTrue(emissions[1].canRedo)
        // After redo: the current state was pushed back onto the undo stack
        assertTrue(emissions[2].canUndo)
        assertFalse(emissions[2].canRedo)
    }
}
