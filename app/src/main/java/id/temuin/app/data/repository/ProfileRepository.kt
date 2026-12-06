package id.temuin.app.data.repository

import id.temuin.app.data.model.Profile
import id.temuin.app.data.model.UserPrivate

data class MyProfileData(
    val profile: Profile,
    val email: String,
    val avatarUrl: String?,
    val reportsCount: Int,
    val completedClaimsCount: Int,
    val memberSinceYear: String
)

data class UserProfileDetail(
    val profile: Profile,
    val userPrivate: UserPrivate,
    val email: String,
    val avatarUrl: String?
)

data class MyReportHistoryItem(
    val id: String,
    val title: String,
    val type: String, // 'lost' atau 'found'
    val status: String, // 'active', 'processing', 'completed', 'cancelled'
    val locationName: String,
    val custodyNote: String?,
    val createdAt: String,
    val primaryPhotoUrl: String?,
    val pendingClaimsCount: Int = 0
)

data class MyClaimHistoryItem(
    val id: String,
    val reportId: String,
    val status: String, // 'pending', 'approved', 'rejected', 'cancelled', 'completed'
    val createdAt: String,
    val reportTitle: String,
    val reportLocationName: String,
    val reportType: String,
    val primaryPhotoUrl: String?,
    val photosCount: Int = 0
)

data class MyReportsResult(
    val items: List<MyReportHistoryItem>,
    val totalCount: Int
)

data class MyClaimsResult(
    val items: List<MyClaimHistoryItem>,
    val totalCount: Int
)

interface ProfileRepository {
    suspend fun getMyProfile(): Result<MyProfileData>
    suspend fun getProfileDetail(): Result<UserProfileDetail>
    suspend fun uploadAvatar(bytes: ByteArray): Result<String>
    suspend fun updateProfile(
        fullName: String,
        avatarPath: String?,
        phone: String?,
        studentId: String?
    ): Result<Unit>
    suspend fun getMyReports(limit: Long = 10, offset: Long = 0): Result<MyReportsResult>
    suspend fun getMyClaims(limit: Long = 10, offset: Long = 0): Result<MyClaimsResult>
    suspend fun updateNotificationSettings(notifyPush: Boolean, notifyEmail: Boolean): Result<Unit>
}
