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

object ReportErrorParser {

    @StringRes
    fun parseErrorMessage(throwable: Throwable): Int {
        val message = throwable.message.orEmpty().lowercase()

        // 1. Gagal unggah foto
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

        // 2. Data tidak ditemukan
        if (message.contains("pgrst116") || message.contains("not found") || message.contains("0 rows")) {
            return R.string.error_report_not_found
        }

        // 3. Galat umum
        return R.string.error_load_failed
    }
}
