package id.temuin.app.ui.chat

import id.temuin.app.data.model.Profile

data class ReportUserUiState(
    val isLoadingUser: Boolean = false,
    val isSubmitting: Boolean = false,
    val isReportSaved: Boolean = false,
    val isBlockSaved: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
    val targetUser: Profile? = null,
    val targetUserAvatarUrl: String? = null,
    val contextSubtitle: String = "",
    val selectedReason: String = "",
    val details: String = ""
) {
    val canSubmit: Boolean
        get() = !isSubmitting && selectedReason.isNotBlank() && (!isReportSaved || !isBlockSaved)
}
