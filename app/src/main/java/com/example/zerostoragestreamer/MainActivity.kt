package com.example.zerostoragestreamer

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.example.zerostoragestreamer.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()

            // Health check and RAM mode enforcement
            val settingsViewModel: SettingsViewModel by viewModel()
            LaunchedEffect(Unit) {
                if (!settingsViewModel.isServerAlive.value) {
                    // Show warning banner in all screens via a composable (omitted for brevity)
                }
                settingsViewModel.enforceRamMode()
            }

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("ZeroStorageStreamer") },
                        navigationIcon = {
                            IconButton(onClick = { navController.navigate("home") }) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Filled.Home,
                                    contentDescription = "Home"
                                )
                            }
                        }
                    )
                },
                containerColor = MaterialTheme.colors.background
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = "home",
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable("home") { HomeScreen(navController) }
                    composable("movieDetail/{id}") { backStackEntry ->
                        val id = backStackEntry.arguments?.getString("id")?.toIntOrNull()
                        // Placeholder list
                        MovieListScreen(
                            navController = navController,
                            items = emptyList()
                        )
                    }
                    composable("showDetail/{tmdbId}/{season}/{episode}") { backStackEntry ->
                        val tmdbId = backStackEntry.arguments?.getString("tmdbId")?.toIntOrNull()
                        val season = backStackEntry.arguments?.getString("season")?.toIntOrNull()
                        val episode = backStackEntry.arguments?.getString("episode")?.toIntOrNull()
                        // Placeholder list
                        ShowDetailScreen(
                            navController = navController,
                            tmdbId = tmdbId ?: 0,
                            seasonNumber = season?.toIntOrNull(),
                            items = emptyList()
                        )
                    }
                    composable("addMagnet") {
                        AddMagnetScreen(
                            navController = navController,
                            viewModel = viewModel<AddMagnetViewModel>(),
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("settings") {
                        SettingsScreen(
                            navController = navController,
                            viewModel = viewModel<SettingsViewModel>(),
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("player/{url}/{hash}") { backStackEntry ->
                        val url = backStackEntry.arguments?.getString("url") ?: ""
                        val hash = backStackEntry.arguments?.getString("hash") ?: ""
                        PlayerScreen(
                            navController = navController,
                            context = applicationContext,
                            streamUrl = url,
                            hash = hash,
                            repository = TorrServerRepository(applicationContext),
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}