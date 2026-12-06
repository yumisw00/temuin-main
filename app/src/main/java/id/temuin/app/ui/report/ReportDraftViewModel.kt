package id.temuin.app.ui.report

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.temuin.app.data.model.Category
import id.temuin.app.data.model.ReportDraft
import id.temuin.app.data.repository.AuthRepository
import id.temuin.app.data.repository.ReportDraftRepository
import id.temuin.app.data.repository.ReportRepository
import id.temuin.app.util.TimeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReportDraftViewModel @Inject constructor(
    private val reportDraftRepository: ReportDraftRepository,
    private val reportRepository: ReportRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    val draft: StateFlow<ReportDraft> = reportDraftRepository.draft

    private val _isPublishing = MutableStateFlow(false)
    val isPublishing: StateFlow<Boolean> = _isPublishing.asStateFlow()

    private val _publishError = MutableStateFlow<String?>(null)
    val publishError: StateFlow<String?> = _publishError.asStateFlow()

    fun selectType(type: String) {
        reportDraftRepository.updateType(type)
    }

    fun addPhoto(context: Context, uri: Uri) {
        viewModelScope.launch {
            reportDraftRepository.addPhoto(context, uri)
        }
    }

    fun removePhoto(photoId: String) {
        reportDraftRepository.removePhoto(photoId)
    }

    fun updateDetail(
        title: String,
        categoryId: Int?,
        categoryName: String?,
        locationName: String,
        description: String,
        custodyNote: String,
        eventDateMillis: Long,
        eventHour: Int,
        eventMinute: Int
    ) {
        reportDraftRepository.updateDetail(
            title = title,
            categoryId = categoryId,
            categoryName = categoryName,
            locationName = locationName,
            description = description,
            custodyNote = custodyNote,
            eventDateMillis = eventDateMillis,
            eventHour = eventHour,
            eventMinute = eventMinute
        )
    }

    fun updateValidation(
        question: String,
        answerKey: String,
        requireAdditionalEvidence: Boolean
    ) {
        reportDraftRepository.updateValidation(
            question = question,
            answerKey = answerKey,
            requireAdditionalEvidence = requireAdditionalEvidence
        )
    }

    fun clearDraft() {
        reportDraftRepository.clearDraft()
    }
}
