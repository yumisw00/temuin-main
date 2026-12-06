package id.temuin.app.ui.report

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import id.temuin.app.R
import id.temuin.app.data.repository.AuthRepository
import id.temuin.app.data.repository.ReportDraftRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReportTypePhotoViewModel @Inject constructor(
    private val reportDraftRepository: ReportDraftRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _isCompressing = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _showExitDialog = MutableStateFlow(false)
    private val _showSourcePickerSheet = MutableStateFlow(false)

    val uiState: StateFlow<ReportTypePhotoUiState> = combine(
        reportDraftRepository.draft,
        _isCompressing,
        _errorMessage,
        _showExitDialog,
        _showSourcePickerSheet
    ) { draft, isCompressing, errorMsg, showExit, showPicker ->
        ReportTypePhotoUiState(
            selectedType = draft.type,
            photos = draft.photos,
            isCompressing = isCompressing,
            errorMessage = errorMsg,
            canProceed = draft.isStep1Valid && !isCompressing,
            showExitDialog = showExit,
            showSourcePickerSheet = showPicker
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ReportTypePhotoUiState()
    )

    fun selectType(type: String) {
        reportDraftRepository.updateType(type)
        _errorMessage.value = null
    }

    fun onAddPhotoClick() {
        if (uiState.value.photos.size >= 3) return
        _showSourcePickerSheet.value = true
    }

    fun dismissSourcePicker() {
        _showSourcePickerSheet.value = false
    }

    fun addPhoto(context: Context, uri: Uri) {
        _showSourcePickerSheet.value = false
        viewModelScope.launch {
            _isCompressing.value = true
            _errorMessage.value = null
            val result = reportDraftRepository.addPhoto(context, uri)
            _isCompressing.value = false
            if (result.isFailure) {
                val error = result.exceptionOrNull()
                Log.e("ReportTypePhotoVM", "Gagal memproses foto: ${error?.javaClass?.simpleName}")
                _errorMessage.value = context.getString(R.string.error_upload_photo)
            }
        }
    }

    fun removePhoto(photoId: String) {
        reportDraftRepository.removePhoto(photoId)
    }

    fun onBackClick(onExitConfirmed: () -> Unit) {
        if (reportDraftRepository.hasUnsavedChanges()) {
            _showExitDialog.value = true
        } else {
            onExitConfirmed()
        }
    }

    fun dismissExitDialog() {
        _showExitDialog.value = false
    }

    fun confirmExit(onExitConfirmed: () -> Unit) {
        _showExitDialog.value = false
        reportDraftRepository.clearDraft()
        onExitConfirmed()
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
