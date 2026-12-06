package id.temuin.app.data.repository

import android.content.Context
import android.net.Uri
import id.temuin.app.data.model.ReportDraft
import id.temuin.app.data.model.ReportDraftPhoto
import id.temuin.app.util.ImageCompressor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

interface ReportDraftRepository {
    val draft: StateFlow<ReportDraft>

    fun updateType(type: String)

    suspend fun addPhoto(context: Context, uri: Uri): Result<Unit>

    fun removePhoto(photoId: String)

    fun updateDetail(
        title: String,
        categoryId: Int?,
        categoryName: String?,
        locationName: String,
        description: String,
        custodyNote: String,
        eventDateMillis: Long,
        eventHour: Int,
        eventMinute: Int
    )

    fun updateValidation(
        question: String,
        answerKey: String,
        requireAdditionalEvidence: Boolean
    )

    fun clearDraft()

    fun hasUnsavedChanges(): Boolean
}

@Singleton
class ReportDraftRepositoryImpl @Inject constructor() : ReportDraftRepository {

    private val _draft = MutableStateFlow(ReportDraft())
    override val draft: StateFlow<ReportDraft> = _draft.asStateFlow()

    override fun updateType(type: String) {
        _draft.update { it.copy(type = type) }
    }

    override suspend fun addPhoto(context: Context, uri: Uri): Result<Unit> {
        return runCatching {
            if (_draft.value.photos.size >= 3) {
                return@runCatching
            }
            val compressedBytes = ImageCompressor.compressImage(context, uri)
                ?: throw IllegalArgumentException("Gagal mengompres gambar")

            val newPhoto = ReportDraftPhoto(
                uri = uri,
                compressedBytes = compressedBytes
            )

            _draft.update { current ->
                if (current.photos.size < 3) {
                    current.copy(photos = current.photos + newPhoto)
                } else {
                    current
                }
            }
        }
    }

    override fun removePhoto(photoId: String) {
        _draft.update { current ->
            current.copy(photos = current.photos.filterNot { it.id == photoId })
        }
    }

    override fun updateDetail(
        title: String,
        categoryId: Int?,
        categoryName: String?,
        locationName: String,
        description: String,
        custodyNote: String,
        eventDateMillis: Long,
        eventHour: Int,
        eventMinute: Int
    ) {
        _draft.update { current ->
            current.copy(
                title = title,
                categoryId = categoryId,
                categoryName = categoryName,
                locationName = locationName,
                description = description,
                custodyNote = custodyNote,
                eventDateMillis = eventDateMillis,
                eventHour = eventHour,
                eventMinute = eventMinute
            )
        }
    }

    override fun updateValidation(
        question: String,
        answerKey: String,
        requireAdditionalEvidence: Boolean
    ) {
        _draft.update { current ->
            current.copy(
                question = question,
                answerKey = answerKey,
                requireAdditionalEvidence = requireAdditionalEvidence
            )
        }
    }

    override fun clearDraft() {
        _draft.value = ReportDraft()
    }

    override fun hasUnsavedChanges(): Boolean {
        return _draft.value.hasAnyInput()
    }
}
