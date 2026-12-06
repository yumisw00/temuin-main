package id.temuin.app.ui.permission

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class LocationPermissionViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(LocationPermissionUiState())
    val uiState: StateFlow<LocationPermissionUiState> = _uiState.asStateFlow()

    fun onPermissionResult(
        isGranted: Boolean,
        isPermanentlyDenied: Boolean
    ) {
        if (isGranted) {
            _uiState.update {
                it.copy(
                    isGranted = true,
                    isPermanentlyDenied = false,
                    shouldNavigateNext = true
                )
            }
        } else if (isPermanentlyDenied) {
            _uiState.update {
                it.copy(
                    isGranted = false,
                    isPermanentlyDenied = true,
                    shouldNavigateNext = false
                )
            }
        } else {
            // Ditolak biasa: lanjut ke layar berikutnya sesuai aturan
            _uiState.update {
                it.copy(
                    isGranted = false,
                    isPermanentlyDenied = false,
                    shouldNavigateNext = true
                )
            }
        }
    }

    fun onSkip() {
        _uiState.update { it.copy(shouldNavigateNext = true) }
    }

    fun resetNavigation() {
        _uiState.update { it.copy(shouldNavigateNext = false) }
    }
}
