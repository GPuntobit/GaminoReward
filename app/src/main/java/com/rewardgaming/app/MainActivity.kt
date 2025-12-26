package com.rewardgaming.app

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import com.rewardgaming.app.core.ConsentManager
import com.rewardgaming.app.core.BillingManager
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.rewardgaming.app.ui.theme.RewardGamingTheme
import com.rewardgaming.app.ui.screens.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        var initError: String? = null
        var consentManager: ConsentManager? = null
        var billingManager: BillingManager? = null

        try {
            consentManager = ConsentManager(this)
            billingManager = BillingManager(this)
        } catch (e: Exception) {
            Log.e("MainActivity", "Error initializing managers", e)
            initError = e.message
        }

        setContent {
            RewardGamingTheme(darkTheme = true) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    if (initError != null) {
                        Text("Error initializing app: $initError")
                    } else if (consentManager != null && billingManager != null) {
                        // Compiler smart-casts these to non-null because of the check
                        AppRoot(consentManager, billingManager)
                    } else {
                        Text("Loading...")
                    }
                }
            }
        }
    }
}

@Composable
fun AppRoot(consentManager: ConsentManager, billingManager: BillingManager) {
    val navController = rememberNavController()

    NavHost(navController, startDestination = "onboarding") {
        composable("onboarding") { OnboardingScreen(navController, consentManager) }
        composable("home") { HomeScreen(navController) }
        composable("wallet") { WalletScreen(navController) }
        composable("premium") { PremiumScreen(navController, billingManager) }
        composable("leaderboard") { LeaderboardScreen(navController) }
        composable("support") { SupportScreen(navController) }
        composable("transparency") { TransparencyScreen() }
    }
}
