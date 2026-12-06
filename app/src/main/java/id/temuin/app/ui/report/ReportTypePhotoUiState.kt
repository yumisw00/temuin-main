package id.temuin.app.ui.report

import id.temuin.app.data.model.ReportDraftPhoto

data class ReportTypePhotoUiState(
    val selectedType: String? = null, // "found" atau "lost"
    val photos: List<ReportDraftPhoto> = emptyList(),
    val isCompressing: Boolean = false,
    val errorMessage: String? = null,
    val canProceed: Boolean = false,
    val showExitDialog: Boolean = false,
    val showSourcePickerSheet: Boolean = false,
    val isNotAuthenticated: Boolean = false
)
