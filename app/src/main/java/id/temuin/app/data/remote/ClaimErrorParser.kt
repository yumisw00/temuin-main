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

object ClaimErrorParser {

    @StringRes
    fun parseErrorMessage(throwable: Throwable): Int {
        val message = throwable.message.orEmpty().lowercase()

        // 1. Gagal unggah bukti foto
        if (throwable is PhotoUploadException || message.contains("photo_upload_failed")) {
            return R.string.error_upload_photo
        }

        // 2. Masalah jaringan / koneksi
        if (throwable is UnknownHostException ||
            throwable is ConnectException ||
            throwable is SocketTimeoutException ||
            throwable is ConnectTimeoutException ||
            throwable is HttpRequestTimeoutException ||
            throwable is SocketException ||
            (throwable is IOException && !message.contains("supabase"))
        ) {
            return R.string.error_no_connection
        }

        // 2. Kode galat RPC spesifik dari PostgreSQL
        return when {
            message.contains("not_allowed") -> R.string.error_rpc_not_allowed
            message.contains("claim_not_pending") -> R.string.error_rpc_claim_not_pending
            message.contains("report_not_active") -> R.string.error_rpc_report_not_active
            message.contains("claim_not_approved") -> R.string.error_rpc_claim_not_approved
            message.contains("invalid_token") -> R.string.error_rpc_invalid_token
            message.contains("token_expired") -> R.string.error_rpc_token_expired
            message.contains("handover_not_pending") -> R.string.error_rpc_handover_not_pending
            message.contains("report_not_cancellable") -> R.string.error_rpc_report_not_cancellable
            message.contains("claim_not_found") -> R.string.error_rpc_claim_not_found
            message.contains("report_not_found") -> R.string.error_rpc_report_not_found
            message.contains("not_authenticated") -> R.string.error_rpc_not_authenticated
            message.contains("claim_not_cancellable") -> R.string.error_rpc_claim_not_cancellable
            message.contains("handover_already_completed") -> R.string.error_rpc_handover_already_completed

            // RLS dan unique constraints
            message.contains("claims_one_active_per_user") || message.contains("duplicate key") ->
                R.string.error_claim_already_exists
            message.contains("row-level security") || message.contains("violates row-level") ->
                R.string.error_claim_own_report

            else -> R.string.error_claim_failed
        }
    }
}
