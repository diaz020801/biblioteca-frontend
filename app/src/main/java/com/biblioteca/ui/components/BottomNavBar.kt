package com.biblioteca.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biblioteca.ui.navigation.Screen
import com.biblioteca.ui.theme.PurpleGlow
import com.biblioteca.ui.theme.PurplePrimary
import com.biblioteca.ui.theme.SurfaceCard
import com.biblioteca.ui.theme.TextMuted

private data class NavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val navItems = listOf(
    NavItem(Screen.Dashboard.route, "HOME", Icons.Rounded.Home),
    NavItem(Screen.Books.route, "LIBROS", Icons.Rounded.MenuBook),
    NavItem(Screen.Rented.route, "ALQUILADOS", Icons.Rounded.Bookmarks),
    NavItem(Screen.More.route, "MÁS", Icons.Rounded.MoreHoriz)
)

/**
 * Barra de navegación inferior: HOME · LIBROS · ALQUILADOS · MÁS.
 * El tab activo se ilumina en púrpura con un halo (según wireframe a color).
 */
@Composable
fun BottomNavBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    Surface(color = SurfaceCard, shadowElevation = 12.dp) {
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(vertical = 8.dp)
        ) {
            navItems.forEach { item ->
                val selected = currentRoute == item.route
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onNavigate(item.route) }
                        .padding(horizontal = 12.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                brush = if (selected) {
                                    Brush.radialGradient(
                                        listOf(
                                            PurplePrimary.copy(alpha = 0.55f),
                                            Color.Transparent
                                        )
                                    )
                                } else {
                                    Brush.radialGradient(
                                        listOf(Color.Transparent, Color.Transparent)
                                    )
                                },
                                shape = CircleShape
                            )
                    ) {
                        Icon(
                            item.icon,
                            contentDescription = item.label,
                            tint = if (selected) PurpleGlow else TextMuted,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Text(
                        text = item.label,
                        fontSize = 10.sp,
                        color = if (selected) PurpleGlow else TextMuted
                    )
                }
            }
        }
    }
}
