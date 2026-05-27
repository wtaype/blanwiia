package com.blankwii.app.feature.shell

import com.blankwii.app.core.model.Smile

data class BlankWiiUiState(
    val booting: Boolean = true,
    val hasAuthSession: Boolean = false,
    val profile: Smile? = null,
    val authLoading: Boolean = false,
    val googlePending: Boolean = false,
    val googleEmail: String = "",
    val message: String? = null,
    val error: String? = null,
) {
    val isLoggedIn: Boolean get() = profile != null || (hasAuthSession && !googlePending)
}
