package com.biblioteca.ui.screens.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.biblioteca.data.model.Book
import com.biblioteca.ui.components.BookCover
import com.biblioteca.ui.components.CategoryChip
import com.biblioteca.ui.components.CategoryVisuals
import com.biblioteca.ui.theme.BackgroundDark
import com.biblioteca.ui.theme.CatHistoria
import com.biblioteca.ui.theme.PurpleGlow
import com.biblioteca.ui.theme.PurplePrimary
import com.biblioteca.ui.theme.SurfaceElevated
import com.biblioteca.ui.theme.TextPrimary
import com.biblioteca.ui.theme.TextSecondary

@Composable
fun BookDetailScreen(
    onBack: () -> Unit,
    onRead: (String) -> Unit,
    onListen: (String) -> Unit,
    viewModel: BookDetailViewModel = hiltViewModel()
) {
    val book by viewModel.book.collectAsStateWithLifecycle()
    val isRented by viewModel.isRented.collectAsStateWithLifecycle()

    val currentBook = book ?: return

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            EpicHeader(currentBook, onBack, viewModel::toggleFavorite)

            Text(
                currentBook.title,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Text(
                currentBook.author,
                fontSize = 15.sp,
                color = TextSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                CategoryChip(currentBook.category)
                Spacer(Modifier.width(12.dp))
                Icon(
                    Icons.Rounded.Star,
                    contentDescription = null,
                    tint = Color(0xFFFACC15),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    " ${currentBook.rating} (${currentBook.ratingCount})",
                    color = TextPrimary,
                    fontSize = 14.sp
                )
            }

            Spacer(Modifier.height(20.dp))

            // Fila de stats
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                StatItem(Icons.Rounded.Loop, "${currentBook.timesRented}", "Veces alquilado")
                StatItem(Icons.Rounded.CalendarMonth, "${currentBook.publicationYear}", "Año de publicación")
                StatItem(Icons.AutoMirrored.Rounded.MenuBook, "${currentBook.pages}", "Páginas")
            }

            Spacer(Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Text(
                    "Introducción",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Text(
                    currentBook.synopsis,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(Modifier.height(28.dp))

            // Acciones: alquilar, o leer/escuchar si ya está alquilado
            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + slideInVertically { it / 2 }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                ) {
                    if (!isRented) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Button(
                                onClick = viewModel::rentBook,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                            ) {
                                Text(
                                    "Alquilar este libro",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            IconButton(
                                onClick = viewModel::toggleFavorite,
                                modifier = Modifier
                                    .size(54.dp)
                                    .background(SurfaceElevated, RoundedCornerShape(14.dp))
                            ) {
                                Icon(
                                    if (currentBook.isFavorite) Icons.Rounded.Favorite
                                    else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "Favorito",
                                    tint = if (currentBook.isFavorite) Color(0xFFF43F5E) else TextSecondary
                                )
                            }
                        }
                    } else {
                        Row {
                            Button(
                                onClick = { onRead(currentBook.id) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text("  Leer", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Spacer(Modifier.width(12.dp))
                            OutlinedButton(
                                onClick = { onListen(currentBook.id) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = PurpleGlow),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Headphones,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text("  Escuchar", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Spacer(Modifier.navigationBarsPadding())
        }
    }
}

/**
 * Cabecera "épica": portada central grande con portadas difuminadas detrás
 * e iluminación dramática con el color de la categoría.
 */
@Composable
private fun EpicHeader(
    book: Book,
    onBack: () -> Unit,
    onToggleSave: () -> Unit
) {
    val glow = CategoryVisuals.color(book.category)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(400.dp)
            .background(
                Brush.radialGradient(
                    colors = listOf(glow.copy(alpha = 0.35f), BackgroundDark),
                    radius = 900f
                )
            )
    ) {
        // Portadas difuminadas de fondo (efecto profundidad)
        BookCover(
            book = book,
            showAuthor = false,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = 8.dp, y = 20.dp)
                .width(110.dp)
                .height(170.dp)
                .rotate(-10f)
                .blur(6.dp)
        )
        BookCover(
            book = book,
            showAuthor = false,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = (-8).dp, y = 20.dp)
                .width(110.dp)
                .height(170.dp)
                .rotate(10f)
                .blur(6.dp)
        )

        // Portada central con sombra dramática
        BookCover(
            book = book,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(top = 40.dp)
                .width(180.dp)
                .height(270.dp)
                .shadow(24.dp, RoundedCornerShape(12.dp), spotColor = glow)
        )

        // Barra superior: atrás + guardar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            CircleIconButton(Icons.AutoMirrored.Rounded.ArrowBack, "Volver", onBack)
            Spacer(Modifier.weight(1f))
            CircleIconButton(
                if (book.isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                "Guardar",
                onToggleSave
            )
        }
    }
}

@Composable
private fun CircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.background(BackgroundDark.copy(alpha = 0.5f), CircleShape)
    ) {
        Icon(icon, contentDescription = contentDescription, tint = TextPrimary)
    }
}

@Composable
private fun StatItem(icon: ImageVector, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            icon,
            contentDescription = null,
            tint = CatHistoria,
            modifier = Modifier.size(20.dp)
        )
        Text(
            value,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.padding(top = 4.dp)
        )
        Text(label, fontSize = 11.sp, color = TextSecondary)
    }
}
