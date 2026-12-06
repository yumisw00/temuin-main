package id.temuin.app.ui.auth

import android.content.Context
import android.util.Patterns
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
class ForgotPasswordViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.update {
            it.copy(
                email = email,
                emailError = null,
                error = null
            )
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

    fun sendResetCode() {
        if (_uiState.value.isLoading) return

        val email = _uiState.value.email.trim()

        if (email.isBlank()) {
            _uiState.update {
                it.copy(emailError = context.getString(R.string.forgot_password_error_email_empty))
            }
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _uiState.update {
                it.copy(emailError = context.getString(R.string.forgot_password_error_email_invalid))
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    emailError = null,
                    error = null
                )
            }

            val result = authRepository.resetPasswordForEmail(email)
            result.fold(
                onSuccess = {
                    // Selalu tampilkan pesan yang sama agar tidak membocorkan
                    // apakah email terdaftar atau tidak
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSent = true,
                            snackbarMessage = context.getString(R.string.forgot_password_success_message)
                        )
                    }
                },
                onFailure = { throwable ->
                    val msg = throwable.message.orEmpty().lowercase()
                    // Rate limit → tampilkan galat
                    if (msg.contains("rate limit") || msg.contains("429") ||
                        msg.contains("for security purposes") || msg.contains("email_rate_limit")
                    ) {
                        val errorResId = AuthErrorParser.parseErrorMessage(throwable)
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = context.getString(errorResId)
                            )
                        }
                    } else {
                        // Untuk galat lain, tetap tampilkan pesan sukses
                        // agar tidak bocorkan info apakah email terdaftar
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isSent = true,
                                snackbarMessage = context.getString(R.string.forgot_password_success_message)
                            )
                        }
                    }
                }
            )
        }
    }
}
