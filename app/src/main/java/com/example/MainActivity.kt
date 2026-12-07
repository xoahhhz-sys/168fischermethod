package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.data.firebase.configureAppCheck
import com.example.ui.screens.ChessAppEntry
import com.example.ui.theme.Ajedrez168Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Must initialize App Check before any Firebase service calls or ViewModels
        configureAppCheck(this, intent)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#070A0F")),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#0E141F"))
        )
        setContent {
            Ajedrez168Theme {
                ChessAppEntry()
            }
        }
    }
}
