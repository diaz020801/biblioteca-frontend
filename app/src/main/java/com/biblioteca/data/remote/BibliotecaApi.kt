package com.biblioteca.data.remote

import com.biblioteca.data.remote.dto.AuthResponseDto
import com.biblioteca.data.remote.dto.BookDto
import com.biblioteca.data.remote.dto.BookmarkDto
import com.biblioteca.data.remote.dto.BookmarkRequestDto
import com.biblioteca.data.remote.dto.CategoryDto
import com.biblioteca.data.remote.dto.ChapterDto
import com.biblioteca.data.remote.dto.FavoriteRequestDto
import com.biblioteca.data.remote.dto.LoginRequestDto
import com.biblioteca.data.remote.dto.MeResponseDto
import com.biblioteca.data.remote.dto.ProgressRequestDto
import com.biblioteca.data.remote.dto.RegisterRequestDto
import com.biblioteca.data.remote.dto.RentRequestDto
import com.biblioteca.data.remote.dto.RentedBookDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Interfaz Retrofit del backend real (Spring Boot en http://10.0.2.2:8080/).
 * Rutas y estructuras tomadas de api-docs.json (OpenAPI del backend):
 * todas cuelgan de /api/v1/. Los endpoints de rentals, favorites y bookmarks
 * requieren JWT (lo agrega AuthInterceptor).
 */
interface BibliotecaApi {

    // ---------- Auth ----------

    @POST("api/v1/auth/register")
    suspend fun register(@Body body: RegisterRequestDto): AuthResponseDto

    @POST("api/v1/auth/login")
    suspend fun login(@Body body: LoginRequestDto): AuthResponseDto

    @GET("api/v1/auth/me")
    suspend fun me(): MeResponseDto

    // ---------- Books ----------

    @GET("api/v1/books")
    suspend fun getBooks(
        @Query("category") category: String? = null,
        @Query("author") author: String? = null,
        @Query("search") search: String? = null,
        @Query("minRating") minRating: Double? = null,
        @Query("page") page: Int? = null,
        @Query("size") size: Int? = null
    ): List<BookDto>

    @GET("api/v1/books/{id}")
    suspend fun getBook(@Path("id") bookId: String): BookDto

    @GET("api/v1/books/{id}/chapters")
    suspend fun getChapters(@Path("id") bookId: String): List<ChapterDto>

    @GET("api/v1/books/{id}/chapters/{number}")
    suspend fun getChapter(
        @Path("id") bookId: String,
        @Path("number") number: Int
    ): ChapterDto

    /** Alterna favorito para el usuario autenticado; devuelve el libro actualizado. */
    @PUT("api/v1/books/{id}/favorite")
    suspend fun toggleFavorite(@Path("id") bookId: String): BookDto

    // ---------- Categories ----------

    @GET("api/v1/categories")
    suspend fun getCategories(): List<CategoryDto>

    // ---------- Rentals ----------

    /** status: "active" | "history" | null (todos). */
    @GET("api/v1/rentals")
    suspend fun getRentals(@Query("status") status: String? = null): List<RentedBookDto>

    @POST("api/v1/rentals")
    suspend fun rentBook(@Body body: RentRequestDto): RentedBookDto

    @PATCH("api/v1/rentals/{id}/return")
    suspend fun returnRental(@Path("id") rentalId: String): RentedBookDto

    /** Variante por id de alquiler, con body { progressPercent }. */
    @PATCH("api/v1/rentals/{id}/progress")
    suspend fun updateRentalProgress(
        @Path("id") rentalId: String,
        @Body body: ProgressRequestDto
    ): RentedBookDto

    /** Variante por id de libro (contrato del frontend): ?percent=NN. */
    @PUT("api/v1/rentals/{bookId}/progress")
    suspend fun updateProgressByBook(
        @Path("bookId") bookId: String,
        @Query("percent") percent: Int
    ): RentedBookDto

    // ---------- Favorites ----------

    @GET("api/v1/favorites")
    suspend fun getFavorites(): List<BookDto>

    @POST("api/v1/favorites")
    suspend fun addFavorite(@Body body: FavoriteRequestDto): BookDto

    @DELETE("api/v1/favorites/{bookId}")
    suspend fun removeFavorite(@Path("bookId") bookId: String)

    // ---------- Bookmarks ----------

    @GET("api/v1/bookmarks")
    suspend fun getBookmarks(@Query("chapterId") chapterId: String? = null): List<BookmarkDto>

    @POST("api/v1/bookmarks")
    suspend fun createBookmark(@Body body: BookmarkRequestDto): BookmarkDto

    @DELETE("api/v1/bookmarks/{id}")
    suspend fun deleteBookmark(@Path("id") bookmarkId: String)
}
