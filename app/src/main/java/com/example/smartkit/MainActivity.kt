package com.example.smartkit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.smartkit.ui.navigation.SmartKitApp
import com.example.smartkit.ui.theme.SmartKitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmartKitTheme {
                SmartKitApp()
            }
        }
    }
}
