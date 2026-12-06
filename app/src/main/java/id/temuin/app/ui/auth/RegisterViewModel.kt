package id.temuin.app.ui.auth

import android.content.Context
import android.util.Log
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import id.temuin.app.R
import id.temuin.app.data.remote.AuthErrorParser
import id.temuin.app.data.repository.AuthRepository
import id.temuin.app.data.repository.PermissionPreferencesRepository
import id.temuin.app.data.repository.SignUpResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val permissionPreferencesRepository: PermissionPreferencesRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onFullNameChange(name: String) {
        _uiState.update {
            it.copy(
                fullName = name,
                nameError = null,
                generalError = null
            )
        }
    }

    fun onPhoneChange(phone: String) {
        _uiState.update {
            it.copy(
                phone = phone,
                phoneError = null,
                generalError = null
            )
        }
    }

    fun onEmailChange(email: String) {
        _uiState.update {
            it.copy(
                email = email,
                emailError = null,
                generalError = null
            )
        }
    }

    fun onPasswordChange(password: String) {
        _uiState.update {
            it.copy(
                password = password,
                passwordError = null,
                generalError = null
            )
        }
    }

    fun onTermsAcceptedChange(accepted: Boolean) {
        _uiState.update {
            it.copy(
                isTermsAccepted = accepted,
                termsError = null,
                generalError = null
            )
        }
    }

    fun onPasswordVisibilityToggle() {
        _uiState.update {
            it.copy(passwordVisible = !it.passwordVisible)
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

    fun clearGeneralError() {
        _uiState.update {
            it.copy(generalError = null)
        }
    }

    fun register() {
        if (_uiState.value.isLoading) return

        val state = _uiState.value
        val fullName = state.fullName.trim()
        val email = state.email.trim()
        val rawPhone = state.phone.trim()
        val password = state.password

        var hasError = false
        var nameError: String? = null
        var emailError: String? = null
        var phoneError: String? = null
        var passwordError: String? = null
        var termsError: String? = null

        // 1. Validasi Nama
        if (fullName.isBlank()) {
            nameError = context.getString(R.string.register_error_name_empty)
            hasError = true
        }

        // 2. Validasi Email (wajib)
        if (email.isBlank()) {
            emailError = context.getString(R.string.register_error_email_empty)
            hasError = true
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailError = context.getString(R.string.register_error_email_invalid)
            hasError = true
        }

        // 3. Validasi Nomor HP (bila diisi: hanya angka 8-15 digit)
        val phoneDigits = rawPhone.filter { it.isDigit() }
        var normalizedPhone: String? = null
        if (rawPhone.isNotBlank()) {
            if (phoneDigits.length !in 8..15) {
                phoneError = context.getString(R.string.register_error_phone_invalid)
                hasError = true
            } else {
                normalizedPhone = if (phoneDigits.startsWith("0")) {
                    "+62" + phoneDigits.substring(1)
                } else if (phoneDigits.startsWith("62")) {
                    "+$phoneDigits"
                } else {
                    "+62$phoneDigits"
                }
            }
        }

        // 4. Validasi Kata Sandi (minimal 8 karakter)
        if (password.length < 8) {
            passwordError = context.getString(R.string.register_error_password_short)
            hasError = true
        }

        // 5. Validasi Persetujuan Syarat & Ketentuan
        if (!state.isTermsAccepted) {
            termsError = context.getString(R.string.register_error_terms_unaccepted)
            hasError = true
        }

        if (hasError) {
            _uiState.update {
                it.copy(
                    nameError = nameError,
                    emailError = emailError,
                    phoneError = phoneError,
                    passwordError = passwordError,
                    termsError = termsError
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    nameError = null,
                    emailError = null,
                    phoneError = null,
                    passwordError = null,
                    termsError = null,
                    generalError = null
                )
            }

            val result = authRepository.signUp(
                fullName = fullName,
                email = email,
                phone = normalizedPhone,
                password = password
            )

            result.fold(
                onSuccess = { signUpResult ->
                    when (signUpResult) {
                        is SignUpResult.Authenticated -> {
                            val hasCompletedPermissions = permissionPreferencesRepository
                                .hasCompletedPermissionOnboarding
                                .first()

                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    isSuccess = true,
                                    needsPermissionOnboarding = !hasCompletedPermissions
                                )
                            }
                        }
                        is SignUpResult.NeedsEmailConfirmation -> {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    needsEmailConfirmation = true,
                                    confirmationEmail = signUpResult.email
                                )
                            }
                        }
                    }
                },
                onFailure = { throwable ->
                    Log.e("RegisterViewModel", "register failed: ${throwable.message}", throwable)
                    val errorResId = AuthErrorParser.parseErrorMessage(throwable)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            generalError = context.getString(errorResId)
                        )
                    }
                }
            )
        }
    }
}
