package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.graphics.toArgb
import com.example.ui.AiraApp
import com.example.ui.theme.AiraTheme
import com.example.ui.theme.AiraVoid

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AiraVoid.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(AiraVoid.toArgb())
        )
        setContent {
            AiraTheme {
                AiraApp()
            }
        }
    }
}
