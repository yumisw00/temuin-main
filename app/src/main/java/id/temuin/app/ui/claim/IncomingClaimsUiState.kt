package id.temuin.app.ui.claim

import id.temuin.app.data.model.Report
import id.temuin.app.data.repository.IncomingClaim

data class IncomingClaimsUiState(
    val reportId: String = "",
    val report: Report? = null,
    val reportPrimaryPhotoUrl: String? = null,
    val claims: List<IncomingClaim> = emptyList(),
    val isLoading: Boolean = false,
    val isActionLoading: Boolean = false,
    val errorMessage: String? = null,
    val actionSuccessMessage: String? = null,
    val showApproveDialogFor: IncomingClaim? = null,
    val showRejectDialogFor: IncomingClaim? = null,
    val rejectionReason: String = "",
    val approvedConversationId: String? = null
)
