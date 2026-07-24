# CONTRATO DE API — BIBLIOTECA (Frontend ↔ Backend)

Actualizado contra la especificación OpenAPI real del backend (`api-docs.json`).
El backend Spring Boot corre en `http://localhost:8080` y **todas las rutas
cuelgan de `/api/v1/`**.

- Base URL de desarrollo (emulador Android → localhost de la PC): `http://10.0.2.2:8080/`
- Formato: JSON (UTF-8). Fechas como **epoch millis** (números, no strings).
- Autenticación: JWT Bearer. `POST /api/v1/auth/login` y `/register` devuelven
  `{ "token": "...", "user": {...} }`; el resto de endpoints protegidos esperan
  el header `Authorization: Bearer <token>`.
- Requieren JWT: **Rentals, Favorites, Bookmarks y `/auth/me`** (y el toggle de
  favorito de Books). Books y Categories son de lectura pública.

## Modelos (schemas del backend)

### Book (`BookResponse`)
```json
{
  "id": "book-1984",
  "title": "1984",
  "author": "George Orwell",
  "category": "Ciencia Ficción",
  "coverUrl": "https://servidor/covers/1984.jpg",
  "rating": 4.6,
  "ratingCount": 120,
  "publicationYear": 1949,
  "pages": 328,
  "timesRented": 235,
  "synopsis": "En una sociedad distópica...",
  "isFavorite": false
}
```
Opcionales (pueden faltar): `coverUrl`, `publicationYear`, `pages`, `synopsis`.

### Category (`CategoryResponse`)
```json
{ "id": "cat-tragedia", "name": "Tragedia", "iconName": "tragedia", "bookCount": 32 }
```
`iconName` es opcional. Valores que el frontend mapea a íconos/colores:
`tragedia, novela, cuento, fantasia, ciencia_ficcion, historia, romance, misterio, biografia, poesia`

### RentedBook (`RentedBookResponse`)
```json
{
  "id": "rental-001",
  "book": { "...": "objeto Book completo" },
  "rentDate": 1721260800000,
  "dueDate": 1721865600000,
  "status": "active",
  "progressPercent": 16
}
```
`status`: `"active"` | `"history"`.

### Chapter (`ChapterResponse`)
```json
{
  "id": "book-selva-ch1",
  "bookId": "book-selva",
  "number": 1,
  "title": "La tortuga gigante",
  "content": "Texto completo del capítulo..."
}
```
`title` y `content` son opcionales en el schema; `content` es el texto completo.

### User (`UserResponse`)
```json
{ "id": "user-1", "email": "demo@biblioteca.com", "name": "Lector UNAMAD" }
```

### AuthResponse
```json
{ "token": "eyJhbGciOi...", "user": { "id": "user-1", "email": "...", "name": "..." } }
```

### Bookmark (`BookmarkResponse`)
```json
{ "id": "bm-1", "chapterId": "book-selva-ch1", "position": 120, "createdAt": 1721260800000 }
```

## Endpoints reales (de api-docs.json)

### Auth
| Método | Ruta | Body | Respuesta |
|---|---|---|---|
| POST | `/api/v1/auth/register` | `{ "email", "name", "password" }` | 201 `AuthResponse` |
| POST | `/api/v1/auth/login` | `{ "email", "password" }` | 200 `AuthResponse` |
| GET | `/api/v1/auth/me` 🔒 | — | `{ "user": User }` |

### Books y Categories (públicos)
| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/api/v1/books?category&author&search&minRating&page&size` | `Book[]` (total en header `X-Total-Count`) |
| GET | `/api/v1/books/{id}` | `Book` |
| GET | `/api/v1/books/{id}/chapters` | `Chapter[]` ordenados por `number` |
| GET | `/api/v1/books/{id}/chapters/{number}` | `Chapter` |
| PUT | `/api/v1/books/{id}/favorite` 🔒 | `Book` actualizado (alterna favorito) |
| GET | `/api/v1/categories` | `Category[]` con `bookCount` calculado |

### Rentals 🔒
| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/api/v1/rentals?status=active\|history` | `RentedBook[]` (sin `status`: todos) |
| POST | `/api/v1/rentals` body `{ "bookId" }` | 201 `RentedBook` (vencimiento +7 días, incrementa `timesRented`) |
| PATCH | `/api/v1/rentals/{id}/return` | `RentedBook` (`status` pasa a `history`) |
| PATCH | `/api/v1/rentals/{id}/progress` body `{ "progressPercent": 0..100 }` | `RentedBook` |
| PUT | `/api/v1/rentals/{bookId}/progress?percent=16` | `RentedBook` (variante por libro, la que usa el frontend) |

### Favorites 🔒
| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/api/v1/favorites` | `Book[]` |
| POST | `/api/v1/favorites` body `{ "bookId" }` | 201 `Book` |
| DELETE | `/api/v1/favorites/{bookId}` | 204 |

### Bookmarks 🔒
| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/api/v1/bookmarks?chapterId=` | `Bookmark[]` |
| POST | `/api/v1/bookmarks` body `{ "chapterId", "position" }` | 201 `Bookmark` |
| DELETE | `/api/v1/bookmarks/{id}` | 204 |

🔒 = requiere `Authorization: Bearer <token>`.

## Comportamiento del frontend

1. El login/registro guarda el JWT en DataStore; `AuthInterceptor` (OkHttp) lo
   agrega a todas las peticiones. Si el backend responde **401** a una petición
   con token, el frontend limpia el token y vuelve a la pantalla de Login.
2. Alquilar crea el registro `active` con `dueDate = rentDate + 7 días`; solo
   con alquiler activo se habilitan Leer / Escuchar.
3. El progreso de lectura se reporta con `PUT /api/v1/rentals/{bookId}/progress?percent=`.
4. El progreso fino del lector (capítulo + scroll) y los marcadores del lector
   siguen siendo estado local del dispositivo.
5. Errores de red (sin conexión, timeout, 5xx) se muestran como mensajes en
   español vía Snackbar; la app nunca crashea por un fallo del backend.

## Notas

- CORS/red local: el emulador Android accede a la PC vía `10.0.2.2`; el
  manifest habilita `usesCleartextTraffic` porque el backend local es `http://`.
- Los DTOs viven en `app/src/main/java/com/biblioteca/data/remote/dto/` y
  coinciden 1:1 con los schemas de `api-docs.json`.
- El flag `USE_REMOTE` de `config/DataConfig.kt` alterna entre el backend real
  y la base Room local sin tocar pantallas ni ViewModels.
