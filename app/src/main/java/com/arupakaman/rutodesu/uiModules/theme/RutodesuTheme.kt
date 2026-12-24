package com.arupakaman.rutodesu.uiModules.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.arupakaman.rutodesu.R

private val LocalPalette = staticCompositionLocalOf { LightPalette }

object RutodesuTheme {
    val palette: Palette
        @Composable
        @ReadOnlyComposable
        get() = LocalPalette.current
}

object TextStyles {
    private val NotoMono = FontFamily(Font(R.font.font_noto_mono))

    val small = mono(12.sp)
    val body = mono(14.sp)

    /** Body text over several lines, set tighter. */
    val paragraph = body.copy(lineHeight = 16.4.sp)
    val menu = mono(16.sp)
    val title = mono(18.sp)
    val button = mono(20.sp).copy(letterSpacing = 1.8.sp)
    val result = mono(24.sp)

    private fun mono(size: TextUnit) = TextStyle(
        fontFamily = NotoMono,
        fontSize = size,
        lineHeight = size * LINE_HEIGHT,
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)
    )

    private const val LINE_HEIGHT = 1.35f
}

@Composable
@ReadOnlyComposable
fun ThemeMode.palette(): Palette = when (this) {
    ThemeMode.SYSTEM -> if (isSystemInDarkTheme()) DarkPalette else LightPalette
    ThemeMode.LIGHT -> LightPalette
    ThemeMode.DARK -> DarkPalette
    ThemeMode.ZEBRINE -> ZebrinePalette
    ThemeMode.REI -> ReiPalette
}

@Composable
fun RutodesuTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val palette = mode.palette()
    val base = if (palette.isDark) darkColorScheme() else lightColorScheme()
    MaterialTheme(
        colorScheme = base.copy(
            primary = palette.text,
            onPrimary = palette.background,
            background = palette.background,
            onBackground = palette.text,
            surface = palette.background,
            onSurface = palette.text,
            onSurfaceVariant = palette.text,
            surfaceContainerHigh = palette.background
        )
    ) {
        CompositionLocalProvider(LocalPalette provides palette, content = content)
    }
}
