package com.biblioteca.data.local

import com.biblioteca.data.local.entity.BookEntity
import com.biblioteca.data.local.entity.CategoryEntity
import com.biblioteca.data.local.entity.ChapterEntity
import com.biblioteca.data.local.entity.RentedBookEntity
import com.biblioteca.data.local.entity.UserEntity
import com.biblioteca.util.Crypto
import java.util.concurrent.TimeUnit

/**
 * Datos de ejemplo precargados en Room la primera vez que se crea la base de datos.
 * Simulan lo que en el futuro devolverá el backend.
 *
 * IMPORTANTE — contenido de capítulos:
 * El texto de los capítulos NO se escribe aquí. Cada capítulo guarda o bien un
 * placeholder corto, o bien una referencia "asset://ruta.txt" que
 * [com.biblioteca.data.local.ChapterContentLoader] resuelve leyendo el archivo
 * desde assets/. Para usar textos reales (obras de dominio público), basta con
 * colocar los .txt en app/src/main/assets/chapters/ — o, en el futuro, el backend
 * devolverá el contenido directamente en el campo `content`.
 */
object SeedData {

    suspend fun seed(db: BibliotecaDatabase) {
        db.bookDao().insertCategories(categories)
        db.bookDao().insertAll(books)
        db.chapterDao().insertAll(chapters())
        db.userDao().insert(demoUser)
        db.rentedBookDao().insert(historyRental)
    }

    // ---------- Categorías (conteos según wireframe) ----------

    private val categories = listOf(
        CategoryEntity("cat-tragedia", "Tragedia", "tragedia", 32),
        CategoryEntity("cat-novela", "Novela", "novela", 45),
        CategoryEntity("cat-cuento", "Cuento", "cuento", 28),
        CategoryEntity("cat-fantasia", "Fantasía", "fantasia", 37),
        CategoryEntity("cat-cienciaf", "Ciencia Ficción", "ciencia_ficcion", 23),
        CategoryEntity("cat-historia", "Historia", "historia", 19),
        CategoryEntity("cat-romance", "Romance", "romance", 41),
        CategoryEntity("cat-misterio", "Misterio", "misterio", 27),
        CategoryEntity("cat-biografia", "Biografía", "biografia", 16),
        CategoryEntity("cat-poesia", "Poesía", "poesia", 14)
    )

    // ---------- Libros ----------

    private val books = listOf(
        BookEntity(
            id = "book-1984",
            title = "1984",
            author = "George Orwell",
            category = "Ciencia Ficción",
            coverUrl = "",
            rating = 4.6f,
            ratingCount = 120,
            publicationYear = 1949,
            pages = 328,
            timesRented = 235,
            synopsis = "En una sociedad distópica controlada por un régimen totalitario, " +
                "Winston Smith lucha por mantener su individualidad y libertad. " +
                "Una obra maestra sobre el poder, la vigilancia y la resistencia humana."
        ),
        BookEntity(
            id = "book-orgullo",
            title = "Orgullo y prejuicio",
            author = "Jane Austen",
            category = "Novela",
            coverUrl = "",
            rating = 4.7f,
            ratingCount = 210,
            publicationYear = 1813,
            pages = 424,
            timesRented = 189,
            synopsis = "Elizabeth Bennet y el señor Darcy protagonizan una historia de " +
                "malentendidos, orgullo y amor en la Inglaterra rural del siglo XIX. " +
                "Un retrato brillante de la sociedad y sus convenciones."
        ),
        BookEntity(
            id = "book-principito",
            title = "El principito",
            author = "Antoine de Saint-Exupéry",
            category = "Cuento",
            coverUrl = "",
            rating = 4.9f,
            ratingCount = 340,
            publicationYear = 1943,
            pages = 96,
            timesRented = 312,
            synopsis = "Un aviador perdido en el desierto conoce a un pequeño príncipe " +
                "venido de otro planeta. Una fábula poética sobre la amistad, el amor " +
                "y lo esencial que es invisible a los ojos."
        ),
        BookEntity(
            id = "book-crimen",
            title = "Crimen y castigo",
            author = "Fyodor Dostoyevski",
            category = "Novela",
            coverUrl = "",
            rating = 4.5f,
            ratingCount = 175,
            publicationYear = 1866,
            pages = 671,
            timesRented = 143,
            synopsis = "Raskólnikov, un estudiante pobre de San Petersburgo, comete un " +
                "crimen convencido de estar por encima de la moral común. La culpa y la " +
                "redención lo arrastran a un intenso drama psicológico."
        ),
        BookEntity(
            id = "book-divina",
            title = "La divina comedia",
            author = "Dante Alighieri",
            category = "Poesía",
            coverUrl = "",
            rating = 4.4f,
            ratingCount = 98,
            publicationYear = 1321,
            pages = 928,
            timesRented = 87,
            synopsis = "Dante recorre el Infierno, el Purgatorio y el Paraíso guiado por " +
                "Virgilio y Beatriz. El gran poema medieval sobre el alma humana y su " +
                "camino hacia la luz."
        ),
        BookEntity(
            id = "book-cienanos",
            title = "Cien años de soledad",
            author = "Gabriel García Márquez",
            category = "Novela",
            coverUrl = "",
            rating = 4.8f,
            ratingCount = 265,
            publicationYear = 1967,
            pages = 471,
            timesRented = 228,
            synopsis = "La historia de la familia Buendía a lo largo de siete generaciones " +
                "en el mítico pueblo de Macondo. La obra cumbre del realismo mágico " +
                "latinoamericano."
        ),
        BookEntity(
            id = "book-selva",
            title = "Cuentos de la selva",
            author = "Horacio Quiroga",
            category = "Cuento",
            coverUrl = "",
            rating = 4.6f,
            ratingCount = 132,
            publicationYear = 1918,
            pages = 160,
            timesRented = 156,
            synopsis = "Relatos ambientados en la selva de Misiones donde los animales " +
                "piensan, hablan y conviven con los hombres. Historias de lealtad, " +
                "ingenio y naturaleza para lectores de todas las edades."
        )
    )

    // ---------- Capítulos ----------

    /**
     * "Cuentos de la selva" es el libro de demostración del lector: sus capítulos
     * referencian archivos .txt en assets/ (allí se pueden colocar los textos reales
     * de dominio público). El resto de libros usa un placeholder corto.
     */
    private fun chapters(): List<ChapterEntity> {
        val result = mutableListOf<ChapterEntity>()

        // Libro demo: contenido cargado desde assets/chapters/cuentos_selva/N.txt
        val selvaTitles = listOf(
            "La tortuga gigante",
            "Las medias de los flamencos",
            "El loro pelado",
            "La guerra de los yacarés"
        )
        selvaTitles.forEachIndexed { index, title ->
            val number = index + 1
            result += ChapterEntity(
                id = "book-selva-ch$number",
                bookId = "book-selva",
                number = number,
                title = title,
                content = "asset://chapters/cuentos_selva/$number.txt"
            )
        }

        // Demás libros: 3 capítulos con texto placeholder corto
        books.filter { it.id != "book-selva" }.forEach { book ->
            for (number in 1..3) {
                result += ChapterEntity(
                    id = "${book.id}-ch$number",
                    bookId = book.id,
                    number = number,
                    title = "Capítulo $number",
                    content = placeholderChapter(book.title, number)
                )
            }
        }
        return result
    }

    /** Texto genérico de relleno (no pertenece a ninguna obra real). */
    private fun placeholderChapter(bookTitle: String, number: Int): String = """
        Este es un texto de demostración para el capítulo $number de "$bookTitle". El contenido real del libro se cargará más adelante desde el backend o desde archivos en la carpeta assets, tal como se hace con el libro de ejemplo del lector.

        Mientras tanto, este párrafo permite probar todas las funciones del lector: el cambio de tema entre claro, oscuro y sepia, el ajuste del tamaño de letra, el guardado automático del progreso de lectura y la creación de marcadores en cualquier punto del texto.

        Al llegar al final de esta página puedes usar los botones de navegación para avanzar al siguiente capítulo o volver al anterior. El progreso se guarda en la base de datos local y se restaura la próxima vez que abras el libro.
    """.trimIndent()

    // ---------- Usuario de demostración ----------

    val demoUser = UserEntity(
        id = "user-demo",
        email = "demo@biblioteca.com",
        name = "Lector UNAMAD",
        passwordHash = Crypto.sha256("demo123")
    )

    // ---------- Un alquiler en historial (para la pestaña "Historial") ----------

    private val historyRental = RentedBookEntity(
        id = "rental-history-1",
        bookId = "book-crimen",
        rentDate = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(30),
        dueDate = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(23),
        status = "history",
        progressPercent = 100
    )
}
