package com.blankwii.app.feature.shell

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.ui.graphics.vector.ImageVector

enum class WiPage(val label: String, val subtitle: String, val icon: ImageVector, val isMain: Boolean = true) {
    Pantalla1("Pantalla 1", "Inicio premium", Icons.Rounded.Home),
    Pantalla2("Pantalla 2", "Modulo base", Icons.Rounded.Widgets),
    Pantalla3("Pantalla 3", "Vista reutilizable", Icons.Rounded.ViewCarousel),
    Pantalla4("Pantalla 4", "Seccion plantilla", Icons.Rounded.Layers),
    Ajustes("Ajustes", "Temas y preferencias", Icons.Rounded.Settings),
    Acerca("Acerca", "Informacion de la app", Icons.Rounded.Info, isMain = false),
    Terminos("Terminos", "Condiciones de uso", Icons.Rounded.Description, isMain = false),
    Privacidad("Privacidad", "Politica base", Icons.Rounded.Security, isMain = false),
    Contacto("Contacto", "Canales de soporte", Icons.Rounded.Mail, isMain = false),
    Racha("Racha", "Progreso diario", Icons.Rounded.LocalFireDepartment, isMain = false),
    Feedback("Feedback", "Ideas y mejoras", Icons.Rounded.Feedback, isMain = false);

    companion object {
        val mainPages = listOf(Pantalla1, Pantalla2, Pantalla3, Pantalla4, Ajustes)
        val aboutPages = listOf(Acerca, Terminos, Privacidad, Contacto, Racha, Feedback)
    }
}
