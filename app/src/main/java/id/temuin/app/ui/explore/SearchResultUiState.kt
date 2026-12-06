package id.temuin.app.ui.explore

import id.temuin.app.data.model.Category
import id.temuin.app.data.model.ReportItem

data class SearchResultUiState(
    val query: String = "",
    val categoryId: Int? = null,
    val categoryName: String? = null,
    val selectedType: String = "all", // "all", "lost", "found"
    val sortDescending: Boolean = true,
    val dateFromMillis: Long? = null,
    val dateToMillis: Long? = null,
    val categories: List<Category> = emptyList(),
    val reports: List<ReportItem> = emptyList(),
    val isFilterSheetVisible: Boolean = false,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val isNotAuthenticated: Boolean = false
)
