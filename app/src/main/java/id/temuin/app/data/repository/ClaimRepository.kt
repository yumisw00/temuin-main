package id.temuin.app.data.repository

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

data class ClaimDetail(
    val claim: Claim,
    val report: Report,
    val category: Category?,
    val primaryPhotoUrl: String?,
    val claimant: Profile?,
    val reporter: Profile?,
    val questions: List<ReportQuestion>,
    val answers: List<ClaimAnswer>,
    val evidence: List<ClaimEvidence>,
    val evidenceUrls: List<String>,
    val handover: Handover?
)

data class IncomingClaim(
    val claim: Claim,
    val claimant: Profile?,
    val claimantAvatarUrl: String?,
    val answers: List<Pair<ReportQuestion, ClaimAnswer>>,
    val evidence: List<ClaimEvidence>,
    val evidenceUrls: List<String>,
    val matchPercentage: Int
)

data class ManageReportData(
    val report: Report,
    val category: Category?,
    val photos: List<ReportPhoto>,
    val photoUrls: List<String>,
    val approvedClaim: Claim?,
    val approvedClaimant: Profile?,
    val handover: Handover?,
    val incomingClaimsCount: Int
)

interface ClaimRepository {
    /**
     * Mengajukan klaim baru.
     * ID klaim dibuat di sisi klien (UUID).
     * Foto bukti diunggah ke bucket 'claim-evidence' dengan path: <user_id>/<claim_id>/evidence_0.jpg
     */
    suspend fun submitClaim(
        claimId: String,
        reportId: String,
        message: String?,
        answers: Map<String, String>, // questionId -> answer
        evidenceBytes: ByteArray?
    ): Result<String>

    /**
     * Memuat detail klaim untuk pengklaim (layar 26: Status Klaim).
     */
    suspend fun getClaimDetail(claimId: String): Result<ClaimDetail>

    /**
     * Memuat daftar klaim masuk untuk pemilik laporan (layar 28: Klaim Masuk).
     */
    suspend fun getIncomingClaims(reportId: String): Result<List<IncomingClaim>>

    /**
     * Memuat data laporan dan serah terima untuk dikelola pemilik (layar 27: Kelola Laporan).
     */
    suspend fun getReportForManage(reportId: String): Result<ManageReportData>

    /**
     * Memutuskan klaim: setujui atau tolak (RPC decide_claim).
     */
    suspend fun decideClaim(claimId: String, approve: Boolean, reason: String?): Result<Unit>

    /**
     * Pengklaim membatalkan klaim miliknya (RPC cancel_claim).
     */
    suspend fun cancelClaim(claimId: String): Result<Unit>

    /**
     * Pemilik laporan membatalkan laporannya (RPC cancel_report).
     */
    suspend fun cancelReport(reportId: String): Result<Unit>

    /**
     * Pemilik laporan membuat token QR serah terima (RPC create_handover_token).
     */
    suspend fun createHandoverToken(claimId: String): Result<HandoverTokenResult>

    /**
     * Pengklaim memindai token QR untuk menyelesaikan serah terima (RPC confirm_handover).
     * Mengembalikan claim_id.
     */
    suspend fun confirmHandover(token: String): Result<String>

    /**
     * Memberikan rating dan ulasan setelah serah terima selesai (insert ke tabel reviews).
     */
    suspend fun submitReview(
        claimId: String,
        revieweeId: String,
        rating: Int,
        comment: String?
    ): Result<Unit>
}
