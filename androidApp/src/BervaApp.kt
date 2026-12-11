package org.example.berva

import android.app.Application
import org.example.berva.core.di.appModule
import org.example.berva.core.di.platformModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class BervaApp : Application() {

//    private val sync: AppIconSync by inject()

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@BervaApp)
            modules(platformModule, appModule)
        }

//        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
//            override fun onStop(owner: LifecycleOwner) = sync.syncNow()
//        })
    }
}