package id.temuin.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Profile(
    @SerialName("id")
    val id: String = "",
    @SerialName("full_name")
    val fullName: String = "",
    @SerialName("avatar_path")
    val avatarPath: String? = null,
    @SerialName("is_identity_verified")
    val isIdentityVerified: Boolean = false,
    @SerialName("rating_avg")
    val ratingAvg: Double = 0.0,
    @SerialName("rating_count")
    val ratingCount: Int = 0,
    @SerialName("created_at")
    val createdAt: String = "",
    @SerialName("updated_at")
    val updatedAt: String = ""
)
