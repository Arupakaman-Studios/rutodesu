package com.arupakaman.rutodesu.uiModules.home

import android.content.Context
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringArrayResource
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arupakaman.rutodesu.BuildConfig
import com.arupakaman.rutodesu.R
import com.arupakaman.rutodesu.ads.Ads
import com.arupakaman.rutodesu.ads.BannerAd
import com.arupakaman.rutodesu.data.RutodesuSharedPrefs
import com.arupakaman.rutodesu.root.deviceRow
import com.arupakaman.rutodesu.root.reportRows
import com.arupakaman.rutodesu.uiModules.RutodesuScaffold
import com.arupakaman.rutodesu.uiModules.openAppInStore
import com.arupakaman.rutodesu.uiModules.settings.SettingsScreen
import com.arupakaman.rutodesu.uiModules.theme.RutodesuTheme
import com.arupakaman.rutodesu.uiModules.theme.ThemeMode
import com.arupakaman.rutodesu.utils.LocaleHelper

/** The app's only activity. Home screen shortcuts point at this class name, so don't move or rename it. */
class ActivityHome : AppCompatActivity() {

    private val viewModel: HomeViewModel by viewModels { HomeViewModel.factory(this) }
    private val prefs by lazy(LazyThreadSafetyMode.NONE) { RutodesuSharedPrefs.getInstance(applicationContext) }
    private val ads by lazy(LazyThreadSafetyMode.NONE) { Ads(this) }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.onAttach(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ads.initialize()
        setContent {
            var themeMode by remember { mutableStateOf(ThemeMode.fromId(prefs.selectedThemeMode)) }
            RutodesuTheme(themeMode) {
                SystemBars()
                RutodesuScaffold(
                    home = { Home() },
                    settings = {
                        Settings(themeMode) {
                            prefs.selectedThemeMode = it.id
                            themeMode = it
                        }
                    }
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
        HomeScreen(
            verdict = when (report?.isRooted) {
                null -> Verdict.UNCHECKED
                true -> Verdict.ROOTED
                false -> Verdict.NOT_ROOTED
            },
            isChecking = state.isChecking,
            rows = remember(report) { report?.let { reportRows(this, it) } ?: listOf(deviceRow(this)) },
            onCheck = {
                viewModel.check()
                ads.onRootCheck()
            },
            onMoreInfo = if (BuildConfig.isAdsOn) {
                { openAppInStore(getString(R.string.pro_package_name)) }
            } else {
                null
            },
            banner = { BannerAd() }
        )
    }

    @Composable
    private fun Settings(themeMode: ThemeMode, onThemeSelect: (ThemeMode) -> Unit) {
        SettingsScreen(
            themeMode = themeMode,
            onThemeSelect = onThemeSelect,
            languages = stringArrayResource(R.array.arr_languages).toList(),
            selectedLanguage = LocaleHelper.getSelectedLanguageCodePosition(this).coerceAtLeast(0),
            onLanguageSelect = {
                val (code, name) = LocaleHelper.getLanguageByPosition(this, it)
                LocaleHelper.setLocale(this, code, name)
                recreate()
            }
        )
    }
}
