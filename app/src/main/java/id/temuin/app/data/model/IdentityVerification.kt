package id.temuin.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class IdentityVerification(
    @SerialName("id")
    val id: String = "",
    @SerialName("user_id")
    val userId: String = "",
    @SerialName("doc_type")
    val docType: String = "",
    @SerialName("doc_path")
    val docPath: String = "",
    @SerialName("selfie_path")
    val selfiePath: String? = null,
    @SerialName("status")
    val status: String = "pending",
    @SerialName("reject_reason")
    val rejectReason: String? = null,
    @SerialName("reviewed_at")
    val reviewedAt: String? = null,
    @SerialName("created_at")
    val createdAt: String = ""
)

@Serializable
data class IdentityVerificationInsertDto(
    @SerialName("user_id")
    val userId: String,
    @SerialName("doc_type")
    val docType: String,
    @SerialName("doc_path")
    val docPath: String,
    @SerialName("selfie_path")
    val selfiePath: String? = null
)
