package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.ComplaintViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: ComplaintViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when (viewModel.currentScreen) {
                        "home" -> HomeScreen(viewModel)
                        "register_pin" -> RegisterPinScreen(viewModel)
                        "verify_pin" -> VerifyPinScreen(viewModel)
                        "citizen_form" -> ComplaintFormScreen(viewModel)
                        "new_connection" -> NewConnectionScreen(viewModel)
                        "tracking" -> TrackingScreen(viewModel)
                        "profile" -> ProfileScreen(viewModel)
                        "notifications" -> NotificationScreen(viewModel)
                        else -> HomeScreen(viewModel)
                    }
                }
            }
        }
    }
}
