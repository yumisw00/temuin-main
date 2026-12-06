package id.temuin.app.data.repository

import id.temuin.app.data.model.IdentityVerification
import id.temuin.app.data.model.Profile
import id.temuin.app.data.model.UserPrivate

enum class VerificationStatus {
    BELUM,
    MENUNGGU,
    DIVERIFIKASI,
    DITOLAK
}

data class IdentityVerificationDetail(
    val verification: IdentityVerification?,
    val profile: Profile,
    val userPrivate: UserPrivate,
    val status: VerificationStatus,
    val docSignedUrl: String?,
    val selfieSignedUrl: String?,
    val validUntilDate: String?,
    val lastUpdatedDate: String?
)

interface IdentityVerificationRepository {
    suspend fun getIdentityVerificationDetail(): Result<IdentityVerificationDetail>
    suspend fun uploadIdentityDocument(bytes: ByteArray, fileExtension: String = "jpg"): Result<String>
    suspend fun uploadSelfieDocument(bytes: ByteArray, fileExtension: String = "jpg"): Result<String>
    suspend fun submitVerification(
        docType: String,
        docPath: String,
        selfiePath: String?
    ): Result<IdentityVerification>
}
