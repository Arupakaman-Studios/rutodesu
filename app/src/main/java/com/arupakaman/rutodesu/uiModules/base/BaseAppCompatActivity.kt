package com.arupakaman.rutodesu.uiModules.base

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.arupakaman.rutodesu.R
import com.arupakaman.rutodesu.data.RutodesuSharedPrefs
import com.arupakaman.rutodesu.uiModules.settings.FragmentSettings
import com.arupakaman.rutodesu.utils.LocaleHelper

abstract class BaseAppCompatActivity : AppCompatActivity() {

    protected val mPrefs by lazy { RutodesuSharedPrefs.getInstance(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        FragmentSettings.updateTheme(mPrefs.selectedThemeMode)
        when(mPrefs.selectedThemeMode){
            3 -> setTheme(R.style.Theme_Rutodesu_Purple)
            4 -> setTheme(R.style.Theme_Rutodesu_Rei)
        }
        super.onCreate(savedInstanceState)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressedDispatcher.onBackPressed()
        return super.onOptionsItemSelected(item)
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.onAttach(newBase))
    }

}