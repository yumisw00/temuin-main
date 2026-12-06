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
import id.temuin.app.util.TimeUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ManageReportViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val claimRepository: ClaimRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val routeData: Route.ManageReport? = runCatching {
        savedStateHandle.toRoute<Route.ManageReport>()
    }.getOrNull()

    private val reportId: String = routeData?.reportId.orEmpty()

    private val _uiState = MutableStateFlow(ManageReportUiState(reportId = reportId))
    val uiState: StateFlow<ManageReportUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        loadData()
    }

    fun loadData() {
        if (reportId.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = claimRepository.getReportForManage(reportId)
            result.fold(
                onSuccess = { data ->
                    _uiState.update {
                        it.copy(
                            data = data,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                    // Jika ada handover yang aktif (pending), mulai timer
                    val handover = data.handover
                    if (handover != null && handover.status == "pending" && !handover.qrExpiresAt.isNullOrBlank()) {
                        // Namun qr_token tidak didapat dari select, harus dipanggil create rpc lagi atau simpan lokal
                        // Untuk simplicity di UI: jika sudah punya handover pending, suruh klik "Buat Token" saja
                        // kecuali rpc create_handover_token idempotent dan mengembalikan token yang sama/baru.
                    }
                },
                onFailure = { e ->
                    Log.e("temuin", "Gagal muat Kelola Laporan: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                    val errorRes = ClaimErrorParser.parseErrorMessage(e)
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = context.getString(errorRes))
                    }
                }
            )
        }
    }

    fun createHandoverToken() {
        val approvedClaimId = _uiState.value.data?.approvedClaim?.id ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isCreatingToken = true, errorMessage = null) }
            val result = claimRepository.createHandoverToken(approvedClaimId)
            result.fold(
                onSuccess = { res ->
                    _uiState.update {
                        it.copy(
                            isCreatingToken = false,
                            qrToken = res.token,
                            qrExpiresAt = res.expiresAt
                        )
                    }
                    startTimer(res.expiresAt)
                },
                onFailure = { throwable ->
                    val errorRes = ClaimErrorParser.parseErrorMessage(throwable)
                    _uiState.update {
                        it.copy(isCreatingToken = false, errorMessage = context.getString(errorRes))
                    }
                }
            )
        }
    }

    private fun startTimer(expiresAt: String) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                val remaining = TimeUtils.getSecondsUntil(expiresAt)
                if (remaining <= 0) {
                    _uiState.update { it.copy(remainingSeconds = 0, qrToken = null) }
                    break
                }
                _uiState.update { it.copy(remainingSeconds = remaining) }
                delay(1000)
            }
        }
    }

    fun setCancelDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showCancelDialog = visible) }
    }

    fun cancelReport() {
        if (reportId.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isCancelling = true, showCancelDialog = false, errorMessage = null) }
            val result = claimRepository.cancelReport(reportId)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(isCancelling = false, cancelSuccess = true)
                    }
                },
                onFailure = { throwable ->
                    val errorRes = ClaimErrorParser.parseErrorMessage(throwable)
                    _uiState.update {
                        it.copy(isCancelling = false, errorMessage = context.getString(errorRes))
                    }
                }
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
