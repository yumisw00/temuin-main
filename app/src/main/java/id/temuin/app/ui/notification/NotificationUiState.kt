package id.temuin.app.ui.notification

import id.temuin.app.data.model.Notification

enum class NotificationFilter {
    ALL,
    UNREAD
}

/**
 * State untuk Layar 44 (Notifikasi).
 * Memuat state loading, pagination, error, empty, dan success.
 */
data class NotificationUiState(
    val filter: NotificationFilter = NotificationFilter.ALL,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = false,
    val notifications: List<Notification> = emptyList(),
    val totalCount: Int = 0,
    val unreadCount: Int = 0,
    val errorMessage: String? = null,
    val isMarkingAllRead: Boolean = false
) {
    val isEmpty: Boolean
        get() = !isLoading && errorMessage == null && notifications.isEmpty()
}
