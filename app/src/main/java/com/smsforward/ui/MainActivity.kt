package com.smsforward.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.smsforward.ui.navigation.AppNavigation
import com.smsforward.ui.theme.SmsForwardTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmsForwardTheme {
                val navController = rememberNavController()
                AppNavigation(navController = navController)
            }
        }
    }
}
