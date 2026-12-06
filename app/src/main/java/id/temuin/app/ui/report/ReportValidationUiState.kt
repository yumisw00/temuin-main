package id.temuin.app.ui.report

data class ReportValidationUiState(
    val type: String = "found",
    val question: String = "",
    val answerKey: String = "",
    val requireAdditionalEvidence: Boolean = false,
    val isPublishing: Boolean = false,
    val questionError: String? = null,
    val answerKeyError: String? = null,
    val publishError: String? = null,
    val publishedReportId: String? = null,
    val canPublish: Boolean = false
)
