package com.arupakaman.rutodesu.uiModules.navigation

import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.arupakaman.rutodesu.R
import com.arupakaman.rutodesu.uiModules.theme.RutodesuTheme
import com.arupakaman.rutodesu.uiModules.theme.TextStyles
import kotlinx.coroutines.launch

val DrawerClosedWidth = 50.dp
private val DrawerOpenWidth = 250.dp

/** How far the drawer is open: 0 is closed, 1 is fully open. */
@Stable
class SideDrawerState(isOpen: Boolean = false) {
    private val animatable = Animatable(if (isOpen) 1f else 0f)

    val progress: Float get() = animatable.value

    /** True while the drawer is open or on its way there. */
    val isOpen: Boolean by derivedStateOf { animatable.targetValue > 0.5f }

    suspend fun toggle() = settle(open = !isOpen)
    suspend fun close() = settle(open = false)
    suspend fun settle(open: Boolean) {
        animatable.animateTo(if (open) 1f else 0f, tween(ANIMATION_MILLIS))
    }

    suspend fun dragBy(fraction: Float) = animatable.snapTo((progress + fraction).coerceIn(0f, 1f))

    private companion object {
        const val ANIMATION_MILLIS = 350
    }
}

data class DrawerItem(@param:StringRes val label: Int, val isSelected: Boolean, val onClick: () -> Unit)

/**
 * The app's signature drawer. It always shows as a narrow strip on the right and is dragged or
 * tapped open, fading the content next to it.
 */
@Composable
fun SideDrawerLayout(
    state: SideDrawerState,
    items: List<DrawerItem>,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()
    Box(modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .padding(end = DrawerClosedWidth)
                .graphicsLayer { alpha = 1f - state.progress / 2 }
        ) {
            content()
        }
        if (state.isOpen) {
            // Tapping beside the open drawer closes it.
            Box(
                Modifier
                    .fillMaxSize()
                    .clickable(interactionSource = null, indication = null) { scope.launch { state.close() } }
            )
        }
        DrawerPanel(state, items, Modifier.align(Alignment.CenterEnd))
    }
}

@Composable
private fun DrawerPanel(state: SideDrawerState, items: List<DrawerItem>, modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    val palette = RutodesuTheme.palette
    val travel = with(LocalDensity.current) { (DrawerOpenWidth - DrawerClosedWidth).toPx() }
    val isListVisible by remember(state) { derivedStateOf { state.progress > 0f } }

    Box(
        modifier
            .fillMaxHeight()
            .layout { measurable, constraints ->
                val width = DrawerClosedWidth.toPx() + travel * state.progress
                val placeable = measurable.measure(
                    constraints.copy(minWidth = width.toInt(), maxWidth = width.toInt())
                )
                layout(placeable.width, placeable.height) { placeable.place(0, 0) }
            }
            .clip(RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp))
            .background(palette.drawer)
            .draggable(
                state = rememberDraggableState { delta -> scope.launch { state.dragBy(-delta / travel) } },
                orientation = Orientation.Horizontal,
                onDragStopped = { velocity ->
                    val open = if (kotlin.math.abs(velocity) > FLING_VELOCITY) velocity < 0 else state.progress > 0.5f
                    scope.launch { state.settle(open) }
                }
            )
    ) {
        if (isListVisible) {
            Box(Modifier.fillMaxSize().padding(horizontal = 25.dp).clipToBounds()) {
                Column(
                    Modifier
                        .align(Alignment.TopStart)
                        .requiredWidth(DrawerOpenWidth - 50.dp)
                        .graphicsLayer { alpha = state.progress }
                        .padding(top = 34.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 20.dp)
                ) {
                    items.forEach { DrawerRow(it) }
                }
            }
        }

        val toggle = { scope.launch { state.toggle() }; Unit }
        DrawerDots(stringResource(R.string.cont_desc_drawer_icon), toggle, Modifier.align(Alignment.TopStart))
        DrawerDots(contentDescription = null, toggle, Modifier.align(Alignment.TopEnd))
        Image(
            painter = painterResource(R.drawable.ic_ruto_text_jp),
            contentDescription = null,
            colorFilter = ColorFilter.tint(palette.icon),
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 2.dp).width(24.dp)
        )
    }
}

@Composable
private fun DrawerDots(contentDescription: String?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.ic_circles_menu),
        contentDescription = contentDescription,
        colorFilter = ColorFilter.tint(RutodesuTheme.palette.icon),
        modifier = modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = 24.dp),
                role = Role.Button,
                onClick = onClick
            )
            .padding(top = 10.dp, bottom = 10.dp)
            .size(24.dp)
    )
}

@Composable
private fun DrawerRow(item: DrawerItem) {
    Text(
        text = stringResource(item.label),
        style = TextStyles.menu,
        color = RutodesuTheme.palette.text,
        textDecoration = if (item.isSelected) TextDecoration.Underline else null,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = item.onClick)
            .semantics { selected = item.isSelected }
            .padding(horizontal = 10.dp, vertical = 15.dp)
    )
}

private const val FLING_VELOCITY = 800f
