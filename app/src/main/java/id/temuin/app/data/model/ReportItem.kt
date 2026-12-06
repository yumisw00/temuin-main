package id.temuin.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ReportItem(
    @SerialName("id") val id: String,
    @SerialName("reporter_id") val reporterId: String,
    @SerialName("type") val type: String, // 'lost' atau 'found'
    @SerialName("category_id") val categoryId: Int,
    @SerialName("title") val title: String,
    @SerialName("description") val description: String? = null,
    @SerialName("location_name") val locationName: String,
    @SerialName("lat") val lat: Double? = null,
    @SerialName("lng") val lng: Double? = null,
    @SerialName("event_at") val eventAt: String = "",
    @SerialName("custody_note") val custodyNote: String? = null,
    @SerialName("status") val status: String = "active",
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("updated_at") val updatedAt: String = "",
    val categoryName: String? = null,
    val categorySlug: String? = null,
    val reporterName: String = "",
    val reporterAvatarUrl: String? = null,
    val isReporterVerified: Boolean = false,
    val primaryPhotoUrl: String? = null
)

@Serializable
data class ReportDetail(
    val report: Report,
    val category: Category? = null,
    val reporter: Profile? = null,
    val photos: List<ReportPhoto> = emptyList(),
    val photoUrls: List<String> = emptyList(),
    val reporterAvatarUrl: String? = null,
    val questions: List<ReportQuestion> = emptyList(),
    val returnedItemsCount: Int = 0
)
