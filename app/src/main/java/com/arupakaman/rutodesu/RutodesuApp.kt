package com.arupakaman.rutodesu

import android.content.Context
import android.content.res.Configuration
import android.app.Application
import com.arupakaman.rutodesu.data.RutodesuSharedPrefs
import com.arupakaman.rutodesu.utils.DefaultExceptionHandler
import com.arupakaman.rutodesu.utils.LocaleHelper

class RutodesuApp : Application() {

    override fun onCreate() {
        super.onCreate()

        if (BuildConfig.DEBUG)
            Thread.setDefaultUncaughtExceptionHandler(DefaultExceptionHandler(this))

        //Init
        RutodesuSharedPrefs.getInstance(this)

    }

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(LocaleHelper.onAttach(base))
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        LocaleHelper.onAttach(this)
    }

}