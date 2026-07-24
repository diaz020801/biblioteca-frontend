package com.biblioteca.data.remote

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Guarda el token JWT en DataStore (sobrevive reinicios de la app) y lo cachea
 * en memoria para que el interceptor de OkHttp pueda leerlo sin bloquear.
 */
@Singleton
class TokenManager @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var cachedToken: String? = null

    @Volatile
    private var loaded = false

    /** Token actual o null si no hay sesión. Primera lectura: carga desde DataStore. */
    fun getToken(): String? {
        if (!loaded) {
            synchronized(this) {
                if (!loaded) {
                    cachedToken = runBlocking { dataStore.data.first()[KEY_TOKEN] }
                    loaded = true
                }
            }
        }
        return cachedToken
    }

    /** Guarda el token tras login o registro. */
    suspend fun saveToken(token: String) {
        cachedToken = token
        loaded = true
        dataStore.edit { it[KEY_TOKEN] = token }
    }

    /** Borra el token (401 del backend, logout o modo invitado). */
    fun clearToken() {
        cachedToken = null
        loaded = true
        scope.launch { dataStore.edit { it.remove(KEY_TOKEN) } }
    }

    private companion object {
        val KEY_TOKEN = stringPreferencesKey("jwt_token")
    }
}
