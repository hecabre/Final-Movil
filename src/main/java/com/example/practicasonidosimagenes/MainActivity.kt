package com.example.practicasonidosimagenes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.practicasonidosimagenes.ui.theme.screens.AppNavigation
import com.example.practicasonidosimagenes.ui.theme.UserViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            val navController = rememberNavController()
            val viewModel: UserViewModel = viewModel(
                factory = UserViewModel.Factory(application)
            )

            AppNavigation(navController, viewModel)
        }
    }
}
