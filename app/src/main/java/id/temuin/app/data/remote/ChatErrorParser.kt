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

object ChatErrorParser {

    @StringRes
    fun parseErrorMessage(throwable: Throwable): Int {
        val message = throwable.message.orEmpty().lowercase()

        // 1. Gagal unggah media foto chat
        if (throwable is PhotoUploadException || message.contains("photo_upload_failed")) {
            return R.string.error_upload_photo
        }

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

        return when {
            message.contains("not_allowed") -> R.string.error_rpc_not_allowed
            message.contains("not_authenticated") -> R.string.error_rpc_not_authenticated
            message.contains("is_blocked") -> R.string.chat_room_user_blocked_notice
            message.contains("duplicate key") || message.contains("user_blocks_pkey") -> R.string.user_block_success
            else -> R.string.error_load_failed
        }
    }
}
