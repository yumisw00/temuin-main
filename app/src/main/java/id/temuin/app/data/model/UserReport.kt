package id.temuin.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserReport(
    @SerialName("id") val id: String = "",
    @SerialName("reporter_id") val reporterId: String,
    @SerialName("reported_id") val reportedId: String,
    @SerialName("conversation_id") val conversationId: String? = null,
    @SerialName("reason") val reason: String,
    @SerialName("details") val details: String? = null,
    @SerialName("status") val status: String = "open", // 'open', 'reviewed', 'dismissed'
    @SerialName("created_at") val createdAt: String = ""
)
