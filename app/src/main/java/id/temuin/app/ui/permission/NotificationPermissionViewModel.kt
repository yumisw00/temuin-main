package id.temuin.app.ui.permission

import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.temuin.app.data.repository.PermissionPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationPermissionViewModel @Inject constructor(
    private val permissionPreferencesRepository: PermissionPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationPermissionUiState())
    val uiState: StateFlow<NotificationPermissionUiState> = _uiState.asStateFlow()

    init {
        checkApiLevel()
    }

    private fun checkApiLevel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            // Android < 13 tidak perlu izin POST_NOTIFICATIONS, lewati otomatis
            completeOnboardingAndNavigate()
        }
    }

    fun onPermissionResult(
        isGranted: Boolean,
        isPermanentlyDenied: Boolean
    ) {
        if (isGranted) {
            _uiState.update {
                it.copy(
                    isGranted = true,
                    isPermanentlyDenied = false
                )
            }
            completeOnboardingAndNavigate()
        } else if (isPermanentlyDenied) {
            _uiState.update {
                it.copy(
                    isGranted = false,
                    isPermanentlyDenied = true,
                    shouldNavigateNext = false
                )
            }
        } else {
            // Ditolak biasa: lanjut ke rute berikutnya
            _uiState.update {
                it.copy(
                    isGranted = false,
                    isPermanentlyDenied = false
                )
            }
            completeOnboardingAndNavigate()
        }
    }

    fun onSkip() {
        completeOnboardingAndNavigate()
    }

    private fun completeOnboardingAndNavigate() {
        viewModelScope.launch {
            permissionPreferencesRepository.setPermissionOnboardingCompleted(true)
            _uiState.update { it.copy(shouldNavigateNext = true) }
        }
    }

    fun resetNavigation() {
        _uiState.update { it.copy(shouldNavigateNext = false) }
    }
}
