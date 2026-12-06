package id.temuin.app.data.remote

import android.util.Log
import id.temuin.app.data.model.Notification
import id.temuin.app.data.repository.NotificationRepository
import id.temuin.app.data.repository.NotificationsResult
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.query.Count
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepositoryImpl @Inject constructor(
    private val postgrest: Postgrest,
    private val auth: Auth
) : NotificationRepository {

    override suspend fun getNotifications(
        limit: Long,
        offset: Long,
        unreadOnly: Boolean
    ): Result<NotificationsResult> {
        return runCatching {
            val user = auth.currentUserOrNull()
                ?: throw IllegalStateException("Pengguna belum terautentikasi")
            val userId = user.id

            val queryResult = postgrest.from("notifications")
                .select {
                    count(Count.EXACT)
                    filter {
                        eq("user_id", userId)
                        if (unreadOnly) {
                            eq("is_read", false)
                        }
                    }
                    order("created_at", Order.DESCENDING)
                    range(offset, offset + limit - 1)
                }

            val totalCount = queryResult.countOrNull()?.toInt() ?: 0
            val items = queryResult.decodeList<Notification>()

            val unreadCount = if (!unreadOnly) {
                try {
                    val countResult = postgrest.from("notifications")
                        .select {
                            filter {
                                eq("user_id", userId)
                                eq("is_read", false)
                            }
                            count(Count.EXACT)
                        }
                    countResult.countOrNull()?.toInt() ?: items.count { !it.isRead }
                } catch (e: Exception) {
                    Log.e("temuin", "Gagal muat Notifikasi (jumlah belum dibaca): ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                    items.count { !it.isRead }
                }
            } else {
                totalCount
            }

            NotificationsResult(
                items = items,
                totalCount = if (totalCount > 0) totalCount else (offset.toInt() + items.size),
                unreadCount = unreadCount
            )
        }.onFailure { e ->
            Log.e("temuin", "Gagal muat Notifikasi: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
        }
    }

    override suspend fun markAsRead(notificationId: String): Result<Unit> {
        return runCatching {
            val user = auth.currentUserOrNull()
                ?: throw IllegalStateException("Pengguna belum terautentikasi")
            postgrest.from("notifications")
                .update(
                    buildJsonObject {
                        put("is_read", true)
                    }
                ) {
                    filter {
                        eq("id", notificationId)
                        eq("user_id", user.id)
                    }
                }
        }
    }

    override suspend fun markAllAsRead(): Result<Unit> {
        return runCatching {
            val user = auth.currentUserOrNull()
                ?: throw IllegalStateException("Pengguna belum terautentikasi")
            postgrest.from("notifications")
                .update(
                    buildJsonObject {
                        put("is_read", true)
                    }
                ) {
                    filter {
                        eq("user_id", user.id)
                        eq("is_read", false)
                    }
                }
        }
    }
}
