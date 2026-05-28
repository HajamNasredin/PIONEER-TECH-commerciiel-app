package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.local.AppDatabase
import com.example.data.repository.PioneerRepository
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ClientDevisFormScreen
import com.example.ui.screens.RapportScreen
import com.example.ui.screens.PioneerInfoScreen
import com.example.ui.screens.SyncScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.PioneerViewModel
import com.example.viewmodel.PioneerViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Create databases infrastructure references locally
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = PioneerRepository(database.appDao())
        val viewModelFactory = PioneerViewModelFactory(repository)
        val viewModel = ViewModelProvider(this, viewModelFactory)[PioneerViewModel::class.java]

        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "dashboard"
                ) {
                    // 1. ACCUEIL (DASHBOARD)
                    composable("dashboard") {
                        DashboardScreen(
                            viewModel = viewModel,
                            onNavigateToDevis = { navController.navigate("devis_form") },
                            onNavigateToRapports = { navController.navigate("rapports") },
                            onNavigateToNotreExp = { navController.navigate("notre_experience") },
                            onNavigateToCommissions = { navController.navigate("commissions") },
                            onNavigateToSync = { navController.navigate("sync_panel") }
                        )
                    }

                    // 2. FORMULAIRE DE PROSPECTION ET DEVIS
                    composable("devis_form") {
                        ClientDevisFormScreen(
                            viewModel = viewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    // 3. RAPPORT JOURNALIER (SUIVI)
                    composable("rapports") {
                        RapportScreen(
                            viewModel = viewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    // 4. PAGE "NOTRE EXPÉRIENCE"
                    composable("notre_experience") {
                        PioneerInfoScreen(
                            initialTab = 0,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    // 5. COMMISSIONS ET RÈGLEMENTS JURIDIQUES
                    composable("commissions") {
                        PioneerInfoScreen(
                            initialTab = 1,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    // 6. MODE TECHNIQUE (SYNC)
                    composable("sync_panel") {
                        SyncScreen(
                            viewModel = viewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
