package id.temuin.app.ui.claim

import id.temuin.app.data.repository.ManageReportData

data class ManageReportUiState(
    val reportId: String = "",
    val data: ManageReportData? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isCancelling: Boolean = false,
    val isCreatingToken: Boolean = false,
    val qrToken: String? = null,
    val qrExpiresAt: String? = null,
    val remainingSeconds: Long = 0,
    val errorMessage: String? = null,
    val showCancelDialog: Boolean = false,
    val cancelSuccess: Boolean = false
) {
    val isProcessing: Boolean
        get() = data?.report?.status == "processing"
}
