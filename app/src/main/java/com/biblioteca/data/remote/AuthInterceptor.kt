package com.biblioteca.data.remote

import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Agrega "Authorization: Bearer <token>" a las peticiones cuando hay sesión.
 * Si el backend responde 401 a una petición que llevaba token (sesión expirada
 * o token inválido), limpia el token y notifica para volver a Login.
 * El 401 de /auth/login o /auth/register es "credenciales incorrectas", no
 * sesión expirada, así que se excluye.
 */
@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val token = tokenManager.getToken()

        val request = if (token.isNullOrBlank()) {
            original
        } else {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }

        val response = chain.proceed(request)

        val path = original.url.encodedPath
        val isAuthCall = path.endsWith("/auth/login") || path.endsWith("/auth/register")
        if (response.code == 401 && !token.isNullOrBlank() && !isAuthCall) {
            tokenManager.clearToken()
            NetworkEvents.notifySessionExpired()
        }
        return response
    }
}
