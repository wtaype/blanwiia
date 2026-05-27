package com.blankwii.app.feature.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blankwii.app.core.model.Smile
import com.blankwii.app.ui.components.AvatarImage
import com.blankwii.app.ui.theme.WiCss
import com.blankwii.app.ui.theme.WiText

@Composable
fun Header(
    profile: Smile?,
    currentPage: WiPage,
    onHome: () -> Unit,
    onStreak: () -> Unit,
    onNotifications: () -> Unit,
    onMenu: () -> Unit,
    streakCount: Int = 0,
    streakActive: Boolean = false,
    showBack: Boolean,
    onBack: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(WiCss.bg.copy(alpha = 0.90f))
            .statusBarsPadding()
            .height(56.dp)
            .border(0.5.dp, WiCss.brd.copy(alpha = 0.22f))
            .padding(horizontal = 14.dp),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .clickable(remember { MutableInteractionSource() }, indication = null, onClick = onHome),
            contentAlignment = Alignment.Center,
        ) {
            Text("BlankWii", style = WiText.h2.copy(color = WiCss.mco, fontSize = 24.sp, fontWeight = FontWeight.Bold), maxLines = 1)
        }
        Box(Modifier.align(Alignment.CenterStart)) {
            if (showBack) HeaderIcon(Icons.AutoMirrored.Rounded.ArrowBack, "Volver", onBack) else ProfileAvatar(profile, onHome)
        }
        Row(Modifier.align(Alignment.CenterEnd), verticalAlignment = Alignment.CenterVertically) {
            HeaderIcon(
                Icons.Rounded.LocalFireDepartment,
                if (streakCount > 0) "Racha $streakCount" else "Racha",
                onStreak,
                tint = if (streakActive) WiCss.warning else WiCss.mco,
                badge = streakCount.takeIf { it > 0 }?.toString(),
            )
            HeaderIcon(Icons.Rounded.Notifications, "Notificaciones", onNotifications)
            HeaderIcon(Icons.Rounded.Menu, "Menu", onMenu)
        }
    }
}

@Composable
private fun ProfileAvatar(profile: Smile?, onClick: () -> Unit) {
    AvatarImage(profile = profile, size = 34.dp, modifier = Modifier.clickable(onClick = onClick))
}

@Composable
private fun HeaderIcon(icon: ImageVector, label: String, onClick: () -> Unit, tint: androidx.compose.ui.graphics.Color = WiCss.mco, badge: String? = null) {
    IconButton(onClick = onClick, modifier = Modifier.size(34.dp)) {
        Box(contentAlignment = Alignment.TopEnd) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
            if (!badge.isNullOrBlank()) {
                Text(
                    badge,
                    color = WiCss.tx,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    modifier = Modifier.align(Alignment.TopEnd).padding(start = 16.dp),
                )
            }
        }
    }
}
