package id.temuin.app.ui.common

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import id.temuin.app.R
import id.temuin.app.data.network.NetworkMonitor
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NoConnectionViewModel @Inject constructor(
    private val networkMonitor: NetworkMonitor,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        NoConnectionUiState(isOnline = networkMonitor.isCurrentlyOnline)
    )
    val uiState: StateFlow<NoConnectionUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            networkMonitor.isOnline.collect { isOnline ->
                _uiState.update { it.copy(isOnline = isOnline) }
            }
        }
    }

    fun retryConnection() {
        if (_uiState.value.isChecking) return

        viewModelScope.launch {
            _uiState.update { it.copy(isChecking = true, errorMessage = null) }
            delay(500) // Feedback visual singkat saat memeriksa ulang

            val online = networkMonitor.isCurrentlyOnline
            if (online) {
                _uiState.update {
                    it.copy(
                        isChecking = false,
                        isOnline = true,
                        shouldNavigateBack = true
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isChecking = false,
                        isOnline = false,
                        errorMessage = context.getString(R.string.no_connection_still_offline)
                    )
                }
            }
        }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun resetNavigation() {
        _uiState.update { it.copy(shouldNavigateBack = false) }
    }
}
