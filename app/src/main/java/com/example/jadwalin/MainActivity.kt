package com.example.jadwalin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.jadwalin.ui.screens.JadwalScreen
import com.example.jadwalin.ui.theme.JadwalinTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JadwalinTheme {
                JadwalScreen()
            }
        }
    }
}