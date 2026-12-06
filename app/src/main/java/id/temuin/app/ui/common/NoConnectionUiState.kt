package id.temuin.app.ui.common

data class NoConnectionUiState(
    val isChecking: Boolean = false,
    val isOnline: Boolean = false,
    val errorMessage: String? = null,
    val shouldNavigateBack: Boolean = false
)
