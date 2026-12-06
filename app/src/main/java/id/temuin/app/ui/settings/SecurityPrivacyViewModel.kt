package id.temuin.app.ui.settings

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import id.temuin.app.R
import id.temuin.app.data.remote.AuthErrorParser
import id.temuin.app.data.repository.AuthRepository
import id.temuin.app.data.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject

@HiltViewModel
class SecurityPrivacyViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val authRepository: AuthRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(SecurityPrivacyUiState(isLoading = true))
    val uiState: StateFlow<SecurityPrivacyUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, isEmpty = false) }

            val result = profileRepository.getProfileDetail()
            result.fold(
                onSuccess = { detail ->
                    val userPrivate = detail.userPrivate
                    val profile = detail.profile

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            hasLoadedData = true,
                            isEmpty = false,
                            notifyPush = userPrivate.notifyPush,
                            notifyEmail = userPrivate.notifyEmail,
                            initialNotifyPush = userPrivate.notifyPush,
                            initialNotifyEmail = userPrivate.notifyEmail,
                            passwordChangedAt = userPrivate.passwordChangedAt,
                            accountCreatedAt = profile.createdAt
                        )
                    }
                },
                onFailure = { e ->
                    Log.e("temuin", "Gagal muat Keamanan & Privasi: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = context.getString(R.string.security_error_desc)
                        )
                    }
                }
            )
        }
    }

    fun onNotifyPushChange(enabled: Boolean) {
        _uiState.update { it.copy(notifyPush = enabled) }
    }

    fun onNotifyEmailChange(enabled: Boolean) {
        _uiState.update { it.copy(notifyEmail = enabled) }
    }

    fun onPhoneVisibilityChange(hidden: Boolean) {
        _uiState.update { it.copy(phoneVisibilityHidden = hidden) }
    }

    fun onPublicProfileChange(visible: Boolean) {
        _uiState.update { it.copy(publicProfileVisible = visible) }
    }

    fun onTwoFactorChange(enabled: Boolean) {
        _uiState.update { it.copy(twoFactorEnabled = enabled) }
    }

    fun saveSettings() {
        val currentState = _uiState.value
        if (currentState.isSaving || !currentState.hasLoadedData) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }

            val result = profileRepository.updateNotificationSettings(
                notifyPush = currentState.notifyPush,
                notifyEmail = currentState.notifyEmail
            )

            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            initialNotifyPush = currentState.notifyPush,
                            initialNotifyEmail = currentState.notifyEmail,
                            snackbarMessage = context.getString(R.string.security_save_success)
                        )
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            snackbarMessage = context.getString(R.string.security_save_error)
                        )
                    }
                }
            )
        }
    }

    fun openChangePasswordSheet() {
        _uiState.update {
            it.copy(
                showChangePasswordSheet = true,
                newPassword = "",
                confirmPassword = "",
                isNewPasswordVisible = false,
                isConfirmPasswordVisible = false,
                newPasswordError = null,
                confirmPasswordError = null,
                changePasswordError = null
            )
        }
    }

    fun dismissChangePasswordSheet() {
        if (!_uiState.value.isChangingPassword) {
            _uiState.update {
                it.copy(
                    showChangePasswordSheet = false,
                    newPassword = "",
                    confirmPassword = "",
                    newPasswordError = null,
                    confirmPasswordError = null,
                    changePasswordError = null
                )
            }
        }
    }

    fun onNewPasswordChange(password: String) {
        _uiState.update {
            it.copy(
                newPassword = password,
                newPasswordError = null,
                changePasswordError = null
            )
        }
    }

    fun onConfirmPasswordChange(password: String) {
        _uiState.update {
            it.copy(
                confirmPassword = password,
                confirmPasswordError = null,
                changePasswordError = null
            )
        }
    }

    fun toggleNewPasswordVisibility() {
        _uiState.update { it.copy(isNewPasswordVisible = !it.isNewPasswordVisible) }
    }

    fun toggleConfirmPasswordVisibility() {
        _uiState.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    fun submitChangePassword() {
        val currentState = _uiState.value
        val password = currentState.newPassword.trim()
        val confirm = currentState.confirmPassword.trim()

        var hasError = false
        var passwordErrorMsg: String? = null
        var confirmErrorMsg: String? = null

        if (password.length < 8) {
            passwordErrorMsg = context.getString(R.string.security_error_password_too_short)
            hasError = true
        }

        if (password != confirm) {
            confirmErrorMsg = context.getString(R.string.security_error_password_mismatch)
            hasError = true
        }

        if (hasError) {
            _uiState.update {
                it.copy(
                    newPasswordError = passwordErrorMsg,
                    confirmPasswordError = confirmErrorMsg
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isChangingPassword = true,
                    changePasswordError = null
                )
            }

            val result = authRepository.updatePassword(password)
            result.fold(
                onSuccess = {
                    val nowIso = Instant.now().toString()
                    _uiState.update {
                        it.copy(
                            isChangingPassword = false,
                            showChangePasswordSheet = false,
                            newPassword = "",
                            confirmPassword = "",
                            passwordChangedAt = nowIso,
                            snackbarMessage = context.getString(R.string.security_change_password_success)
                        )
                    }
                },
                onFailure = { throwable ->
                    val errorResId = AuthErrorParser.parseErrorMessage(throwable)
                    _uiState.update {
                        it.copy(
                            isChangingPassword = false,
                            changePasswordError = context.getString(errorResId)
                        )
                    }
                }
            )
        }
    }

    fun dismissSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
