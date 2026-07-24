package com.biblioteca.ui.screens.reader

import android.speech.tts.TextToSpeech
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ListAlt
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Nightlight
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.biblioteca.ui.theme.Border
import com.biblioteca.ui.theme.LightBackground
import com.biblioteca.ui.theme.LightText
import com.biblioteca.ui.theme.PurpleGlow
import com.biblioteca.ui.theme.PurplePrimary
import com.biblioteca.ui.theme.SepiaBackground
import com.biblioteca.ui.theme.SepiaText
import com.biblioteca.ui.theme.SurfaceCard
import com.biblioteca.ui.theme.SurfaceElevated
import com.biblioteca.ui.theme.TextMuted
import com.biblioteca.ui.theme.TextPrimary
import java.util.Locale

/** Colores del lector según el tema elegido (Claro / Oscuro / Sepia). */
private data class ReaderColors(val background: Color, val text: Color, val chrome: Color)

private fun readerColors(theme: String): ReaderColors = when (theme) {
    "light" -> ReaderColors(LightBackground, LightText, Color(0xFFF0EDF7))
    "sepia" -> ReaderColors(SepiaBackground, SepiaText, Color(0xFFEADFC8))
    else -> ReaderColors(Color(0xFF0D0B1A), TextPrimary, SurfaceCard)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    onBack: () -> Unit,
    viewModel: ReaderViewModel = hiltViewModel()
) {
    val book by viewModel.book.collectAsStateWithLifecycle()
    val chapters by viewModel.chapters.collectAsStateWithLifecycle()
    val chapterIndex by viewModel.currentChapterIndex.collectAsStateWithLifecycle()
    val chapter by viewModel.currentChapter.collectAsStateWithLifecycle()
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val percentRead by viewModel.percentRead.collectAsStateWithLifecycle()
    val minutesRemaining by viewModel.minutesRemaining.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val pendingRestore by viewModel.pendingScrollRestore.collectAsStateWithLifecycle()

    val colors = readerColors(prefs.theme)
    val animatedBackground by animateColorAsState(colors.background, label = "readerBg")

    var showChapterMenu by remember { mutableStateOf(false) }
    var showFontSettings by remember { mutableStateOf(false) }
    var showChaptersSheet by remember { mutableStateOf(false) }
    var showBookmarksSheet by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    // Restaurar posición guardada al abrir / cambiar capítulo
    LaunchedEffect(chapter?.id, pendingRestore) {
        val restore = pendingRestore
        if (chapter != null && restore != null) {
            scrollState.scrollTo(restore)
            viewModel.consumeScrollRestore()
        }
    }

    // Guardar progreso mientras se lee (debounce en el ViewModel)
    LaunchedEffect(chapter?.id) {
        snapshotFlow { scrollState.value }.collect { value ->
            viewModel.onScroll(value, scrollState.maxValue)
        }
    }

    // ---------- Narración con voz (TTS nativo de Android) ----------
    val context = LocalContext.current
    var ttsReady by remember { mutableStateOf(false) }
    var isNarrating by remember { mutableStateOf(false) }
    val tts = remember {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                instance?.language = Locale("es", "ES")
                ttsReady = true
            }
        }
        instance
    }
    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    fun toggleNarration() {
        if (isNarrating) {
            tts.stop()
            isNarrating = false
        } else {
            val content = chapter?.content ?: return
            if (!ttsReady) return
            // TTS acepta ~4000 caracteres por llamada: se trocea por párrafos
            tts.speak(content.take(3900), TextToSpeech.QUEUE_FLUSH, null, "chapter")
            content.drop(3900).chunked(3900).forEachIndexed { i, part ->
                tts.speak(part, TextToSpeech.QUEUE_ADD, null, "chapter-$i")
            }
            isNarrating = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(animatedBackground)
            .statusBarsPadding()
    ) {
        // ---------- Header ----------
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Volver", tint = colors.text)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    book?.title ?: "",
                    color = colors.text,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    book?.author ?: "",
                    color = colors.text.copy(alpha = 0.6f),
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
            // Selector de capítulo (dropdown)
            Box {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable { showChapterMenu = true }
                        .background(colors.chrome, RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Text(
                        "Capítulo ${chapter?.number ?: 1}",
                        color = colors.text,
                        fontSize = 12.sp
                    )
                    Icon(
                        Icons.Rounded.ArrowDropDown,
                        contentDescription = "Elegir capítulo",
                        tint = colors.text
                    )
                }
                DropdownMenu(
                    expanded = showChapterMenu,
                    onDismissRequest = { showChapterMenu = false }
                ) {
                    chapters.forEachIndexed { index, item ->
                        DropdownMenuItem(
                            text = { Text("${item.number}. ${item.title}", fontSize = 13.sp) },
                            onClick = {
                                showChapterMenu = false
                                viewModel.selectChapter(index)
                            }
                        )
                    }
                }
            }
            IconButton(onClick = { showFontSettings = true }) {
                Text("Aa", color = colors.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            IconButton(onClick = { /* menú adicional decorativo */ }) {
                Icon(Icons.Rounded.MoreHoriz, "Más opciones", tint = colors.text)
            }
        }

        // ---------- Barra de progreso ----------
        LinearProgressIndicator(
            progress = { percentRead / 100f },
            color = PurplePrimary,
            trackColor = colors.text.copy(alpha = 0.12f),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )
        Text(
            "$percentRead% leído · $minutesRemaining min restantes",
            color = colors.text.copy(alpha = 0.55f),
            fontSize = 11.sp,
            modifier = Modifier.padding(start = 16.dp, top = 4.dp, bottom = 6.dp)
        )

        // ---------- Contenido del capítulo ----------
        Box(modifier = Modifier.weight(1f)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 22.dp)
            ) {
                Spacer(Modifier.height(18.dp))
                Text(
                    chapter?.title ?: "",
                    color = if (prefs.theme == "dark") PurpleGlow else colors.text,
                    fontSize = (prefs.fontSize + 6).sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(18.dp))
                Text(
                    chapter?.content ?: "",
                    color = colors.text,
                    fontSize = prefs.fontSize.sp,
                    lineHeight = (prefs.fontSize * 1.65f).sp,
                    fontFamily = if (prefs.serifFont) FontFamily.Serif else FontFamily.SansSerif,
                    textAlign = TextAlign.Justify
                )

                // Navegación entre capítulos
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp)
                ) {
                    TextButton(
                        onClick = viewModel::previousChapter,
                        enabled = chapterIndex > 0
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.NavigateBefore, null, tint = PurpleGlow)
                        Text("Anterior", color = PurpleGlow)
                    }
                    TextButton(
                        onClick = viewModel::nextChapter,
                        enabled = chapterIndex < chapters.lastIndex
                    ) {
                        Text("Siguiente", color = PurpleGlow)
                        Icon(Icons.AutoMirrored.Rounded.NavigateNext, null, tint = PurpleGlow)
                    }
                }
            }

            // ---------- Selector de tema flotante: Claro / Oscuro / Sepia ----------
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 10.dp)
                    .background(colors.chrome.copy(alpha = 0.92f), RoundedCornerShape(20.dp))
                    .padding(8.dp)
            ) {
                ThemeDot("Claro", Icons.Rounded.WbSunny, prefs.theme == "light") {
                    viewModel.setTheme("light")
                }
                ThemeDot("Oscuro", Icons.Rounded.Nightlight, prefs.theme == "dark") {
                    viewModel.setTheme("dark")
                }
                ThemeDot("Sepia", Icons.Rounded.WbSunny, prefs.theme == "sepia", tint = SepiaText) {
                    viewModel.setTheme("sepia")
                }
            }

            // Banner de narración activa
            if (isNarrating) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp)
                        .background(SurfaceElevated, RoundedCornerShape(14.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Icon(
                        Icons.Rounded.RecordVoiceOver,
                        contentDescription = null,
                        tint = PurpleGlow,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        "  Narrando con IA — capítulo ${chapter?.number}",
                        color = TextPrimary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // ---------- Barra inferior del lector ----------
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.chrome)
                .navigationBarsPadding()
                .padding(vertical = 6.dp)
        ) {
            ReaderBarItem(Icons.Rounded.ListAlt, "Capítulos", colors.text) {
                showChaptersSheet = true
            }
            ReaderBarItem(Icons.Rounded.Bookmarks, "Marcadores", colors.text) {
                showBookmarksSheet = true
            }
            // Botón central: narración por voz
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(52.dp)
                    .background(
                        if (isNarrating) PurpleGlow else PurplePrimary,
                        CircleShape
                    )
                    .clickable { toggleNarration() }
            ) {
                Icon(
                    Icons.Rounded.RecordVoiceOver,
                    contentDescription = "Narrar con voz",
                    tint = TextPrimary
                )
            }
            ReaderBarItem(Icons.Rounded.RecordVoiceOver, "Voz IA", colors.text) {
                toggleNarration()
            }
            ReaderBarItem(Icons.Rounded.MoreHoriz, "Más", colors.text) { }
        }
    }

    // ---------- Ajustes "Aa": tamaño y tipo de letra ----------
    if (showFontSettings) {
        ModalBottomSheet(
            onDismissRequest = { showFontSettings = false },
            containerColor = SurfaceCard
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text(
                    "Ajustes de lectura",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    "Tamaño de fuente: ${prefs.fontSize.toInt()} sp",
                    color = TextPrimary.copy(alpha = 0.8f),
                    fontSize = 13.sp
                )
                Slider(
                    value = prefs.fontSize,
                    onValueChange = viewModel::setFontSize,
                    valueRange = 14f..26f,
                    colors = SliderDefaults.colors(
                        thumbColor = PurpleGlow,
                        activeTrackColor = PurplePrimary
                    )
                )
                Spacer(Modifier.height(8.dp))
                Text("Tipo de letra", color = TextPrimary.copy(alpha = 0.8f), fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = prefs.serifFont,
                        onClick = { viewModel.setSerifFont(true) },
                        label = { Text("Serif", fontFamily = FontFamily.Serif) },
                        colors = readerChipColors()
                    )
                    FilterChip(
                        selected = !prefs.serifFont,
                        onClick = { viewModel.setSerifFont(false) },
                        label = { Text("Sans", fontFamily = FontFamily.SansSerif) },
                        colors = readerChipColors()
                    )
                }
                Spacer(Modifier.height(28.dp))
            }
        }
    }

    // ---------- Lista de capítulos ----------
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
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showChaptersSheet = false
                                viewModel.selectChapter(index)
                            }
                            .padding(vertical = 12.dp)
                    ) {
                        Text(
                            "${item.number}.",
                            color = if (index == chapterIndex) PurpleGlow else TextMuted,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "  ${item.title}",
                            color = if (index == chapterIndex) TextPrimary else TextMuted,
                            fontSize = 14.sp
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    // ---------- Marcadores ----------
    if (showBookmarksSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBookmarksSheet = false },
            containerColor = SurfaceCard
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Marcadores",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = viewModel::addBookmarkAtCurrentPosition) {
                        Text("+ Agregar aquí", color = PurpleGlow, fontSize = 13.sp)
                    }
                }
                if (bookmarks.isEmpty()) {
                    Text(
                        "Sin marcadores todavía. Usa \"Agregar aquí\" para guardar tu posición actual.",
                        color = TextMuted,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                }
                bookmarks.forEach { bookmark ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showBookmarksSheet = false
                                viewModel.goToBookmark(bookmark)
                            }
                            .padding(vertical = 10.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Bookmarks,
                            contentDescription = null,
                            tint = PurpleGlow,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 12.dp)
                        ) {
                            Text(bookmark.chapterTitle, color = TextPrimary, fontSize = 14.sp)
                            Text(bookmark.positionLabel, color = TextMuted, fontSize = 12.sp)
                        }
                        IconButton(onClick = { viewModel.deleteBookmark(bookmark.id) }) {
                            Icon(
                                Icons.Rounded.Delete,
                                contentDescription = "Eliminar marcador",
                                tint = TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun ThemeDot(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    tint: Color = Color.Unspecified,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
                .background(
                    if (selected) PurplePrimary else SurfaceElevated,
                    CircleShape
                )
                .clickable(onClick = onClick)
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (tint == Color.Unspecified) TextPrimary else tint,
                modifier = Modifier.size(16.dp)
            )
        }
        Text(label, fontSize = 9.sp, color = TextMuted)
    }
}

@Composable
private fun ReaderBarItem(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint.copy(alpha = 0.8f), modifier = Modifier.size(22.dp))
        Text(label, fontSize = 9.sp, color = tint.copy(alpha = 0.6f))
    }
}

@Composable
private fun readerChipColors() = FilterChipDefaults.filterChipColors(
    containerColor = SurfaceElevated,
    labelColor = TextPrimary,
    selectedContainerColor = PurplePrimary,
    selectedLabelColor = TextPrimary
)
