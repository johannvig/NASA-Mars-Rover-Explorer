package com.example.movierecap.nasa.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NasaApp() {
    val model: ExplorerViewModel = viewModel(factory = ExplorerViewModel.Factory)
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val colors = darkColorScheme(
        primary = Color(0xFFFFAE85), onPrimary = Color(0xFF351507),
        background = Color(0xFF0C111B), surface = Color(0xFF121C2B),
        surfaceVariant = Color(0xFF233047), secondary = Color(0xFFA4C9ED)
    )
    MaterialTheme(colorScheme = colors) {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("MARS EXPLORER", style = MaterialTheme.typography.titleMedium)
                            Text("NASA • CARNET D’EXPLORATION", style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary)
                        }
                    },
                    navigationIcon = {
                        if (route != null && route != "search") IconButton(onClick = { nav.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Retour")
                        }
                    }
                )
            }
        ) { padding ->
            NavHost(navController = nav, startDestination = "search", modifier = Modifier.padding(padding).consumeWindowInsets(padding)) {
                composable("search") {
                    SearchScreen { query ->
                        model.search(query)
                        nav.navigate("photos") { launchSingleTop = true }
                    }
                }
                composable("photos") {
                    GalleryScreen(model, onEdit = { nav.popBackStack("search", false) }) { photo ->
                        model.select(photo)
                        nav.navigate("detail") { launchSingleTop = true }
                    }
                }
                composable("detail") {
                    DetailScreen(model, onSearch = { nav.popBackStack("search", false) })
                }
            }
        }
    }
}
