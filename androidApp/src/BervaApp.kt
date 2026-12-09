package org.example.berva

import android.app.Application
import org.example.berva.core.di.appModule
import org.example.berva.core.di.platformModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

// as user taps on the app icon object of this class is being created;
// basically it is our custom application class (represents the context of the app);
// since BervaApp is inherited from Application it is being the Context of our app
class BervaApp : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
//            registers app's context
            androidContext(this@BervaApp)
//            passing modules, created before
            modules(platformModule, appModule)
        }
    }
}