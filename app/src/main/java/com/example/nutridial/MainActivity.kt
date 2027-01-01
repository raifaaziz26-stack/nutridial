package com.example.nutridial

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.nutridial.presentation.NutriDialRoot
import com.example.nutridial.ui.theme.NutriDialTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NutriDialTheme {
                NutriDialRoot()
            }
        }
    }
}
