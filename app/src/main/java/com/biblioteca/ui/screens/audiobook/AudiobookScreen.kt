package com.biblioteca.ui.screens.audiobook

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.ListAlt
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.biblioteca.ui.components.BookCover
import com.biblioteca.ui.components.CategoryVisuals
import com.biblioteca.ui.theme.BackgroundDark
import com.biblioteca.ui.theme.PurpleGlow
import com.biblioteca.ui.theme.PurplePrimary
import com.biblioteca.ui.theme.SurfaceCard
import com.biblioteca.ui.theme.TextMuted
import com.biblioteca.ui.theme.TextPrimary
import com.biblioteca.ui.theme.TextSecondary
import java.util.Locale

private fun formatTime(totalSeconds: Int): String =
    String.format(Locale.US, "%d:%02d", totalSeconds / 60, totalSeconds % 60)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudiobookScreen(
    onBack: () -> Unit,
    viewModel: AudiobookViewModel = hiltViewModel()
) {
    val book by viewModel.book.collectAsStateWithLifecycle()
    val chapter by viewModel.currentChapter.collectAsStateWithLifecycle()
    val chapters by viewModel.chapters.collectAsStateWithLifecycle()
    val chapterIndex by viewModel.chapterIndex.collectAsStateWithLifecycle()
    val position by viewModel.positionSeconds.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val speed by viewModel.speed.collectAsStateWithLifecycle()

    var showChaptersSheet by remember { mutableStateOf(false) }

    val currentBook = book
    val glow = currentBook?.let { CategoryVisuals.color(it.category) } ?: PurplePrimary

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(glow.copy(alpha = 0.18f), BackgroundDark, BackgroundDark)
                )
            )
            .statusBarsPadding()
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Volver", tint = TextPrimary)
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    currentBook?.title ?: "",
                    color = TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(currentBook?.author ?: "", color = TextSecondary, fontSize = 12.sp)
            }
            Spacer(Modifier.width(48.dp))
        }

        Spacer(Modifier.weight(0.6f))

        // Portada grande con marco de color y sombra difuminada
        if (currentBook != null) {
            BookCover(
                book = currentBook,
                modifier = Modifier
                    .width(230.dp)
                    .height(330.dp)
                    .shadow(30.dp, RoundedCornerShape(16.dp), spotColor = glow)
                    .border(2.dp, glow.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
                    .padding(2.dp)
            )
        }

        Spacer(Modifier.weight(0.6f))

        Text(
            "Capítulo ${chapter?.number ?: 1}",
            color = TextPrimary,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            chapter?.title ?: "",
            color = TextSecondary,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 2.dp)
        )

        Spacer(Modifier.height(10.dp))

        // Onda de audio decorativa animada
        AudioWave(isPlaying = isPlaying, color = glow)

        // Barra de progreso simulada (arrastrable)
        Column(modifier = Modifier.padding(horizontal = 28.dp)) {
            Slider(
                value = position.toFloat(),
                onValueChange = { viewModel.seekTo(it.toInt()) },
                valueRange = 0f..viewModel.durationSeconds.toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = PurpleGlow,
                    activeTrackColor = PurplePrimary,
                    inactiveTrackColor = TextMuted.copy(alpha = 0.3f)
                )
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(formatTime(position), color = TextSecondary, fontSize = 12.sp)
                Spacer(Modifier.weight(1f))
                Text(
                    formatTime(viewModel.durationSeconds),
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Controles: retroceder · play/pausa · avanzar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(36.dp)
        ) {
            IconButton(onClick = viewModel::skipBack) {
                Icon(
                    Icons.Rounded.Replay10,
                    contentDescription = "Retroceder",
                    tint = TextPrimary,
                    modifier = Modifier.size(34.dp)
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(78.dp)
                    .shadow(20.dp, CircleShape, spotColor = PurplePrimary)
                    .background(
                        Brush.linearGradient(listOf(PurpleGlow, PurplePrimary)),
                        CircleShape
                    )
                    .clickable { viewModel.togglePlay() }
            ) {
                Icon(
                    if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pausa" else "Reproducir",
                    tint = TextPrimary,
                    modifier = Modifier.size(42.dp)
                )
            }
            IconButton(onClick = viewModel::skipForward) {
                Icon(
                    Icons.Rounded.Forward10,
                    contentDescription = "Avanzar",
                    tint = TextPrimary,
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        Spacer(Modifier.weight(1f))

        // Barra inferior: Velocidad · Temporizador · Capítulos · Más
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceCard)
                .navigationBarsPadding()
                .padding(vertical = 10.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { viewModel.cycleSpeed() }
            ) {
                Text(
                    "${speed}x",
                    color = PurpleGlow,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text("Velocidad", fontSize = 10.sp, color = TextMuted)
            }
            BottomItem(Icons.Rounded.Timer, "Temporizador") { /* decorativo */ }
            BottomItem(Icons.Rounded.ListAlt, "Capítulos") { showChaptersSheet = true }
            BottomItem(Icons.Rounded.MoreHoriz, "Más") { /* decorativo */ }
        }
    }

    if (showChaptersSheet) {
        ModalBottomSheet(
            onDismissRequest = { showChaptersSheet = false },
            containerColor = SurfaceCard
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text(
                    "Capítulos",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(Modifier.height(8.dp))
                chapters.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showChaptersSheet = false
                                viewModel.selectChapter(index)
                            }
                            .padding(vertical = 12.dp)
                    ) {
                        Text(
                            "${item.number}.  ${item.title}",
                            color = if (index == chapterIndex) PurpleGlow else TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

/** Barras animadas decorativas que "bailan" mientras suena el audio simulado. */
@Composable
private fun AudioWave(isPlaying: Boolean, color: Color) {
    val transition = rememberInfiniteTransition(label = "wave")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wavePhase"
    )
    val heights = listOf(8, 16, 24, 14, 20, 10, 26, 18, 12, 22, 16, 8)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .height(32.dp)
            .padding(vertical = 4.dp)
    ) {
        heights.forEachIndexed { index, base ->
            val factor = if (isPlaying) {
                0.5f + 0.5f * kotlin.math.abs(
                    kotlin.math.sin(phase * Math.PI.toFloat() + index)
                )
            } else 0.35f
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height((base * factor).dp)
                    .background(color.copy(alpha = 0.7f), RoundedCornerShape(2.dp))
            )
        }
    }
}

@Composable
private fun BottomItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Icon(icon, contentDescription = label, tint = TextSecondary, modifier = Modifier.size(22.dp))
        Text(label, fontSize = 10.sp, color = TextMuted)
    }
}
