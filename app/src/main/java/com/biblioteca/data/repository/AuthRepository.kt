package com.biblioteca.data.repository

import com.biblioteca.config.DataConfig
import com.biblioteca.data.local.dao.UserDao
import com.biblioteca.data.model.User
import com.biblioteca.data.remote.BibliotecaApi
import com.biblioteca.data.remote.TokenManager
import com.biblioteca.data.remote.dto.LoginRequestDto
import com.biblioteca.data.remote.dto.RegisterRequestDto
import com.biblioteca.data.remote.toSpanishMessage
import com.biblioteca.util.Crypto
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Autenticación con fuente intercambiable según DataConfig.USE_REMOTE:
 *  - remoto: POST /api/v1/auth/login | /register del backend; el JWT devuelto
 *    se guarda en DataStore (TokenManager) y AuthInterceptor lo agrega a cada
 *    petición protegida.
 *  - local: Room con contraseña hasheada (usuario demo: demo@biblioteca.com / demo123).
 */
@Singleton
class AuthRepository @Inject constructor(
    private val userDao: UserDao,
    private val api: BibliotecaApi,
    private val tokenManager: TokenManager
) {
    sealed interface LoginResult {
        data class Success(val user: User) : LoginResult
        data class Error(val message: String) : LoginResult
    }

    suspend fun login(email: String, password: String): LoginResult {
        if (email.isBlank() || password.isBlank()) {
            return LoginResult.Error("Ingresa tu correo y contraseña.")
        }
        return if (DataConfig.USE_REMOTE) {
            remoteLogin(email.trim(), password)
        } else {
            localLogin(email.trim(), password)
        }
    }

    /** Registro contra el backend; guarda el token igual que el login. */
    suspend fun register(name: String, email: String, password: String): LoginResult {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            return LoginResult.Error("Completa todos los campos.")
        }
        if (!DataConfig.USE_REMOTE) {
            return LoginResult.Error("El registro requiere el backend remoto.")
        }
        return try {
            val response = api.register(RegisterRequestDto(email.trim(), name.trim(), password))
            tokenManager.saveToken(response.token)
            LoginResult.Success(response.user.toDomain())
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            when (e.code()) {
                400, 409 -> LoginResult.Error("No se pudo registrar: el correo ya está en uso o los datos no son válidos.")
                else -> LoginResult.Error(e.toSpanishMessage())
            }
        } catch (e: Throwable) {
            LoginResult.Error(e.toSpanishMessage())
        }
    }

    private suspend fun remoteLogin(email: String, password: String): LoginResult =
        try {
            val response = api.login(LoginRequestDto(email, password))
            tokenManager.saveToken(response.token)
            LoginResult.Success(response.user.toDomain())
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            when (e.code()) {
                400, 401, 404 -> LoginResult.Error("Correo o contraseña incorrectos.")
                else -> LoginResult.Error(e.toSpanishMessage())
            }
        } catch (e: Throwable) {
            LoginResult.Error(e.toSpanishMessage())
        }

    private suspend fun localLogin(email: String, password: String): LoginResult {
        val user = userDao.findByEmail(email)
            ?: return LoginResult.Error("No existe una cuenta con ese correo.")
        if (user.passwordHash != Crypto.sha256(password)) {
            return LoginResult.Error("Contraseña incorrecta.")
        }
        return LoginResult.Success(user.toDomain())
    }

    /** "Continuar como invitado": sin credenciales ni token (se limpia el anterior). */
    fun guestUser(): User {
        tokenManager.clearToken()
        return User(id = "guest", email = "", name = "Invitado")
    }
}
