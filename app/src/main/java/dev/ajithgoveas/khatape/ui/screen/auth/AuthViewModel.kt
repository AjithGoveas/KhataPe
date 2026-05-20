package dev.ajithgoveas.khatape.ui.screen.auth

import dev.ajithgoveas.khatape.domain.usecase.auth.LoginUserUseCase
import dev.ajithgoveas.khatape.domain.usecase.auth.RegisterUserUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

class AuthViewModel(
    private val registerUserUseCase: RegisterUserUseCase,
    private val loginUserUseCase: LoginUserUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _sideEffect = MutableSharedFlow<AuthSideEffect>()
    val sideEffect: SharedFlow<AuthSideEffect> = _sideEffect.asSharedFlow()

    fun onEvent(event: AuthEvent) {
        when (event) {
            is AuthEvent.OnNameChanged -> _uiState.update { it.copy(name = event.name, isError = false, errorMessage = null) }
            is AuthEvent.OnEmailChanged -> _uiState.update { it.copy(email = event.email, isError = false, errorMessage = null) }
            is AuthEvent.OnMobileChanged -> _uiState.update { it.copy(mobile = event.mobile, isError = false, errorMessage = null) }
            is AuthEvent.OnPasswordChanged -> _uiState.update { it.copy(password = event.password, isError = false, errorMessage = null) }
            is AuthEvent.OnConfirmPasswordChanged -> _uiState.update { it.copy(confirmPassword = event.password, isError = false, errorMessage = null) }
            is AuthEvent.OnTermsAcceptedChanged -> _uiState.update { it.copy(termsAccepted = event.accepted) }
            is AuthEvent.OnRegisterClicked -> registerUser()
            is AuthEvent.OnLoginClicked -> loginUser()
        }
    }

    private fun registerUser() {
        val state = _uiState.value
        if (!state.termsAccepted) {
            _uiState.update { it.copy(isError = true, errorMessage = "You must accept the terms of service") }
            return
        }
        if (state.password != state.confirmPassword) {
            _uiState.update { it.copy(isError = true, errorMessage = "Passwords do not match") }
            return
        }

        _uiState.update { it.copy(isLoading = true, isError = false, errorMessage = null) }
        viewModelScope.launch {
            val result = registerUserUseCase(
                name = state.name,
                email = state.email,
                mobile = state.mobile,
                passwordPlain = state.password
            )

            if (result.isSuccess) {
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                _sideEffect.emit(AuthSideEffect.MapsToHome)
            } else {
                val errorMsg = result.exceptionOrNull()?.message ?: "Unknown error occurred"
                _uiState.update { it.copy(isLoading = false, isError = true, errorMessage = errorMsg) }
                _sideEffect.emit(AuthSideEffect.ShowToast(errorMsg))
            }
        }
    }

    private fun loginUser() {
        val state = _uiState.value
        _uiState.update { it.copy(isLoading = true, isError = false, errorMessage = null) }
        
        viewModelScope.launch {
            val result = loginUserUseCase(
                email = state.email,
                passwordPlain = state.password
            )

            if (result.isSuccess) {
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                _sideEffect.emit(AuthSideEffect.MapsToHome)
            } else {
                val errorMsg = result.exceptionOrNull()?.message ?: "Invalid credentials"
                _uiState.update { it.copy(isLoading = false, isError = true, errorMessage = errorMsg) }
                _sideEffect.emit(AuthSideEffect.ShowToast(errorMsg))
            }
        }
    }
}
