package id.temuin.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ReportPhoto(
    @SerialName("id")
    val id: String = "",
    @SerialName("report_id")
    val reportId: String = "",
    @SerialName("storage_path")
    val storagePath: String,
    @SerialName("sort_order")
    val sortOrder: Int = 0,
    @SerialName("created_at")
    val createdAt: String = ""
)
