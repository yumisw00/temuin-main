package id.temuin.app.ui.auth

import android.content.Context
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import id.temuin.app.data.remote.AuthErrorParser
import id.temuin.app.data.repository.AuthRepository
import id.temuin.app.data.repository.PermissionPreferencesRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OtpRegisterViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val authRepository: AuthRepository,
    private val permissionPreferencesRepository: PermissionPreferencesRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val email: String = savedStateHandle.get<String>("target").orEmpty()

    private val _uiState = MutableStateFlow(OtpRegisterUiState(email = email))
    val uiState: StateFlow<OtpRegisterUiState> = _uiState.asStateFlow()

    /** True jika setelah verifikasi OTP berhasil, izin belum dikerjakan */
    private val _needsPermissionOnboarding = MutableStateFlow(false)
    val needsPermissionOnboarding: StateFlow<Boolean> = _needsPermissionOnboarding.asStateFlow()

    private var timerJob: Job? = null

    init {
        startCountdown()
    }

    private fun startCountdown() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            _uiState.update { it.copy(remainingSeconds = COUNTDOWN_SECONDS) }
            for (i in COUNTDOWN_SECONDS downTo 1) {
                _uiState.update { it.copy(remainingSeconds = i) }
                delay(1000L)
            }
            _uiState.update { it.copy(remainingSeconds = 0) }
        }
    }

    fun onOtpChange(otp: String) {
        _uiState.update {
            it.copy(
                otp = otp,
                error = null,
                isOtpError = false
            )
        }
    }

    fun verifyOtp() {
        if (_uiState.value.isLoading) return
        val otp = _uiState.value.otp
        if (otp.length < OTP_LENGTH) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    error = null,
                    isOtpError = false
                )
            }

            val result = authRepository.verifySignUpOtp(email, otp)
            result.fold(
                onSuccess = {
                    val hasCompletedPermissions = permissionPreferencesRepository
                        .hasCompletedPermissionOnboarding
                        .first()

                    _needsPermissionOnboarding.value = !hasCompletedPermissions

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isVerified = true
                        )
                    }
                },
                onFailure = { throwable ->
                    Log.e("OtpRegisterViewModel", "verifyOtp failed: ${throwable.message}", throwable)
                    val errorResId = AuthErrorParser.parseErrorMessage(throwable)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = context.getString(errorResId),
                            isOtpError = true,
                            otp = ""
                        )
                    }
                }
            )
        }
    }

    fun resendCode() {
        if (_uiState.value.remainingSeconds > 0) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(error = null, isOtpError = false)
            }
            val result = authRepository.resendSignUpOtp(email)
            result.fold(
                onSuccess = {
                    startCountdown()
                },
                onFailure = { throwable ->
                    Log.e("OtpRegisterViewModel", "resendCode failed: ${throwable.message}", throwable)
                    val errorResId = AuthErrorParser.parseErrorMessage(throwable)
                    _uiState.update {
                        it.copy(error = context.getString(errorResId))
                    }
                }
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    companion object {
        private const val COUNTDOWN_SECONDS = 60
        private const val OTP_LENGTH = 6
    }
}
