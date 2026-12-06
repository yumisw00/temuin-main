package id.temuin.app.data.model

import android.net.Uri
import java.util.Calendar
import java.util.UUID

data class ReportDraftPhoto(
    val id: String = UUID.randomUUID().toString(),
    val uri: Uri,
    val compressedBytes: ByteArray? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as ReportDraftPhoto
        return id == other.id
    }

    override fun hashCode(): Int {
        return id.hashCode()
    }
}

data class ReportDraft(
    val reportId: String = UUID.randomUUID().toString(),
    val type: String? = null, // "lost" atau "found"
    val photos: List<ReportDraftPhoto> = emptyList(),
    val title: String = "",
    val categoryId: Int? = null,
    val categoryName: String? = null,
    val locationName: String = "",
    val eventDateMillis: Long = System.currentTimeMillis(),
    val eventHour: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
    val eventMinute: Int = Calendar.getInstance().get(Calendar.MINUTE),
    val description: String = "",
    val custodyNote: String = "",
    val question: String = "",
    val answerKey: String = "",
    val requireAdditionalEvidence: Boolean = false
) {
    val isStep1Valid: Boolean
        get() = !type.isNullOrBlank() && photos.isNotEmpty()

    val isStep2Valid: Boolean
        get() = title.trim().length in 3..120 &&
                categoryId != null &&
                locationName.trim().length in 2..200 &&
                description.trim().length >= 10 &&
                (custodyNote.isBlank() || custodyNote.length <= 300)

    val isStep3Valid: Boolean
        get() = question.trim().length in 3..300 &&
                answerKey.trim().length in 1..300

    fun hasAnyInput(): Boolean {
        return type != null ||
                photos.isNotEmpty() ||
                title.isNotBlank() ||
                categoryId != null ||
                locationName.isNotBlank() ||
                description.isNotBlank() ||
                custodyNote.isNotBlank() ||
                question.isNotBlank() ||
                answerKey.isNotBlank()
    }
}
