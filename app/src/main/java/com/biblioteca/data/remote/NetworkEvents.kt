package com.biblioteca.data.remote

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Canal de eventos de red hacia la raíz de la app (AppRoot en MainActivity):
 *  - [sessionExpired]: el backend respondió 401 con token presente → limpiar
 *    sesión y volver a Login.
 *  - [errors]: mensajes de error en español para mostrar en un Snackbar
 *    (sin conexión, timeout, error 500...), sin tocar pantallas ni ViewModels.
 */
object NetworkEvents {

    private val _sessionExpired = MutableSharedFlow<Unit>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val sessionExpired: SharedFlow<Unit> = _sessionExpired.asSharedFlow()

    private val _errors = MutableSharedFlow<String>(
        extraBufferCapacity = 4,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val errors: SharedFlow<String> = _errors.asSharedFlow()

    fun notifySessionExpired() {
        _sessionExpired.tryEmit(Unit)
    }

    fun notifyError(message: String) {
        _errors.tryEmit(message)
    }
}
