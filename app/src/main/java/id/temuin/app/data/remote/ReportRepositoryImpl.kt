package id.temuin.app.data.remote

import id.temuin.app.data.model.Category
import id.temuin.app.data.model.Profile
import id.temuin.app.data.model.Report
import id.temuin.app.data.model.ReportDetail
import id.temuin.app.data.model.ReportItem
import id.temuin.app.data.model.ReportPhoto
import id.temuin.app.data.model.ReportQuestion
import id.temuin.app.data.repository.ReportRepository
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.postgrest.query.filter.TextSearchType
import io.github.jan.supabase.storage.Storage
import android.util.Log
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
private data class CreateReportDto(
    @SerialName("id") val id: String,
    @SerialName("reporter_id") val reporterId: String,
    @SerialName("type") val type: String,
    @SerialName("category_id") val categoryId: Int,
    @SerialName("title") val title: String,
    @SerialName("description") val description: String? = null,
    @SerialName("location_name") val locationName: String,
    @SerialName("lat") val lat: Double? = null,
    @SerialName("lng") val lng: Double? = null,
    @SerialName("event_at") val eventAt: String,
    @SerialName("custody_note") val custodyNote: String? = null
)

@Serializable
private data class InsertReportPhotoDto(
    @SerialName("report_id") val reportId: String,
    @SerialName("storage_path") val storagePath: String,
    @SerialName("sort_order") val sortOrder: Int
)

@Serializable
private data class InsertReportQuestionDto(
    @SerialName("id") val id: String,
    @SerialName("report_id") val reportId: String,
    @SerialName("question") val question: String,
    @SerialName("sort_order") val sortOrder: Int = 0
)

@Serializable
private data class InsertReportAnswerKeyDto(
    @SerialName("question_id") val questionId: String,
    @SerialName("answer") val answer: String
)

@Serializable
private data class ReportDto(
    @SerialName("id") val id: String,
    @SerialName("reporter_id") val reporterId: String,
    @SerialName("type") val type: String,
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
    @SerialName("categories") val category: Category? = null,
    @SerialName("profiles") val reporter: Profile? = null,
    @SerialName("report_photos") val photos: List<ReportPhoto> = emptyList()
)

@Serializable
private data class ReportDetailDto(
    @SerialName("id") val id: String,
    @SerialName("reporter_id") val reporterId: String,
    @SerialName("type") val type: String,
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
    @SerialName("categories") val category: Category? = null,
    @SerialName("profiles") val reporter: Profile? = null,
    @SerialName("report_photos") val photos: List<ReportPhoto> = emptyList(),
    @SerialName("report_questions") val questions: List<ReportQuestion> = emptyList()
)

@Singleton
class ReportRepositoryImpl @Inject constructor(
    private val postgrest: Postgrest,
    private val storage: Storage,
    private val auth: Auth
) : ReportRepository {

    override suspend fun getCategories(): Result<List<Category>> {
        return runCatching {
            postgrest.from("categories")
                .select {
                    order("sort_order", Order.ASCENDING)
                }
                .decodeList<Category>()
        }.onFailure { e ->
            Log.e("temuin", "Gagal muat Kategori: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
        }
    }

    override suspend fun getReports(
        type: String?,
        categoryId: Int?,
        query: String?,
        limit: Long,
        offset: Long,
        sortDescending: Boolean
    ): Result<List<ReportItem>> {
        return runCatching {
            val selectColumns = Columns.raw(
                "id, reporter_id, type, category_id, title, description, location_name, " +
                "lat, lng, event_at, custody_note, status, created_at, updated_at, " +
                "categories(id, slug, name, icon, sort_order), " +
                "profiles!reporter_id(id, full_name, avatar_path, is_identity_verified, rating_avg, rating_count, created_at, updated_at), " +
                "report_photos(id, report_id, storage_path, sort_order, created_at)"
            )

            val dtoList = postgrest.from("reports")
                .select(selectColumns) {
                    filter {
                        eq("status", "active")
                        if (!type.isNullOrBlank() && type != "all") {
                            eq("type", type)
                        }
                        if (categoryId != null) {
                            eq("category_id", categoryId)
                        }
                        if (!query.isNullOrBlank()) {
                            textSearch(
                                column = "search_vec",
                                query = query.trim(),
                                textSearchType = TextSearchType.WEBSEARCH,
                                config = "simple"
                            )
                        }
                    }
                    order("created_at", if (sortDescending) Order.DESCENDING else Order.ASCENDING)
                    range(offset, offset + limit - 1)
                }
                .decodeList<ReportDto>()

            dtoList.map { dto ->
                val primaryPhoto = dto.photos.minByOrNull { it.sortOrder }
                val photoUrl = primaryPhoto?.let { getPublicPhotoUrl(it.storagePath) }
                val avatarUrl = dto.reporter?.avatarPath?.let { getPublicAvatarUrl(it) }

                ReportItem(
                    id = dto.id,
                    reporterId = dto.reporterId,
                    type = dto.type,
                    categoryId = dto.categoryId,
                    title = dto.title,
                    description = dto.description,
                    locationName = dto.locationName,
                    lat = dto.lat,
                    lng = dto.lng,
                    eventAt = dto.eventAt,
                    custodyNote = dto.custodyNote,
                    status = dto.status,
                    createdAt = dto.createdAt,
                    updatedAt = dto.updatedAt,
                    categoryName = dto.category?.name,
                    categorySlug = dto.category?.slug,
                    reporterName = dto.reporter?.fullName.orEmpty(),
                    reporterAvatarUrl = avatarUrl,
                    isReporterVerified = dto.reporter?.isIdentityVerified ?: false,
                    primaryPhotoUrl = photoUrl
                )
            }
        }.onFailure { e ->
            Log.e("temuin", "Gagal muat Beranda/Pencarian: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
        }
    }

    override suspend fun getReportDetail(reportId: String): Result<ReportDetail> {
        return runCatching {
            val selectColumns = Columns.raw(
                "id, reporter_id, type, category_id, title, description, location_name, " +
                "lat, lng, event_at, custody_note, status, created_at, updated_at, " +
                "categories(id, slug, name, icon, sort_order), " +
                "profiles!reporter_id(id, full_name, avatar_path, is_identity_verified, rating_avg, rating_count, created_at, updated_at), " +
                "report_photos(id, report_id, storage_path, sort_order, created_at), " +
                "report_questions(id, report_id, question, sort_order, created_at)"
            )

            val dto = postgrest.from("reports")
                .select(selectColumns) {
                    filter {
                        eq("id", reportId)
                    }
                    limit(1)
                }
                .decodeList<ReportDetailDto>()
                .firstOrNull()
                ?: throw NoSuchElementException("report_not_found")

            val sortedPhotos = dto.photos.sortedBy { it.sortOrder }
            val photoUrls = sortedPhotos.map { getPublicPhotoUrl(it.storagePath) }
            val avatarUrl = dto.reporter?.avatarPath?.let { getPublicAvatarUrl(it) }

            // Menghitung jumlah laporan yang selesai dikembalikan oleh pelapor ini
            val returnedCount = try {
                postgrest.from("reports")
                    .select(Columns.raw("id")) {
                        filter {
                            eq("reporter_id", dto.reporterId)
                            eq("status", "completed")
                        }
                        count(io.github.jan.supabase.postgrest.query.Count.EXACT)
                    }
                    .countOrNull()?.toInt() ?: 0
            } catch (e: Exception) {
                Log.e("temuin", "Gagal muat Detail Laporan (jumlah dikembalikan): ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                0
            }

            val report = Report(
                id = dto.id,
                reporterId = dto.reporterId,
                type = dto.type,
                categoryId = dto.categoryId,
                title = dto.title,
                description = dto.description,
                locationName = dto.locationName,
                lat = dto.lat,
                lng = dto.lng,
                eventAt = dto.eventAt,
                custodyNote = dto.custodyNote,
                status = dto.status,
                createdAt = dto.createdAt,
                updatedAt = dto.updatedAt
            )

            ReportDetail(
                report = report,
                category = dto.category,
                reporter = dto.reporter,
                photos = sortedPhotos,
                photoUrls = photoUrls,
                reporterAvatarUrl = avatarUrl,
                questions = dto.questions.sortedBy { it.sortOrder },
                returnedItemsCount = returnedCount
            )
        }.onFailure { e ->
            Log.e("temuin", "Gagal muat Detail Laporan: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
        }
    }

    override suspend fun createReport(
        reportId: String,
        type: String,
        categoryId: Int,
        title: String,
        description: String?,
        locationName: String,
        lat: Double?,
        lng: Double?,
        eventAt: String,
        custodyNote: String?,
        photoBytesList: List<ByteArray>,
        question: String,
        answerKey: String
    ): Result<String> {
        return runCatching {
            val user = auth.currentUserOrNull() ?: throw IllegalStateException("not_authenticated")
            val userId = user.id

            // 1. Unggah foto ke storage bucket report-photos
            // Path: <user_id>/<report_id>/photo_<index>.jpg
            val photoPaths = mutableListOf<String>()
            try {
                photoBytesList.forEachIndexed { index, bytes ->
                    val path = "$userId/$reportId/photo_$index.jpg"
                    storage.from("report-photos").upload(path, bytes) {
                        upsert = true
                    }
                    photoPaths.add(path)
                }
            } catch (e: Exception) {
                Log.e("ReportRepository", "Unggah foto laporan gagal: ${e.javaClass.simpleName}")
                throw PhotoUploadException()
            }

            // 2. Simpan atau perbarui data laporan (upsert untuk menghindari duplikasi saat coba lagi)
            val reportDto = CreateReportDto(
                id = reportId,
                reporterId = userId,
                type = type,
                categoryId = categoryId,
                title = title.trim(),
                description = description?.trim()?.ifBlank { null },
                locationName = locationName.trim(),
                lat = lat,
                lng = lng,
                eventAt = eventAt,
                custodyNote = custodyNote?.trim()?.ifBlank { null }
            )
            postgrest.from("reports").upsert(reportDto)

            // 3. Simpan foto laporan (hapus entri lama jika retry, lalu insert baru)
            try {
                postgrest.from("report_photos").delete {
                    filter { eq("report_id", reportId) }
                }
            } catch (_: Exception) {}

            if (photoPaths.isNotEmpty()) {
                val photoDtos = photoPaths.mapIndexed { index, path ->
                    InsertReportPhotoDto(
                        reportId = reportId,
                        storagePath = path,
                        sortOrder = index
                    )
                }
                postgrest.from("report_photos").insert(photoDtos)
            }

            // 4. Simpan pertanyaan verifikasi dan kunci jawaban (hapus pertanyaan lama jika retry)
            try {
                postgrest.from("report_questions").delete {
                    filter { eq("report_id", reportId) }
                }
            } catch (_: Exception) {}

            val questionId = UUID.randomUUID().toString()
            val questionDto = InsertReportQuestionDto(
                id = questionId,
                reportId = reportId,
                question = question.trim(),
                sortOrder = 0
            )
            postgrest.from("report_questions").insert(questionDto)

            val answerKeyDto = InsertReportAnswerKeyDto(
                questionId = questionId,
                answer = answerKey.trim()
            )
            postgrest.from("report_answer_keys").insert(answerKeyDto)

            reportId
        }
    }

    override fun getPublicPhotoUrl(storagePath: String): String {
        return storage.from("report-photos").publicUrl(storagePath)
    }

    override fun getPublicAvatarUrl(avatarPath: String): String {
        return storage.from("avatars").publicUrl(avatarPath)
    }
}
