package com.biblioteca.ui.screens.books

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.biblioteca.ui.components.BookCard
import com.biblioteca.ui.components.SearchBar
import com.biblioteca.ui.theme.PurpleGlow
import com.biblioteca.ui.theme.PurplePrimary
import com.biblioteca.ui.theme.SurfaceCard
import com.biblioteca.ui.theme.SurfaceElevated
import com.biblioteca.ui.theme.TextMuted
import com.biblioteca.ui.theme.TextPrimary
import com.biblioteca.ui.theme.TextSecondary

private val categoryNames = listOf(
    "Tragedia", "Novela", "Cuento", "Fantasía", "Ciencia Ficción",
    "Historia", "Romance", "Misterio", "Biografía", "Poesía"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BooksScreen(
    contentPadding: PaddingValues,
    onBookClick: (String) -> Unit,
    viewModel: BooksViewModel = hiltViewModel()
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val filters by viewModel.filters.collectAsStateWithLifecycle()
    val books by viewModel.books.collectAsStateWithLifecycle()
    val authors by viewModel.authors.collectAsStateWithLifecycle()
    var showFilters by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            "Libros",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            SearchBar(
                value = query,
                onValueChange = viewModel::onQueryChange,
                placeholder = "Buscar libros, autores, categorías...",
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { showFilters = true }) {
                Icon(
                    Icons.Rounded.Tune,
                    contentDescription = "Filtros",
                    tint = if (filters.isActive) PurpleGlow else TextSecondary
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        if (books.isEmpty()) {
            Text(
                "No se encontraron libros con esos criterios.",
                color = TextMuted,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp)
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(
                    bottom = contentPadding.calculateBottomPadding() + 16.dp
                )
            ) {
                items(books, key = { it.id }) { book ->
                    BookCard(book = book, onClick = { onBookClick(book.id) })
                }
            }
        }
    }

    if (showFilters) {
        ModalBottomSheet(
            onDismissRequest = { showFilters = false },
            containerColor = SurfaceCard
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Filtros",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = viewModel::clearFilters) {
                        Text("Limpiar", color = PurpleGlow)
                    }
                }

                Text("Categoría", color = TextSecondary, fontSize = 13.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categoryNames.forEach { name ->
                        val selected = filters.category == name
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.setCategory(if (selected) null else name) },
                            label = { Text(name, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = SurfaceElevated,
                                labelColor = TextSecondary,
                                selectedContainerColor = PurplePrimary,
                                selectedLabelColor = TextPrimary
                            )
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text("Autor", color = TextSecondary, fontSize = 13.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    authors.forEach { author ->
                        val selected = filters.author == author
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.setAuthor(if (selected) null else author) },
                            label = { Text(author, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = SurfaceElevated,
                                labelColor = TextSecondary,
                                selectedContainerColor = PurplePrimary,
                                selectedLabelColor = TextPrimary
                            )
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    "Calificación mínima: ${"%.1f".format(filters.minRating)} ★",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                Slider(
                    value = filters.minRating,
                    onValueChange = viewModel::setMinRating,
                    valueRange = 0f..5f,
                    steps = 9,
                    colors = SliderDefaults.colors(
                        thumbColor = PurpleGlow,
                        activeTrackColor = PurplePrimary
                    )
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
