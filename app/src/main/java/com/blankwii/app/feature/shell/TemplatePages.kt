package com.blankwii.app.feature.shell

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.blankwii.app.R
import com.blankwii.app.core.model.Smile
import com.blankwii.app.core.streak.StreakState
import com.blankwii.app.ui.components.GlassCard
import com.blankwii.app.ui.components.GoldPill
import com.blankwii.app.ui.components.saludar
import com.blankwii.app.ui.components.wiDia
import com.blankwii.app.ui.theme.WiCss
import com.blankwii.app.ui.theme.WiText
import com.blankwii.app.ui.theme.WiThemeColors
import com.blankwii.app.ui.theme.WiThemes

@Composable
fun TemplatePage(
    page: WiPage,
    state: BlankWiiUiState,
    streak: StreakState,
    viewModel: BlankWiiViewModel,
    onNavigate: (WiPage) -> Unit,
    onLogout: () -> Unit
) {
    when (page) {
        WiPage.Pantalla1 -> HomePage(state.profile, onNavigate)
        WiPage.Ajustes -> Ajustes(state, viewModel, onNavigate, onLogout)
        WiPage.Racha -> RachaPage(streak)
        in WiPage.mainPages -> PlaceholderPage(page)
        else -> InfoPage(page)
    }
}

@Composable
private fun HomePage(profile: Smile?, onNavigate: (WiPage) -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, top = 22.dp, end = 20.dp, bottom = 104.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            GlassCard(Modifier.fillMaxWidth(), intensity = 0.78f) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        GoldPill(wiDia())
                        Text("${saludar()}, ${profile?.nombre?.ifBlank { profile.usuario } ?: "amigo"}", style = WiText.h1.copy(color = WiCss.tx1), modifier = Modifier.padding(top = 10.dp))
                        Text("Una base premium lista para crear apps Wii sin repetir trabajo.", style = WiText.body, modifier = Modifier.padding(top = 4.dp))
                    }
                    Box(Modifier.size(58.dp).clip(CircleShape).background(WiCss.mco.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
                        Image(painterResource(R.drawable.blankwii_logo), null, modifier = Modifier.size(46.dp).clip(CircleShape))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                    QuickStat("6", "temas", Icons.Rounded.Palette, Modifier.weight(1f))
                    QuickStat("Auth", "Firebase", Icons.Rounded.CloudDone, Modifier.weight(1f))
                    QuickStat("Shell", "premium", Icons.Rounded.RocketLaunch, Modifier.weight(1f))
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                ActionTile("Pagina 2", "Modulo base", Icons.Rounded.Widgets, { onNavigate(WiPage.Pantalla2) }, Modifier.weight(1f))
                ActionTile("Pagina 3", "Vista reusable", Icons.Rounded.AutoAwesome, { onNavigate(WiPage.Pantalla3) }, Modifier.weight(1f))
            }
        }
        item { ActionTile("Ajustes", "Temas y preferencias", Icons.Rounded.Palette, { onNavigate(WiPage.Ajustes) }, Modifier.fillMaxWidth()) }
    }
}

@Composable
private fun PlaceholderPage(page: WiPage) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            GlassCard(Modifier.fillMaxWidth(), intensity = 0.72f) {
                GoldPill(page.label)
                Text(page.label, style = WiText.h1, modifier = Modifier.padding(top = 10.dp))
                Text("Placeholder premium para reemplazar por una feature real en tu siguiente proyecto.", style = WiText.body, modifier = Modifier.padding(top = 4.dp))
            }
        }
        items(3) { index -> ActionTile("Bloque ${index + 1}", "Componente base listo para adaptar", Icons.Rounded.AutoAwesome, {}, Modifier.fillMaxWidth()) }
    }
}

@Composable
private fun InfoPage(page: WiPage) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 22.dp, end = 20.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            GlassCard(Modifier.fillMaxWidth(), intensity = 0.78f) {
                GoldPill(page.label)
                Text(page.label, style = WiText.display, modifier = Modifier.padding(top = 10.dp))
                val description = when (page) {
                    WiPage.Acerca -> "BlankWii es la plantilla Android definitiva para desarrolladores móviles exigentes, diseñada bajo los más altos estándares de UI/UX."
                    WiPage.Privacidad -> "Tus datos están protegidos. Usamos encriptación segura y cumplimos con los estándares de privacidad más estrictos."
                    WiPage.Terminos -> "Condiciones legales simples y transparentes para garantizar el uso correcto y ético de la plataforma."
                    WiPage.Contacto -> "Canales oficiales para contactar al equipo de soporte de BlankWii y resolver tus dudas técnicas de forma ágil."
                    WiPage.Feedback -> "Tu opinión impulsa BlankWii. Compártenos tus ideas de mejora o reporta fallos técnicos aquí."
                    else -> "Página informativa oficial de BlankWii."
                }
                Text(description, style = WiText.body, modifier = Modifier.padding(top = 8.dp))
            }
        }

        when (page) {
            WiPage.Acerca -> {
                item {
                    GlassCard(Modifier.fillMaxWidth(), intensity = 0.58f) {
                        Text("El propósito de BlankWii", style = WiText.h2, color = WiCss.mco)
                        Text(
                            "Esta plantilla premium fue desarrollada para que no pierdas tiempo repitiendo código básico. Cuenta con una arquitectura robusta en Jetpack Compose, integración nativa de Firebase, sistema de temas dinámico y una caché ultrarrápida.",
                            style = WiText.body,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
                item {
                    GlassCard(Modifier.fillMaxWidth(), intensity = 0.58f) {
                        Text("Tecnologías Core", style = WiText.h3)
                        Text("• Kotlin y Jetpack Compose para la UI declarativa.\n• Firebase Auth y Firestore para datos en la nube.\n• SharedPreferences para caché local instantánea (0ms).\n• Material Design 3 con tematización dinámica.", style = WiText.body, modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }
            WiPage.Privacidad -> {
                item {
                    GlassCard(Modifier.fillMaxWidth(), intensity = 0.58f) {
                        Text("Protección de Datos", style = WiText.h3)
                        Text("No compartimos ni vendemos tu información personal. Todo el perfil y preferencias se encriptan en el almacenamiento local y se sincronizan cifrados con Firebase Firestore.", style = WiText.body, modifier = Modifier.padding(top = 8.dp))
                    }
                }
                item {
                    GlassCard(Modifier.fillMaxWidth(), intensity = 0.58f) {
                        Text("Proveedores de Confianza", style = WiText.h3)
                        Text("Google Firebase garantiza una infraestructura segura y escalable de nivel mundial para salvaguardar tu sesión y datos sincronizados.", style = WiText.body, modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }
            WiPage.Contacto -> {
                item {
                    GlassCard(Modifier.fillMaxWidth(), intensity = 0.58f) {
                        Text("Correo Electrónico Directo", style = WiText.h3)
                        Text("Soporte oficial y técnico escribiendo directamente a: wilder.taype@hotmail.com. Responderemos de inmediato.", style = WiText.body, modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }
            WiPage.Feedback -> {
                item {
                    GlassCard(Modifier.fillMaxWidth(), intensity = 0.58f) {
                        Text("Reportes y Propuestas", style = WiText.h3)
                        Text("Si encuentras algún error o tienes una idea para mejorar el rendimiento o diseño de la plantilla, por favor envíanos un correo o abre un Issue en el repositorio de BlankWii.", style = WiText.body, modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }
            else -> {}
        }
    }
}

@Composable
private fun ThemeSwatch(theme: WiThemeColors, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(theme.mco)
            .border(if (selected) 3.dp else 1.dp, if (selected) WiCss.mco else theme.brd.copy(alpha = 0.75f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Box(Modifier.size(24.dp).clip(CircleShape).background(WiCss.wb.copy(alpha = 0.88f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Check, null, tint = theme.mco, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun SettingsInfoRow(icon: ImageVector, title: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(42.dp).clip(CircleShape).background(WiCss.mco.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = WiCss.mco, modifier = Modifier.size(20.dp))
        }
        Column(Modifier.weight(1f).padding(start = 14.dp)) {
            Text(title, style = WiText.h3, maxLines = 1)
            Text(value, style = WiText.tiny, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun QuickStat(value: String, label: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Column(modifier.clip(WiCss.glassShape(0.35f)).background(WiCss.softSurface(if (WiCss.isDark) 0.72f else 0.34f)).border(WiCss.glassBorder(0.35f), WiCss.glassShape(0.35f)).padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = WiCss.mco, modifier = Modifier.size(18.dp))
        Text(value, style = WiText.h3.copy(fontWeight = FontWeight.Bold), modifier = Modifier.padding(top = 4.dp), maxLines = 1)
        Text(label, style = WiText.tiny, maxLines = 1)
    }
}

@Composable
private fun ActionTile(title: String, body: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    GlassCard(modifier, intensity = 0.58f, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).clip(CircleShape).background(WiCss.mco.copy(alpha = if (WiCss.isDark) 0.14f else 0.20f)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = WiCss.mco, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(title, style = WiText.h3, maxLines = 1)
                Text(body, style = WiText.tiny, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.Rounded.NorthEast, null, tint = WiCss.mco, modifier = Modifier.size(18.dp))
        }
    }
}
