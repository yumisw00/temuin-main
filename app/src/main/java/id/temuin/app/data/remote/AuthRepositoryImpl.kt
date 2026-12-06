package id.temuin.app.data.remote

import android.util.Log
import id.temuin.app.data.repository.AuthRepository
import id.temuin.app.data.repository.AuthSessionStatus
import id.temuin.app.data.repository.SignUpResult
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val auth: Auth
) : AuthRepository {

    private val _isPasswordRecoveryInProgress = MutableStateFlow(false)
    override val isPasswordRecoveryInProgress: StateFlow<Boolean> =
        _isPasswordRecoveryInProgress.asStateFlow()

    override fun setPasswordRecoveryInProgress(inProgress: Boolean) {
        _isPasswordRecoveryInProgress.value = inProgress
    }

    override val sessionStatus: Flow<AuthSessionStatus> = auth.sessionStatus.map { status ->
        when (status) {
            is SessionStatus.Initializing -> AuthSessionStatus.Initializing
            is SessionStatus.Authenticated -> AuthSessionStatus.Authenticated(
                status.session.user?.email ?: auth.currentUserOrNull()?.email
            )
            is SessionStatus.NotAuthenticated -> AuthSessionStatus.NotAuthenticated
            is SessionStatus.RefreshFailure -> AuthSessionStatus.NotAuthenticated
        }
    }

    override suspend fun signUp(
        fullName: String,
        email: String,
        phone: String?,
        password: String
    ): Result<SignUpResult> {
        return runCatching {
            auth.signUpWith(Email) {
                this.email = email
                this.password = password
                data = buildJsonObject {
                    put("full_name", fullName)
                    if (!phone.isNullOrBlank()) {
                        put("phone", phone)
                    }
                }
            }

            val session = auth.currentSessionOrNull()
            if (session != null) {
                SignUpResult.Authenticated
            } else {
                SignUpResult.NeedsEmailConfirmation(email)
            }
        }.onFailure { throwable ->
            Log.e("AuthRepository", "signUp failed: ${throwable.message}", throwable)
        }
    }

    override suspend fun signIn(
        email: String,
        password: String
    ): Result<Unit> {
        return runCatching {
            auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
        }.onFailure { throwable ->
            Log.e("AuthRepository", "signIn failed: ${throwable.message}", throwable)
        }
    }

    override suspend fun signOut(): Result<Unit> {
        return runCatching {
            _isPasswordRecoveryInProgress.value = false
            auth.signOut()
        }
    }

    override fun getCurrentUserEmail(): String? {
        return auth.currentUserOrNull()?.email
    }

    override fun getCurrentUserId(): String? {
        return auth.currentUserOrNull()?.id
    }

    override suspend fun resetPasswordForEmail(email: String): Result<Unit> {
        return runCatching {
            auth.resetPasswordForEmail(email)
        }
    }

    override suspend fun verifyRecoveryOtp(email: String, token: String): Result<Unit> {
        return runCatching {
            auth.verifyEmailOtp(
                type = OtpType.Email.RECOVERY,
                email = email,
                token = token
            )
            _isPasswordRecoveryInProgress.value = true
        }
    }

    override suspend fun verifySignUpOtp(email: String, token: String): Result<Unit> {
        return runCatching {
            auth.verifyEmailOtp(
                type = OtpType.Email.SIGNUP,
                email = email,
                token = token
            )
        }
    }

    override suspend fun resendSignUpOtp(email: String): Result<Unit> {
        return runCatching {
            auth.resendEmail(OtpType.Email.SIGNUP, email)
        }
    }

    override suspend fun updatePassword(newPassword: String): Result<Unit> {
        return runCatching {
            auth.updateUser {
                password = newPassword
            }
        }
    }
}
