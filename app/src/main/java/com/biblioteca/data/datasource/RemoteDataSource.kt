package com.biblioteca.data.datasource

import com.biblioteca.data.remote.BibliotecaApi
import com.biblioteca.data.remote.NetworkEvents
import com.biblioteca.data.remote.dto.BookmarkDto
import com.biblioteca.data.remote.dto.BookmarkRequestDto
import com.biblioteca.data.remote.dto.FavoriteRequestDto
import com.biblioteca.data.remote.dto.RentRequestDto
import com.biblioteca.data.remote.toSpanishMessage
import com.biblioteca.data.model.Book
import com.biblioteca.data.model.Category
import com.biblioteca.data.model.Chapter
import com.biblioteca.data.model.RentedBook
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Fuente de datos REMOTA (Retrofit contra el backend Spring Boot) — ACTIVA.
 *
 * Como la API es de una sola respuesta (no reactiva como Room), los flows se
 * reconstruyen a partir de [refreshTrigger]: tras cada mutación (alquilar,
 * favorito) se re-emite y todos los observadores vuelven a consultar la API,
 * de modo que la UI se actualiza igual que con Room.
 *
 * Errores de red: nunca se propagan a los ViewModels (no crashea); se
 * notifica un mensaje en español vía [NetworkEvents] y el flow emite un valor
 * de respaldo (lista vacía / null).
 */
@Singleton
class RemoteDataSource @Inject constructor(
    private val api: BibliotecaApi
) : BookDataSource {

    /** Re-emite para que los flows vuelvan a consultar la API tras una mutación. */
    private val refreshTrigger = MutableSharedFlow<Unit>(replay = 1).apply { tryEmit(Unit) }

    override fun observeBooks(): Flow<List<Book>> =
        remoteFlow(emptyList()) { api.getBooks().map { it.toDomain() } }

    override fun observeBook(bookId: String): Flow<Book?> =
        remoteFlow(null) { api.getBook(bookId).toDomain() }

    override fun observeCategories(): Flow<List<Category>> =
        remoteFlow(emptyList()) { api.getCategories().map { it.toDomain() } }

    override fun observeChapters(bookId: String): Flow<List<Chapter>> =
        remoteFlow(emptyList()) {
            api.getChapters(bookId).map { it.toDomain() }.sortedBy { it.number }
        }

    override fun observeRentals(status: String): Flow<List<RentedBook>> =
        remoteFlow(emptyList()) { api.getRentals(status).map { it.toDomain() } }

    override fun observeAllRentals(): Flow<List<RentedBook>> =
        remoteFlow(emptyList()) { api.getRentals(null).map { it.toDomain() } }

    override fun observeIsRented(bookId: String): Flow<Boolean> =
        remoteFlow(false) { api.getRentals("active").any { it.book.id == bookId } }

    override suspend fun rentBook(bookId: String) = runAction {
        api.rentBook(RentRequestDto(bookId))
    }

    override suspend fun toggleFavorite(bookId: String) = runAction {
        api.toggleFavorite(bookId)
    }

    override suspend fun updateRentalProgress(bookId: String, percent: Int) =
        // Se llama con debounce mientras el usuario lee: sin refresh ni snackbar
        // para no re-consultar todo el catálogo a cada scroll.
        runAction(notifyError = false, refreshAfter = false) {
            api.updateProgressByBook(bookId, percent.coerceIn(0, 100))
        }

    // ---------- Endpoints adicionales del backend (fuera de BookDataSource) ----------

    suspend fun returnRental(rentalId: String) = runAction {
        api.returnRental(rentalId)
    }

    suspend fun getChapter(bookId: String, number: Int): Chapter? =
        try {
            api.getChapter(bookId, number).toDomain()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            notify(e)
            null
        }

    fun observeFavorites(): Flow<List<Book>> =
        remoteFlow(emptyList()) { api.getFavorites().map { it.toDomain() } }

    suspend fun addFavorite(bookId: String) = runAction {
        api.addFavorite(FavoriteRequestDto(bookId))
    }

    suspend fun removeFavorite(bookId: String) = runAction {
        api.removeFavorite(bookId)
    }

    suspend fun getBookmarks(chapterId: String? = null): List<BookmarkDto> =
        try {
            api.getBookmarks(chapterId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            notify(e)
            emptyList()
        }

    suspend fun createBookmark(chapterId: String, position: Int) = runAction(refreshAfter = false) {
        api.createBookmark(BookmarkRequestDto(chapterId, position))
    }

    suspend fun deleteBookmark(bookmarkId: String) = runAction(refreshAfter = false) {
        api.deleteBookmark(bookmarkId)
    }

    // ---------- Helpers ----------

    /**
     * Flow que consulta la API en cada emisión de [refreshTrigger].
     * Ante un error emite [fallback] y notifica el mensaje (excepto 401 sin
     * sesión: el modo invitado consulta rentals y el backend responde 401;
     * ese caso se resuelve en silencio con el valor de respaldo).
     */
    private fun <T> remoteFlow(fallback: T, fetch: suspend () -> T): Flow<T> =
        refreshTrigger.map {
            try {
                fetch()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                if ((e as? HttpException)?.code() != 401) notify(e)
                fallback
            }
        }

    /** Ejecuta una mutación sin dejar escapar excepciones hacia los ViewModels. */
    private suspend fun runAction(
        notifyError: Boolean = true,
        refreshAfter: Boolean = true,
        block: suspend () -> Any?
    ) {
        try {
            block()
            if (refreshAfter) refreshTrigger.tryEmit(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            if (notifyError) notify(e)
        }
    }

    private fun notify(e: Throwable) = NetworkEvents.notifyError(e.toSpanishMessage())
}
