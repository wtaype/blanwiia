package com.blankwii.app.feature.shell

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blankwii.app.R
import com.blankwii.app.core.model.Smile
import com.blankwii.app.ui.components.GlassCard
import com.blankwii.app.ui.components.GoldPill
import com.blankwii.app.ui.components.WiButton
import com.blankwii.app.ui.components.WiField
import com.blankwii.app.ui.theme.WiCss
import com.blankwii.app.ui.theme.WiText
import com.blankwii.app.ui.theme.WiThemeColors
import com.blankwii.app.ui.theme.WiThemes
import com.blankwii.app.ui.theme.WiiFontFamily

private enum class AjustesPage { Main, Personal, Password }

@Composable
fun Ajustes(
    state: BlankWiiUiState,
    viewModel: BlankWiiViewModel,
    onNavigate: (WiPage) -> Unit,
    onLogout: () -> Unit,
) {
    var page by remember { mutableStateOf(AjustesPage.Main) }
    val activeTheme by viewModel.activeTheme.collectAsState()

    fun backToMain() {
        page = AjustesPage.Main
    }

    when (page) {
        AjustesPage.Main -> AjustesMain(
            profile = state.profile,
            activeTheme = activeTheme,
            onSelectTheme = { viewModel.changeTheme(it) },
            onPersonal = { page = AjustesPage.Personal },
            onPassword = { page = AjustesPage.Password },
            onNavigate = onNavigate,
            onLogout = onLogout,
        )
        AjustesPage.Personal -> SettingsSubPage(onBack = ::backToMain) { PersonalInfo(state.profile) }
        AjustesPage.Password -> SettingsSubPage(onBack = ::backToMain) { PasswordSettings(state.profile, state.authLoading) { viewModel.recoverPassword(it) } }
    }
}

@Composable
private fun AjustesMain(
    profile: Smile?,
    activeTheme: WiThemeColors,
    onSelectTheme: (WiThemeColors) -> Unit,
    onPersonal: () -> Unit,
    onPassword: () -> Unit,
    onNavigate: (WiPage) -> Unit,
    onLogout: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 22.dp, end = 20.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Tarjeta de Perfil Premium
        item {
            GlassCard(Modifier.fillMaxWidth(), intensity = 0.78f) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .size(104.dp)
                            .clip(CircleShape)
                            .background(WiCss.mco.copy(alpha = 0.18f))
                            .border(2.dp, WiCss.brd, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = profile?.nombreCompleto?.take(1)?.uppercase().orEmpty().ifBlank { "B" },
                            style = WiText.display.copy(color = WiCss.mco, fontSize = 42.sp)
                        )
                    }
                    Text(profile?.nombreCompleto?.ifBlank { profile.usuario } ?: "Usuario BlankWii", style = WiText.h2, modifier = Modifier.padding(top = 12.dp))
                    Text(profile?.email.orEmpty(), style = WiText.small, modifier = Modifier.padding(top = 2.dp))
                    
                    GoldPill(profile?.plan?.uppercase() ?: "FREE", modifier = Modifier.padding(top = 10.dp))
                }
            }
        }

        // Sección de Selección de Tema Personalizado
        item {
            GlassCard(Modifier.fillMaxWidth(), intensity = 0.62f) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Personalizar tema", style = WiText.h3.copy(color = WiCss.mco))
                    Text("Selecciona una paleta de color profesional.", style = WiText.tiny, modifier = Modifier.padding(top = 2.dp, bottom = 14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        WiThemes.forEach { theme ->
                            val isSelected = theme.name == activeTheme.name
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(theme.mco)
                                    .clickable { onSelectTheme(theme) }
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) WiCss.white else theme.brd.copy(alpha = 0.60f),
                                        shape = CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Seleccionado",
                                        tint = if (theme.name == "Oro" || theme.name == "Paz") Color.Black else Color.White,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Tarjeta de Configuración de la Cuenta
        item {
            Text("Ajustes de cuenta", style = WiText.label, color = WiCss.mco, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
            GlassCard(Modifier.fillMaxWidth(), intensity = 0.58f) {
                Column {
                    SettingsRow(Icons.Rounded.Person, "Informacion personal", profile?.usuario?.let { "@$it" }.orEmpty(), onPersonal)
                    HorizontalDivider(color = WiCss.brd.copy(alpha = 0.22f))
                    SettingsRow(Icons.Rounded.Password, "Contrasena", "Recuperar acceso por correo", onPassword)
                    HorizontalDivider(color = WiCss.brd.copy(alpha = 0.22f))
                    SettingsRow(Icons.Rounded.Security, "Privacidad", "Politica de datos base", { onNavigate(WiPage.Privacidad) })
                    HorizontalDivider(color = WiCss.brd.copy(alpha = 0.22f))
                    SettingsRow(Icons.Rounded.Info, "Acerca de la app", "Informacion y detalles", { onNavigate(WiPage.Acerca) })
                    HorizontalDivider(color = WiCss.brd.copy(alpha = 0.22f))
                    SettingsRow(Icons.Rounded.Mail, "Contacto de ayuda", "Canales oficiales", { onNavigate(WiPage.Contacto) })
                    HorizontalDivider(color = WiCss.brd.copy(alpha = 0.22f))
                    SettingsRow(Icons.Rounded.Feedback, "Feedback", "Ideas y comentarios", { onNavigate(WiPage.Feedback) })
                }
            }
        }

        // Botón de Cierre de Sesión
        item {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(WiCss.white.copy(alpha = 0.12f))
                    .border(
                        1.dp,
                        WiCss.error.copy(alpha = 0.34f),
                        RoundedCornerShape(18.dp)
                    )
                    .clickable(onClick = onLogout)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, null, tint = WiCss.error)
                Spacer(Modifier.width(8.dp))
                Text("Cerrar sesion", style = WiText.h3.copy(color = WiCss.error))
            }
            Text(
                "BlankWii v1.0.0 — Plantilla Premium",
                style = WiText.tiny,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
            )
        }
    }
}

@Composable
private fun PersonalInfo(profile: Smile?) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), intensity = 0.78f) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(WiCss.mco.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Person, null, tint = WiCss.mco, modifier = Modifier.size(24.dp))
                    }
                    Column(Modifier.padding(start = 12.dp)) {
                        Text("Informacion personal", style = WiText.h2)
                        Text("Detalles de tu sesion en la nube.", style = WiText.small)
                    }
                }
            }
        }

        if (profile == null) {
            item {
                GlassCard(Modifier.fillMaxWidth()) {
                    Text("No se pudo cargar la sesion del perfil.", style = WiText.body, textAlign = TextAlign.Center)
                }
            }
        } else {
            item {
                GlassCard(Modifier.fillMaxWidth(), intensity = 0.58f) {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        InfoColumn("Correo electronico", profile.email)
                        HorizontalDivider(color = WiCss.brd.copy(alpha = 0.15f))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Box(Modifier.weight(1f)) { InfoColumn("Nombre", profile.nombre.ifBlank { "No registrado" }) }
                            Box(Modifier.weight(1f)) { InfoColumn("Apellidos", profile.apellidos.ifBlank { "No registrado" }) }
                        }
                        HorizontalDivider(color = WiCss.brd.copy(alpha = 0.15f))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Box(Modifier.weight(1f)) { InfoColumn("Usuario", "@${profile.usuario}") }
                            Box(Modifier.weight(1f)) { InfoColumn("Rol", profile.rol.uppercase()) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoColumn(label: String, value: String) {
    Column(Modifier.fillMaxWidth()) {
        Text(label.uppercase(), style = WiText.label.copy(color = WiCss.mco, fontWeight = FontWeight.SemiBold))
        Text(
            value,
            style = WiText.body.copy(color = WiCss.tx1, fontWeight = FontWeight.Medium),
            modifier = Modifier.padding(top = 4.dp),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PasswordSettings(profile: Smile?, loading: Boolean, onRecover: (String) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), intensity = 0.78f) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(WiCss.mco.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Password, null, tint = WiCss.mco, modifier = Modifier.size(24.dp))
                    }
                    Column(Modifier.padding(start = 12.dp)) {
                        Text("Contraseña y seguridad", style = WiText.h2)
                        Text("Acciones de proteccion de cuenta.", style = WiText.small)
                    }
                }
            }
        }

        item {
            GlassCard(Modifier.fillMaxWidth(), intensity = 0.58f) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Correo registrado", style = WiText.h3)
                    Text(profile?.email.orEmpty().ifBlank { "Sin correo registrado" }, style = WiText.body)
                    Spacer(Modifier.height(6.dp))
                    WiButton(
                        text = "Enviar enlace de recuperacion",
                        onClick = { profile?.email?.takeIf { it.isNotBlank() }?.let(onRecover) },
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Rounded.Lock,
                        loading = loading
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSubPage(onBack: () -> Unit, content: @Composable () -> Unit) {
    BackHandler(onBack = onBack)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                var totalDrag = 0f
                detectHorizontalDragGestures(
                    onDragStart = { totalDrag = 0f },
                    onHorizontalDrag = { _, dragAmount -> totalDrag += dragAmount },
                    onDragEnd = {
                        if (totalDrag > 100f) onBack()
                    },
                )
            },
    ) {
        content()
    }
}

@Composable
private fun SettingsRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(WiCss.mco.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = WiCss.mco, modifier = Modifier.size(18.dp))
        }
        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
            Text(title, style = WiText.h3.copy(fontSize = 14.sp))
            if (subtitle.isNotBlank()) Text(subtitle, style = WiText.tiny, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.Rounded.PlayArrow, null, tint = WiCss.mco.copy(alpha = 0.50f), modifier = Modifier.size(16.dp))
    }
}
