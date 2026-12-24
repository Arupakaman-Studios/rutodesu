package com.arupakaman.rutodesu.uiModules.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.arupakaman.rutodesu.R
import com.arupakaman.rutodesu.uiModules.theme.Charcoal
import com.arupakaman.rutodesu.uiModules.theme.Graphite
import com.arupakaman.rutodesu.uiModules.theme.LightPalette
import com.arupakaman.rutodesu.uiModules.theme.Lilac
import com.arupakaman.rutodesu.uiModules.theme.ReiBlue
import com.arupakaman.rutodesu.uiModules.theme.ReiRed
import com.arupakaman.rutodesu.uiModules.theme.RutodesuTheme
import com.arupakaman.rutodesu.uiModules.theme.TextStyles
import com.arupakaman.rutodesu.uiModules.theme.ThemeMode

/** @param onPrivacyChoices opens the ad consent choices, or null where there are none to show. */
@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    onThemeSelect: (ThemeMode) -> Unit,
    languages: List<String>,
    selectedLanguage: Int,
    onLanguageSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onPrivacyChoices: (() -> Unit)? = null
) {
    val palette = RutodesuTheme.palette
    var isLanguageDialogOpen by rememberSaveable { mutableStateOf(false) }

    Box(modifier.fillMaxSize().verticalScroll(rememberScrollState()), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 600.dp).fillMaxWidth().padding(10.dp)) {
            Text(stringResource(R.string.title_personalization), style = TextStyles.body, color = palette.text)
            HorizontalDivider(Modifier.padding(top = 4.dp), thickness = 0.5.dp, color = palette.text)
            Text(
                text = stringResource(R.string.title_theme),
                style = TextStyles.body,
                color = palette.text,
                modifier = Modifier.padding(top = 10.dp)
            )
            ThemePicker(themeMode, onThemeSelect, Modifier.padding(top = 10.dp, bottom = 5.dp))
            Column(
                Modifier
                    .padding(top = 15.dp)
                    .fillMaxWidth()
                    .clickable(role = Role.Button) { isLanguageDialogOpen = true }
                    .padding(vertical = 10.dp)
            ) {
                Text(stringResource(R.string.title_change_language), style = TextStyles.body, color = palette.text)
                Text(
                    text = stringResource(R.string.desc_current_language_colon) + " " + languages[selectedLanguage],
                    style = TextStyles.small,
                    color = palette.text,
                    modifier = Modifier.padding(top = 5.dp)
                )
            }
            if (onPrivacyChoices != null) {
                Text(
                    text = stringResource(R.string.title_privacy_choices),
                    style = TextStyles.body,
                    color = palette.text,
                    modifier = Modifier
                        .padding(top = 5.dp)
                        .fillMaxWidth()
                        .clickable(role = Role.Button, onClick = onPrivacyChoices)
                        .padding(vertical = 15.dp)
                )
            }
        }
    }

    if (isLanguageDialogOpen) {
        LanguageDialog(
            languages = languages,
            selected = selectedLanguage,
            onDismiss = { isLanguageDialogOpen = false },
            onSelect = {
                isLanguageDialogOpen = false
                onLanguageSelect(it)
            }
        )
    }
}

@Composable
private fun ThemePicker(selected: ThemeMode, onSelect: (ThemeMode) -> Unit, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxWidth().selectableGroup()) {
        val cellWidth = maxWidth / 4 + 10.dp
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(15.dp)) {
            ThemeMode.entries.chunked(3).forEach { modes ->
                Row(Modifier.align(Alignment.CenterHorizontally)) {
                    modes.forEach { ThemeOption(it, it == selected, cellWidth) { onSelect(it) } }
                }
            }
        }
    }
}

@Composable
private fun ThemeOption(mode: ThemeMode, isSelected: Boolean, width: Dp, onClick: () -> Unit) {
    val mist = LightPalette.drawer
    val (fill, border) = when (mode) {
        ThemeMode.SYSTEM -> Brush.verticalGradient(
            0f to Color.White, 0.5f to Color.White, 0.5f to Charcoal, 1f to Charcoal
        ) to RutodesuTheme.palette.drawer
        ThemeMode.LIGHT -> SolidColor(Color.White) to mist
        ThemeMode.DARK -> SolidColor(Charcoal) to Graphite
        ThemeMode.ZEBRINE -> SolidColor(Lilac) to mist
        ThemeMode.REI -> SolidColor(ReiBlue) to mist
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(width)
            .clip(RoundedCornerShape(5.dp))
            .selectable(isSelected, role = Role.RadioButton, onClick = onClick)
    ) {
        Box(Modifier.size(40.dp).background(fill, CircleShape).border(1.dp, border, CircleShape))
        Text(
            text = stringResource(mode.label),
            style = TextStyles.small,
            color = RutodesuTheme.palette.text,
            textDecoration = if (isSelected) TextDecoration.Underline else null,
            maxLines = 1,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@Composable
private fun LanguageDialog(languages: List<String>, selected: Int, onDismiss: () -> Unit, onSelect: (Int) -> Unit) {
    var choice by remember { mutableIntStateOf(selected) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(15.dp),
        title = {
            Text(
                text = stringResource(R.string.title_select_language_colon),
                style = TextStyles.menu.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(Modifier.selectableGroup()) {
                languages.forEachIndexed { index, language ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(index == choice, role = Role.RadioButton) { choice = index }
                            .padding(vertical = 12.dp)
                    ) {
                        RadioButton(
                            selected = index == choice,
                            onClick = null,
                            colors = RadioButtonDefaults.colors(selectedColor = ReiRed)
                        )
                        Text(language, style = TextStyles.menu, modifier = Modifier.padding(start = 16.dp))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSelect(choice) }) {
                Text(stringResource(R.string.action_select), style = TextStyles.body)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel), style = TextStyles.body) }
        }
    )
}
