package id.temuin.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ClaimEvidence(
    @SerialName("id") val id: String,
    @SerialName("claim_id") val claimId: String,
    @SerialName("storage_path") val storagePath: String,
    @SerialName("created_at") val createdAt: String = ""
)
