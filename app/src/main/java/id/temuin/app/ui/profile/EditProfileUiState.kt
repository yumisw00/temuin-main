package id.temuin.app.ui.profile

import android.net.Uri

data class EditProfileUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isSaveSuccess: Boolean = false,
    val errorMessage: String? = null,
    val isEmpty: Boolean = false,

    // Data awal dari database
    val initialFullName: String = "",
    val initialPhone: String = "",
    val initialStudentId: String = "",
    val currentAvatarPath: String? = null,
    val currentAvatarUrl: String? = null,
    val email: String = "",

    // Data isian pengguna
    val fullName: String = "",
    val phone: String = "",
    val studentId: String = "",
    val selectedAvatarUri: Uri? = null,
    val newAvatarBytes: ByteArray? = null,

    // Pesan kesalahan validasi lokal
    val fullNameError: String? = null,
    val phoneError: String? = null,
    val studentIdError: String? = null,

    // Dialog konfirmasi bila keluar dengan perubahan yang belum disimpan
    val showDiscardDialog: Boolean = false
) {
    /**
     * Memeriksa apakah terdapat perubahan pada data formulir dibandingkan data awal.
     */
    val hasChanges: Boolean
        get() {
            val nameChanged = fullName.trim() != initialFullName.trim()
            val phoneChanged = phone.trim() != initialPhone.trim()
            val studentIdChanged = studentId.trim() != initialStudentId.trim()
            val avatarChanged = newAvatarBytes != null
            return nameChanged || phoneChanged || studentIdChanged || avatarChanged
        }

    /**
     * Memeriksa apakah seluruh isian form valid sesuai aturan validasi.
     */
    val isFormValid: Boolean
        get() {
            val isNameValid = fullName.isNotBlank() && fullName.trim().length <= 100 && fullNameError == null
            val isPhoneValid = phoneError == null
            val isStudentIdValid = studentIdError == null
            return isNameValid && isPhoneValid && isStudentIdValid
        }

    /**
     * Tombol Simpan hanya aktif jika ada perubahan, form valid, dan tidak sedang dalam proses simpan/muat.
     */
    val canSave: Boolean
        get() = hasChanges && isFormValid && !isLoading && !isSaving
}
