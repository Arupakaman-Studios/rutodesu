package com.arupakaman.rutodesu.uiModules.home

import androidx.compose.animation.core.animate
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity

/** Folds the artwork away as the list is dragged up, and unfolds it once the list is back at its top. */
@Stable
class CollapsingState(initialFraction: Float = 0f) {
    /** 0 is fully visible, 1 is folded away. */
    var fraction by mutableFloatStateOf(initialFraction)
        private set

    /** Artwork height in pixels, set during layout. */
    var range = 0f

    val connection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset =
            if (available.y < 0) consume(available.y) else Offset.Zero

        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset =
            if (available.y > 0) consume(available.y) else Offset.Zero

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            if (fraction > 0f && fraction < 1f) {
                animate(fraction, if (fraction > 0.5f) 1f else 0f) { value, _ -> fraction = value }
            }
            return Velocity.Zero
        }
    }

    private fun consume(delta: Float): Offset {
        if (range <= 0f) return Offset.Zero
        val before = fraction
        fraction = (before - delta / range).coerceIn(0f, 1f)
        return Offset(0f, (before - fraction) * range)
    }

    companion object {
        val Saver = Saver<CollapsingState, Float>(save = { it.fraction }, restore = { CollapsingState(it) })
    }
}
