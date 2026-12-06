package id.temuin.app.data.remote

import androidx.annotation.StringRes
import id.temuin.app.R
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketException
import java.net.UnknownHostException

object AuthErrorParser {

    @StringRes
    fun parseErrorMessage(throwable: Throwable): Int {
        val message = throwable.message.orEmpty().lowercase()

        // 1. Masalah koneksi / jaringan
        if (throwable is UnknownHostException ||
            throwable is ConnectException ||
            throwable is SocketTimeoutException ||
            throwable is ConnectTimeoutException ||
            throwable is HttpRequestTimeoutException ||
            throwable is SocketException ||
            (throwable is IOException && !message.contains("supabase"))
        ) {
            return R.string.error_auth_no_connection
        }

        // 2. Kredensial salah
        if (message.contains("invalid login credentials") ||
            message.contains("invalid credentials") ||
            message.contains("invalid_grant") ||
            message.contains("wrong password") ||
            message.contains("user not found")
        ) {
            return R.string.error_auth_invalid_credentials
        }

        // 3. Email sudah terdaftar
        if (message.contains("user already registered") ||
            message.contains("already registered") ||
            message.contains("user_already_exists") ||
            message.contains("email already in use") ||
            message.contains("email_exists")
        ) {
            return R.string.error_auth_user_already_registered
        }

        // 4. Kata sandi terlalu lemah
        if (message.contains("password should be at least") ||
            message.contains("weak password") ||
            message.contains("password is too weak") ||
            message.contains("password too short")
        ) {
            return R.string.error_auth_weak_password
        }

        // 5. Terlalu banyak percobaan / rate limit
        if (message.contains("rate limit") ||
            message.contains("too many requests") ||
            message.contains("over_request_rate_limit") ||
            message.contains("429")
        ) {
            return R.string.error_auth_rate_limit
        }

        // 6. OTP salah / kedaluwarsa
        if (message.contains("otp_expired") ||
            message.contains("token has expired") ||
            message.contains("invalid otp") ||
            message.contains("otp_disabled") ||
            message.contains("token is expired or invalid")
        ) {
            return R.string.error_auth_otp_invalid
        }

        // 7. Batas pengiriman email (kirim ulang OTP)
        if (message.contains("email_rate_limit") ||
            message.contains("for security purposes") ||
            message.contains("email rate limit")
        ) {
            return R.string.error_auth_email_rate_limit
        }

        // 8. Kata sandi baru sama dengan yang lama
        if (message.contains("same_password") ||
            message.contains("different from the old password") ||
            message.contains("new password should be different") ||
            message.contains("password is the same")
        ) {
            return R.string.error_auth_same_password
        }

        // 9. Gagal mengirim email konfirmasi (SMTP Supabase bermasalah / kuota habis)
        if (message.contains("error sending confirmation email") ||
            message.contains("error sending confirmation mail") ||
            message.contains("error sending email") ||
            message.contains("unexpected_failure")
        ) {
            return R.string.error_auth_email_send_failed
        }

        // 10. Galat umum
        return R.string.error_auth_generic
    }
}
