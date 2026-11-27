package com.example.fixmystreet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.fixmystreet.ui.navigation.FixMyStreetApp
import com.example.fixmystreet.ui.theme.FixMyStreetTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FixMyStreetTheme {
                FixMyStreetApp()
            }
        }
    }
}