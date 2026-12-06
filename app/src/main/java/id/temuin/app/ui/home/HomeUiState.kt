package id.temuin.app.ui.home

import id.temuin.app.data.model.Category
import id.temuin.app.data.model.ReportItem

data class HomeUiState(
    val userName: String = "",
    val categories: List<Category> = emptyList(),
    val reports: List<ReportItem> = emptyList(),
    val selectedType: String = "all", // "all", "lost", atau "found"
    val lostCount: Int = 0,
    val foundCount: Int = 0,
    val selectedAreaFilter: String = "all", // "all", "nearest", "today", "campus"
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val isNotAuthenticated: Boolean = false
)
