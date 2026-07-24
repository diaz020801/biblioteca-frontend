package com.biblioteca

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application de la app. Punto de entrada de Hilt (inyección de dependencias).
 */
@HiltAndroidApp
class BibliotecaApp : Application()
