package com.example.mobile.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mobile.data.repo.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLogin: Boolean = true,
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val passwordConfirm: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val info: String? = null,
)

class AuthViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(AuthUiState())
    val state = _state.asStateFlow()

    fun toggleMode(isLogin: Boolean) {
        _state.update { it.copy(isLogin = isLogin, error = null, info = null) }
    }

    fun updateName(v: String) = _state.update { it.copy(name = v, error = null, info = null) }
    fun updateEmail(v: String) = _state.update { it.copy(email = v.trim(), error = null, info = null) }
    fun updatePassword(v: String) = _state.update { it.copy(password = v, error = null, info = null) }
    fun updatePasswordConfirm(v: String) = _state.update { it.copy(passwordConfirm = v, error = null, info = null) }

    fun submit() {
        val s = _state.value
        if (s.isLoading) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null, info = null) }
            try {
                if (s.isLogin) {
                    authRepository.login(email = s.email, password = s.password)
                } else {
                    if (s.password != s.passwordConfirm) {
                        _state.update { it.copy(isLoading = false, error = "Пароли не совпадают") }
                        return@launch
                    }
                    if (s.password.length < 6) {
                        _state.update { it.copy(isLoading = false, error = "Пароль должен содержать минимум 6 символов") }
                        return@launch
                    }
                    authRepository.register(name = s.name, email = s.email, password = s.password)
                    _state.update {
                        it.copy(
                            isLoading = false,
                            info = "Регистрация успешна. Теперь войдите.",
                            isLogin = true,
                            password = "",
                            passwordConfirm = "",
                        )
                    }
                    return@launch
                }
                _state.update { it.copy(isLoading = false) }
            } catch (t: Throwable) {
                _state.update { it.copy(isLoading = false, error = t.message ?: "Ошибка") }
            }
        }
    }
}

class AuthViewModelFactory(
    private val authRepository: AuthRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AuthViewModel(authRepository) as T
    }
}

