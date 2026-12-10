package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.data.firebase.configureAppCheck
import com.example.ui.JapaneseMasterApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Initialize Firebase App Check BEFORE any Firebase / Compose / ViewModel initialization.
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            JapaneseMasterApp()
        }
    }
}
