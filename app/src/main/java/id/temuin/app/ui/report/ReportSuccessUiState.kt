package id.temuin.app.ui.report

data class ReportSuccessUiState(
    val reportId: String = "",
    val shortId: String = "",
    val type: String = "found",
    val title: String = "",
    val locationName: String = "",
    val primaryPhotoUrl: String? = null,
    val questionsCount: Int = 1,
    val isLoading: Boolean = false,
    val error: String? = null
)
