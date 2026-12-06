package id.temuin.app.ui.auth

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import id.temuin.app.R
import id.temuin.app.data.remote.AuthErrorParser
import id.temuin.app.data.repository.AuthRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OtpRecoveryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val authRepository: AuthRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val email: String = savedStateHandle.get<String>("target").orEmpty()

    private val _uiState = MutableStateFlow(OtpRecoveryUiState(email = email))
    val uiState: StateFlow<OtpRecoveryUiState> = _uiState.asStateFlow()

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

            val result = authRepository.verifyRecoveryOtp(email, otp)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isVerified = true
                        )
                    }
                },
                onFailure = { throwable ->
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
            val result = authRepository.resetPasswordForEmail(email)
            result.fold(
                onSuccess = {
                    startCountdown()
                },
                onFailure = { throwable ->
                    val errorResId = AuthErrorParser.parseErrorMessage(throwable)
                    _uiState.update {
                        it.copy(error = context.getString(errorResId))
                    }
                }
            )
        }
    }

    /** Panggil saat pengguna keluar alur sebelum selesai membuat sandi baru */
    fun cancelRecoveryFlow() {
        viewModelScope.launch {
            if (authRepository.isPasswordRecoveryInProgress.value) {
                authRepository.signOut()
            }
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
