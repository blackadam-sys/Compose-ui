package com.fabulouslife.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.fabulouslife.app.ui.navigation.FabulousRoot
import com.fabulouslife.app.ui.theme.FabulousTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as FabulousApplication
        setContent {
            val themeMode by app.preferences.themeMode.collectAsState(initial = "system")
            FabulousTheme(themeMode = themeMode) {
                FabulousRoot(repository = app.repository, preferences = app.preferences)
            }
        }
    }
}
