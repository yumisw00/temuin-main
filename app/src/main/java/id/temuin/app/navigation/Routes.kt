package id.temuin.app.navigation

import kotlinx.serialization.Serializable

sealed interface Route {
    @Serializable
    data object Splash : Route

    @Serializable
    data object Login : Route

    @Serializable
    data object Register : Route

    @Serializable
    data class OtpRegister(val target: String) : Route

    @Serializable
    data object ForgotPassword : Route

    @Serializable
    data class OtpRecovery(val target: String) : Route

    @Serializable
    data object NewPassword : Route

    @Serializable
    data object PermissionLocation : Route

    @Serializable
    data object PermissionCamera : Route

    @Serializable
    data object PermissionNotification : Route

    @Serializable
    data object NoConnection : Route

    // Tahap 3: Kerangka utama & Jelajah
    @Serializable
    data object Home : Route

    @Serializable
    data object Explore : Route

    @Serializable
    data object ExploreMap : Route

    @Serializable
    data class SearchResult(
        val query: String? = null,
        val categoryId: Int? = null,
        val categoryName: String? = null,
        val type: String? = null // 'all', 'lost', 'found'
    ) : Route

    @Serializable
    data class ItemDetail(val reportId: String) : Route

    @Serializable
    data class ComingSoon(val title: String) : Route

    // Tahap 4: Buat Laporan
    @Serializable
    data object ReportFlow : Route

    @Serializable
    data object ReportType : Route

    @Serializable
    data object ReportDetail : Route

    @Serializable
    data object ReportValidation : Route

    @Serializable
    data object PickLocation : Route

    @Serializable
    data class ReportSuccess(val reportId: String) : Route

    // Tahap 5: Klaim, Kelola Laporan, QR
    @Serializable
    data class SubmitClaim(val reportId: String) : Route

    @Serializable
    data class ClaimStatus(val claimId: String) : Route

    @Serializable
    data class ManageReport(val reportId: String) : Route

    @Serializable
    data class IncomingClaims(val reportId: String) : Route

    @Serializable
    data class ScanQr(val claimId: String) : Route

    // Tahap 6: Chat
    @Serializable
    data object ConversationList : Route

    @Serializable
    data class ChatRoom(val conversationId: String) : Route

    @Serializable
    data class UserProfile(val userId: String) : Route

    @Serializable
    data class ReportUser(val userId: String, val conversationId: String? = null) : Route

    // Tahap 7: Profil
    @Serializable
    data object Profile : Route

    @Serializable
    data object EditProfile : Route

    @Serializable
    data object IdentityVerification : Route

    @Serializable
    data object SecurityPrivacy : Route

    @Serializable
    data class ActivityHistory(val initialTab: Int = 0) : Route

    @Serializable
    data object Notifications : Route
}
