package id.temuin.app.ui.notification

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import id.temuin.app.R
import id.temuin.app.data.repository.NotificationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationUiState(isLoading = true))
    val uiState: StateFlow<NotificationUiState> = _uiState.asStateFlow()

    private val pageSize: Long = 20L

    init {
        loadNotifications()
    }

    fun setFilter(filter: NotificationFilter) {
        if (_uiState.value.filter == filter) return
        _uiState.update { it.copy(filter = filter) }
        loadNotifications()
    }

    fun loadNotifications(isRefresh: Boolean = false) {
        viewModelScope.launch {
            val currentFilter = _uiState.value.filter
            val unreadOnly = currentFilter == NotificationFilter.UNREAD
            _uiState.update {
                it.copy(
                    isLoading = !isRefresh,
                    isRefreshing = isRefresh,
                    errorMessage = null
                )
            }
            val result = notificationRepository.getNotifications(
                limit = pageSize,
                offset = 0,
                unreadOnly = unreadOnly
            )
            result.fold(
                onSuccess = { res ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            notifications = res.items,
                            totalCount = res.totalCount,
                            unreadCount = res.unreadCount,
                            hasMore = res.items.size < res.totalCount,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { e ->
                    Log.e("temuin", "Gagal muat Notifikasi: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = context.getString(R.string.notification_error_desc)
                        )
                    }
                }
            )
        }
    }

    fun loadMore() {
        val currentState = _uiState.value
        if (!currentState.hasMore || currentState.isLoadingMore || currentState.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }
            val currentCount = currentState.notifications.size.toLong()
            val unreadOnly = currentState.filter == NotificationFilter.UNREAD
            val result = notificationRepository.getNotifications(
                limit = pageSize,
                offset = currentCount,
                unreadOnly = unreadOnly
            )
            result.fold(
                onSuccess = { res ->
                    _uiState.update {
                        val updatedList = it.notifications + res.items
                        it.copy(
                            isLoadingMore = false,
                            notifications = updatedList,
                            totalCount = res.totalCount,
                            unreadCount = res.unreadCount,
                            hasMore = updatedList.size < res.totalCount
                        )
                    }
                },
                onFailure = { e ->
                    Log.e("temuin", "Gagal muat Notifikasi (Lanjutan): ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                    _uiState.update { it.copy(isLoadingMore = false) }
                }
            )
        }
    }

    fun markAsRead(notificationId: String) {
        val target = _uiState.value.notifications.find { it.id == notificationId }
        if (target == null || target.isRead) return

        val previousNotifications = _uiState.value.notifications
        val previousUnreadCount = _uiState.value.unreadCount

        // Optimistic UI update
        _uiState.update { state ->
            val updatedList = state.notifications.map { notif ->
                if (notif.id == notificationId) notif.copy(isRead = true) else notif
            }
            state.copy(
                notifications = if (state.filter == NotificationFilter.UNREAD) {
                    updatedList.filter { !it.isRead }
                } else {
                    updatedList
                },
                unreadCount = (state.unreadCount - 1).coerceAtLeast(0)
            )
        }

        viewModelScope.launch {
            val result = notificationRepository.markAsRead(notificationId)
            if (result.isFailure) {
                // Revert jika gagal
                _uiState.update { state ->
                    state.copy(
                        notifications = previousNotifications,
                        unreadCount = previousUnreadCount
                    )
                }
            }
        }
    }

    fun markAllAsRead() {
        val currentState = _uiState.value
        if (currentState.unreadCount == 0 || currentState.isMarkingAllRead) return

        val previousNotifications = currentState.notifications
        val previousUnreadCount = currentState.unreadCount

        // Optimistic UI update
        _uiState.update { state ->
            state.copy(
                isMarkingAllRead = true,
                notifications = if (state.filter == NotificationFilter.UNREAD) {
                    emptyList()
                } else {
                    state.notifications.map { it.copy(isRead = true) }
                },
                unreadCount = 0
            )
        }

        viewModelScope.launch {
            val result = notificationRepository.markAllAsRead()
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isMarkingAllRead = false) }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            isMarkingAllRead = false,
                            notifications = previousNotifications,
                            unreadCount = previousUnreadCount
                        )
                    }
                }
            )
        }
    }
}
