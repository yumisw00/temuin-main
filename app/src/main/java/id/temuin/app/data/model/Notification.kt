package id.temuin.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

@Serializable
data class Notification(
    @SerialName("id") val id: String,
    @SerialName("user_id") val userId: String,
    @SerialName("type") val type: String, // claim_received, claim_approved, claim_rejected, handover_completed, system, ai_match, message
    @SerialName("title") val title: String,
    @SerialName("body") val body: String? = null,
    @SerialName("data") val data: JsonObject? = null,
    @SerialName("is_read") val isRead: Boolean = false,
    @SerialName("created_at") val createdAt: String = ""
) {
    val claimId: String?
        get() = data?.get("claim_id")?.jsonPrimitive?.contentOrNull

    val reportId: String?
        get() = data?.get("report_id")?.jsonPrimitive?.contentOrNull

    val conversationId: String?
        get() = data?.get("conversation_id")?.jsonPrimitive?.contentOrNull
}
