package com.mvl.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mvl.app.ui.Screen
import com.mvl.app.ui.screens.*
import com.mvl.app.ui.theme.MVLTheme
import com.mvl.app.viewmodel.MVLViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MVLTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.White
                ) {
                    MVLApp()
                }
            }
        }
    }
}

@Composable
fun MVLApp() {
    val navController = rememberNavController()
    val viewModel: MVLViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Screen.Map.route
    ) {
        composable(Screen.Map.route) {
            MapScreen(
                viewModel = viewModel,
                onNavigateToLocationDetail = { label ->
                    navController.navigate(Screen.LocationDetail.createRoute(label))
                },
                onNavigateToBooking = {
                    navController.navigate(Screen.Booking.route)
                }
            )
        }

        composable(
            route = Screen.LocationDetail.route,
            arguments = listOf(
                navArgument("label") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val label = backStackEntry.arguments?.getString("label") ?: "A"
            LocationDetailScreen(
                label = label,
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Booking.route) {
            BookingScreen(
                viewModel = viewModel,
                onNavigateToHistory = {
                    navController.navigate(Screen.History.route) {
                        popUpTo(Screen.Map.route) { inclusive = false }
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.History.route) {
            HistoryScreen(
                viewModel = viewModel
            )
        }
    }
}
