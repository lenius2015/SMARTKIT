package com.example.smartkit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.smartkit.ui.navigation.SmartKitApp
import com.example.smartkit.ui.theme.SmartKitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var isDarkTheme by remember { mutableStateOf(false) }
            var saveHistory by remember { mutableStateOf(true) }

            SmartKitTheme(darkTheme = isDarkTheme) {
                SmartKitApp(
                    isDarkTheme = isDarkTheme,
                    onThemeChange = { isDarkTheme = it },
                    saveHistory = saveHistory,
                    onSaveHistoryChange = { saveHistory = it }
                )
            }
        }
    }
}
