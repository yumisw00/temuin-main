package id.temuin.app.data.repository

import id.temuin.app.data.model.Notification

data class NotificationsResult(
    val items: List<Notification>,
    val totalCount: Int,
    val unreadCount: Int
)

interface NotificationRepository {
    /**
     * Mengambil daftar notifikasi milik pengguna saat ini dengan pagination.
     * Hasil diurutkan berdasarkan created_at desc (terbaru lebih dahulu).
     *
     * @param limit Jumlah notifikasi per halaman
     * @param offset Titik awal pagination
     * @param unreadOnly Jika true, hanya mengambil notifikasi yang belum dibaca (is_read = false)
     */
    suspend fun getNotifications(
        limit: Long = 20,
        offset: Long = 0,
        unreadOnly: Boolean = false
    ): Result<NotificationsResult>

    /**
     * Menandai satu notifikasi sebagai sudah dibaca (is_read = true).
     * Hanya memperbarui kolom `is_read` sesuai GRANT skema database.
     */
    suspend fun markAsRead(notificationId: String): Result<Unit>

    /**
     * Menandai semua notifikasi milik pengguna saat ini sebagai sudah dibaca.
     * Hanya memperbarui kolom `is_read` sesuai GRANT skema database.
     */
    suspend fun markAllAsRead(): Result<Unit>
}
