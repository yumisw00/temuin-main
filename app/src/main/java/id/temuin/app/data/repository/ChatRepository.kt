package id.temuin.app.data.repository

import id.temuin.app.data.model.Claim
import id.temuin.app.data.model.Conversation
import id.temuin.app.data.model.Handover
import id.temuin.app.data.model.Message
import id.temuin.app.data.model.Profile
import id.temuin.app.data.model.Report
import id.temuin.app.data.model.Review
import id.temuin.app.data.model.UserReport
import kotlinx.coroutines.flow.Flow

data class ConversationItem(
    val conversation: Conversation,
    val otherUser: Profile,
    val otherUserAvatarUrl: String?,
    val otherUserRole: String, // Penemu / Pemilik
    val report: Report,
    val reportThumbnailUrl: String?,
    val lastMessage: Message?,
    val unreadCount: Int,
    val claimStatus: String
)

data class ConversationDetail(
    val conversation: Conversation,
    val otherUser: Profile,
    val otherUserAvatarUrl: String?,
    val otherUserRole: String,
    val report: Report,
    val reportCategoryName: String?,
    val reportThumbnailUrl: String?,
    val claim: Claim?,
    val handover: Handover?,
    val review: Review?,
    val isBlockedByMe: Boolean,
    val currentUserId: String
)

data class MessageItem(
    val message: Message,
    val mediaUrl: String? = null,
    val isFromMe: Boolean = false,
    val isDelivered: Boolean = true
)

data class UserProfileData(
    val profile: Profile,
    val avatarUrl: String?,
    val reportsCount: Int,
    val completedClaimsCount: Int,
    val reviews: List<Review>,
    val ratingDistribution: Map<Int, Int>, // 5, 4, 3, 2, 1 -> count
    val isBlocked: Boolean
)

interface ChatRepository {
    suspend fun getConversations(): Result<List<ConversationItem>>
    suspend fun getConversationDetail(conversationId: String): Result<ConversationDetail>
    suspend fun getMessages(conversationId: String): Result<List<MessageItem>>
    fun subscribeMessages(conversationId: String): Flow<MessageItem>
    suspend fun sendMessage(
        conversationId: String,
        body: String?,
        mediaPath: String? = null,
        clientTempId: String? = null
    ): Result<MessageItem>
    suspend fun uploadChatMedia(conversationId: String, bytes: ByteArray, fileName: String): Result<String>
    suspend fun markConversationAsRead(conversationId: String): Result<Unit>
    suspend fun markAllConversationsAsRead(): Result<Unit>
    suspend fun getUserProfile(userId: String): Result<UserProfileData>
    suspend fun blockUser(userId: String): Result<Unit>
    suspend fun unblockUser(userId: String): Result<Unit>
    suspend fun isUserBlocked(userId: String): Result<Boolean>
    suspend fun reportUser(
        reportedUserId: String,
        conversationId: String?,
        reason: String,
        details: String?
    ): Result<UserReport>
    suspend fun findConversationByReportId(reportId: String): Result<String?>
}
