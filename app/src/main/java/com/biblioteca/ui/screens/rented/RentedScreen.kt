package com.biblioteca.ui.screens.rented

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.biblioteca.data.model.RentedBook
import com.biblioteca.ui.components.BookCover
import com.biblioteca.ui.components.SearchBar
import com.biblioteca.ui.components.formatDate
import com.biblioteca.ui.theme.DangerRed
import com.biblioteca.ui.theme.PurpleGlow
import com.biblioteca.ui.theme.PurplePrimary
import com.biblioteca.ui.theme.SuccessGreen
import com.biblioteca.ui.theme.SurfaceCard
import com.biblioteca.ui.theme.TextMuted
import com.biblioteca.ui.theme.TextPrimary
import com.biblioteca.ui.theme.TextSecondary
import com.biblioteca.ui.theme.WarningAmber
import java.util.concurrent.TimeUnit

@Composable
fun RentedScreen(
    contentPadding: PaddingValues,
    onBookClick: (String) -> Unit,
    viewModel: RentedViewModel = hiltViewModel()
) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val rentals by viewModel.rentals.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            "Libros Alquilados",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        )

        SearchBar(
            value = query,
            onValueChange = viewModel::onQueryChange,
            placeholder = "Buscar en tus libros alquilados..."
        )

        Spacer(Modifier.height(12.dp))

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.Transparent,
            contentColor = PurpleGlow,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    color = PurplePrimary,
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab])
                )
            }
        ) {
            listOf("Activos", "Historial").forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { viewModel.selectTab(index) },
                    text = {
                        Text(
                            title,
                            color = if (selectedTab == index) TextPrimary else TextMuted,
                            fontWeight = if (selectedTab == index) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        if (rentals.isEmpty()) {
            Text(
                if (selectedTab == 0) "Aún no tienes libros alquilados.\nExplora el catálogo y alquila tu primer libro."
                else "Tu historial está vacío.",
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
                items(rentals, key = { it.id }) { rental ->
                    RentalCard(
                        rental = rental,
                        showDueBadge = selectedTab == 0,
                        onClick = { onBookClick(rental.book.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun RentalCard(
    rental: RentedBook,
    showDueBadge: Boolean,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp)
        ) {
            BookCover(
                book = rental.book,
                showAuthor = false,
                modifier = Modifier
                    .width(52.dp)
                    .height(72.dp)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    rental.book.title,
                    color = TextPrimary,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    rental.book.author,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Fecha de alquiler: ${formatDate(rental.rentDate)}",
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }
            if (showDueBadge) {
                DueBadge(rental.dueDate)
            } else {
                Text("Devuelto", color = TextMuted, fontSize = 11.sp)
            }
        }
    }
}

/** Badge "Vence en X días" coloreado según urgencia. */
@Composable
private fun DueBadge(dueDate: Long) {
    val daysLeft = TimeUnit.MILLISECONDS.toDays(dueDate - System.currentTimeMillis())
        .coerceAtLeast(0)
    val color = when {
        daysLeft <= 2 -> DangerRed
        daysLeft <= 4 -> WarningAmber
        else -> SuccessGreen
    }
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.16f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            "Vence en\n$daysLeft días",
            color = color,
            fontSize = 11.sp,
            lineHeight = 13.sp,
            textAlign = TextAlign.Center
        )
    }
}
