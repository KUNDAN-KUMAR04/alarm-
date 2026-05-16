package cz.bornasp.charging

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.view.WindowCompat
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cz.bornasp.charging.service.ChargeMonitor
import cz.bornasp.charging.ui.navigation.ChargingNavHost
import cz.bornasp.charging.ui.theme.ChargingTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Start charge monitoring service
        Intent(this, ChargeMonitor::class.java).also { intent ->
            applicationContext.startForegroundService(intent)
        }

        // Enable edge-to-edge experience: let the application draw behind the system bars
        WindowCompat.setDecorFitsSystemWindows(window, false)

        // Handle incoming intent extras from alarm notifications if needed
        handleAlarmIntent(intent)

        setContent {
            ChargingTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ChargingApp()
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Handle notifications hitting an already running instance of MainActivity
        handleAlarmIntent(intent)
    }

    private fun handleAlarmIntent(intent: Intent?) {
        intent?.let {
            if (it.hasExtra("ALARM_TRIGGERED")) {
                // TODO: Extract extras and route to "alarms" destination if necessary
                // e.g., globalNavigationController?.navigate("alarms")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    ChargingTheme {
        ChargingApp()
    }
}

@Composable
fun ChargingApp(navController: NavHostController = rememberNavController()) {
    // If you are replacing the original ChargingNavHost with the new explicit layout:
    MainNavigation(navController = navController)
    
    // Note: If you want to keep your project's custom layout, you should instead add 
    // the "alarms" composable block inside your existing `ChargingNavHost` file.
}

@Composable
fun MainNavigation(navController: NavHostController) {
    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            // Falls back to your default charging screen layout
            ChargingNavHost(navController = navController) 
        }
        composable("alarms") {
            // Pass your alarm view model reference here as needed
            // AlarmsScreen(viewModel)
        }
    }
}