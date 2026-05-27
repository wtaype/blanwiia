package com.blankwii.app.feature.shell

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.blankwii.app.core.auth.AuthRepository
import com.blankwii.app.core.model.Smile
import com.blankwii.app.ui.theme.OroThemeColors
import com.blankwii.app.ui.theme.WiThemeColors
import com.blankwii.app.ui.theme.WiThemes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class BlankWiiViewModel(application: Application) : AndroidViewModel(application) {
    private val authRepository = AuthRepository()
    private val prefs = application.getSharedPreferences("blankwii_prefs", Context.MODE_PRIVATE)
    private val initialCachedProfile = loadCachedProfile(prefs)

    // Estado inicial: booting=true de inmediato — NO bloqueamos el hilo principal.
    // La verificación de sesión sucede en Dispatchers.IO en segundo plano.
    private val _uiState = MutableStateFlow(
        BlankWiiUiState(
            booting = false,
            hasAuthSession = initialCachedProfile != null,
            profile = initialCachedProfile,
        )
    )
    val uiState: StateFlow<BlankWiiUiState> = _uiState.asStateFlow()

    private val _activeTheme = MutableStateFlow(
        prefs.getString("active_theme", "Oro")
            .let { savedName -> WiThemes.find { it.name == savedName } ?: OroThemeColors }
    )
    val activeTheme: StateFlow<WiThemeColors> = _activeTheme.asStateFlow()

    init {
        // Toda la carga de sesión ocurre en Dispatchers.IO, nunca en el hilo principal.
        viewModelScope.launch {
            loadSessionAsync()
        }
    }

    /**
     * Carga la sesión de forma completamente asíncrona en Dispatchers.IO.
     * Primero lee el caché local (SharedPreferences) sin tocar Firebase.
     * Si hay caché, muestra el perfil en milisegundos y luego refresca en segundo plano.
     */
    private suspend fun loadSessionAsync() {
        // Inicializar Firebase manualmente en Dispatchers.IO para evitar bloquear el hilo principal
        withContext(Dispatchers.IO) {
            runCatching {
                com.google.firebase.FirebaseApp.initializeApp(getApplication())
            }
        }

        // 1. Comprobar si hay sesión de Firebase (solo accede a la caché local del SDK, muy rápido)
        val hasSession = withContext(Dispatchers.IO) {
            runCatching { authRepository.isLoggedIn }.getOrDefault(false)
        }

        if (!hasSession) {
            // Sin sesión: mostrar login directamente
            clearCachedProfile(prefs)
            _uiState.value = _uiState.value.copy(
                booting = false,
                profile = null,
                hasAuthSession = false,
                googlePending = false,
                googleEmail = "",
            )
            return
        }

        // 2. Intentar leer caché local primero (0ms de red, instantáneo)
        val cachedProfile = withContext(Dispatchers.IO) {
            loadCachedProfile(prefs)
        }

        if (cachedProfile != null) {
            // Perfil en caché: mostrar home INMEDIATAMENTE sin esperar a Firestore
            _uiState.value = _uiState.value.copy(
                booting = false,
                profile = cachedProfile,
                hasAuthSession = true,
                googlePending = false,
                googleEmail = "",
            )
            // Refrescar perfil desde Firestore en segundo plano (silenciosamente)
            refreshProfileFromFirestoreAsync()
        } else {
            // 3. Sin caché: obtener perfil desde Firestore (primera vez o perfil limpiado)
            val freshProfile = withContext(Dispatchers.IO) {
                runCatching { authRepository.getSessionProfile() }.getOrNull()
            }
            when {
                freshProfile != null -> {
                    saveCachedProfile(prefs, freshProfile)
                    _uiState.value = _uiState.value.copy(
                        booting = false,
                        profile = freshProfile,
                        hasAuthSession = true,
                        googlePending = false,
                        googleEmail = "",
                    )
                }
                else -> {
                    // Sesión Firebase existe pero sin perfil Firestore (registro Google incompleto)
                    val email = withContext(Dispatchers.IO) {
                        runCatching { authRepository.currentEmail }.getOrDefault("")
                    }
                    _uiState.value = _uiState.value.copy(
                        booting = false,
                        profile = null,
                        hasAuthSession = false,
                        googlePending = true,
                        googleEmail = email.orEmpty(),
                    )
                }
            }
        }
    }

    /**
     * Refresca el perfil desde Firestore silenciosamente mientras el usuario ya está en home.
     * No bloquea la UI ni el arranque.
     */
    private fun refreshProfileFromFirestoreAsync() {
        viewModelScope.launch {
            val fresh = withContext(Dispatchers.IO) {
                runCatching { authRepository.getSessionProfile() }.getOrNull()
            }
            if (fresh != null) {
                saveCachedProfile(prefs, fresh)
                _uiState.value = _uiState.value.copy(profile = fresh)
            }
        }
    }

    fun changeTheme(theme: WiThemeColors) {
        _activeTheme.value = theme
        prefs.edit().putString("active_theme", theme.name).apply()
    }

    fun setProfile(profile: Smile?) {
        if (profile != null) {
            saveCachedProfile(prefs, profile)
        } else {
            clearCachedProfile(prefs)
        }
        _uiState.value = _uiState.value.copy(
            booting = false,
            profile = profile,
            hasAuthSession = profile != null,
            googlePending = false,
            googleEmail = "",
        )
    }

    fun consumeMessages() {
        _uiState.value = _uiState.value.copy(message = null, error = null)
    }

    fun logout(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { authRepository.logout(context) }
        }
        clearCachedProfile(prefs)
        _uiState.value = _uiState.value.copy(
            booting = false,
            profile = null,
            hasAuthSession = false,
            googlePending = false,
            googleEmail = "",
        )
    }

    fun updatePhoto(url: String) {
        val profile = _uiState.value.profile ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(authLoading = true)
            runCatching {
                withContext(Dispatchers.IO) {
                    authRepository.updateProfilePhoto(profile.usuario, url.ifBlank { null })
                    authRepository.getSessionProfile()
                }
            }.onSuccess { fresh ->
                if (fresh != null) {
                    setProfile(fresh)
                    _uiState.value = _uiState.value.copy(authLoading = false, message = "Foto actualizada")
                } else {
                    _uiState.value = _uiState.value.copy(authLoading = false, error = "No se pudo recuperar el perfil")
                }
            }.onFailure {
                _uiState.value = _uiState.value.copy(authLoading = false, error = it.message ?: "Error al actualizar foto")
            }
        }
    }

    fun recoverPassword(email: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(authLoading = true)
            runCatching {
                withContext(Dispatchers.IO) { authRepository.recover(email) }
            }.onSuccess {
                _uiState.value = _uiState.value.copy(authLoading = false, message = "Enlace enviado al correo")
            }.onFailure {
                _uiState.value = _uiState.value.copy(authLoading = false, error = it.message ?: "Error al enviar correo")
            }
        }
    }

    private fun saveCachedProfile(prefs: SharedPreferences, profile: Smile) {
        prefs.edit().apply {
            putString("profile_uid", profile.uid)
            putString("profile_usuario", profile.usuario)
            putString("profile_nombre", profile.nombre)
            putString("profile_apellidos", profile.apellidos)
            putString("profile_email", profile.email)
            putString("profile_avatar", profile.avatar)
            putString("profile_plan", profile.plan)
            putString("profile_rol", profile.rol)
            putString("profile_estado", profile.estado)
            putBoolean("profile_activo", profile.activo)
            putString("profile_registradoCon", profile.registradoCon)
            putBoolean("profile_terminos", profile.terminos)
            putString("profile_tema", profile.tema)
            putBoolean("profile_verificado", profile.verificado)
            putString("profile_segmento", profile.segmento)
            putBoolean("profile_has_cache", true)
            apply()
        }
    }

    private fun loadCachedProfile(prefs: SharedPreferences): Smile? {
        if (!prefs.getBoolean("profile_has_cache", false)) return null
        return Smile(
            uid = prefs.getString("profile_uid", "").orEmpty(),
            usuario = prefs.getString("profile_usuario", "").orEmpty(),
            nombre = prefs.getString("profile_nombre", "").orEmpty(),
            apellidos = prefs.getString("profile_apellidos", "").orEmpty(),
            email = prefs.getString("profile_email", "").orEmpty(),
            avatar = prefs.getString("profile_avatar", null),
            plan = prefs.getString("profile_plan", "free").orEmpty(),
            rol = prefs.getString("profile_rol", "usuario").orEmpty(),
            estado = prefs.getString("profile_estado", "activo").orEmpty(),
            activo = prefs.getBoolean("profile_activo", true),
            registradoCon = prefs.getString("profile_registradoCon", "correo").orEmpty(),
            terminos = prefs.getBoolean("profile_terminos", true),
            tema = prefs.getString("profile_tema", "Paz").orEmpty(),
            verificado = prefs.getBoolean("profile_verificado", false),
            segmento = prefs.getString("profile_segmento", "publico").orEmpty(),
        )
    }

    private fun clearCachedProfile(prefs: SharedPreferences) {
        prefs.edit().apply {
            remove("profile_uid")
            remove("profile_usuario")
            remove("profile_nombre")
            remove("profile_apellidos")
            remove("profile_email")
            remove("profile_avatar")
            remove("profile_plan")
            remove("profile_rol")
            remove("profile_estado")
            remove("profile_activo")
            remove("profile_registradoCon")
            remove("profile_terminos")
            remove("profile_tema")
            remove("profile_verificado")
            remove("profile_segmento")
            remove("profile_has_cache")
            apply()
        }
    }
}
