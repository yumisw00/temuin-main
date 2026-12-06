package id.temuin.app.ui.profile

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import id.temuin.app.R
import id.temuin.app.data.repository.IdentityVerificationRepository
import id.temuin.app.util.ImageCompressor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class IdentityVerificationViewModel @Inject constructor(
    private val identityRepository: IdentityVerificationRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(IdentityVerificationUiState(isLoading = true))
    val uiState: StateFlow<IdentityVerificationUiState> = _uiState.asStateFlow()

    init {
        loadVerification()
    }

    fun loadVerification(isRefresh: Boolean = false) {
        viewModelScope.launch {
            if (isRefresh) {
                _uiState.update { it.copy(isRefreshing = true, errorMessage = null) }
            } else {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            }

            val result = identityRepository.getIdentityVerificationDetail()
            result.fold(
                onSuccess = { detail ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            isEmpty = false,
                            detail = detail,
                            selectedFilterDocType = detail.verification?.docType?.ifBlank { null },
                            errorMessage = null
                        )
                    }
                },
                onFailure = { e ->
                    Log.e("temuin", "Gagal muat Verifikasi Identitas: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = context.getString(R.string.identity_error_desc)
                        )
                    }
                }
            )
        }
    }

    fun selectFilterDocType(type: String) {
        _uiState.update {
            val next = if (it.selectedFilterDocType == type) null else type
            it.copy(selectedFilterDocType = next)
        }
    }

    fun openUploadSheet(preselectedDocType: String? = null) {
        _uiState.update {
            it.copy(
                showUploadSheet = true,
                selectedDocType = preselectedDocType ?: it.selectedDocType,
                selectedDocUri = null,
                compressedDocBytes = null,
                selectedSelfieUri = null,
                compressedSelfieBytes = null,
                uploadError = null
            )
        }
    }

    fun closeUploadSheet() {
        if (!_uiState.value.isUploading) {
            _uiState.update {
                it.copy(
                    showUploadSheet = false,
                    uploadError = null
                )
            }
        }
    }

    fun onDocTypeChange(type: String) {
        _uiState.update {
            it.copy(selectedDocType = type)
        }
    }

    fun onDocPhotoSelected(uri: Uri?) {
        if (uri == null) {
            _uiState.update {
                it.copy(selectedDocUri = null, compressedDocBytes = null)
            }
            return
        }

        viewModelScope.launch {
            val compressed = ImageCompressor.compressFromUri(context, uri)
            _uiState.update {
                it.copy(
                    selectedDocUri = uri,
                    compressedDocBytes = compressed,
                    uploadError = if (compressed == null) context.getString(R.string.identity_submit_error) else null
                )
            }
        }
    }

    fun onSelfiePhotoSelected(uri: Uri?) {
        if (uri == null) {
            _uiState.update {
                it.copy(selectedSelfieUri = null, compressedSelfieBytes = null)
            }
            return
        }

        viewModelScope.launch {
            val compressed = ImageCompressor.compressFromUri(context, uri)
            _uiState.update {
                it.copy(
                    selectedSelfieUri = uri,
                    compressedSelfieBytes = compressed
                )
            }
        }
    }

    fun submitVerification() {
        val state = _uiState.value
        val docBytes = state.compressedDocBytes
        if (docBytes == null) {
            _uiState.update {
                it.copy(uploadError = context.getString(R.string.identity_error_no_doc))
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isUploading = true, uploadError = null) }

            // 1. Unggah dokumen identitas terkompresi
            val uploadDocResult = identityRepository.uploadIdentityDocument(docBytes)
            val docPath = uploadDocResult.getOrElse { throwable ->
                Log.e("IdentityVerificationVM", "Unggah dokumen gagal: ${throwable.javaClass.simpleName}")
                _uiState.update { s ->
                    s.copy(
                        isUploading = false,
                        uploadError = context.getString(R.string.error_upload_photo)
                    )
                }
                return@launch
            }

            // 2. Unggah swafoto (selfie) terkompresi jika ada
            var selfiePath: String? = null
            val selfieBytes = state.compressedSelfieBytes
            if (selfieBytes != null) {
                val uploadSelfieResult = identityRepository.uploadSelfieDocument(selfieBytes)
                if (uploadSelfieResult.isFailure) {
                    val throwable = uploadSelfieResult.exceptionOrNull()
                    Log.e("IdentityVerificationVM", "Unggah swafoto gagal: ${throwable?.javaClass?.simpleName}")
                    _uiState.update { s ->
                        s.copy(
                            isUploading = false,
                            uploadError = context.getString(R.string.error_upload_photo)
                        )
                    }
                    return@launch
                }
                selfiePath = uploadSelfieResult.getOrNull()
            }

            // 3. Simpan data verifikasi ke tabel identity_verifications
            val submitResult = identityRepository.submitVerification(
                docType = state.selectedDocType,
                docPath = docPath,
                selfiePath = selfiePath
            )

            submitResult.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isUploading = false,
                            showUploadSheet = false,
                            selectedDocUri = null,
                            compressedDocBytes = null,
                            selectedSelfieUri = null,
                            compressedSelfieBytes = null,
                            uploadSuccessMessage = context.getString(R.string.identity_submit_success)
                        )
                    }
                    loadVerification(isRefresh = true)
                },
                onFailure = { throwable ->
                    Log.e("IdentityVerificationVM", "Submit verifikasi gagal: ${throwable.javaClass.simpleName}")
                    _uiState.update { s ->
                        s.copy(
                            isUploading = false,
                            uploadError = context.getString(R.string.identity_submit_error)
                        )
                    }
                }
            )
        }
    }

    fun openHelpDialog() {
        _uiState.update { it.copy(showHelpDialog = true) }
    }

    fun closeHelpDialog() {
        _uiState.update { it.copy(showHelpDialog = false) }
    }

    fun clearUploadError() {
        _uiState.update { it.copy(uploadError = null) }
    }

    fun clearSuccessMessage() {
        _uiState.update { it.copy(uploadSuccessMessage = null) }
    }
}
