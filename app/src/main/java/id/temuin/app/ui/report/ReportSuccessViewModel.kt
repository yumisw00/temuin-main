package id.temuin.app.ui.report

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.temuin.app.data.repository.ReportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReportSuccessViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val reportRepository: ReportRepository
) : ViewModel() {

    private val reportId: String = checkNotNull(savedStateHandle["reportId"])

    private val _uiState = MutableStateFlow(
        ReportSuccessUiState(
            reportId = reportId,
            shortId = "TMU-${reportId.take(5).uppercase()}",
            isLoading = true
        )
    )
    val uiState: StateFlow<ReportSuccessUiState> = _uiState.asStateFlow()

    init {
        loadReportDetail()
    }

    fun retry() {
        loadReportDetail()
    }

    private fun loadReportDetail() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = reportRepository.getReportDetail(reportId)
            result.onSuccess { detail ->
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        type = detail.report.type,
                        title = detail.report.title,
                        locationName = detail.report.locationName,
                        primaryPhotoUrl = detail.photoUrls.firstOrNull(),
                        questionsCount = maxOf(1, detail.questions.size)
                    )
                }
            }.onFailure { e ->
                Log.e("temuin", "Gagal muat ReportSuccess: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Gagal memuat laporan"
                    )
                }
            }
        }
    }
}
