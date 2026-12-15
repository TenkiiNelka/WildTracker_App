package com.example.wildlifetracker

//Launches the app and sets up navigation and UI

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Create the Navigation Controller
                    val navController = rememberNavController()

                    // Initialize the ViewModels
                    val authViewModel: AuthViewModel = viewModel()
                    val observationViewModel: ObservationViewModel = viewModel()

                    // Set up the Navigation Host
                    NavHost(navController = navController, startDestination = Screen.Splash.route) {

                        composable(Screen.Splash.route) {
                            SplashScreen(navController)
                        }

                        composable(Screen.Login.route) {
                            LoginScreen(navController, authViewModel)
                        }

                        composable(Screen.Dashboard.route) {
                            DashboardScreen(navController, observationViewModel, authViewModel)
                        }

                        composable(Screen.Form.route) {
                            ObservationFormScreen(navController, observationViewModel)
                        }

                        composable(Screen.Media.route) {
                            MediaCaptureScreen(navController)
                        }

                        // The strictly defined ID as an IntType
                        composable(
                            route = "detail/{id}",
                            arguments = listOf(navArgument("id") { type = NavType.IntType })
                        ) { backStackEntry ->
                            // We grab it as an Int, defaulting to 0 if something goes wrong
                            val id = backStackEntry.arguments?.getInt("id") ?: 0
                            ObservationDetailScreen(navController, observationViewModel, id)
                        }

                        // The Full Screen Map Route
                        composable("map") {
                            MapScreen(navController, observationViewModel)
                        }
                    }
                }
            }
        }
    }
}