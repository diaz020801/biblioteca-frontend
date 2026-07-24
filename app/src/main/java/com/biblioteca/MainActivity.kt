package com.biblioteca

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.biblioteca.data.remote.NetworkEvents
import com.biblioteca.ui.components.BottomNavBar
import com.biblioteca.ui.navigation.BibliotecaNavGraph
import com.biblioteca.ui.navigation.Screen
import com.biblioteca.ui.theme.BackgroundDark
import com.biblioteca.ui.theme.BibliotecaTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BibliotecaTheme {
                AppRoot()
            }
        }
    }
}

@Composable
private fun AppRoot() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in Screen.bottomBarRoutes
    val snackbarHostState = remember { SnackbarHostState() }

    // Eventos de red globales: errores (snackbar en español) y sesión expirada
    // (401 del backend → limpiar y volver a Login). Ninguna pantalla los maneja.
    LaunchedEffect(Unit) {
        launch {
            NetworkEvents.errors.collect { message ->
                snackbarHostState.showSnackbar(message)
            }
        }
        launch {
            NetworkEvents.sessionExpired.collect {
                val route = navController.currentBackStackEntry?.destination?.route
                if (route != Screen.Login.route) {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
                snackbarHostState.showSnackbar("Tu sesión expiró. Inicia sesión nuevamente.")
            }
        }
    }

    Scaffold(
        containerColor = BackgroundDark,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        if (route != currentRoute) {
                            navController.navigate(route) {
                                // Un solo nivel por tab: volver a Home limpia el stack de tabs
                                popUpTo(Screen.Dashboard.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { padding ->
        // El padding se entrega a cada pantalla vía contentPadding;
        // las pantallas de detalle/lector/audiolibro son fullscreen.
        BibliotecaNavGraph(
            navController = navController,
            contentPadding = padding
        )
    }
}
