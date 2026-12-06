package id.temuin.app.data.remote

import id.temuin.app.data.model.Category
import id.temuin.app.data.model.Claim
import id.temuin.app.data.model.Conversation
import id.temuin.app.data.model.Handover
import id.temuin.app.data.model.Message
import id.temuin.app.data.model.Profile
import id.temuin.app.data.model.Report
import id.temuin.app.data.model.ReportPhoto
import id.temuin.app.data.model.Review
import id.temuin.app.data.model.UserBlock
import id.temuin.app.data.model.UserReport
import id.temuin.app.data.repository.ChatRepository
import id.temuin.app.data.repository.ConversationDetail
import id.temuin.app.data.repository.ConversationItem
import id.temuin.app.data.repository.MessageItem
import id.temuin.app.data.repository.UserProfileData
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.postgrest.query.filter.FilterOperator
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.decodeRecord
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.storage.Storage
import android.util.Log
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.Instant
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.hours

@Serializable
private data class InsertMessageWithIdDto(
    @SerialName("id") val id: String,
    @SerialName("conversation_id") val conversationId: String,
    @SerialName("sender_id") val senderId: String,
    @SerialName("kind") val kind: String,
    @SerialName("body") val body: String?,
    @SerialName("media_path") val mediaPath: String?
)

@Serializable
private data class InsertMessageNoIdDto(
    @SerialName("conversation_id") val conversationId: String,
    @SerialName("sender_id") val senderId: String,
    @SerialName("kind") val kind: String,
    @SerialName("body") val body: String?,
    @SerialName("media_path") val mediaPath: String?
)

@Serializable
private data class ChatIdOnlyDto(
    @SerialName("id") val id: String = ""
)

@Serializable
private data class ReportNestedDto(
    @SerialName("id") val id: String,
    @SerialName("reporter_id") val reporterId: String,
    @SerialName("type") val type: String,
    @SerialName("category_id") val categoryId: Int,
    @SerialName("title") val title: String,
    @SerialName("description") val description: String? = null,
    @SerialName("location_name") val locationName: String,
    @SerialName("lat") val lat: Double? = null,
    @SerialName("lng") val lng: Double? = null,
    @SerialName("event_at") val eventAt: String = "",
    @SerialName("custody_note") val custodyNote: String? = null,
    @SerialName("status") val status: String = "active",
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("updated_at") val updatedAt: String = "",
    @SerialName("categories") val category: Category? = null,
    @SerialName("report_photos") val photos: List<ReportPhoto> = emptyList()
)

@Serializable
private data class ClaimWithHandoverDto(
    @SerialName("id") val id: String,
    @SerialName("report_id") val reportId: String,
    @SerialName("claimant_id") val claimantId: String,
    @SerialName("message") val message: String? = null,
    @SerialName("status") val status: String = "pending",
    @SerialName("rejection_reason") val rejectionReason: String? = null,
    @SerialName("decided_at") val decidedAt: String? = null,
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("updated_at") val updatedAt: String = "",
    @SerialName("handovers") val handover: Handover? = null
)

@Serializable
private data class ConversationDetailDto(
    @SerialName("id") val id: String,
    @SerialName("claim_id") val claimId: String,
    @SerialName("report_id") val reportId: String,
    @SerialName("reporter_id") val reporterId: String,
    @SerialName("claimant_id") val claimantId: String,
    @SerialName("status") val status: String = "active",
    @SerialName("meeting_name") val meetingName: String? = null,
    @SerialName("meeting_lat") val meetingLat: Double? = null,
    @SerialName("meeting_lng") val meetingLng: Double? = null,
    @SerialName("meeting_at") val meetingAt: String? = null,
    @SerialName("last_message_at") val lastMessageAt: String? = null,
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("updated_at") val updatedAt: String = "",
    @SerialName("reporter") val reporter: Profile? = null,
    @SerialName("claimant") val claimant: Profile? = null,
    @SerialName("reports") val report: ReportNestedDto? = null,
    @SerialName("claims") val claim: ClaimWithHandoverDto? = null
)

@Singleton
class ChatRepositoryImpl @Inject constructor(
    private val postgrest: Postgrest,
    private val storage: Storage,
    private val auth: Auth,
    private val realtime: Realtime
) : ChatRepository {

    private fun requireUserId(): String {
        return auth.currentUserOrNull()?.id
            ?: auth.currentSessionOrNull()?.user?.id
            ?: throw IllegalStateException("User not authenticated")
    }

    override suspend fun getConversations(): Result<List<ConversationItem>> {
        return runCatching {
            val currentUserId = requireUserId()

            val selectColumns = Columns.raw(
                "id, claim_id, report_id, reporter_id, claimant_id, status, meeting_name, meeting_lat, meeting_lng, meeting_at, last_message_at, created_at, updated_at, " +
                "reporter:profiles!reporter_id(id, full_name, avatar_path, is_identity_verified, rating_avg, rating_count, created_at, updated_at), " +
                "claimant:profiles!claimant_id(id, full_name, avatar_path, is_identity_verified, rating_avg, rating_count, created_at, updated_at), " +
                "reports(id, reporter_id, type, category_id, title, description, location_name, lat, lng, event_at, custody_note, status, created_at, updated_at, " +
                "categories(id, slug, name, icon), " +
                "report_photos(id, report_id, storage_path, sort_order)), " +
                "claims(id, report_id, claimant_id, message, status, rejection_reason, decided_at, created_at, updated_at)"
            )

            val dtoList = postgrest.from("conversations")
                .select(selectColumns) {
                    order("last_message_at", Order.DESCENDING, nullsFirst = false)
                }
                .decodeList<ConversationDetailDto>()

            if (dtoList.isEmpty()) return@runCatching emptyList()

            val conversationIds = dtoList.map { it.id }

            // Ambil pesan terakhir & unread untuk tiap percakapan
            val allMessages = try {
                postgrest.from("messages")
                    .select {
                        filter {
                            isIn("conversation_id", conversationIds)
                        }
                        order("created_at", Order.DESCENDING)
                    }
                    .decodeList<Message>()
            } catch (e: Exception) {
                Log.e("temuin", "Gagal muat Daftar Chat (pesan): ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                emptyList()
            }

            val messagesByConv = allMessages.groupBy { it.conversationId }

            dtoList.mapNotNull { dto ->
                val otherUser = if (dto.reporterId == currentUserId) {
                    dto.claimant
                } else {
                    dto.reporter
                } ?: Profile(id = if (dto.reporterId == currentUserId) dto.claimantId else dto.reporterId)

                val otherUserAvatarUrl = otherUser.avatarPath?.let {
                    storage.from("avatars").publicUrl(it)
                }

                val report = dto.report?.let { r ->
                    Report(
                        id = r.id,
                        reporterId = r.reporterId,
                        type = r.type,
                        categoryId = r.categoryId,
                        title = r.title,
                        description = r.description,
                        locationName = r.locationName,
                        lat = r.lat,
                        lng = r.lng,
                        eventAt = r.eventAt,
                        custodyNote = r.custodyNote,
                        status = r.status,
                        createdAt = r.createdAt,
                        updatedAt = r.updatedAt
                    )
                } ?: return@mapNotNull null

                val role = if (dto.reporterId == otherUser.id) {
                    if (report.type == "found") "Penemu" else "Pemilik"
                } else {
                    if (report.type == "found") "Pemilik" else "Penemu"
                }

                val sortedPhotos = dto.report.photos.sortedBy { it.sortOrder }
                val reportThumbnailUrl = sortedPhotos.firstOrNull()?.storagePath?.let {
                    storage.from("report-photos").publicUrl(it)
                }

                val convMessages = messagesByConv[dto.id].orEmpty()
                val lastMessage = convMessages.firstOrNull()
                val unreadCount = convMessages.count { it.senderId != currentUserId && it.readAt == null }

                val conversation = Conversation(
                    id = dto.id,
                    claimId = dto.claimId,
                    reportId = dto.reportId,
                    reporterId = dto.reporterId,
                    claimantId = dto.claimantId,
                    status = dto.status,
                    meetingName = dto.meetingName,
                    meetingLat = dto.meetingLat,
                    meetingLng = dto.meetingLng,
                    meetingAt = dto.meetingAt,
                    lastMessageAt = dto.lastMessageAt,
                    createdAt = dto.createdAt,
                    updatedAt = dto.updatedAt
                )

                ConversationItem(
                    conversation = conversation,
                    otherUser = otherUser,
                    otherUserAvatarUrl = otherUserAvatarUrl,
                    otherUserRole = role,
                    report = report,
                    reportThumbnailUrl = reportThumbnailUrl,
                    lastMessage = lastMessage,
                    unreadCount = unreadCount,
                    claimStatus = dto.claim?.status ?: "approved"
                )
            }
        }.onFailure { e ->
            Log.e("temuin", "Gagal muat Daftar Chat: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
        }
    }

    override suspend fun getConversationDetail(conversationId: String): Result<ConversationDetail> {
        return runCatching {
            val currentUserId = requireUserId()

            val selectColumns = Columns.raw(
                "id, claim_id, report_id, reporter_id, claimant_id, status, meeting_name, meeting_lat, meeting_lng, meeting_at, last_message_at, created_at, updated_at, " +
                "reporter:profiles!reporter_id(id, full_name, avatar_path, is_identity_verified, rating_avg, rating_count, created_at, updated_at), " +
                "claimant:profiles!claimant_id(id, full_name, avatar_path, is_identity_verified, rating_avg, rating_count, created_at, updated_at), " +
                "reports(id, reporter_id, type, category_id, title, description, location_name, lat, lng, event_at, custody_note, status, created_at, updated_at, " +
                "categories(id, slug, name, icon), " +
                "report_photos(id, report_id, storage_path, sort_order)), " +
                "claims(id, report_id, claimant_id, message, status, rejection_reason, decided_at, created_at, updated_at, " +
                "handovers(id, claim_id, status, qr_expires_at, scanned_by, completed_at, created_at))"
            )

            val dto = postgrest.from("conversations")
                .select(selectColumns) {
                    filter { eq("id", conversationId) }
                    limit(1)
                }
                .decodeList<ConversationDetailDto>()
                .firstOrNull()
                ?: throw NoSuchElementException("conversation_not_found")

            val otherUser = if (dto.reporterId == currentUserId) {
                dto.claimant
            } else {
                dto.reporter
            } ?: Profile(id = if (dto.reporterId == currentUserId) dto.claimantId else dto.reporterId)

            val otherUserAvatarUrl = otherUser.avatarPath?.let {
                storage.from("avatars").publicUrl(it)
            }

            val reportDto = dto.report ?: throw IllegalStateException("Report not found for conversation")
            val report = Report(
                id = reportDto.id,
                reporterId = reportDto.reporterId,
                type = reportDto.type,
                categoryId = reportDto.categoryId,
                title = reportDto.title,
                description = reportDto.description,
                locationName = reportDto.locationName,
                lat = reportDto.lat,
                lng = reportDto.lng,
                eventAt = reportDto.eventAt,
                custodyNote = reportDto.custodyNote,
                status = reportDto.status,
                createdAt = reportDto.createdAt,
                updatedAt = reportDto.updatedAt
            )

            val role = if (dto.reporterId == otherUser.id) {
                if (report.type == "found") "Penemu" else "Pemilik"
            } else {
                if (report.type == "found") "Pemilik" else "Penemu"
            }

            val sortedPhotos = reportDto.photos.sortedBy { it.sortOrder }
            val reportThumbnailUrl = sortedPhotos.firstOrNull()?.storagePath?.let {
                storage.from("report-photos").publicUrl(it)
            }

            val claim = dto.claim?.let { c ->
                Claim(
                    id = c.id,
                    reportId = c.reportId,
                    claimantId = c.claimantId,
                    message = c.message,
                    status = c.status,
                    rejectionReason = c.rejectionReason,
                    decidedAt = c.decidedAt,
                    createdAt = c.createdAt,
                    updatedAt = c.updatedAt
                )
            }

            val handover = dto.claim?.handover

            // Ambil ulasan jika serah terima selesai
            val review = try {
                postgrest.from("reviews")
                    .select {
                        filter {
                            eq("claim_id", dto.claimId)
                        }
                    }
                    .decodeList<Review>()
                    .firstOrNull { it.reviewerId == currentUserId || it.revieweeId == currentUserId }
            } catch (e: Exception) {
                Log.e("temuin", "Gagal muat Ruang Chat (ulasan): ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                null
            }

            // Periksa apakah saya memblokir pengguna ini
            val isBlockedByMe = try {
                val blocks = postgrest.from("user_blocks")
                    .select {
                        filter {
                            eq("blocker_id", currentUserId)
                            eq("blocked_id", otherUser.id)
                        }
                    }
                    .decodeList<UserBlock>()
                blocks.isNotEmpty()
            } catch (e: Exception) {
                Log.e("temuin", "Gagal muat Ruang Chat (blokir): ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                false
            }

            val conversation = Conversation(
                id = dto.id,
                claimId = dto.claimId,
                reportId = dto.reportId,
                reporterId = dto.reporterId,
                claimantId = dto.claimantId,
                status = dto.status,
                meetingName = dto.meetingName,
                meetingLat = dto.meetingLat,
                meetingLng = dto.meetingLng,
                meetingAt = dto.meetingAt,
                lastMessageAt = dto.lastMessageAt,
                createdAt = dto.createdAt,
                updatedAt = dto.updatedAt
            )

            ConversationDetail(
                conversation = conversation,
                otherUser = otherUser,
                otherUserAvatarUrl = otherUserAvatarUrl,
                otherUserRole = role,
                report = report,
                reportCategoryName = reportDto.category?.name,
                reportThumbnailUrl = reportThumbnailUrl,
                claim = claim,
                handover = handover,
                review = review,
                isBlockedByMe = isBlockedByMe,
                currentUserId = currentUserId
            )
        }.onFailure { e ->
            Log.e("temuin", "Gagal muat Ruang Chat: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
        }
    }

    override suspend fun getMessages(conversationId: String): Result<List<MessageItem>> {
        return runCatching {
            val currentUserId = requireUserId()

            val messages = postgrest.from("messages")
                .select {
                    filter {
                        eq("conversation_id", conversationId)
                    }
                    order("created_at", Order.ASCENDING)
                }
                .decodeList<Message>()

            messages.map { msg ->
                val mediaUrl = msg.mediaPath?.let { path ->
                    try {
                        storage.from("chat-media").createSignedUrl(path, 2.hours)
                    } catch (_: Exception) {
                        null
                    }
                }
                MessageItem(
                    message = msg,
                    mediaUrl = mediaUrl,
                    isFromMe = (msg.senderId == currentUserId),
                    isDelivered = true
                )
            }
        }.onFailure { e ->
            Log.e("temuin", "Gagal muat Pesan Chat: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
        }
    }

    override fun subscribeMessages(conversationId: String): Flow<MessageItem> = callbackFlow {
        val currentUserId = auth.currentUserOrNull()?.id ?: auth.currentSessionOrNull()?.user?.id.orEmpty()
        val channelName = "messages-$conversationId"
        val channel = realtime.channel(channelName)

        val changeFlow = channel.postgresChangeFlow<PostgresAction.Insert>(schema = "public") {
            table = "messages"
            filter("conversation_id", FilterOperator.EQ, conversationId)
        }

        val job = launch {
            changeFlow.collect { action ->
                try {
                    val message = action.decodeRecord<Message>()
                    val mediaUrl = message.mediaPath?.let { path ->
                        try {
                            storage.from("chat-media").createSignedUrl(path, 2.hours)
                        } catch (_: Exception) {
                            null
                        }
                    }
                    trySend(
                        MessageItem(
                            message = message,
                            mediaUrl = mediaUrl,
                            isFromMe = (message.senderId == currentUserId),
                            isDelivered = true
                        )
                    )
                } catch (e: Exception) {
                    Log.e("temuin", "Gagal muat Realtime Pesan: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                }
            }
        }

        try {
            channel.subscribe(blockUntilSubscribed = false)
        } catch (e: Exception) {
            Log.e("temuin", "Gagal muat Langganan Chat: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
        }

        awaitClose {
            job.cancel()
            launch {
                try {
                    channel.unsubscribe()
                    realtime.removeChannel(channel)
                } catch (_: Exception) {
                    // Abaikan galat unsubscribe
                }
            }
        }
    }

    override suspend fun sendMessage(
        conversationId: String,
        body: String?,
        mediaPath: String?,
        clientTempId: String?
    ): Result<MessageItem> {
        return runCatching {
            val currentUserId = requireUserId()
            val kind = if (mediaPath != null) "image" else "text"
            val messageId = clientTempId ?: UUID.randomUUID().toString()

            val inserted = try {
                postgrest.from("messages")
                    .insert(
                        InsertMessageWithIdDto(
                            id = messageId,
                            conversationId = conversationId,
                            senderId = currentUserId,
                            kind = kind,
                            body = body,
                            mediaPath = mediaPath
                        )
                    ) {
                        select()
                    }
                    .decodeList<Message>()
                    .first()
            } catch (e: Exception) {
                // Cadangan bila grant DB membatasi kolom id
                postgrest.from("messages")
                    .insert(
                        InsertMessageNoIdDto(
                            conversationId = conversationId,
                            senderId = currentUserId,
                            kind = kind,
                            body = body,
                            mediaPath = mediaPath
                        )
                    ) {
                        select()
                    }
                    .decodeList<Message>()
                    .first()
            }

            val mediaUrl = inserted.mediaPath?.let { path ->
                try {
                    storage.from("chat-media").createSignedUrl(path, 2.hours)
                } catch (_: Exception) {
                    null
                }
            }

            MessageItem(
                message = inserted,
                mediaUrl = mediaUrl,
                isFromMe = true,
                isDelivered = true
            )
        }
    }

    override suspend fun uploadChatMedia(
        conversationId: String,
        bytes: ByteArray,
        fileName: String
    ): Result<String> {
        return runCatching {
            val currentUserId = requireUserId()
            val path = "$conversationId/$currentUserId/$fileName"
            try {
                storage.from("chat-media").upload(path, bytes)
                path
            } catch (e: Exception) {
                Log.e("ChatRepository", "Unggah media chat gagal: ${e.javaClass.simpleName}")
                throw PhotoUploadException()
            }
        }
    }

    override suspend fun markConversationAsRead(conversationId: String): Result<Unit> {
        return runCatching {
            val currentUserId = requireUserId()
            val nowStr = Instant.now().toString()
            postgrest.from("messages")
                .update(
                    buildJsonObject {
                        put("read_at", nowStr)
                    }
                ) {
                    filter {
                        eq("conversation_id", conversationId)
                        neq("sender_id", currentUserId)
                        exact("read_at", null)
                    }
                }
        }
    }

    override suspend fun markAllConversationsAsRead(): Result<Unit> {
        return runCatching {
            val currentUserId = requireUserId()
            val nowStr = Instant.now().toString()
            postgrest.from("messages")
                .update(
                    buildJsonObject {
                        put("read_at", nowStr)
                    }
                ) {
                    filter {
                        neq("sender_id", currentUserId)
                        exact("read_at", null)
                    }
                }
        }
    }

    override suspend fun getUserProfile(userId: String): Result<UserProfileData> {
        return runCatching {
            val currentUserId = requireUserId()

            // 1. Profil pengguna
            val profile = postgrest.from("profiles")
                .select {
                    filter { eq("id", userId) }
                    limit(1)
                }
                .decodeList<Profile>()
                .firstOrNull()
                ?: throw NoSuchElementException("profile_not_found")

            val avatarUrl = profile.avatarPath?.let {
                storage.from("avatars").publicUrl(it)
            }

            // 2. Jumlah laporan dibuat
            val reports = try {
                postgrest.from("reports")
                    .select(Columns.raw("id")) {
                        filter {
                            eq("reporter_id", userId)
                            neq("status", "hidden")
                        }
                    }
                    .decodeList<ChatIdOnlyDto>()
            } catch (e: Exception) {
                Log.e("temuin", "Gagal muat Profil Pengguna (laporan): ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                emptyList()
            }

            // 3. Jumlah klaim sukses
            val claimsCount = try {
                val claims = postgrest.from("claims")
                    .select(Columns.raw("id")) {
                        filter {
                            eq("claimant_id", userId)
                            eq("status", "completed")
                        }
                    }
                    .decodeList<ChatIdOnlyDto>()
                claims.size
            } catch (e: Exception) {
                Log.e("temuin", "Gagal muat Profil Pengguna (klaim): ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                0
            }

            // 4. Ulasan untuk pengguna ini
            val reviews = try {
                postgrest.from("reviews")
                    .select {
                        filter { eq("reviewee_id", userId) }
                        order("created_at", Order.DESCENDING)
                    }
                    .decodeList<Review>()
            } catch (e: Exception) {
                Log.e("temuin", "Gagal muat Profil Pengguna (ulasan): ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                emptyList()
            }

            val distribution = (1..5).associateWith { star ->
                reviews.count { it.rating == star }
            }

            // 5. Cek apakah pengguna diblokir
            val isBlocked = try {
                val blocks = postgrest.from("user_blocks")
                    .select {
                        filter {
                            eq("blocker_id", currentUserId)
                            eq("blocked_id", userId)
                        }
                    }
                    .decodeList<UserBlock>()
                blocks.isNotEmpty()
            } catch (e: Exception) {
                Log.e("temuin", "Gagal muat Profil Pengguna (blokir): ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                false
            }

            UserProfileData(
                profile = profile,
                avatarUrl = avatarUrl,
                reportsCount = reports.size,
                completedClaimsCount = claimsCount,
                reviews = reviews,
                ratingDistribution = distribution,
                isBlocked = isBlocked
            )
        }.onFailure { e ->
            Log.e("temuin", "Gagal muat Profil Pengguna: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
        }
    }

    override suspend fun blockUser(userId: String): Result<Unit> {
        return runCatching {
            val currentUserId = requireUserId()
            try {
                postgrest.from("user_blocks").insert(
                    UserBlock(blockerId = currentUserId, blockedId = userId)
                )
            } catch (e: Exception) {
                // Jika sudah ada blokir (duplicate key), anggap sukses
                val msg = e.message.orEmpty()
                if (!msg.contains("duplicate key") && !msg.contains("user_blocks_pkey")) {
                    throw e
                }
            }
        }
    }

    override suspend fun unblockUser(userId: String): Result<Unit> {
        return runCatching {
            val currentUserId = requireUserId()
            postgrest.from("user_blocks").delete {
                filter {
                    eq("blocker_id", currentUserId)
                    eq("blocked_id", userId)
                }
            }
        }
    }

    override suspend fun isUserBlocked(userId: String): Result<Boolean> {
        return runCatching {
            val currentUserId = requireUserId()
            val blocks = postgrest.from("user_blocks").select {
                filter {
                    eq("blocker_id", currentUserId)
                    eq("blocked_id", userId)
                }
            }.decodeList<UserBlock>()
            blocks.isNotEmpty()
        }
    }

    override suspend fun reportUser(
        reportedUserId: String,
        conversationId: String?,
        reason: String,
        details: String?
    ): Result<UserReport> {
        return runCatching {
            val currentUserId = requireUserId()
            postgrest.from("user_reports").insert(
                UserReport(
                    reporterId = currentUserId,
                    reportedId = reportedUserId,
                    conversationId = conversationId,
                    reason = reason.trim(),
                    details = details?.trim()?.ifBlank { null }
                )
            ) {
                select()
            }.decodeList<UserReport>().first()
        }
    }

    override suspend fun findConversationByReportId(reportId: String): Result<String?> {
        return runCatching {
            val currentUserId = requireUserId()
            val list = postgrest.from("conversations").select {
                filter {
                    eq("report_id", reportId)
                }
            }.decodeList<Conversation>()
            list.firstOrNull { it.reporterId == currentUserId || it.claimantId == currentUserId }?.id
        }.onFailure { e ->
            Log.e("temuin", "Gagal muat Percakapan Laporan: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
        }
    }
}
