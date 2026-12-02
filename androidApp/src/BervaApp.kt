package org.example.berva

import android.app.Application
import org.example.berva.core.di.AppContainer
import org.example.berva.core.di.createAppContainer

// as user taps on the app icon object of this class is being created;
// basically it is our custom application class (represents the context of the app);
// since BervaApp is inherited from Application it is being the Context of our app
class BervaApp : Application() {

//    container is NOT being created with BervaApp object;
//    it is only created when being referred to;
//    since BervaApp represents the context itself, "this" allows to pass the application context
    val container: AppContainer by lazy { createAppContainer(this) }
}