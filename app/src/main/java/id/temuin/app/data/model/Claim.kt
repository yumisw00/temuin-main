package id.temuin.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Claim(
    @SerialName("id") val id: String,
    @SerialName("report_id") val reportId: String,
    @SerialName("claimant_id") val claimantId: String,
    @SerialName("message") val message: String? = null,
    @SerialName("status") val status: String = "pending", // pending, approved, rejected, cancelled, completed
    @SerialName("rejection_reason") val rejectionReason: String? = null,
    @SerialName("decided_at") val decidedAt: String? = null,
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("updated_at") val updatedAt: String = ""
)
