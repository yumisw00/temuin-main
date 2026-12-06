package id.temuin.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Handover(
    @SerialName("id") val id: String,
    @SerialName("claim_id") val claimId: String,
    @SerialName("qr_expires_at") val qrExpiresAt: String? = null,
    @SerialName("status") val status: String = "pending", // pending, completed, expired
    @SerialName("scanned_by") val scannedBy: String? = null,
    @SerialName("completed_at") val completedAt: String? = null,
    @SerialName("created_at") val createdAt: String = ""
)

@Serializable
data class HandoverTokenResult(
    @SerialName("token") val token: String,
    @SerialName("expires_at") val expiresAt: String
)
