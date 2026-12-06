package id.temuin.app.ui.report

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import id.temuin.app.R
import id.temuin.app.data.remote.PhotoUploadException
import id.temuin.app.data.repository.AuthRepository
import id.temuin.app.data.repository.ReportDraftRepository
import id.temuin.app.data.repository.ReportRepository
import id.temuin.app.util.TimeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReportValidationViewModel @Inject constructor(
    private val reportDraftRepository: ReportDraftRepository,
    private val reportRepository: ReportRepository,
    private val authRepository: AuthRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportValidationUiState())
    val uiState: StateFlow<ReportValidationUiState> = _uiState.asStateFlow()

    init {
        val draft = reportDraftRepository.draft.value
        _uiState.update { current ->
            current.copy(
                type = draft.type ?: "found",
                question = draft.question,
                answerKey = draft.answerKey,
                requireAdditionalEvidence = draft.requireAdditionalEvidence,
                canPublish = draft.isStep3Valid
            )
        }
    }

    fun onQuestionChange(question: String) {
        val error = when {
            question.isBlank() -> "Pertanyaan verifikasi tidak boleh kosong"
            question.trim().length < 3 -> "Pertanyaan minimal 3 karakter"
            question.trim().length > 300 -> "Pertanyaan maksimal 300 karakter"
            else -> null
        }
        _uiState.update {
            it.copy(
                question = question,
                questionError = error,
                publishError = null
            )
        }
        checkCanPublish()
        syncToDraft()
    }

    fun onAnswerKeyChange(answer: String) {
        val error = when {
            answer.isBlank() -> "Kunci jawaban tidak boleh kosong"
            answer.trim().length > 300 -> "Kunci jawaban maksimal 300 karakter"
            else -> null
        }
        _uiState.update {
            it.copy(
                answerKey = answer,
                answerKeyError = error,
                publishError = null
            )
        }
        checkCanPublish()
        syncToDraft()
    }

    fun onRequireEvidenceChange(checked: Boolean) {
        _uiState.update { it.copy(requireAdditionalEvidence = checked) }
        syncToDraft()
    }

    private fun checkCanPublish() {
        val s = _uiState.value
        val isValid = s.question.trim().length in 3..300 &&
                s.answerKey.trim().length in 1..300
        _uiState.update { it.copy(canPublish = isValid) }
    }

    private fun syncToDraft() {
        val s = _uiState.value
        reportDraftRepository.updateValidation(
            question = s.question,
            answerKey = s.answerKey,
            requireAdditionalEvidence = s.requireAdditionalEvidence
        )
    }

    fun clearPublishError() {
        _uiState.update { it.copy(publishError = null) }
    }

    fun publishReport(onSuccess: (String) -> Unit) {
        val s = _uiState.value
        var hasError = false

        if (s.question.trim().length < 3) {
            _uiState.update { it.copy(questionError = "Pertanyaan minimal 3 karakter") }
            hasError = true
        }
        if (s.answerKey.trim().isBlank()) {
            _uiState.update { it.copy(answerKeyError = "Kunci jawaban tidak boleh kosong") }
            hasError = true
        }

        if (hasError) return

        syncToDraft()
        val draft = reportDraftRepository.draft.value

        val photoBytes = draft.photos.mapNotNull { it.compressedBytes }
        if (photoBytes.isEmpty()) {
            _uiState.update { it.copy(publishError = context.getString(R.string.report_error_photo_empty)) }
            return
        }

        val eventAtIso = TimeUtils.toIsoOffsetString(
            dateMillis = draft.eventDateMillis,
            hour = draft.eventHour,
            minute = draft.eventMinute
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isPublishing = true, publishError = null) }

            val result = reportRepository.createReport(
                reportId = draft.reportId,
                type = draft.type ?: "found",
                categoryId = draft.categoryId ?: 1,
                title = draft.title,
                description = draft.description,
                locationName = draft.locationName,
                lat = null,
                lng = null,
                eventAt = eventAtIso,
                custodyNote = if (draft.type == "found") draft.custodyNote else null,
                photoBytesList = photoBytes,
                question = s.question,
                answerKey = s.answerKey
            )

            result.onSuccess { reportId ->
                _uiState.update {
                    it.copy(
                        isPublishing = false,
                        publishedReportId = reportId
                    )
                }
                reportDraftRepository.clearDraft()
                onSuccess(reportId)
            }.onFailure { throwable ->
                Log.e("ReportValidationVM", "Publikasi laporan gagal: ${throwable.javaClass.simpleName}")
                val errorMessage = if (throwable is PhotoUploadException || throwable.message == "photo_upload_failed") {
                    context.getString(R.string.error_upload_photo)
                } else {
                    context.getString(R.string.report_error_save_failed)
                }
                _uiState.update {
                    it.copy(
                        isPublishing = false,
                        publishError = errorMessage
                    )
                }
            }
        }
    }
}
