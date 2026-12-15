package org.example.berva

import android.app.Application
import org.example.berva.di.appModule
import org.example.berva.di.platformModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class BervaApp : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@BervaApp)
            modules(platformModule, appModule)
        }
    }
}
