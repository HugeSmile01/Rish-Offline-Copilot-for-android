package com.rish.offlinecopilot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.rish.offlinecopilot.ui.RishApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val locator = (application as RishApplication).serviceLocator

        setContent {
            RishApp(container = locator.appContainer)
        }
    }
}
