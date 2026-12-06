package id.temuin.app.data.remote

import id.temuin.app.data.model.Claim
import id.temuin.app.data.model.Profile
import id.temuin.app.data.model.Report
import id.temuin.app.data.model.UserPrivate
import id.temuin.app.data.repository.MyClaimHistoryItem
import id.temuin.app.data.repository.MyClaimsResult
import id.temuin.app.data.repository.MyProfileData
import id.temuin.app.data.repository.MyReportHistoryItem
import id.temuin.app.data.repository.MyReportsResult
import id.temuin.app.data.repository.ProfileRepository
import id.temuin.app.data.repository.UserProfileDetail
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Count
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.Storage
import android.util.Log
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
private data class ProfileIdOnlyDto(
    @SerialName("id") val id: String = ""
)

@Serializable
private data class MyReportDto(
    @SerialName("id") val id: String,
    @SerialName("reporter_id") val reporterId: String,
    @SerialName("type") val type: String,
    @SerialName("status") val status: String = "active",
    @SerialName("title") val title: String,
    @SerialName("location_name") val locationName: String,
    @SerialName("custody_note") val custodyNote: String? = null,
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("report_photos") val photos: List<PhotoDto> = emptyList(),
    @SerialName("claims") val claims: List<ClaimStatusDto> = emptyList()
)

@Serializable
private data class PhotoDto(
    @SerialName("storage_path") val storagePath: String,
    @SerialName("sort_order") val sortOrder: Int = 0
)

@Serializable
private data class ClaimStatusDto(
    @SerialName("id") val id: String,
    @SerialName("status") val status: String
)

@Serializable
private data class MyClaimDto(
    @SerialName("id") val id: String,
    @SerialName("report_id") val reportId: String,
    @SerialName("status") val status: String = "pending",
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("reports") val report: ClaimReportDto? = null
)

@Serializable
private data class ClaimReportDto(
    @SerialName("id") val id: String,
    @SerialName("title") val title: String,
    @SerialName("location_name") val locationName: String,
    @SerialName("type") val type: String = "found",
    @SerialName("report_photos") val photos: List<PhotoDto> = emptyList()
)

@Singleton
class ProfileRepositoryImpl @Inject constructor(
    private val auth: Auth,
    private val postgrest: Postgrest,
    private val storage: Storage
) : ProfileRepository {

    override suspend fun getMyProfile(): Result<MyProfileData> {
        return runCatching {
            val user = auth.currentUserOrNull()
                ?: throw IllegalStateException("Pengguna belum terautentikasi")
            val userId = user.id
            val email = user.email.orEmpty()

            // 1. Ambil profil pengguna
            val profile = postgrest.from("profiles")
                .select {
                    filter { eq("id", userId) }
                    limit(1)
                }
                .decodeList<Profile>()
                .firstOrNull()
                ?: throw NoSuchElementException("profile_not_found")

            // 2. URL Avatar publik jika ada
            val avatarUrl = profile.avatarPath?.let { path ->
                storage.from("avatars").publicUrl(path)
            }

            // 3. Jumlah laporan aktif/dibuat milik sendiri
            val reportsCount = try {
                val reportsResult = postgrest.from("reports")
                    .select(Columns.raw("id")) {
                        count(Count.EXACT)
                        filter {
                            eq("reporter_id", userId)
                            neq("status", "hidden")
                        }
                    }
                reportsResult.countOrNull()?.toInt() ?: reportsResult.decodeList<ProfileIdOnlyDto>().size
            } catch (e: Exception) {
                Log.e("temuin", "Gagal muat Profil (jumlah laporan): ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                0
            }

            // 4. Jumlah klaim sukses milik sendiri
            val completedClaimsCount = try {
                val claimsResult = postgrest.from("claims")
                    .select(Columns.raw("id")) {
                        count(Count.EXACT)
                        filter {
                            eq("claimant_id", userId)
                            eq("status", "completed")
                        }
                    }
                claimsResult.countOrNull()?.toInt() ?: claimsResult.decodeList<ProfileIdOnlyDto>().size
            } catch (e: Exception) {
                Log.e("temuin", "Gagal muat Profil (jumlah klaim): ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                0
            }

            // 5. Tahun bergabung dari created_at
            val memberSinceYear = if (profile.createdAt.length >= 4) {
                profile.createdAt.substring(0, 4)
            } else {
                "2024"
            }

            MyProfileData(
                profile = profile,
                email = email,
                avatarUrl = avatarUrl,
                reportsCount = reportsCount,
                completedClaimsCount = completedClaimsCount,
                memberSinceYear = memberSinceYear
            )
        }.onFailure { e ->
            Log.e("temuin", "Gagal muat Profil: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
        }
    }

    override suspend fun getProfileDetail(): Result<UserProfileDetail> {
        return runCatching {
            val user = auth.currentUserOrNull()
                ?: throw IllegalStateException("Pengguna belum terautentikasi")
            val userId = user.id
            val email = user.email.orEmpty()

            // 1. Ambil profiles
            val profile = postgrest.from("profiles")
                .select {
                    filter { eq("id", userId) }
                    limit(1)
                }
                .decodeList<Profile>()
                .firstOrNull()
                ?: throw NoSuchElementException("profile_not_found")

            // 2. Ambil user_private (bila ada)
            val userPrivate = try {
                postgrest.from("user_private")
                    .select {
                        filter { eq("user_id", userId) }
                    }
                    .decodeList<UserPrivate>()
                    .firstOrNull() ?: UserPrivate(userId = userId)
            } catch (e: Exception) {
                Log.e("temuin", "Gagal muat Detail Profil (user_private): ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                UserPrivate(userId = userId)
            }

            // 3. URL Avatar publik jika ada
            val avatarUrl = profile.avatarPath?.let { path ->
                storage.from("avatars").publicUrl(path)
            }

            UserProfileDetail(
                profile = profile,
                userPrivate = userPrivate,
                email = email,
                avatarUrl = avatarUrl
            )
        }.onFailure { e ->
            Log.e("temuin", "Gagal muat Detail Profil: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
        }
    }

    override suspend fun uploadAvatar(bytes: ByteArray): Result<String> {
        return runCatching {
            val user = auth.currentUserOrNull()
                ?: throw IllegalStateException("Pengguna belum terautentikasi")
            val userId = user.id
            val path = "$userId/avatar_${System.currentTimeMillis()}.jpg"

            try {
                storage.from("avatars").upload(path, bytes) {
                    upsert = true
                }
                path
            } catch (e: Exception) {
                Log.e("ProfileRepository", "Unggah avatar gagal: ${e.javaClass.simpleName}")
                throw PhotoUploadException()
            }
        }
    }

    override suspend fun updateProfile(
        fullName: String,
        avatarPath: String?,
        phone: String?,
        studentId: String?
    ): Result<Unit> {
        return runCatching {
            val user = auth.currentUserOrNull()
                ?: throw IllegalStateException("Pengguna belum terautentikasi")
            val userId = user.id

            // 1. Perbarui profiles (Hanya kolom yang diizinkan GRANT UPDATE: full_name, avatar_path)
            postgrest.from("profiles")
                .update(
                    buildJsonObject {
                        put("full_name", fullName.trim())
                        if (avatarPath != null) {
                            put("avatar_path", avatarPath)
                        }
                    }
                ) {
                    filter { eq("id", userId) }
                }

            // 2. Perbarui user_private (Hanya kolom yang diizinkan GRANT UPDATE: phone, student_id)
            val cleanPhone = phone?.trim()?.replace(" ", "")?.replace("-", "")
            val cleanStudentId = studentId?.trim()

            postgrest.from("user_private")
                .update(
                    buildJsonObject {
                        if (cleanPhone.isNullOrBlank()) {
                            put("phone", JsonNull)
                        } else {
                            put("phone", cleanPhone)
                        }
                        if (cleanStudentId.isNullOrBlank()) {
                            put("student_id", JsonNull)
                        } else {
                            put("student_id", cleanStudentId)
                        }
                    }
                ) {
                    filter { eq("user_id", userId) }
                }
        }
    }

    override suspend fun getMyReports(limit: Long, offset: Long): Result<MyReportsResult> {
        return runCatching {
            val user = auth.currentUserOrNull()
                ?: throw IllegalStateException("Pengguna belum terautentikasi")
            val userId = user.id

            val selectColumns = Columns.raw(
                "id, reporter_id, type, status, title, location_name, custody_note, created_at, " +
                "report_photos(storage_path, sort_order), " +
                "claims(id, status)"
            )

            val queryResult = postgrest.from("reports")
                .select(selectColumns) {
                    count(Count.EXACT)
                    filter {
                        eq("reporter_id", userId)
                        neq("status", "hidden")
                    }
                    order("created_at", Order.DESCENDING)
                    range(offset, offset + limit - 1)
                }

            val totalCount = queryResult.countOrNull()?.toInt() ?: 0
            val dtoList = queryResult.decodeList<MyReportDto>()

            val items = dtoList.map { dto ->
                val primaryPhoto = dto.photos.minByOrNull { it.sortOrder }
                val photoUrl = primaryPhoto?.let {
                    storage.from("report-photos").publicUrl(it.storagePath)
                }
                val pendingCount = dto.claims.count { it.status == "pending" }

                MyReportHistoryItem(
                    id = dto.id,
                    title = dto.title,
                    type = dto.type,
                    status = dto.status,
                    locationName = dto.locationName,
                    custodyNote = dto.custodyNote,
                    createdAt = dto.createdAt,
                    primaryPhotoUrl = photoUrl,
                    pendingClaimsCount = pendingCount
                )
            }

            MyReportsResult(
                items = items,
                totalCount = if (totalCount > 0) totalCount else (offset.toInt() + items.size)
            )
        }.onFailure { e ->
            Log.e("temuin", "Gagal muat Riwayat Laporan: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
        }
    }

    override suspend fun getMyClaims(limit: Long, offset: Long): Result<MyClaimsResult> {
        return runCatching {
            val user = auth.currentUserOrNull()
                ?: throw IllegalStateException("Pengguna belum terautentikasi")
            val userId = user.id

            val selectColumns = Columns.raw(
                "id, report_id, status, created_at, " +
                "reports(id, title, location_name, type, report_photos(storage_path, sort_order))"
            )

            val queryResult = postgrest.from("claims")
                .select(selectColumns) {
                    count(Count.EXACT)
                    filter {
                        eq("claimant_id", userId)
                    }
                    order("created_at", Order.DESCENDING)
                    range(offset, offset + limit - 1)
                }

            val totalCount = queryResult.countOrNull()?.toInt() ?: 0
            val dtoList = queryResult.decodeList<MyClaimDto>()

            val items = dtoList.map { dto ->
                val report = dto.report
                val primaryPhoto = report?.photos?.minByOrNull { it.sortOrder }
                val photoUrl = primaryPhoto?.let {
                    storage.from("report-photos").publicUrl(it.storagePath)
                }

                MyClaimHistoryItem(
                    id = dto.id,
                    reportId = dto.reportId,
                    status = dto.status,
                    createdAt = dto.createdAt,
                    reportTitle = report?.title ?: "Laporan Barang",
                    reportLocationName = report?.locationName ?: "-",
                    reportType = report?.type ?: "found",
                    primaryPhotoUrl = photoUrl,
                    photosCount = report?.photos?.size ?: 0
                )
            }

            MyClaimsResult(
                items = items,
                totalCount = if (totalCount > 0) totalCount else (offset.toInt() + items.size)
            )
        }.onFailure { e ->
            Log.e("temuin", "Gagal muat Riwayat Klaim: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
        }
    }

    override suspend fun updateNotificationSettings(
        notifyPush: Boolean,
        notifyEmail: Boolean
    ): Result<Unit> {
        return runCatching {
            val user = auth.currentUserOrNull()
                ?: throw IllegalStateException("Pengguna belum terautentikasi")
            val userId = user.id

            postgrest.from("user_private")
                .update(
                    buildJsonObject {
                        put("notify_push", notifyPush)
                        put("notify_email", notifyEmail)
                    }
                ) {
                    filter { eq("user_id", userId) }
                }
        }
    }
}
