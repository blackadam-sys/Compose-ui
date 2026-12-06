package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.navigation.FabulousRoot
import com.example.ui.theme.FabulousTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as FabulousApplication
        setContent {
            val themeMode by app.preferences.themeMode.collectAsStateWithLifecycle(initialValue = "system")
            FabulousTheme(themeMode = themeMode) {
                FabulousRoot(repository = app.repository, preferences = app.preferences)
            }
        }
    }
}
