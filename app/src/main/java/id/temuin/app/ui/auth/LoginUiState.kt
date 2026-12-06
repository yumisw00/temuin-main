package id.temuin.app.ui.auth

data class LoginUiState(
    val email: String = "",
    val emailError: String? = null,
    val password: String = "",
    val passwordError: String? = null,
    val rememberMe: Boolean = false,
    val passwordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false,
    val snackbarMessage: String? = null
) {
    val isEmpty: Boolean
        get() = email.isBlank() && password.isBlank()
}
