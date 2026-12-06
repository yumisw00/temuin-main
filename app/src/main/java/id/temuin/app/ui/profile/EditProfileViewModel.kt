package id.temuin.app.ui.profile

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import id.temuin.app.R
import id.temuin.app.data.repository.ProfileRepository
import id.temuin.app.util.ImageCompressor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditProfileUiState(isLoading = true))
    val uiState: StateFlow<EditProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfileData()
    }

    fun loadProfileData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, isEmpty = false) }
            val result = profileRepository.getProfileDetail()
            result.fold(
                onSuccess = { detail ->
                    val fullName = detail.profile.fullName
                    val phone = normalizePhoneForDisplay(detail.userPrivate.phone.orEmpty())
                    val studentId = detail.userPrivate.studentId.orEmpty()
                    val isEmpty = fullName.isBlank() && detail.email.isBlank()

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isEmpty = isEmpty,
                            initialFullName = fullName,
                            initialPhone = phone,
                            initialStudentId = studentId,
                            currentAvatarPath = detail.profile.avatarPath,
                            currentAvatarUrl = detail.avatarUrl,
                            email = detail.email,
                            fullName = fullName,
                            phone = phone,
                            studentId = studentId,
                            selectedAvatarUri = null,
                            newAvatarBytes = null,
                            fullNameError = null,
                            phoneError = null,
                            studentIdError = null,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { e ->
                    Log.e("temuin", "Gagal muat Ubah Profil: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = context.getString(R.string.error_load_failed)
                        )
                    }
                }
            )
        }
    }

    fun onFullNameChange(value: String) {
        val error = when {
            value.isBlank() -> context.getString(R.string.edit_profile_error_name_empty)
            value.trim().length > 100 -> context.getString(R.string.edit_profile_error_name_too_long)
            else -> null
        }
        _uiState.update {
            it.copy(
                fullName = value,
                fullNameError = error
            )
        }
    }

    fun onPhoneChange(value: String) {
        val cleanPhone = stripPhonePrefix(value)
        val error = if (cleanPhone.isNotEmpty()) {
            if (!cleanPhone.matches(Regex("""^[0-9]{8,14}$"""))) {
                context.getString(R.string.edit_profile_error_phone_invalid)
            } else {
                null
            }
        } else {
            null
        }
        _uiState.update {
            it.copy(
                phone = value,
                phoneError = error
            )
        }
    }

    fun onStudentIdChange(value: String) {
        val trimmed = value.trim()
        val error = when {
            trimmed.length > 30 -> context.getString(R.string.edit_profile_error_student_id_too_long)
            trimmed.isNotEmpty() && !trimmed.matches(Regex("""^[A-Za-z0-9.\-\/ ]*$""")) ->
                context.getString(R.string.edit_profile_error_student_id_invalid)
            else -> null
        }
        _uiState.update {
            it.copy(
                studentId = value,
                studentIdError = error
            )
        }
    }

    fun onAvatarSelected(uri: Uri?) {
        if (uri == null) return
        viewModelScope.launch {
            val bytes = ImageCompressor.compressFromUri(context, uri)
            if (bytes != null) {
                _uiState.update {
                    it.copy(
                        selectedAvatarUri = uri,
                        newAvatarBytes = bytes,
                        errorMessage = null
                    )
                }
            } else {
                Log.e("EditProfileViewModel", "Kompres avatar gagal")
                _uiState.update {
                    it.copy(errorMessage = context.getString(R.string.error_upload_photo))
                }
            }
        }
    }

    fun saveProfile() {
        val state = _uiState.value
        if (!state.canSave) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }

            // 1. Unggah avatar baru jika ada
            var newAvatarPath: String? = null
            if (state.newAvatarBytes != null) {
                val uploadResult = profileRepository.uploadAvatar(state.newAvatarBytes)
                if (uploadResult.isFailure) {
                    val throwable = uploadResult.exceptionOrNull()
                    Log.e("EditProfileViewModel", "Unggah avatar gagal: ${throwable?.javaClass?.simpleName}")
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = context.getString(R.string.error_upload_photo)
                        )
                    }
                    return@launch
                }
                newAvatarPath = uploadResult.getOrNull()
            }

            // 2. Simpan pembaruan ke database
            val normalizedLocalPhone = normalizePhoneForDisplay(state.phone)
            val phoneToSave = formatPhoneForStorage(normalizedLocalPhone)
            val updateResult = profileRepository.updateProfile(
                fullName = state.fullName.trim(),
                avatarPath = newAvatarPath,
                phone = phoneToSave,
                studentId = state.studentId.trim().ifBlank { null }
            )

            updateResult.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            isSaveSuccess = true,
                            initialFullName = state.fullName.trim(),
                            initialPhone = normalizedLocalPhone,
                            phone = normalizedLocalPhone,
                            initialStudentId = state.studentId.trim(),
                            currentAvatarPath = newAvatarPath ?: state.currentAvatarPath,
                            newAvatarBytes = null
                        )
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = context.getString(R.string.edit_profile_error_save)
                        )
                    }
                }
            )
        }
    }

    fun onBackPressed(onConfirmExit: () -> Unit) {
        if (_uiState.value.hasChanges) {
            _uiState.update { it.copy(showDiscardDialog = true) }
        } else {
            onConfirmExit()
        }
    }

    fun dismissDiscardDialog() {
        _uiState.update { it.copy(showDiscardDialog = false) }
    }

    fun confirmDiscard(onConfirmExit: () -> Unit) {
        _uiState.update { it.copy(showDiscardDialog = false) }
        onConfirmExit()
    }

    fun onSaveSuccessHandled() {
        _uiState.update { it.copy(isSaveSuccess = false) }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun normalizePhoneForDisplay(raw: String): String {
        val trimmed = raw.trim()
        return when {
            trimmed.startsWith("+62") -> trimmed.removePrefix("+62").trimStart()
            trimmed.startsWith("62") && trimmed.length > 9 -> trimmed.removePrefix("62").trimStart()
            trimmed.startsWith("0") -> trimmed.removePrefix("0").trimStart()
            else -> trimmed
        }
    }

    private fun stripPhonePrefix(raw: String): String {
        val noSeparators = raw.trim().replace(" ", "").replace("-", "")
        return when {
            noSeparators.startsWith("+62") -> noSeparators.removePrefix("+62")
            noSeparators.startsWith("62") && noSeparators.length > 9 -> noSeparators.removePrefix("62")
            noSeparators.startsWith("0") -> noSeparators.removePrefix("0")
            else -> noSeparators
        }
    }

    private fun formatPhoneForStorage(displayPhone: String): String? {
        val digits = stripPhonePrefix(displayPhone)
        return if (digits.isBlank()) null else "+62$digits"
    }
}
