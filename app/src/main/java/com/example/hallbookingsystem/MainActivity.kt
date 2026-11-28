package com.example.hallbookingsystem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.hallbookingsystem.navigation.AppNavigation
import com.example.hallbookingsystem.ui.theme.HallReservationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HallReservationTheme {
                AppNavigation()
            }
        }
    }
}

