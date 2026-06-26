package com.drcmind.nearbyapp

import android.app.Application
import com.drcmind.nearbyapp.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class NearByApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@NearByApp)
            modules(appModule)
        }
    }
}