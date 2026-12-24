package com.arupakaman.rutodesu.uiModules.home

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arupakaman.rutodesu.BuildConfig
import com.arupakaman.rutodesu.R
import com.arupakaman.rutodesu.ads.Ads
import com.arupakaman.rutodesu.ads.BannerAd
import com.arupakaman.rutodesu.data.AppLanguage
import com.arupakaman.rutodesu.root.InfoRow
import com.arupakaman.rutodesu.root.deviceRow
import com.arupakaman.rutodesu.root.reportRows
import com.arupakaman.rutodesu.uiModules.RutodesuScaffold
import com.arupakaman.rutodesu.uiModules.copyReport
import com.arupakaman.rutodesu.uiModules.openAppInStore
import com.arupakaman.rutodesu.uiModules.settings.SettingsScreen
import com.arupakaman.rutodesu.uiModules.settings.SettingsViewModel
import com.arupakaman.rutodesu.uiModules.theme.RutodesuTheme
import com.arupakaman.rutodesu.uiModules.shareReport
import com.arupakaman.rutodesu.uiModules.theme.ThemeMode

/** The app's only activity. Home screen shortcuts point at this class name, so don't move or rename it. */
class ActivityHome : AppCompatActivity() {

    private val viewModel: HomeViewModel by viewModels { HomeViewModel.factory(this) }
    private val settingsViewModel: SettingsViewModel by viewModels { SettingsViewModel.factory(this) }
    private val ads by lazy(LazyThreadSafetyMode.NONE) { Ads(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Keeps the splash screen until the saved theme is known, so the wrong theme never flashes.
        installSplashScreen().setKeepOnScreenCondition { settingsViewModel.themeMode.value == null }
        super.onCreate(savedInstanceState)
        AppLanguage.migrateFromV1(this)
        enableEdgeToEdge()
        ads.initialize()
        setContent {
            val savedTheme by settingsViewModel.themeMode.collectAsStateWithLifecycle()
            val themeMode = savedTheme ?: return@setContent
            RutodesuTheme(themeMode) {
                SystemBars()
                RutodesuScaffold(
                    home = { Home() },
                    settings = { Settings(themeMode) }
                )
            }
        }
    }

    /** Dark or light status bar icons, following the chosen theme rather than the system one. */
    @Composable
    private fun SystemBars() {
        val isDark = RutodesuTheme.palette.isDark
        LaunchedEffect(isDark) {
            val style =
                if (isDark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.BLACK)
                }
            enableEdgeToEdge(style, style)
        }
    }

    @Composable
    private fun Home() {
        val state by viewModel.uiState.collectAsStateWithLifecycle()
        val report = state.report
        val verdict = when (report?.isRooted) {
            null -> Verdict.UNCHECKED
            true -> Verdict.ROOTED
            false -> Verdict.NOT_ROOTED
        }
        val rows = remember(report) { report?.let { reportRows(this, it) } ?: listOf(deviceRow(this)) }
        HomeScreen(
            verdict = verdict,
            isChecking = state.isChecking,
            rows = rows,
            onCheck = {
                viewModel.check()
                ads.onRootCheck()
            },
            actions = if (BuildConfig.isAdsOn) {
                listOf(
                    InfoAction(R.string.title_get_more_info) { openAppInStore(getString(R.string.pro_package_name)) }
                )
            } else {
                listOf(
                    InfoAction(R.string.action_copy) { copyReport(reportText(verdict, rows)) },
                    InfoAction(R.string.title_share) { shareReport(reportText(verdict, rows)) }
                )
            },
            banner = { BannerAd(ads) }
        )
    }

    private fun reportText(verdict: Verdict, rows: List<InfoRow>): String {
        val result = getString(if (verdict == Verdict.ROOTED) R.string.title_rooted else R.string.title_not_rooted)
        return (listOf(getString(R.string.title_result) to result) + rows)
            .joinToString("\n") { (name, value) -> "$name : $value" }
    }

    @Composable
    private fun Settings(themeMode: ThemeMode) {
        val languages = mapOf(
            AppLanguage.SYSTEM to stringResource(R.string.title_system),
            AppLanguage.ENGLISH to stringResource(R.string.english),
            AppLanguage.JAPANESE to stringResource(R.string.japanese)
        )
        SettingsScreen(
            themeMode = themeMode,
            onThemeSelect = settingsViewModel::setThemeMode,
            languages = languages.values.toList(),
            selectedLanguage = languages.keys.indexOf(AppLanguage.current()),
            onLanguageSelect = { languages.keys.elementAt(it).apply() },
            onPrivacyChoices = if (ads.isPrivacyChoiceRequired) ads::showPrivacyChoices else null
        )
    }
}
