package id.temuin.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserPrivate(
    @SerialName("user_id")
    val userId: String = "",
    @SerialName("phone")
    val phone: String? = null,
    @SerialName("student_id")
    val studentId: String? = null,
    @SerialName("notify_push")
    val notifyPush: Boolean = true,
    @SerialName("notify_email")
    val notifyEmail: Boolean = true,
    @SerialName("password_changed_at")
    val passwordChangedAt: String? = null,
    @SerialName("created_at")
    val createdAt: String = ""
)
