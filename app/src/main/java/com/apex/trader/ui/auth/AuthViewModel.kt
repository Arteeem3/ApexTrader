package com.apex.trader.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.apex.trader.data.local.TokenManager
import com.apex.trader.data.repository.TradingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val login: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isRegisterMode: Boolean = false,
    val trustDevice: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isAuthenticated: Boolean = false,
    val successMessage: String? = null,
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TradingRepository.getInstance()
    private val tokenManager = TokenManager(application)

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        // Try to restore session from saved token
        val savedToken = tokenManager.getToken()
        val savedLogin = tokenManager.getLogin()
        if (savedToken != null && savedLogin != null) {
            repository.restoreSession(savedToken, savedLogin)
            _uiState.value = _uiState.value.copy(isAuthenticated = true)
        }
    }

    fun onLoginChange(value: String) {
        _uiState.value = _uiState.value.copy(login = value, error = null)
    }

    fun onPasswordChange(value: String) {
        _uiState.value = _uiState.value.copy(password = value, error = null)
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.value = _uiState.value.copy(confirmPassword = value, error = null)
    }

    fun onTrustDeviceChange(value: Boolean) {
        _uiState.value = _uiState.value.copy(trustDevice = value)
    }

    fun toggleMode() {
        _uiState.value = _uiState.value.copy(
            isRegisterMode = !_uiState.value.isRegisterMode,
            error = null,
            successMessage = null,
        )
    }

    // Keep backward-compatible methods for demo cards
    fun onInstitutionIdChange(value: String) = onLoginChange(value)
    fun onSecurityTokenChange(value: String) = onPasswordChange(value)

    fun onLogin() {
        val state = _uiState.value
        if (state.login.isBlank() || state.password.isBlank()) {
            _uiState.value = state.copy(error = "Заполните все поля")
            return
        }

        if (state.isRegisterMode) {
            onRegister()
            return
        }

        viewModelScope.launch {
            _uiState.value = state.copy(isLoading = true, error = null)
            val result = repository.authenticate(state.login, state.password)
            result.fold(
                onSuccess = { response ->
                    tokenManager.saveToken(response.accessToken)
                    tokenManager.saveLogin(state.login)
                    
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isAuthenticated = true,
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Ошибка авторизации",
                    )
                }
            )
        }
    }

    private fun onRegister() {
        val state = _uiState.value
        if (state.login.isBlank() || state.password.isBlank()) {
            _uiState.value = state.copy(error = "Заполните все поля")
            return
        }
        if (state.password.length < 4) {
            _uiState.value = state.copy(error = "Пароль должен быть не менее 4 символов")
            return
        }
        if (state.confirmPassword != state.password) {
            _uiState.value = state.copy(error = "Пароли не совпадают")
            return
        }

        viewModelScope.launch {
            _uiState.value = state.copy(isLoading = true, error = null)
            val result = repository.register(state.login, state.password)
            result.fold(
                onSuccess = { response ->
                    // Auto-login after successful registration
                    viewModelScope.launch {
                        val loginResult = repository.authenticate(state.login, state.password)
                        loginResult.fold(
                            onSuccess = { loginResp ->
                                tokenManager.saveToken(loginResp.accessToken)
                                tokenManager.saveLogin(state.login)
                                
                                _uiState.value = _uiState.value.copy(
                                    isLoading = false,
                                    isAuthenticated = true,
                                )
                            },
                            onFailure = {
                                _uiState.value = _uiState.value.copy(
                                    isLoading = false,
                                    isRegisterMode = false,
                                    successMessage = "Регистрация успешна! Войдите в аккаунт.",
                                )
                            }
                        )
                    }
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Ошибка регистрации",
                    )
                }
            )
        }
    }

    fun logout() {
        tokenManager.clearToken()
        _uiState.value = AuthUiState()
    }

    fun getRepository(): TradingRepository = repository
}
