package com.biblioteca.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.biblioteca.ui.theme.CatBiografia
import com.biblioteca.ui.theme.CatCienciaF
import com.biblioteca.ui.theme.CatCuento
import com.biblioteca.ui.theme.CatFantasia
import com.biblioteca.ui.theme.CatHistoria
import com.biblioteca.ui.theme.CatMisterio
import com.biblioteca.ui.theme.CatNovela
import com.biblioteca.ui.theme.CatPoesia
import com.biblioteca.ui.theme.CatRomance
import com.biblioteca.ui.theme.CatTragedia
import com.biblioteca.ui.theme.PurpleGlow

/**
 * Mapea una categoría (nombre visible o iconName) a su color e ícono.
 */
object CategoryVisuals {

    fun color(category: String): Color = when (normalize(category)) {
        "tragedia" -> CatTragedia
        "novela" -> CatNovela
        "cuento" -> CatCuento
        "fantasia" -> CatFantasia
        "ciencia_ficcion" -> CatCienciaF
        "historia" -> CatHistoria
        "romance" -> CatRomance
        "misterio" -> CatMisterio
        "biografia" -> CatBiografia
        "poesia" -> CatPoesia
        else -> PurpleGlow
    }

    fun icon(category: String): ImageVector = when (normalize(category)) {
        "tragedia" -> Icons.Rounded.TheaterComedy
        "novela" -> Icons.Rounded.MenuBook
        "cuento" -> Icons.Rounded.AutoStories
        "fantasia" -> Icons.Rounded.AutoAwesome
        "ciencia_ficcion" -> Icons.Rounded.RocketLaunch
        "historia" -> Icons.Rounded.AccountBalance
        "romance" -> Icons.Rounded.Favorite
        "misterio" -> Icons.Rounded.Search
        "biografia" -> Icons.Rounded.Person
        "poesia" -> Icons.Rounded.HistoryEdu
        else -> Icons.Rounded.MenuBook
    }

    private fun normalize(raw: String): String = raw.trim().lowercase()
        .replace("á", "a").replace("é", "e").replace("í", "i")
        .replace("ó", "o").replace("ú", "u")
        .replace(" ", "_")
}
