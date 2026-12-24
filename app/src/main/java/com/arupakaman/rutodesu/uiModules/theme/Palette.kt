package com.arupakaman.rutodesu.uiModules.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** The app's own colours. Each theme defines all of them. */
@Immutable
data class Palette(
    val isDark: Boolean,
    val background: Color,
    /** Side drawer and the strip behind the status bar. */
    val drawer: Color,
    val block: Color,
    val text: Color,
    val icon: Color,
    val button: Color,
    val buttonText: Color
)

private val Ink = Color(0xFF1B1B22)
private val Mist = Color(0xFFDCE3E3)
internal val Charcoal = Color(0xFF1A1A1A)
internal val Graphite = Color(0xFF333333)
internal val Lilac = Color(0xFFDFDBE3)
internal val ReiBlue = Color(0xFFA1B4F4)

val ReiRed = Color(0xFFAE0A18)
val RootedGreen = Color(0xFF037F51)

val LightPalette = Palette(
    isDark = false,
    background = Color.White,
    drawer = Mist,
    block = Color(0xFFF9F9F9),
    text = Ink,
    icon = Color.Black,
    button = Color.Black,
    buttonText = Color.White
)

val DarkPalette = Palette(
    isDark = true,
    background = Charcoal,
    drawer = Graphite,
    block = Graphite,
    text = Mist,
    icon = Mist,
    button = Color(0xFF404040),
    buttonText = Color.White
)

val ZebrinePalette = LightPalette.copy(
    background = Lilac,
    block = Mist,
    button = Mist,
    buttonText = Color.Black
)

val ReiPalette = LightPalette.copy(
    drawer = ReiBlue,
    block = Color(0xFFF1F4FD),
    button = ReiBlue
)
