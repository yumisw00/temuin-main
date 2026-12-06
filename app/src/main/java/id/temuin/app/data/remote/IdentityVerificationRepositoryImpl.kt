package id.temuin.app.data.remote

import id.temuin.app.data.model.IdentityVerification
import id.temuin.app.data.model.IdentityVerificationInsertDto
import id.temuin.app.data.model.Profile
import id.temuin.app.data.model.UserPrivate
import id.temuin.app.data.repository.IdentityVerificationDetail
import id.temuin.app.data.repository.IdentityVerificationRepository
import id.temuin.app.data.repository.VerificationStatus
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.Storage
import android.util.Log
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.hours

@Singleton
class IdentityVerificationRepositoryImpl @Inject constructor(
    private val auth: Auth,
    private val postgrest: Postgrest,
    private val storage: Storage
) : IdentityVerificationRepository {

    private val jakartaZone = ZoneId.of("Asia/Jakarta")
    private val indonesianLocale = Locale("id", "ID")
    private val dateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", indonesianLocale)

    override suspend fun getIdentityVerificationDetail(): Result<IdentityVerificationDetail> {
        return runCatching {
            val user = auth.currentUserOrNull()
                ?: throw IllegalStateException("Pengguna belum login")
            val userId = user.id

            // 1. Ambil data profil publik
            val profile = postgrest.from("profiles")
                .select {
                    filter {
                        eq("id", userId)
                    }
                    limit(1)
                }
                .decodeList<Profile>()
                .firstOrNull()
                ?: throw NoSuchElementException("profile_not_found")

            // 2. Ambil data privat (NIM, dsb.)
            val userPrivate = try {
                postgrest.from("user_private")
                    .select {
                        filter {
                            eq("user_id", userId)
                        }
                    }
                    .decodeList<UserPrivate>()
                    .firstOrNull() ?: UserPrivate(userId = userId)
            } catch (e: Exception) {
                Log.e("temuin", "Gagal muat Verifikasi Identitas (user_private): ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                UserPrivate(userId = userId)
            }

            // 3. Ambil verifikasi identitas terbaru milik user
            val verification = try {
                postgrest.from("identity_verifications")
                    .select {
                        filter {
                            eq("user_id", userId)
                        }
                        order("created_at", order = Order.DESCENDING)
                        limit(1)
                    }
                    .decodeList<IdentityVerification>()
                    .firstOrNull()
            } catch (e: Exception) {
                Log.e("temuin", "Gagal muat Verifikasi Identitas (dokumen): ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                null
            }

            // 4. Hitung status verifikasi
            val status = when {
                verification?.status == "approved" || profile.isIdentityVerified -> VerificationStatus.DIVERIFIKASI
                verification?.status == "pending" -> VerificationStatus.MENUNGGU
                verification?.status == "rejected" -> VerificationStatus.DITOLAK
                else -> VerificationStatus.BELUM
            }

            // 5. Signed URL sementara dari bucket privat identity-docs (1 jam)
            val docSignedUrl = verification?.docPath?.let { path ->
                try {
                    storage.from("identity-docs").createSignedUrl(path, 1.hours)
                } catch (_: Exception) {
                    null
                }
            }

            val selfieSignedUrl = verification?.selfiePath?.let { path ->
                try {
                    storage.from("identity-docs").createSignedUrl(path, 1.hours)
                } catch (_: Exception) {
                    null
                }
            }

            // 6. Tanggal validitas (1 tahun setelah disetujui / dibuat)
            val validUntilDate = if (status == VerificationStatus.DIVERIFIKASI) {
                val baseInstant = parseToInstant(verification?.reviewedAt)
                    ?: parseToInstant(verification?.createdAt)
                    ?: parseToInstant(profile.updatedAt)
                    ?: Instant.now()
                baseInstant.atZone(jakartaZone).plusYears(1).format(dateFormatter)
            } else {
                null
            }

            // 7. Tanggal terakhir diperbarui
            val lastUpdatedInstant = parseToInstant(verification?.createdAt)
                ?: parseToInstant(profile.updatedAt)
                ?: Instant.now()
            val lastUpdatedDate = lastUpdatedInstant.atZone(jakartaZone).format(dateFormatter)

            IdentityVerificationDetail(
                verification = verification,
                profile = profile,
                userPrivate = userPrivate,
                status = status,
                docSignedUrl = docSignedUrl,
                selfieSignedUrl = selfieSignedUrl,
                validUntilDate = validUntilDate,
                lastUpdatedDate = lastUpdatedDate
            )
        }.onFailure { e ->
            Log.e("temuin", "Gagal muat Verifikasi Identitas: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
        }
    }

    override suspend fun uploadIdentityDocument(
        bytes: ByteArray,
        fileExtension: String
    ): Result<String> {
        return runCatching {
            val user = auth.currentUserOrNull()
                ?: throw IllegalStateException("Pengguna belum login")
            val userId = user.id
            val path = "$userId/doc_${System.currentTimeMillis()}.$fileExtension"

            try {
                storage.from("identity-docs").upload(path, bytes) {
                    upsert = true
                }
                path
            } catch (e: Exception) {
                Log.e("IdentityVerificationRepo", "Unggah dokumen identitas gagal: ${e.javaClass.simpleName}")
                throw PhotoUploadException()
            }
        }
    }

    override suspend fun uploadSelfieDocument(
        bytes: ByteArray,
        fileExtension: String
    ): Result<String> {
        return runCatching {
            val user = auth.currentUserOrNull()
                ?: throw IllegalStateException("Pengguna belum login")
            val userId = user.id
            val path = "$userId/selfie_${System.currentTimeMillis()}.$fileExtension"

            try {
                storage.from("identity-docs").upload(path, bytes) {
                    upsert = true
                }
                path
            } catch (e: Exception) {
                Log.e("IdentityVerificationRepo", "Unggah swafoto gagal: ${e.javaClass.simpleName}")
                throw PhotoUploadException()
            }
        }
    }

    override suspend fun submitVerification(
        docType: String,
        docPath: String,
        selfiePath: String?
    ): Result<IdentityVerification> {
        return runCatching {
            val user = auth.currentUserOrNull()
                ?: throw IllegalStateException("Pengguna belum login")
            val userId = user.id

            val dto = IdentityVerificationInsertDto(
                userId = userId,
                docType = docType.lowercase(Locale.ROOT),
                docPath = docPath,
                selfiePath = selfiePath
            )

            val inserted = postgrest.from("identity_verifications")
                .insert(dto) {
                    select()
                }
                .decodeList<IdentityVerification>()
                .first()

            inserted
        }
    }

    private fun parseToInstant(isoString: String?): Instant? {
        if (isoString.isNullOrBlank()) return null
        return try {
            OffsetDateTime.parse(isoString).toInstant()
        } catch (_: Exception) {
            try {
                Instant.parse(isoString)
            } catch (_: Exception) {
                null
            }
        }
    }
}
