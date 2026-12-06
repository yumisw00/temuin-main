package id.temuin.app.ui.claim

import id.temuin.app.data.repository.ClaimDetail

data class ScanQrUiState(
    val claimId: String = "",
    val claimDetail: ClaimDetail? = null,
    val isLoading: Boolean = false,
    val isVerifying: Boolean = false,
    val qrToken: String? = null,
    val errorMessage: String? = null,
    val handoverSuccessClaimId: String? = null,
    val isTorchOn: Boolean = false,
    val showManualInputDialog: Boolean = false,
    val showHandoverDialog: Boolean = false,
    val manualToken: String = ""
)
