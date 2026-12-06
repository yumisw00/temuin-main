package id.temuin.app.data.remote

import id.temuin.app.data.model.Category
import id.temuin.app.data.model.Claim
import id.temuin.app.data.model.ClaimAnswer
import id.temuin.app.data.model.ClaimEvidence
import id.temuin.app.data.model.Handover
import id.temuin.app.data.model.HandoverTokenResult
import id.temuin.app.data.model.Profile
import id.temuin.app.data.model.Report
import id.temuin.app.data.model.ReportPhoto
import id.temuin.app.data.model.ReportQuestion
import id.temuin.app.data.repository.ClaimDetail
import id.temuin.app.data.repository.ClaimRepository
import id.temuin.app.data.repository.IncomingClaim
import id.temuin.app.data.repository.ManageReportData
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.Storage
import android.util.Log
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.hours

@Serializable
private data class InsertClaimDto(
    @SerialName("id") val id: String,
    @SerialName("report_id") val reportId: String,
    @SerialName("claimant_id") val claimantId: String,
    @SerialName("message") val message: String? = null
)

@Serializable
private data class InsertClaimAnswerDto(
    @SerialName("claim_id") val claimId: String,
    @SerialName("question_id") val questionId: String,
    @SerialName("answer") val answer: String
)

@Serializable
private data class InsertClaimEvidenceDto(
    @SerialName("id") val id: String = UUID.randomUUID().toString(),
    @SerialName("claim_id") val claimId: String,
    @SerialName("storage_path") val storagePath: String
)

@Serializable
private data class InsertReviewDto(
    @SerialName("claim_id") val claimId: String,
    @SerialName("reviewer_id") val reviewerId: String,
    @SerialName("reviewee_id") val revieweeId: String,
    @SerialName("rating") val rating: Int,
    @SerialName("comment") val comment: String? = null
)

@Serializable
private data class ReportWithCategoryPhotosDto(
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
    @SerialName("report_photos") val photos: List<ReportPhoto> = emptyList(),
    @SerialName("report_questions") val questions: List<ReportQuestion> = emptyList(),
    @SerialName("profiles") val reporter: Profile? = null
)

@Serializable
private data class ClaimDetailDto(
    @SerialName("id") val id: String,
    @SerialName("report_id") val reportId: String,
    @SerialName("claimant_id") val claimantId: String,
    @SerialName("message") val message: String? = null,
    @SerialName("status") val status: String = "pending",
    @SerialName("rejection_reason") val rejectionReason: String? = null,
    @SerialName("decided_at") val decidedAt: String? = null,
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("updated_at") val updatedAt: String = "",
    @SerialName("reports") val report: ReportWithCategoryPhotosDto? = null,
    @SerialName("profiles") val claimant: Profile? = null,
    @SerialName("claim_answers") val answers: List<ClaimAnswer> = emptyList(),
    @SerialName("claim_evidence") val evidence: List<ClaimEvidence> = emptyList(),
    @SerialName("handovers") val handover: Handover? = null
)

@Serializable
private data class IncomingClaimDto(
    @SerialName("id") val id: String,
    @SerialName("report_id") val reportId: String,
    @SerialName("claimant_id") val claimantId: String,
    @SerialName("message") val message: String? = null,
    @SerialName("status") val status: String = "pending",
    @SerialName("rejection_reason") val rejectionReason: String? = null,
    @SerialName("decided_at") val decidedAt: String? = null,
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("updated_at") val updatedAt: String = "",
    @SerialName("profiles") val claimant: Profile? = null,
    @SerialName("claim_answers") val answers: List<ClaimAnswer> = emptyList(),
    @SerialName("claim_evidence") val evidence: List<ClaimEvidence> = emptyList()
)

@Singleton
class ClaimRepositoryImpl @Inject constructor(
    private val postgrest: Postgrest,
    private val storage: Storage,
    private val auth: Auth
) : ClaimRepository {

    override suspend fun submitClaim(
        claimId: String,
        reportId: String,
        message: String?,
        answers: Map<String, String>,
        evidenceBytes: ByteArray?
    ): Result<String> {
        return runCatching {
            val user = auth.currentUserOrNull() ?: throw IllegalStateException("not_authenticated")
            val userId = user.id

            // 1. Simpan baris klaim ke tabel claims
            val claimDto = InsertClaimDto(
                id = claimId,
                reportId = reportId,
                claimantId = userId,
                message = message?.ifBlank { null }
            )
            postgrest.from("claims").insert(claimDto)

            // 2. Unggah bukti foto jika ada
            if (evidenceBytes != null && evidenceBytes.isNotEmpty()) {
                val storagePath = "$userId/$claimId/evidence_0.jpg"
                try {
                    storage.from("claim-evidence").upload(storagePath, evidenceBytes) {
                        upsert = true
                    }
                } catch (e: Exception) {
                    Log.e("ClaimRepository", "Unggah bukti klaim gagal: ${e.javaClass.simpleName}")
                    throw PhotoUploadException()
                }
                val evidenceDto = InsertClaimEvidenceDto(
                    id = UUID.randomUUID().toString(),
                    claimId = claimId,
                    storagePath = storagePath
                )
                postgrest.from("claim_evidence").insert(evidenceDto)
            }

            // 3. Simpan jawaban pertanyaan validasi
            if (answers.isNotEmpty()) {
                val answerDtos = answers.map { (qId, ans) ->
                    InsertClaimAnswerDto(
                        claimId = claimId,
                        questionId = qId,
                        answer = ans.trim()
                    )
                }
                postgrest.from("claim_answers").insert(answerDtos)
            }

            claimId
        }
    }

    override suspend fun getClaimDetail(claimId: String): Result<ClaimDetail> {
        return runCatching {
            val selectColumns = Columns.raw(
                "id, report_id, claimant_id, message, status, rejection_reason, decided_at, created_at, updated_at, " +
                "reports(id, reporter_id, type, category_id, title, description, location_name, lat, lng, event_at, custody_note, status, created_at, updated_at, " +
                "categories(id, slug, name, icon, sort_order), " +
                "report_photos(id, report_id, storage_path, sort_order, created_at), " +
                "report_questions(id, report_id, question, sort_order, created_at), " +
                "profiles!reporter_id(id, full_name, avatar_path, is_identity_verified, rating_avg, rating_count, created_at, updated_at)), " +
                "profiles!claimant_id(id, full_name, avatar_path, is_identity_verified, rating_avg, rating_count, created_at, updated_at), " +
                "claim_answers(claim_id, question_id, answer), " +
                "claim_evidence(id, claim_id, storage_path, created_at), " +
                "handovers(id, claim_id, status, qr_expires_at, scanned_by, completed_at, created_at)"
            )

            val dto = postgrest.from("claims")
                .select(selectColumns) {
                    filter { eq("id", claimId) }
                    limit(1)
                }
                .decodeList<ClaimDetailDto>()
                .firstOrNull()
                ?: throw NoSuchElementException("claim_not_found")

            val reportDto = dto.report ?: throw IllegalStateException("report_not_found")
            val report = Report(
                id = reportDto.id,
                reporterId = reportDto.reporterId,
                type = reportDto.type,
                categoryId = reportDto.categoryId,
                title = reportDto.title,
                description = reportDto.description,
                locationName = reportDto.locationName,
                lat = reportDto.lat,
                lng = reportDto.lng,
                eventAt = reportDto.eventAt,
                custodyNote = reportDto.custodyNote,
                status = reportDto.status,
                createdAt = reportDto.createdAt,
                updatedAt = reportDto.updatedAt
            )

            val primaryPhoto = reportDto.photos.minByOrNull { it.sortOrder }
            val primaryPhotoUrl = primaryPhoto?.let {
                storage.from("report-photos").publicUrl(it.storagePath)
            }

            // Bukti dari bucket privat claim-evidence
            val evidenceUrls = dto.evidence.map { ev ->
                try {
                    storage.from("claim-evidence").createSignedUrl(ev.storagePath, 1.hours)
                } catch (_: Exception) {
                    ""
                }
            }

            val claim = Claim(
                id = dto.id,
                reportId = dto.reportId,
                claimantId = dto.claimantId,
                message = dto.message,
                status = dto.status,
                rejectionReason = dto.rejectionReason,
                decidedAt = dto.decidedAt,
                createdAt = dto.createdAt,
                updatedAt = dto.updatedAt
            )

            ClaimDetail(
                claim = claim,
                report = report,
                category = reportDto.category,
                primaryPhotoUrl = primaryPhotoUrl,
                claimant = dto.claimant,
                reporter = reportDto.reporter,
                questions = reportDto.questions.sortedBy { it.sortOrder },
                answers = dto.answers,
                evidence = dto.evidence,
                evidenceUrls = evidenceUrls,
                handover = dto.handover
            )
        }.onFailure { e ->
            Log.e("temuin", "Gagal muat Status Klaim: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
        }
    }

    override suspend fun getIncomingClaims(reportId: String): Result<List<IncomingClaim>> {
        return runCatching {
            // Ambil pertanyaan laporan terlebih dahulu
            val questions = try {
                postgrest.from("report_questions")
                    .select {
                        filter { eq("report_id", reportId) }
                        order("sort_order", Order.ASCENDING)
                    }
                    .decodeList<ReportQuestion>()
            } catch (e: Exception) {
                Log.e("temuin", "Gagal muat Klaim Masuk (pertanyaan): ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                emptyList()
            }
            val questionMap = questions.associateBy { it.id }

            val selectColumns = Columns.raw(
                "id, report_id, claimant_id, message, status, rejection_reason, decided_at, created_at, updated_at, " +
                "profiles!claimant_id(id, full_name, avatar_path, is_identity_verified, rating_avg, rating_count, created_at, updated_at), " +
                "claim_answers(claim_id, question_id, answer), " +
                "claim_evidence(id, claim_id, storage_path, created_at)"
            )

            val dtoList = postgrest.from("claims")
                .select(selectColumns) {
                    filter { eq("report_id", reportId) }
                    order("created_at", Order.DESCENDING)
                }
                .decodeList<IncomingClaimDto>()

            dtoList.map { dto ->
                val claim = Claim(
                    id = dto.id,
                    reportId = dto.reportId,
                    claimantId = dto.claimantId,
                    message = dto.message,
                    status = dto.status,
                    rejectionReason = dto.rejectionReason,
                    decidedAt = dto.decidedAt,
                    createdAt = dto.createdAt,
                    updatedAt = dto.updatedAt
                )

                val claimantAvatarUrl = dto.claimant?.avatarPath?.let {
                    storage.from("avatars").publicUrl(it)
                }

                val evidenceUrls = dto.evidence.map { ev ->
                    try {
                        storage.from("claim-evidence").createSignedUrl(ev.storagePath, 1.hours)
                    } catch (_: Exception) {
                        ""
                    }
                }

                val pairedAnswers = dto.answers.mapNotNull { ans ->
                    val q = questionMap[ans.questionId]
                    if (q != null) q to ans else null
                }

                // Kalkulasi kecocokan indikatif
                val matchScore = when {
                    dto.evidence.isNotEmpty() && dto.answers.isNotEmpty() -> 100
                    dto.answers.isNotEmpty() -> 75
                    else -> 50
                }

                IncomingClaim(
                    claim = claim,
                    claimant = dto.claimant,
                    claimantAvatarUrl = claimantAvatarUrl,
                    answers = pairedAnswers,
                    evidence = dto.evidence,
                    evidenceUrls = evidenceUrls,
                    matchPercentage = matchScore
                )
            }
        }.onFailure { e ->
            Log.e("temuin", "Gagal muat Klaim Masuk: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
        }
    }

    override suspend fun getReportForManage(reportId: String): Result<ManageReportData> {
        return runCatching {
            val selectColumns = Columns.raw(
                "id, reporter_id, type, category_id, title, description, location_name, lat, lng, event_at, custody_note, status, created_at, updated_at, " +
                "categories(id, slug, name, icon, sort_order), " +
                "report_photos(id, report_id, storage_path, sort_order, created_at), " +
                "report_questions(id, report_id, question, sort_order, created_at)"
            )

            val reportDto = postgrest.from("reports")
                .select(selectColumns) {
                    filter { eq("id", reportId) }
                    limit(1)
                }
                .decodeList<ReportWithCategoryPhotosDto>()
                .firstOrNull()
                ?: throw NoSuchElementException("report_not_found")

            val report = Report(
                id = reportDto.id,
                reporterId = reportDto.reporterId,
                type = reportDto.type,
                categoryId = reportDto.categoryId,
                title = reportDto.title,
                description = reportDto.description,
                locationName = reportDto.locationName,
                lat = reportDto.lat,
                lng = reportDto.lng,
                eventAt = reportDto.eventAt,
                custodyNote = reportDto.custodyNote,
                status = reportDto.status,
                createdAt = reportDto.createdAt,
                updatedAt = reportDto.updatedAt
            )

            val sortedPhotos = reportDto.photos.sortedBy { it.sortOrder }
            val photoUrls = sortedPhotos.map {
                storage.from("report-photos").publicUrl(it.storagePath)
            }

            // Ambil semua klaim untuk laporan ini
            val claimsColumns = Columns.raw(
                "id, report_id, claimant_id, message, status, rejection_reason, decided_at, created_at, updated_at, " +
                "profiles!claimant_id(id, full_name, avatar_path, is_identity_verified, rating_avg, rating_count, created_at, updated_at), " +
                "handovers(id, claim_id, status, qr_expires_at, scanned_by, completed_at, created_at)"
            )
            val claims = try {
                postgrest.from("claims")
                    .select(claimsColumns) {
                        filter { eq("report_id", reportId) }
                    }
                    .decodeList<ClaimDetailDto>()
            } catch (e: Exception) {
                Log.e("temuin", "Gagal muat Kelola Laporan (klaim): ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                emptyList()
            }

            val approvedClaimDto = claims.firstOrNull { it.status == "approved" || it.status == "completed" }
            val approvedClaim = approvedClaimDto?.let {
                Claim(
                    id = it.id,
                    reportId = it.reportId,
                    claimantId = it.claimantId,
                    message = it.message,
                    status = it.status,
                    rejectionReason = it.rejectionReason,
                    decidedAt = it.decidedAt,
                    createdAt = it.createdAt,
                    updatedAt = it.updatedAt
                )
            }
            val handover = approvedClaimDto?.handover

            ManageReportData(
                report = report,
                category = reportDto.category,
                photos = sortedPhotos,
                photoUrls = photoUrls,
                approvedClaim = approvedClaim,
                approvedClaimant = approvedClaimDto?.claimant,
                handover = handover,
                incomingClaimsCount = claims.count { it.status == "pending" }
            )
        }.onFailure { e ->
            Log.e("temuin", "Gagal muat Kelola Laporan: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
        }
    }

    override suspend fun decideClaim(claimId: String, approve: Boolean, reason: String?): Result<Unit> {
        return runCatching {
            postgrest.rpc(
                function = "decide_claim",
                parameters = buildJsonObject {
                    put("p_claim_id", claimId)
                    put("p_approve", approve)
                    if (!reason.isNullOrBlank()) {
                        put("p_reason", reason.trim())
                    }
                }
            )
        }
    }

    override suspend fun cancelClaim(claimId: String): Result<Unit> {
        return runCatching {
            postgrest.rpc(
                function = "cancel_claim",
                parameters = buildJsonObject {
                    put("p_claim_id", claimId)
                }
            )
        }
    }

    override suspend fun cancelReport(reportId: String): Result<Unit> {
        return runCatching {
            postgrest.rpc(
                function = "cancel_report",
                parameters = buildJsonObject {
                    put("p_report_id", reportId)
                }
            )
        }
    }

    override suspend fun createHandoverToken(claimId: String): Result<HandoverTokenResult> {
        return runCatching {
            postgrest.rpc(
                function = "create_handover_token",
                parameters = buildJsonObject {
                    put("p_claim_id", claimId)
                }
            ).decodeAs<HandoverTokenResult>()
        }
    }

    override suspend fun confirmHandover(token: String): Result<String> {
        return runCatching {
            postgrest.rpc(
                function = "confirm_handover",
                parameters = buildJsonObject {
                    put("p_token", token.trim())
                }
            ).decodeAs<String>()
        }
    }

    override suspend fun submitReview(
        claimId: String,
        revieweeId: String,
        rating: Int,
        comment: String?
    ): Result<Unit> {
        return runCatching {
            val user = auth.currentUserOrNull() ?: throw IllegalStateException("not_authenticated")
            val reviewDto = InsertReviewDto(
                claimId = claimId,
                reviewerId = user.id,
                revieweeId = revieweeId,
                rating = rating,
                comment = comment?.trim()?.ifBlank { null }
            )
            postgrest.from("reviews").insert(reviewDto)
        }
    }
}
