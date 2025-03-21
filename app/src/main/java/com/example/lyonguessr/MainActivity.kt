package com.example.lyonguessr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import com.example.lyonguessr.ui.theme.LyonGuessrTheme
import com.example.lyonguessr.view.CreateGameView
import com.example.lyonguessr.view.LyonGuesserGame

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LyonGuessrTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CreateGameView(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

