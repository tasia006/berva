package org.example.berva

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

//        application is an android system function which returns basic parental context;
//        since we have our own custom context we perform a type cast
//        and access the container
        val container = (application as BervaApp).container

//        setContent is a function which transfers android window management to jetpack compose
        setContent {
//            we pass our container object (not initialized yet!) down to
//            ui components
            App(container = container)
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
