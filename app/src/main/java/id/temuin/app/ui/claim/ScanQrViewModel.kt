package id.temuin.app.ui.claim

import android.content.Context
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import id.temuin.app.data.remote.ClaimErrorParser
import id.temuin.app.data.repository.ClaimRepository
import id.temuin.app.navigation.Route
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScanQrViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val claimRepository: ClaimRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val routeData: Route.ScanQr? = runCatching {
        savedStateHandle.toRoute<Route.ScanQr>()
    }.getOrNull()

    private val claimId: String = routeData?.claimId.orEmpty()

    private val _uiState = MutableStateFlow(ScanQrUiState(claimId = claimId))
    val uiState: StateFlow<ScanQrUiState> = _uiState.asStateFlow()

    init {
        loadClaim()
    }

    fun loadClaim() {
        if (claimId.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = claimRepository.getClaimDetail(claimId)
            result.fold(
                onSuccess = { detail ->
                    _uiState.update { it.copy(claimDetail = detail, isLoading = false) }
                },
                onFailure = { e ->
                    Log.e("temuin", "Gagal muat Pindai QR: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                    val errorRes = ClaimErrorParser.parseErrorMessage(e)
                    _uiState.update { it.copy(isLoading = false, errorMessage = context.getString(errorRes)) }
                }
            )
        }
    }

    fun onQrScanned(token: String) {
        if (_uiState.value.isVerifying) return
        verifyToken(token)
    }

    fun verifyToken(token: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifying = true, errorMessage = null, showManualInputDialog = false) }
            val result = claimRepository.confirmHandover(token)
            result.fold(
                onSuccess = { cid ->
                    _uiState.update { it.copy(isVerifying = false, handoverSuccessClaimId = cid, showHandoverDialog = true) }
                },
                onFailure = { throwable ->
                    val errorRes = ClaimErrorParser.parseErrorMessage(throwable)
                    _uiState.update { it.copy(isVerifying = false, errorMessage = context.getString(errorRes)) }
                }
            )
        }
    }

    fun submitReview(rating: Int, comment: String?) {
        val claimId = _uiState.value.handoverSuccessClaimId ?: return
        val detail = _uiState.value.claimDetail ?: return
        val reporterId = detail.report.reporterId

        viewModelScope.launch {
            _uiState.update { it.copy(isVerifying = true, showHandoverDialog = false) }
            if (rating !in 1..5) {
                _uiState.update { it.copy(isVerifying = false, qrToken = "SUCCESS") }
                return@launch
            }
            val result = claimRepository.submitReview(
                claimId = claimId,
                revieweeId = reporterId,
                rating = rating,
                comment = comment
            )
            result.onSuccess {
                // Selesai, navigasi keluar diatur oleh screen listener
                _uiState.update { it.copy(isVerifying = false, qrToken = "SUCCESS") }
            }.onFailure {
                // Tetap keluar meskipun ulasan gagal agar flow tidak stuck
                _uiState.update { it.copy(isVerifying = false, qrToken = "SUCCESS") }
            }
        }
    }

    fun setShowHandoverDialog(show: Boolean) {
        _uiState.update { it.copy(showHandoverDialog = show) }
    }

    fun toggleTorch() {
        _uiState.update { it.copy(isTorchOn = !it.isTorchOn) }
    }

    fun setShowManualInputDialog(show: Boolean) {
        _uiState.update { it.copy(showManualInputDialog = show, manualToken = "") }
    }

    fun onManualTokenChanged(token: String) {
        _uiState.update { it.copy(manualToken = token) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
