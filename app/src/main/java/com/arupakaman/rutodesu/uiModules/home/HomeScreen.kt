package com.arupakaman.rutodesu.uiModules.home

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.rememberScrollableState
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.arupakaman.rutodesu.R
import com.arupakaman.rutodesu.root.InfoRow
import com.arupakaman.rutodesu.uiModules.theme.ReiRed
import com.arupakaman.rutodesu.uiModules.theme.RootedGreen
import com.arupakaman.rutodesu.uiModules.theme.RutodesuTheme
import com.arupakaman.rutodesu.uiModules.theme.TextStyles

/** What the check found, or that it has not run yet. */
enum class Verdict { UNCHECKED, ROOTED, NOT_ROOTED }

/** An underlined link beside the "information" title. */
data class InfoAction(@StringRes val label: Int, val onClick: () -> Unit)

/**
 * @param actions shown once a check has finished.
 * @param banner ad shown over the bottom of the artwork; empty in ad-free versions.
 */
@Composable
fun HomeScreen(
    verdict: Verdict,
    isChecking: Boolean,
    rows: List<InfoRow>,
    onCheck: () -> Unit,
    actions: List<InfoAction>,
    modifier: Modifier = Modifier,
    banner: @Composable () -> Unit = {}
) {
    BoxWithConstraints(modifier.fillMaxSize().padding(10.dp), contentAlignment = Alignment.TopCenter) {
        if (maxWidth > maxHeight) {
            Row(Modifier.widthIn(max = 1100.dp), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                Artwork(Modifier.weight(1f).fillMaxHeight(), banner)
                Column(Modifier.weight(1f)) {
                    Results(verdict, rows, actions, Modifier.weight(1f))
                    CheckButton(isChecked = verdict != Verdict.UNCHECKED, isChecking, onCheck)
                }
            }
        } else {
            val collapsing = rememberSaveable(saver = CollapsingState.Saver) { CollapsingState() }
            val columnWidth = minOf(maxWidth, 600.dp)
            val artHeight = minOf(columnWidth, maxHeight * 0.5f)
            val artHeightPx = with(LocalDensity.current) { artHeight.toPx() }
            SideEffect { collapsing.range = artHeightPx }

            Column(
                Modifier
                    .widthIn(max = columnWidth)
                    .nestedScroll(collapsing.connection)
                    // Lets a drag that starts outside the list fold the artwork too.
                    .scrollable(rememberScrollableState { 0f }, Orientation.Vertical)
            ) {
                Artwork(
                    Modifier
                        .fillMaxWidth()
                        .layout { measurable, constraints ->
                            val full = artHeight.roundToPx()
                            val placeable = measurable.measure(constraints.copy(minHeight = full, maxHeight = full))
                            val visible = (full * (1 - collapsing.fraction)).toInt()
                            layout(placeable.width, visible) { placeable.place(0, visible - full) }
                        }
                        .graphicsLayer { alpha = 1 - collapsing.fraction },
                    banner
                )
                Spacer(Modifier.height(10.dp))
                Results(verdict, rows, actions, Modifier.weight(1f))
                CheckButton(isChecked = verdict != Verdict.UNCHECKED, isChecking, onCheck)
            }
        }
        if (isChecking) {
            CircularProgressIndicator(Modifier.align(Alignment.Center), color = RutodesuTheme.palette.text)
        }
    }
}

@Composable
private fun Artwork(modifier: Modifier, banner: @Composable () -> Unit) {
    Box(modifier) {
        Image(
            painter = painterResource(R.drawable.img_ruto_art),
            contentDescription = stringResource(R.string.cont_desc_ruto_art_home),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp))
        )
        Box(Modifier.align(Alignment.BottomCenter)) { banner() }
    }
}

@Composable
private fun Results(verdict: Verdict, rows: List<InfoRow>, actions: List<InfoAction>, modifier: Modifier = Modifier) {
    val palette = RutodesuTheme.palette
    Column(modifier) {
        SectionTitle(stringResource(R.string.title_result))
        val (label, color) = when (verdict) {
            Verdict.UNCHECKED -> R.string.title_unchecked to palette.text
            Verdict.ROOTED -> R.string.title_rooted to RootedGreen
            Verdict.NOT_ROOTED -> R.string.title_not_rooted to ReiRed
        }
        Text(
            text = stringResource(label),
            style = TextStyles.result,
            color = color,
            modifier = Modifier.padding(top = 5.dp).semantics { liveRegion = LiveRegionMode.Polite }
        )
        Spacer(Modifier.height(20.dp))
        SectionTitle(stringResource(R.string.title_information)) {
            if (verdict != Verdict.UNCHECKED) {
                actions.forEach { (label, onClick) ->
                    Text(
                        text = stringResource(label),
                        style = TextStyles.body,
                        color = palette.text,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.clickable(role = Role.Button, onClick = onClick).padding(start = 15.dp)
                    )
                }
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(2.dp),
            modifier = Modifier
                .padding(vertical = 10.dp)
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(5.dp))
                .background(palette.block)
        ) {
            items(rows) { (name, value) ->
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("$name : ") }
                        append(value)
                    },
                    style = TextStyles.small,
                    color = palette.text,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String, action: @Composable () -> Unit = {}) {
    val color = RutodesuTheme.palette.text
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text, style = TextStyles.title, color = color, modifier = Modifier.weight(1f))
        action()
    }
    HorizontalDivider(Modifier.padding(top = 3.dp), thickness = 0.5.dp, color = color)
}

@Composable
private fun CheckButton(isChecked: Boolean, isChecking: Boolean, onClick: () -> Unit) {
    val palette = RutodesuTheme.palette
    val container = if (isChecked) palette.background else palette.button
    val label = if (isChecked) palette.text else palette.buttonText
    Button(
        onClick = onClick,
        enabled = !isChecking,
        shape = RoundedCornerShape(10.dp),
        border = if (isChecked) BorderStroke(1.dp, palette.text) else null,
        colors = ButtonDefaults.buttonColors(container, label, container, label),
        elevation = if (isChecked) null else ButtonDefaults.buttonElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp)
    ) {
        Text(
            text = stringResource(if (isChecked) R.string.action_check_again else R.string.action_check),
            style = TextStyles.button
        )
    }
}
