package com.arupakaman.rutodesu.uiModules

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.arupakaman.rutodesu.BuildConfig
import com.arupakaman.rutodesu.R
import com.arupakaman.rutodesu.uiModules.about.AboutScreen
import com.arupakaman.rutodesu.uiModules.navigation.Destination
import com.arupakaman.rutodesu.uiModules.navigation.DrawerItem
import com.arupakaman.rutodesu.uiModules.navigation.SideDrawerLayout
import com.arupakaman.rutodesu.uiModules.navigation.SideDrawerState
import com.arupakaman.rutodesu.uiModules.theme.RutodesuTheme
import com.arupakaman.rutodesu.utils.AppReviewUtil
import com.arupakaman.rutodesu.utils.toast
import kotlinx.coroutines.launch

/** System bar spacing, the side drawer, navigation and back handling around the three screens. */
@Composable
fun RutodesuScaffold(home: @Composable () -> Unit, settings: @Composable () -> Unit) {
    val activity = requireNotNull(LocalActivity.current)
    val palette = RutodesuTheme.palette
    val backStack = rememberNavBackStack(Destination.Home)
    val drawer = remember { SideDrawerState() }
    val scope = rememberCoroutineScope()

    fun open(destination: Destination) {
        // Home always stays at the bottom, so back from any screen returns there.
        while (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
        if (destination != Destination.Home) backStack.add(destination)
    }

    fun rate() = AppReviewUtil.askForReview(activity)
    fun openProVersion() = activity.openAppInStore(activity.getString(R.string.pro_package_name))

    fun screenItem(label: Int, destination: Destination) =
        DrawerItem(label, isSelected = backStack.last() == destination) {
            open(destination)
            scope.launch { drawer.close() }
        }

    fun actionItem(label: Int, action: () -> Unit) = DrawerItem(label, isSelected = false) {
        action()
        scope.launch { drawer.close() }
    }

    val items = buildList {
        add(screenItem(R.string.title_home, Destination.Home))
        add(screenItem(R.string.title_settings, Destination.Settings))
        add(screenItem(R.string.title_about, Destination.About))
        add(actionItem(R.string.title_contact, activity::openContactMail))
        add(actionItem(R.string.title_share, activity::openShareAppIntent))
        add(actionItem(R.string.title_rate, ::rate))
        if (BuildConfig.isAdsOn) add(actionItem(R.string.title_rutodesu_pro, ::openProVersion))
    }

    Box(Modifier.fillMaxSize().background(palette.background)) {
        Box(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(palette.drawer))
        SideDrawerLayout(drawer, items, Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) {
            NavDisplay(
                backStack = backStack,
                onBack = { backStack.removeLastOrNull() },
                entryProvider = entryProvider {
                    entry<Destination.Home> { home() }
                    entry<Destination.Settings> { settings() }
                    entry<Destination.About> {
                        AboutScreen(
                            onContact = activity::openContactMail,
                            onShare = activity::openShareAppIntent,
                            onRate = ::rate
                        )
                    }
                }
            )
        }
    }

    var lastBackPress by remember { mutableLongStateOf(0L) }
    BackHandler(enabled = backStack.size == 1 && !drawer.isOpen) {
        val now = System.currentTimeMillis()
        if (now - lastBackPress < EXIT_WINDOW_MILLIS) {
            activity.finish()
        } else {
            lastBackPress = now
            activity.toast(R.string.msg_home_back_press_again_to_exit)
        }
    }
    BackHandler(enabled = drawer.isOpen) { scope.launch { drawer.close() } }
}

private const val EXIT_WINDOW_MILLIS = 1000L
