package id.temuin.app.ui.report

import id.temuin.app.data.model.Category

data class ReportDetailUiState(
    val type: String = "found", // "found" atau "lost"
    val categories: List<Category> = emptyList(),
    val isLoadingCategories: Boolean = false,
    val title: String = "",
    val categoryId: Int? = null,
    val categoryName: String? = null,
    val eventDateMillis: Long = System.currentTimeMillis(),
    val eventHour: Int = 8,
    val eventMinute: Int = 30,
    val locationName: String = "",
    val description: String = "",
    val custodyNote: String = "",
    val showDatePicker: Boolean = false,
    val showTimePicker: Boolean = false,
    val titleError: String? = null,
    val categoryError: String? = null,
    val locationError: String? = null,
    val descriptionError: String? = null,
    val custodyError: String? = null,
    val canProceed: Boolean = false
)
