package com.example.spendly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.spendly.data.ServiceType
import com.example.spendly.ui.LoginScreen
import com.example.spendly.ui.ServiceSelectionScreen
import com.example.spendly.ui.UnifiedDashboardScreen
import com.example.spendly.ui.WebViewScreen
import com.example.spendly.ui.theme.SpendlyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SpendlyTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    // Start at Dashboard by default (assuming already logged in for MVP, or LoginScreen if we want to enforce it)
    // For "All-in-One" feel, let's start at LoginScreen, then Dashboard.
    NavHost(navController = navController, startDestination = "login") {
        
        composable("login") {
            LoginScreen(
                onLogin = { mobile ->
                     // In a real app, verify mobile or save it.
                     // Here we just navigate to Dashboard
                     navController.navigate("dashboard") {
                         popUpTo("login") { inclusive = true }
                     }
                }
            )
        }

        composable("dashboard") {
            UnifiedDashboardScreen(
                onConnectService = {
                    navController.navigate("selection")
                }
            )
        }

        composable("selection") {
            ServiceSelectionScreen(
                onServiceSelected = { service ->
                    navController.navigate("webview/${service.name}")
                }
            )
        }

        composable(
            route = "webview/{serviceName}",
            arguments = listOf(navArgument("serviceName") { type = NavType.StringType })
        ) { backStackEntry ->
            val serviceName = backStackEntry.arguments?.getString("serviceName") ?: return@composable
            val service = ServiceType.valueOf(serviceName)
            
            WebViewScreen(
                url = service.url,
                serviceName = service.displayName,
                onLoginSuccess = { data ->
                    // Optionally pop back to dashboard after some time or manual back
                }
            )
        }
    }
}