package com.ipn.upiicsa.moneytrack

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ipn.upiicsa.moneytrack.ui.screens.AddMovimientoScreen
import com.ipn.upiicsa.moneytrack.ui.screens.HomeScreen
import com.ipn.upiicsa.moneytrack.ui.viewmodel.MainViewModel
import com.ipn.upiicsa.moneytrack.utils.NotificacionUtils

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificacionUtils.crearCanal(this)

        setContent {
            val notifLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { }

            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }

            MaterialTheme {
                Surface {
                    val navController = rememberNavController()
                    val sharedViewModel: MainViewModel = viewModel()

                    NavHost(navController = navController, startDestination = "home") {
                        composable("home") {
                            HomeScreen(
                                viewModel = sharedViewModel,
                                onNavigateToAdd = { navController.navigate("add") }
                            )
                        }
                        composable("add") {
                            AddMovimientoScreen(
                                viewModel = sharedViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
