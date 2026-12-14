package org.example.berva

import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import org.example.berva.core.di.appModule
import org.example.berva.core.di.platformModule
import org.example.berva.settings.data.AppIconSync
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class BervaApp : Application() {

    private val sync: AppIconSync by inject()

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@BervaApp)
            modules(platformModule, appModule)
        }

        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStop(owner: LifecycleOwner) = sync.syncNow()
        })
    }
}
