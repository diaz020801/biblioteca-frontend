package com.biblioteca.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.biblioteca.ui.screens.audiobook.AudiobookScreen
import com.biblioteca.ui.screens.books.BooksScreen
import com.biblioteca.ui.screens.dashboard.DashboardScreen
import com.biblioteca.ui.screens.detail.BookDetailScreen
import com.biblioteca.ui.screens.login.LoginScreen
import com.biblioteca.ui.screens.more.MoreScreen
import com.biblioteca.ui.screens.reader.ReaderScreen
import com.biblioteca.ui.screens.rented.RentedScreen

/**
 * Grafo de navegación. Transiciones suaves tipo Netflix (fade + slide).
 */
@Composable
fun BibliotecaNavGraph(
    navController: NavHostController,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route,
        modifier = modifier,
        enterTransition = {
            fadeIn(tween(300)) + slideInHorizontally(tween(300)) { it / 6 }
        },
        exitTransition = { fadeOut(tween(250)) },
        popEnterTransition = { fadeIn(tween(300)) },
        popExitTransition = {
            fadeOut(tween(250)) + slideOutHorizontally(tween(250)) { it / 6 }
        }
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoggedIn = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                contentPadding = contentPadding,
                onSearchTap = { navController.navigate(Screen.Books.route) },
                onBookClick = { bookId -> navController.navigate(Screen.Detail.create(bookId)) },
                onSeeAll = { navController.navigate(Screen.Books.route) }
            )
        }

        composable(Screen.Books.route) {
            BooksScreen(
                contentPadding = contentPadding,
                onBookClick = { bookId -> navController.navigate(Screen.Detail.create(bookId)) }
            )
        }

        composable(Screen.Rented.route) {
            RentedScreen(
                contentPadding = contentPadding,
                onBookClick = { bookId -> navController.navigate(Screen.Detail.create(bookId)) }
            )
        }

        composable(Screen.More.route) {
            MoreScreen(
                contentPadding = contentPadding,
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(navArgument("bookId") { type = NavType.StringType })
        ) {
            BookDetailScreen(
                onBack = { navController.popBackStack() },
                onRead = { bookId -> navController.navigate(Screen.Reader.create(bookId)) },
                onListen = { bookId -> navController.navigate(Screen.Audiobook.create(bookId)) }
            )
        }

        composable(
            route = Screen.Reader.route,
            arguments = listOf(navArgument("bookId") { type = NavType.StringType })
        ) {
            ReaderScreen(onBack = { navController.popBackStack() })
        }

        composable(
            route = Screen.Audiobook.route,
            arguments = listOf(navArgument("bookId") { type = NavType.StringType })
        ) {
            AudiobookScreen(onBack = { navController.popBackStack() })
        }
    }
}
