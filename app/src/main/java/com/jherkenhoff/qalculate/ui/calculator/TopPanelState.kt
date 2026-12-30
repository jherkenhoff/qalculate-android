package com.jherkenhoff.qalculate.ui.calculator

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateTo
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity
import kotlin.math.abs

/** Flings faster than this (px/s) decide the target by direction alone. */
private const val FlingThreshold = 800f

/**
 * State of the top sheet. [fraction] is 0 when collapsed and 1 when fully expanded.
 * All drag deltas are in px, positive = finger moving down = expanding.
 */
@Stable
class TopPanelState {
    var fraction by mutableFloatStateOf(0f)
        private set

    /** Travel distance between collapsed and expanded. Set by the layout while measuring. */
    var travelPx = 0f

    /** When false, the sheet cannot be expanded (drags, flings, [expand] and [toggle] only collapse). */
    var enabled = true

    /** Called with the sheet's fraction once [settle] or [collapse] finishes animating. */
    var onSettled: ((Float) -> Unit)? = null

    // Incremented to abort a running animation as soon as something else moves the sheet.
    private var generation = 0

    /** Moves the sheet by [delta] px and returns the part of it that was used. */
    fun dragBy(delta: Float): Float {
        if (travelPx <= 0f || (delta > 0f && !enabled)) return 0f
        generation++
        val old = fraction
        fraction = (old + delta / travelPx).coerceIn(0f, 1f)
        return (fraction - old) * travelPx
    }

    /** Animates to the anchor that matches the release [velocity] (px/s). */
    suspend fun settle(velocity: Float) {
        val expand = if (abs(velocity) > FlingThreshold) velocity > 0f else fraction > 0.5f
        animateTo(if (expand && enabled) 1f else 0f, velocity)
    }

    suspend fun collapse() = animateTo(0f)

    /** Expands the sheet; ignored while [enabled] is false. */
    suspend fun expand() { if (enabled) animateTo(1f) }

    /** Expands if the sheet is collapsed, collapses if it is expanded. */
    suspend fun toggle() = animateTo(if (fraction > 0.5f) 0f else if (enabled) 1f else 0f)

    private suspend fun animateTo(target: Float, velocity: Float = 0f) {
        val myGeneration = ++generation
        val initialVelocity = if (travelPx > 0f) velocity / travelPx else 0f
        AnimationState(initialValue = fraction, initialVelocity = initialVelocity).animateTo(
            targetValue = target,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow, visibilityThreshold = 0.001f),
        ) {
            if (myGeneration != generation) cancelAnimation()
            else fraction = value.coerceIn(0f, 1f)
        }
        onSettled?.invoke(fraction)
    }

    /**
     * Connects the history list to the sheet. Dragging down expands the sheet first and
     * scrolls the list afterwards; dragging up scrolls the list to its newest entry
     * first and collapses the sheet with what is left over.
     */
    val nestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset =
            if (source == NestedScrollSource.UserInput && available.y > 0f)
                Offset(0f, dragBy(available.y))
            else Offset.Zero

        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset =
            if (source == NestedScrollSource.UserInput && available.y < 0f)
                Offset(0f, dragBy(available.y))
            else Offset.Zero

        override suspend fun onPreFling(available: Velocity): Velocity {
            // Only take over the fling if the sheet was left between its two anchors
            if (fraction <= 0f || fraction >= 1f) return Velocity.Zero
            settle(available.y)
            return available
        }
    }
}

@Composable
fun rememberTopPanelState(): TopPanelState = remember { TopPanelState() }
