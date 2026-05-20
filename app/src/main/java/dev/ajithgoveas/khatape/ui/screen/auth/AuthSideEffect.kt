package dev.ajithgoveas.khatape.ui.screen.auth

sealed interface AuthSideEffect {
    object MapsToHome : AuthSideEffect
    data class ShowToast(val message: String) : AuthSideEffect
}
