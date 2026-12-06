package id.temuin.app.ui.explore

import id.temuin.app.data.model.ReportDetail

data class ItemDetailUiState(
    val reportId: String = "",
    val detail: ReportDetail? = null,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val isNotAuthenticated: Boolean = false,
    val currentUserId: String? = null,
    val conversationId: String? = null
)
