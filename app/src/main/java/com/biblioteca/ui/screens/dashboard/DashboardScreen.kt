package com.biblioteca.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.biblioteca.data.model.Category
import com.biblioteca.ui.components.BookCover
import com.biblioteca.ui.components.CategoryVisuals
import com.biblioteca.ui.components.SearchBar
import com.biblioteca.ui.components.formatDate
import com.biblioteca.ui.theme.BackgroundDark
import com.biblioteca.ui.theme.BackgroundGrad1
import com.biblioteca.ui.theme.PurpleGlow
import com.biblioteca.ui.theme.SurfaceCard
import com.biblioteca.ui.theme.TextPrimary
import com.biblioteca.ui.theme.TextSecondary

@Composable
fun DashboardScreen(
    contentPadding: PaddingValues,
    onSearchTap: () -> Unit,
    onBookClick: (String) -> Unit,
    onSeeAll: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val recent by viewModel.recentActivity.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BackgroundGrad1, BackgroundDark)))
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = contentPadding.calculateBottomPadding() + 16.dp)
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        ) {
            Text(
                "¡Hola, Bienvenido!",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { /* Notificaciones: decorativo en el prototipo */ }) {
                Icon(
                    Icons.Rounded.Notifications,
                    contentDescription = "Notificaciones",
                    tint = TextSecondary
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Búsqueda: al tocarla navega al catálogo
        Box(modifier = Modifier.clickable(onClick = onSearchTap)) {
            SearchBar(
                value = "",
                onValueChange = {},
                placeholder = "Buscar libros, categorías, autores...",
                enabled = false
            )
        }

        Spacer(Modifier.height(24.dp))

        Text(
            "Resumen de libros alquilados",
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )
        Text("Por categoría", fontSize = 13.sp, color = TextSecondary)

        Spacer(Modifier.height(14.dp))

        // Grid de 10 categorías: 2 filas de 5
        categories.chunked(5).forEach { rowCategories ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                rowCategories.forEach { category ->
                    CategoryCell(category, Modifier.weight(1f))
                }
                repeat(5 - rowCategories.size) { Spacer(Modifier.weight(1f)) }
            }
        }

        Spacer(Modifier.height(20.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "Actividad reciente",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Text(
                "Ver todo",
                fontSize = 13.sp,
                color = PurpleGlow,
                modifier = Modifier.clickable(onClick = onSeeAll)
            )
        }

        Spacer(Modifier.height(12.dp))

        recent.forEach { activity ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .clickable { onBookClick(activity.book.id) }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(10.dp)
                ) {
                    BookCover(
                        book = activity.book,
                        showAuthor = false,
                        modifier = Modifier
                            .width(42.dp)
                            .height(58.dp)
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp)
                    ) {
                        Text(
                            activity.book.title,
                            color = TextPrimary,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            activity.book.author,
                            color = TextSecondary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        formatDate(activity.date),
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryCell(category: Category, modifier: Modifier = Modifier) {
    val color = CategoryVisuals.color(category.iconName)
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        modifier = modifier.height(96.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
        ) {
            Icon(
                CategoryVisuals.icon(category.iconName),
                contentDescription = category.name,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
            Text(
                category.name,
                fontSize = 9.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                lineHeight = 11.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                category.bookCount.toString(),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }
    }
}
