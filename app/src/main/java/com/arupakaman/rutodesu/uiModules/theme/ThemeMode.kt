package com.arupakaman.rutodesu.uiModules.theme

import androidx.annotation.StringRes
import com.arupakaman.rutodesu.R

/** The five themes. [id] is the value stored in preferences since version 1.0, so never change it. */
enum class ThemeMode(val id: Int, @StringRes val label: Int) {
    SYSTEM(0, R.string.title_system),
    LIGHT(1, R.string.title_light),
    DARK(2, R.string.title_dark),
    ZEBRINE(3, R.string.title_zebrine),
    REI(4, R.string.title_rei);

    companion object {
        fun fromId(id: Int): ThemeMode = entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}
