package com.arupakaman.rutodesu.uiModules

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.arupakaman.rutodesu.R
import com.arupakaman.rutodesu.uiModules.about.AboutScreen
import com.arupakaman.rutodesu.uiModules.home.HomeScreen
import com.arupakaman.rutodesu.uiModules.home.InfoAction
import com.arupakaman.rutodesu.uiModules.home.Verdict
import com.arupakaman.rutodesu.uiModules.navigation.DrawerItem
import com.arupakaman.rutodesu.uiModules.navigation.SideDrawerLayout
import com.arupakaman.rutodesu.uiModules.navigation.SideDrawerState
import com.arupakaman.rutodesu.uiModules.settings.SettingsScreen
import com.arupakaman.rutodesu.uiModules.theme.RutodesuTheme
import com.arupakaman.rutodesu.uiModules.theme.ThemeMode

// Every preview here is also a screenshot test. After an intended change, run
// ./gradlew recordRoborazziFDroidDebug and commit the new images.

private val sampleRows = listOf(
    "device" to "Google Pixel",
    "android" to "Android 17",
    "su path" to "/system/xbin/su",
    "root management apps" to "found: \ncom.topjohnwu.magisk"
)

@Composable
private fun PreviewFrame(mode: ThemeMode, isDrawerOpen: Boolean = false, content: @Composable () -> Unit) {
    RutodesuTheme(mode) {
        val labels = listOf(R.string.title_home, R.string.title_settings, R.string.title_about, R.string.title_contact)
        Box(Modifier.fillMaxSize().background(RutodesuTheme.palette.background)) {
            SideDrawerLayout(
                state = remember { SideDrawerState(isDrawerOpen) },
                items = labels.map { DrawerItem(it, isSelected = it == R.string.title_home, onClick = {}) },
                content = content
            )
        }
    }
}

@Composable
private fun PreviewHome(mode: ThemeMode, verdict: Verdict, isDrawerOpen: Boolean = false, moreInfo: Boolean = false) =
    PreviewFrame(mode, isDrawerOpen) {
        HomeScreen(
            verdict = verdict,
            isChecking = false,
            rows = if (verdict == Verdict.UNCHECKED) sampleRows.take(1) else sampleRows,
            onCheck = {},
            actions =
                if (moreInfo) {
                    listOf(InfoAction(R.string.title_get_more_info) {})
                } else {
                    listOf(InfoAction(R.string.action_copy) {}, InfoAction(R.string.title_share) {})
                }
        )
    }

@Composable
private fun PreviewSettings(mode: ThemeMode) = PreviewFrame(mode) {
    SettingsScreen(
        themeMode = mode,
        onThemeSelect = {},
        languages = listOf("system", "English", "日本語"),
        selectedLanguage = 1,
        onLanguageSelect = {},
        onPrivacyChoices = {}
    )
}

@Preview
@Composable
private fun HomeLightUnchecked() = PreviewHome(ThemeMode.LIGHT, Verdict.UNCHECKED)

@Preview
@Composable
private fun HomeLightNotRootedFree() = PreviewHome(ThemeMode.LIGHT, Verdict.NOT_ROOTED, moreInfo = true)

@Preview
@Composable
private fun HomeDarkRooted() = PreviewHome(ThemeMode.DARK, Verdict.ROOTED)

@Preview
@Composable
private fun HomeZebrineUnchecked() = PreviewHome(ThemeMode.ZEBRINE, Verdict.UNCHECKED)

@Preview
@Composable
private fun HomeReiUnchecked() = PreviewHome(ThemeMode.REI, Verdict.UNCHECKED)

@Preview
@Composable
private fun HomeDrawerOpen() = PreviewHome(ThemeMode.LIGHT, Verdict.UNCHECKED, isDrawerOpen = true)

@Preview(widthDp = 800, heightDp = 360)
@Composable
private fun HomeLandscape() = PreviewHome(ThemeMode.LIGHT, Verdict.ROOTED)

@Preview(locale = "ja")
@Composable
private fun HomeJapanese() = PreviewHome(ThemeMode.LIGHT, Verdict.NOT_ROOTED, isDrawerOpen = true)

@Preview
@Composable
private fun SettingsLight() = PreviewSettings(ThemeMode.LIGHT)

@Preview
@Composable
private fun SettingsDark() = PreviewSettings(ThemeMode.DARK)

@Preview
@Composable
private fun AboutLight() = PreviewFrame(ThemeMode.LIGHT) { AboutScreen({}, {}, {}) }
