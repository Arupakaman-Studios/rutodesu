package com.arupakaman.rutodesu.data

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit
import androidx.core.os.LocaleListCompat

/** The app language. Android 13+ also shows this choice in the system settings. */
enum class AppLanguage(val tag: String) {
    SYSTEM(""),
    ENGLISH("en"),
    JAPANESE("ja");

    fun apply() = AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))

    companion object {
        fun current(): AppLanguage {
            val language = AppCompatDelegate.getApplicationLocales()[0]?.language ?: return SYSTEM
            return entries.firstOrNull { it.tag == language } ?: SYSTEM
        }

        /**
         * Carries over the language saved by version 1.x, once. That version saved English on first
         * launch without asking, so only Japanese is certain to be the user's own choice.
         */
        fun migrateFromV1(context: Context) {
            val prefs = context.getSharedPreferences(LEGACY_PREFS, Context.MODE_PRIVATE)
            val saved = prefs.getString(LEGACY_LANGUAGE_CODE, null) ?: return
            prefs.edit {
                remove(LEGACY_LANGUAGE_CODE)
                remove(LEGACY_LANGUAGE_NAME)
            }
            if (saved == JAPANESE.tag) JAPANESE.apply()
        }

        private const val LEGACY_LANGUAGE_CODE = "selectedLanguageCode"
        private const val LEGACY_LANGUAGE_NAME = "selectedLanguageName"
    }
}
