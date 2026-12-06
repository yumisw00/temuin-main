package id.temuin.app.ui.claim

import android.content.Context
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import id.temuin.app.R
import id.temuin.app.data.remote.ClaimErrorParser
import id.temuin.app.data.repository.ChatRepository
import id.temuin.app.data.repository.ClaimRepository
import id.temuin.app.data.repository.IncomingClaim
import id.temuin.app.data.repository.ReportRepository
import id.temuin.app.navigation.Route
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class IncomingClaimsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val claimRepository: ClaimRepository,
    private val reportRepository: ReportRepository,
    private val chatRepository: ChatRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val routeData: Route.IncomingClaims? = runCatching {
        savedStateHandle.toRoute<Route.IncomingClaims>()
    }.getOrNull()

    private val reportId: String = routeData?.reportId.orEmpty()

    private val _uiState = MutableStateFlow(IncomingClaimsUiState(reportId = reportId))
    val uiState: StateFlow<IncomingClaimsUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        if (reportId.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            // Ambil info laporan
            val reportResult = reportRepository.getReportDetail(reportId)
            reportResult.onSuccess { detail ->
                _uiState.update {
                    it.copy(
                        report = detail.report,
                        reportPrimaryPhotoUrl = detail.photoUrls.firstOrNull()
                    )
                }
            }.onFailure { e ->
                Log.e("temuin", "Gagal muat Klaim Masuk (Laporan): ${e.javaClass.simpleName}: ${e.message?.take(400)}")
            }

            // Ambil daftar klaim
            val claimsResult = claimRepository.getIncomingClaims(reportId)
            claimsResult.fold(
                onSuccess = { claims ->
                    _uiState.update {
                        it.copy(
                            claims = claims.filter { c -> c.claim.status == "pending" },
                            isLoading = false
                        )
                    }
                },
                onFailure = { e ->
                    Log.e("temuin", "Gagal muat Klaim Masuk: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                    val errorRes = ClaimErrorParser.parseErrorMessage(e)
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = context.getString(errorRes))
                    }
                }
            )
        }
    }

    fun showApproveDialog(claim: IncomingClaim?) {
        _uiState.update { it.copy(showApproveDialogFor = claim) }
    }

    fun showRejectDialog(claim: IncomingClaim?) {
        _uiState.update { it.copy(showRejectDialogFor = claim, rejectionReason = "") }
    }

    fun onRejectionReasonChanged(reason: String) {
        _uiState.update { it.copy(rejectionReason = reason) }
    }

    fun approveClaim(claimId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isActionLoading = true, showApproveDialogFor = null) }
            val result = claimRepository.decideClaim(claimId, true, null)
            result.fold(
                onSuccess = {
                    val convId = chatRepository.findConversationByReportId(reportId).getOrNull()
                    _uiState.update {
                        it.copy(
                            isActionLoading = false,
                            actionSuccessMessage = context.getString(R.string.incoming_claims_approve_success),
                            approvedConversationId = convId
                        )
                    }
                    loadData()
                },
                onFailure = { throwable ->
                    val errorRes = ClaimErrorParser.parseErrorMessage(throwable)
                    _uiState.update {
                        it.copy(isActionLoading = false, errorMessage = context.getString(errorRes))
                    }
                }
            )
        }
    }

    fun rejectClaim(claimId: String) {
        val reason = _uiState.value.rejectionReason
        viewModelScope.launch {
            _uiState.update { it.copy(isActionLoading = true, showRejectDialogFor = null) }
            val result = claimRepository.decideClaim(claimId, false, reason)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isActionLoading = false,
                            actionSuccessMessage = context.getString(R.string.incoming_claims_reject_success)
                        )
                    }
                    loadData()
                },
                onFailure = { throwable ->
                    val errorRes = ClaimErrorParser.parseErrorMessage(throwable)
                    _uiState.update {
                        it.copy(isActionLoading = false, errorMessage = context.getString(errorRes))
                    }
                }
            )
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(actionSuccessMessage = null, errorMessage = null) }
    }
}
