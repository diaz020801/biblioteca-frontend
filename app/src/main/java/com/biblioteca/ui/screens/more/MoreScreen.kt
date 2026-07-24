package com.biblioteca.ui.screens.more

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biblioteca.ui.theme.DangerRed
import com.biblioteca.ui.theme.PurpleGlow
import com.biblioteca.ui.theme.SurfaceCard
import com.biblioteca.ui.theme.TextMuted
import com.biblioteca.ui.theme.TextPrimary
import com.biblioteca.ui.theme.TextSecondary

@Composable
fun MoreScreen(
    contentPadding: PaddingValues,
    onLogout: () -> Unit
) {
    var showAbout by remember { mutableStateOf(false) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(bottom = contentPadding.calculateBottomPadding())
    ) {
        Text(
            "Más",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        )

        MoreItem(Icons.Rounded.Person, "Perfil") {
            infoMessage = "Gestión de perfil disponible cuando el backend esté conectado."
        }
        MoreItem(Icons.Rounded.Settings, "Configuración") {
            infoMessage = "Configuración general de la app (próximamente)."
        }
        MoreItem(Icons.Rounded.Palette, "Tema") {
            infoMessage = "La app usa el tema oscuro púrpura de BIBLIOTECA. " +
                "Los temas del lector (claro/oscuro/sepia) se cambian dentro del lector."
        }
        MoreItem(Icons.AutoMirrored.Rounded.HelpOutline, "Ayuda") {
            infoMessage = "Alquila un libro desde su detalle para habilitar Leer y Escuchar. " +
                "Usuario demo: demo@biblioteca.com / demo123."
        }
        MoreItem(Icons.Rounded.Info, "Acerca de") { showAbout = true }

        Spacer(Modifier.height(12.dp))

        MoreItem(
            Icons.AutoMirrored.Rounded.Logout,
            "Cerrar sesión",
            tint = DangerRed,
            onClick = onLogout
        )
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            containerColor = SurfaceCard,
            title = { Text("BIBLIOTECA", color = TextPrimary) },
            text = {
                Text(
                    "Tu mundo, tus historias.\n\nVersión 1.0.0\n" +
                        "Proyecto universitario — UNAMAD.\n" +
                        "Frontend Android (Jetpack Compose + Room).",
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showAbout = false }) {
                    Text("Cerrar", color = PurpleGlow)
                }
            }
        )
    }

    if (infoMessage != null) {
        AlertDialog(
            onDismissRequest = { infoMessage = null },
            containerColor = SurfaceCard,
            text = { Text(infoMessage.orEmpty(), color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = { infoMessage = null }) {
                    Text("Entendido", color = PurpleGlow)
                }
            }
        )
    }
}

@Composable
private fun MoreItem(
    icon: ImageVector,
    label: String,
    tint: androidx.compose.ui.graphics.Color = PurpleGlow,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            Text(
                label,
                color = if (tint == DangerRed) DangerRed else TextPrimary,
                fontSize = 15.sp,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp)
            )
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = TextMuted
            )
        }
    }
}
