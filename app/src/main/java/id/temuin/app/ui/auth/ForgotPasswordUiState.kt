package id.temuin.app.ui.auth

data class ForgotPasswordUiState(
    val email: String = "",
    val emailError: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSent: Boolean = false,
    val snackbarMessage: String? = null
) {
    val isEmpty: Boolean
        get() = email.isBlank()
}
