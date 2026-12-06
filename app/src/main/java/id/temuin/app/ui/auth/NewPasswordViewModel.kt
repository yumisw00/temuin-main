package id.temuin.app.ui.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import id.temuin.app.R
import id.temuin.app.data.remote.AuthErrorParser
import id.temuin.app.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NewPasswordViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(NewPasswordUiState())
    val uiState: StateFlow<NewPasswordUiState> = _uiState.asStateFlow()

    fun onPasswordChange(password: String) {
        _uiState.update { current ->
            applyPasswordEvaluation(
                state = current.copy(
                    password = password,
                    passwordError = null,
                    error = null
                )
            )
        }
    }

    fun onConfirmPasswordChange(confirmPassword: String) {
        _uiState.update { current ->
            applyPasswordEvaluation(
                state = current.copy(
                    confirmPassword = confirmPassword,
                    confirmPasswordError = null,
                    error = null
                )
            )
        }
    }

    private fun applyPasswordEvaluation(state: NewPasswordUiState): NewPasswordUiState {
        val password = state.password
        val confirm = state.confirmPassword
        val hasMinLength = password.length >= MIN_PASSWORD_LENGTH
        val hasUpperAndLower = password.any { it.isUpperCase() } && password.any { it.isLowerCase() }
        val hasNumberOrSymbol = password.any { it.isDigit() || !it.isLetterOrDigit() }
        val passwordsMatch = password.isNotEmpty() && password == confirm

        val passedComplexity = listOf(hasMinLength, hasUpperAndLower, hasNumberOrSymbol).count { it }
        val strength = when {
            password.isEmpty() -> PasswordStrength.EMPTY
            passedComplexity <= 1 -> PasswordStrength.WEAK
            passedComplexity == 2 -> PasswordStrength.MEDIUM
            else -> PasswordStrength.STRONG
        }

        return state.copy(
            hasMinLength = hasMinLength,
            hasUpperAndLower = hasUpperAndLower,
            hasNumberOrSymbol = hasNumberOrSymbol,
            passwordsMatch = passwordsMatch,
            strength = strength
        )
    }

    fun onPasswordVisibilityToggle() {
        _uiState.update {
            it.copy(passwordVisible = !it.passwordVisible)
        }
    }

    fun onConfirmPasswordVisibilityToggle() {
        _uiState.update {
            it.copy(confirmPasswordVisible = !it.confirmPasswordVisible)
        }
    }

    fun showComingSoonSnackbar() {
        _uiState.update {
            it.copy(snackbarMessage = context.getString(R.string.feature_coming_soon))
        }
    }

    fun clearSnackbarMessage() {
        _uiState.update {
            it.copy(snackbarMessage = null)
        }
    }

    fun submitNewPassword() {
        if (_uiState.value.isLoading) return

        val state = _uiState.value
        val password = state.password
        val confirmPassword = state.confirmPassword

        var hasError = false
        var passwordError: String? = null
        var confirmPasswordError: String? = null

        if (password.isBlank()) {
            passwordError = context.getString(R.string.new_password_error_empty)
            hasError = true
        } else if (password.length < MIN_PASSWORD_LENGTH) {
            passwordError = context.getString(R.string.new_password_error_short)
            hasError = true
        }

        if (confirmPassword.isBlank()) {
            confirmPasswordError = context.getString(R.string.new_password_error_confirm_empty)
            hasError = true
        } else if (password != confirmPassword) {
            confirmPasswordError = context.getString(R.string.new_password_error_mismatch)
            hasError = true
        }

        if (hasError) {
            _uiState.update {
                it.copy(
                    passwordError = passwordError,
                    confirmPasswordError = confirmPasswordError
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    passwordError = null,
                    confirmPasswordError = null,
                    error = null
                )
            }

            val result = authRepository.updatePassword(password)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSuccess = true,
                            snackbarMessage = context.getString(R.string.new_password_success)
                        )
                    }
                    // Sign out setelah berhasil ganti sandi; penanda recovery juga direset
                    authRepository.signOut()
                },
                onFailure = { throwable ->
                    val errorResId = AuthErrorParser.parseErrorMessage(throwable)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = context.getString(errorResId)
                        )
                    }
                }
            )
        }
    }

    /** Dipanggil jika pengguna keluar sebelum selesai */
    fun cancelRecoveryFlow() {
        viewModelScope.launch {
            if (authRepository.isPasswordRecoveryInProgress.value) {
                authRepository.signOut()
            }
        }
    }

    companion object {
        private const val MIN_PASSWORD_LENGTH = 8
    }
}
