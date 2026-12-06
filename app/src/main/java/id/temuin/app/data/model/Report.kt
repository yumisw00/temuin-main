package id.temuin.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Report(
    @SerialName("id")
    val id: String,
    @SerialName("reporter_id")
    val reporterId: String,
    @SerialName("type")
    val type: String, // 'lost' atau 'found'
    @SerialName("category_id")
    val categoryId: Int,
    @SerialName("title")
    val title: String,
    @SerialName("description")
    val description: String? = null,
    @SerialName("location_name")
    val locationName: String,
    @SerialName("lat")
    val lat: Double? = null,
    @SerialName("lng")
    val lng: Double? = null,
    @SerialName("event_at")
    val eventAt: String = "",
    @SerialName("custody_note")
    val custodyNote: String? = null,
    @SerialName("status")
    val status: String = "active", // 'active', 'processing', 'completed', 'cancelled', 'hidden'
    @SerialName("created_at")
    val createdAt: String = "",
    @SerialName("updated_at")
    val updatedAt: String = ""
)
