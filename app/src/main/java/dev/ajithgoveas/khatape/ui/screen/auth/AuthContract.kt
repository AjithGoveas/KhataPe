package dev.ajithgoveas.khatape.ui.screen.auth

data class AuthUiState(
    val isLoading: Boolean = false,
    val isError: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val name: String = "",
    val email: String = "",
    val mobile: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val termsAccepted: Boolean = false
)

sealed interface AuthEvent {
    data class OnNameChanged(val name: String) : AuthEvent
    data class OnEmailChanged(val email: String) : AuthEvent
    data class OnMobileChanged(val mobile: String) : AuthEvent
    data class OnPasswordChanged(val password: String) : AuthEvent
    data class OnConfirmPasswordChanged(val password: String) : AuthEvent
    data class OnTermsAcceptedChanged(val accepted: Boolean) : AuthEvent
    object OnRegisterClicked : AuthEvent
    object OnLoginClicked : AuthEvent
}
// Note: AuthSideEffect is already defined in AuthSideEffect.kt
