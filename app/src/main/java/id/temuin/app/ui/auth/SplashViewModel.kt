package id.temuin.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.temuin.app.data.repository.AuthRepository
import id.temuin.app.data.repository.AuthSessionStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SplashUiState())
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()

    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {
            val startTime = System.currentTimeMillis()

            // Tunggu hingga status auth bukan lagi Initializing
            val finalStatus = authRepository.sessionStatus.first { status ->
                status !is AuthSessionStatus.Initializing
            }

            // Layar tampil minimal ~1.5 detik (1500 ms) sesuai spesifikasi
            val elapsed = System.currentTimeMillis() - startTime
            val remaining = MIN_SPLASH_DURATION_MS - elapsed
            if (remaining > 0) {
                delay(remaining)
            }

            val destination = when (finalStatus) {
                is AuthSessionStatus.Authenticated -> {
                    // Jika sesi aktif dari verifikasi OTP pemulihan sandi,
                    // jangan arahkan ke Home. Sign out dan ke Login.
                    if (authRepository.isPasswordRecoveryInProgress.value) {
                        authRepository.signOut()
                        SplashDestination.Login
                    } else {
                        SplashDestination.Home
                    }
                }
                else -> SplashDestination.Login
            }

            _uiState.update {
                it.copy(
                    destination = destination,
                    isLoading = false
                )
            }
        }
    }

    companion object {
        private const val MIN_SPLASH_DURATION_MS = 1500L
    }
}
