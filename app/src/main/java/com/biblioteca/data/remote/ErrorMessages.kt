package com.biblioteca.data.remote

import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

/** Traduce errores de red/HTTP a mensajes claros en español para la UI. */
fun Throwable.toSpanishMessage(): String = when (this) {
    is SocketTimeoutException ->
        "El servidor tardó demasiado en responder. Inténtalo de nuevo."
    is IOException ->
        "Sin conexión con el servidor. Verifica tu red y que el backend esté encendido."
    is HttpException -> when (code()) {
        401 -> "Tu sesión expiró. Inicia sesión nuevamente."
        403 -> "No tienes permisos para realizar esta acción."
        404 -> "El recurso solicitado no existe en el servidor."
        409 -> "La operación entra en conflicto con el estado actual (¿libro ya alquilado?)."
        in 500..599 -> "Error interno del servidor (${code()}). Inténtalo más tarde."
        else -> "Error del servidor (código ${code()})."
    }
    else -> "Ocurrió un error inesperado: ${message ?: "desconocido"}."
}
