package id.temuin.app.ui.claim

import id.temuin.app.data.repository.ClaimDetail

data class ClaimStatusUiState(
    val claimId: String = "",
    val claimDetail: ClaimDetail? = null,
    val isLoading: Boolean = false,
    val isCancelling: Boolean = false,
    val showCancelDialog: Boolean = false,
    val errorMessage: String? = null,
    val cancelSuccess: Boolean = false
) {
    val canCancel: Boolean
        get() = claimDetail?.claim?.status in listOf("pending", "approved")
}
