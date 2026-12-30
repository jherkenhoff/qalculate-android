package com.jherkenhoff.qalculate.ui.calculator

import org.junit.Assert.assertEquals
import org.junit.Test

class TopSheetStateTest {
    private fun state() = TopSheetState().apply { travelPx = 200f }

    @Test
    fun dragByReturnsOnlyTheUsedDelta() {
        val state = state()
        assertEquals(50f, state.dragBy(50f), 0.01f)
        assertEquals(150f, state.dragBy(500f), 0.01f)
        assertEquals(1f, state.fraction, 0.001f)
        assertEquals(-200f, state.dragBy(-500f), 0.01f)
        assertEquals(0f, state.fraction, 0.001f)
    }

    @Test
    fun disabledSheetCannotExpand() {
        val state = state().apply { enabled = false }
        assertEquals(0f, state.dragBy(50f), 0.01f)
        assertEquals(0f, state.fraction, 0.001f)
    }
}
