package id.temuin.app.ui.claim

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import id.temuin.app.R
import id.temuin.app.data.remote.ClaimErrorParser
import id.temuin.app.data.remote.PhotoUploadException
import id.temuin.app.data.repository.AuthRepository
import id.temuin.app.data.repository.ClaimRepository
import id.temuin.app.data.repository.ReportRepository
import id.temuin.app.navigation.Route
import id.temuin.app.util.ImageCompressor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class SubmitClaimViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val reportRepository: ReportRepository,
    private val claimRepository: ClaimRepository,
    private val authRepository: AuthRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val routeData: Route.SubmitClaim? = runCatching {
        savedStateHandle.toRoute<Route.SubmitClaim>()
    }.getOrNull()

    private val reportId: String = routeData?.reportId.orEmpty()

    private val _uiState = MutableStateFlow(SubmitClaimUiState(reportId = reportId))
    val uiState: StateFlow<SubmitClaimUiState> = _uiState.asStateFlow()

    init {
        loadReport()
    }

    fun loadReport() {
        if (reportId.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val currentUserId = authRepository.getCurrentUserId()
            if (currentUserId == null) {
                _uiState.update { it.copy(isLoading = false, isNotAuthenticated = true) }
                return@launch
            }

            val result = reportRepository.getReportDetail(reportId)
            result.fold(
                onSuccess = { detail ->
                    if (detail.report.reporterId == currentUserId) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                reportDetail = detail,
                                errorMessage = context.getString(R.string.error_claim_own_report)
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                reportDetail = detail,
                                errorMessage = null
                            )
                        }
                    }
                },
                onFailure = { e ->
                    Log.e("temuin", "Gagal muat Ajukan Klaim: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                    val errorRes = ClaimErrorParser.parseErrorMessage(e)
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = context.getString(errorRes))
                    }
                }
            )
        }
    }

    fun onAnswerChanged(questionId: String, answer: String) {
        val limited = if (answer.length <= 300) answer else answer.take(300)
        _uiState.update { state ->
            val updated = state.answers.toMutableMap()
            updated[questionId] = limited
            state.copy(answers = updated)
        }
    }

    fun onEvidenceSelected(uri: Uri?) {
        if (uri == null) {
            _uiState.update { it.copy(evidenceUri = null, evidenceBytes = null) }
            return
        }
        viewModelScope.launch {
            val bytes = ImageCompressor.compressImage(context, uri)
            _uiState.update {
                it.copy(evidenceUri = uri, evidenceBytes = bytes)
            }
        }
    }

    fun onAgreementToggled(agreed: Boolean) {
        _uiState.update { it.copy(isAgreed = agreed) }
    }

    fun submitClaim() {
        val currentState = _uiState.value
        if (!currentState.canSubmit) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val claimId = UUID.randomUUID().toString()

            val result = claimRepository.submitClaim(
                claimId = claimId,
                reportId = reportId,
                message = null,
                answers = currentState.answers,
                evidenceBytes = currentState.evidenceBytes
            )

            result.fold(
                onSuccess = { id ->
                    _uiState.update {
                        it.copy(isSubmitting = false, submitSuccessClaimId = id)
                    }
                },
                onFailure = { throwable ->
                    Log.e("SubmitClaimViewModel", "Submit klaim gagal: ${throwable.javaClass.simpleName}")
                    val errorRes = if (throwable is PhotoUploadException || throwable.message == "photo_upload_failed") {
                        R.string.error_upload_photo
                    } else {
                        ClaimErrorParser.parseErrorMessage(throwable)
                    }
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = context.getString(errorRes)
                        )
                    }
                }
            )
        }
    }
}
