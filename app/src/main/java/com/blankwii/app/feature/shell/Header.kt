package com.blankwii.app.feature.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blankwii.app.R
import com.blankwii.app.core.model.Smile
import com.blankwii.app.ui.theme.WiCss
import com.blankwii.app.ui.theme.WiText

@Composable
fun Header(
    profile: Smile?,
    currentPage: WiPage,
    onHome: () -> Unit,
    onNotifications: () -> Unit,
    onMenu: () -> Unit,
    showBack: Boolean,
    onBack: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(WiCss.bg.copy(alpha = 0.90f))
            .statusBarsPadding()
            .height(56.dp)
            .border(0.5.dp, WiCss.brd.copy(alpha = 0.22f))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showBack) HeaderIcon(Icons.AutoMirrored.Rounded.ArrowBack, "Volver", onBack) else ProfileAvatar(profile, onHome)
        Box(
            modifier = Modifier
                .weight(1f)
                .clickable(remember { MutableInteractionSource() }, indication = null, onClick = onHome),
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.blankwii_logo), null, modifier = Modifier.size(24.dp).clip(CircleShape))
                Text("BlankWii", style = WiText.h2.copy(color = WiCss.mco, fontSize = 24.sp, fontWeight = FontWeight.Bold), modifier = Modifier.padding(start = 8.dp), maxLines = 1)
            }
        }
        Spacer(Modifier.size(2.dp))
        HeaderIcon(Icons.Rounded.Notifications, "Notificaciones", onNotifications)
        HeaderIcon(Icons.Rounded.Menu, "Menu", onMenu)
    }
}

@Composable
private fun ProfileAvatar(profile: Smile?, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(34.dp).clip(CircleShape).background(WiCss.mco.copy(alpha = 0.25f)).border(1.5.dp, WiCss.brd, CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        val initials = profile?.nombreCompleto
            ?.takeIf { it.isNotBlank() }
            ?.split(Regex("\\s+"))
            ?.take(2)
            ?.joinToString("") { it.first().uppercase() }
            ?: "BW"
        Text(initials, style = WiText.tiny.copy(color = WiCss.mco, fontWeight = FontWeight.Bold, fontSize = 11.sp))
    }
}

@Composable
private fun HeaderIcon(icon: ImageVector, label: String, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(34.dp)) {
        Icon(icon, contentDescription = label, tint = WiCss.mco, modifier = Modifier.size(20.dp))
    }
}
