package id.temuin.app.ui.profile

import android.net.Uri
import id.temuin.app.data.repository.IdentityVerificationDetail
import id.temuin.app.data.repository.VerificationStatus

data class IdentityVerificationUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isEmpty: Boolean = false,
    val errorMessage: String? = null,
    val detail: IdentityVerificationDetail? = null,
    val selectedFilterDocType: String? = null,

    // Lembar Unggah / Pembaruan Dokumen
    val showUploadSheet: Boolean = false,
    val isUploading: Boolean = false,
    val uploadError: String? = null,
    val uploadSuccessMessage: String? = null,
    val selectedDocType: String = "ktp",
    val selectedDocUri: Uri? = null,
    val compressedDocBytes: ByteArray? = null,
    val selectedSelfieUri: Uri? = null,
    val compressedSelfieBytes: ByteArray? = null,

    // Dialog Bantuan & Edukasi Keamanan
    val showHelpDialog: Boolean = false
) {
    val status: VerificationStatus
        get() = detail?.status ?: VerificationStatus.BELUM

    val canSubmit: Boolean
        get() = compressedDocBytes != null && !isUploading

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as IdentityVerificationUiState

        if (isLoading != other.isLoading) return false
        if (isRefreshing != other.isRefreshing) return false
        if (isEmpty != other.isEmpty) return false
        if (errorMessage != other.errorMessage) return false
        if (detail != other.detail) return false
        if (selectedFilterDocType != other.selectedFilterDocType) return false
        if (showUploadSheet != other.showUploadSheet) return false
        if (isUploading != other.isUploading) return false
        if (uploadError != other.uploadError) return false
        if (uploadSuccessMessage != other.uploadSuccessMessage) return false
        if (selectedDocType != other.selectedDocType) return false
        if (selectedDocUri != other.selectedDocUri) return false
        if (selectedSelfieUri != other.selectedSelfieUri) return false
        if (showHelpDialog != other.showHelpDialog) return false

        if (compressedDocBytes != null) {
            if (other.compressedDocBytes == null) return false
            if (!compressedDocBytes.contentEquals(other.compressedDocBytes)) return false
        } else if (other.compressedDocBytes != null) return false

        if (compressedSelfieBytes != null) {
            if (other.compressedSelfieBytes == null) return false
            if (!compressedSelfieBytes.contentEquals(other.compressedSelfieBytes)) return false
        } else if (other.compressedSelfieBytes != null) return false

        return true
    }

    override fun hashCode(): Int {
        var result = isLoading.hashCode()
        result = 31 * result + isRefreshing.hashCode()
        result = 31 * result + isEmpty.hashCode()
        result = 31 * result + (errorMessage?.hashCode() ?: 0)
        result = 31 * result + (detail?.hashCode() ?: 0)
        result = 31 * result + (selectedFilterDocType?.hashCode() ?: 0)
        result = 31 * result + showUploadSheet.hashCode()
        result = 31 * result + isUploading.hashCode()
        result = 31 * result + (uploadError?.hashCode() ?: 0)
        result = 31 * result + (uploadSuccessMessage?.hashCode() ?: 0)
        result = 31 * result + selectedDocType.hashCode()
        result = 31 * result + (selectedDocUri?.hashCode() ?: 0)
        result = 31 * result + (selectedSelfieUri?.hashCode() ?: 0)
        result = 31 * result + showHelpDialog.hashCode()
        result = 31 * result + (compressedDocBytes?.contentHashCode() ?: 0)
        result = 31 * result + (compressedSelfieBytes?.contentHashCode() ?: 0)
        return result
    }
}
