package com.biblioteca.ui.navigation

/** Rutas de navegación de la app. */
sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Dashboard : Screen("dashboard")
    data object Books : Screen("books")
    data object Rented : Screen("rented")
    data object More : Screen("more")

    data object Detail : Screen("detail/{bookId}") {
        fun create(bookId: String) = "detail/$bookId"
    }

    data object Reader : Screen("reader/{bookId}") {
        fun create(bookId: String) = "reader/$bookId"
    }

    data object Audiobook : Screen("audiobook/{bookId}") {
        fun create(bookId: String) = "audiobook/$bookId"
    }

    companion object {
        /** Rutas donde la barra de navegación inferior es visible. */
        val bottomBarRoutes = setOf(
            Dashboard.route, Books.route, Rented.route, More.route
        )
    }
}
