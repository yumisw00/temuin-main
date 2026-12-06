package id.temuin.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Conversation(
    @SerialName("id") val id: String,
    @SerialName("claim_id") val claimId: String,
    @SerialName("report_id") val reportId: String,
    @SerialName("reporter_id") val reporterId: String,
    @SerialName("claimant_id") val claimantId: String,
    @SerialName("status") val status: String = "active", // 'active', 'archived'
    @SerialName("meeting_name") val meetingName: String? = null,
    @SerialName("meeting_lat") val meetingLat: Double? = null,
    @SerialName("meeting_lng") val meetingLng: Double? = null,
    @SerialName("meeting_at") val meetingAt: String? = null,
    @SerialName("last_message_at") val lastMessageAt: String? = null,
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("updated_at") val updatedAt: String = ""
)
