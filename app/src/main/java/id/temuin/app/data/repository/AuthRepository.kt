package id.temuin.app.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

sealed interface AuthSessionStatus {
    data object Initializing : AuthSessionStatus
    data class Authenticated(val email: String? = null) : AuthSessionStatus
    data object NotAuthenticated : AuthSessionStatus
}

sealed interface SignUpResult {
    data object Authenticated : SignUpResult
    data class NeedsEmailConfirmation(val email: String) : SignUpResult
}

interface AuthRepository {
    val sessionStatus: Flow<AuthSessionStatus>

    /** True saat alur pemulihan sandi berlangsung (OTP recovery berhasil, sesi aktif tapi belum ganti sandi) */
    val isPasswordRecoveryInProgress: StateFlow<Boolean>

    fun setPasswordRecoveryInProgress(inProgress: Boolean)

    suspend fun signUp(
        fullName: String,
        email: String,
        phone: String?,
        password: String
    ): Result<SignUpResult>

    suspend fun signIn(
        email: String,
        password: String
    ): Result<Unit>

    suspend fun signOut(): Result<Unit>

    fun getCurrentUserEmail(): String?

    fun getCurrentUserId(): String?

    /** Kirim email pemulihan sandi (kode 6 digit) */
    suspend fun resetPasswordForEmail(email: String): Result<Unit>

    /** Verifikasi OTP pemulihan sandi */
    suspend fun verifyRecoveryOtp(email: String, token: String): Result<Unit>

    /** Verifikasi OTP pendaftaran */
    suspend fun verifySignUpOtp(email: String, token: String): Result<Unit>

    /** Kirim ulang OTP pendaftaran */
    suspend fun resendSignUpOtp(email: String): Result<Unit>

    /** Perbarui kata sandi pengguna yang sedang login */
    suspend fun updatePassword(newPassword: String): Result<Unit>
}
