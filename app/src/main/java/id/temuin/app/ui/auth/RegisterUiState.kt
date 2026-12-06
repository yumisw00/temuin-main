package id.temuin.app.ui.auth

data class RegisterUiState(
    val fullName: String = "",
    val nameError: String? = null,
    val phone: String = "",
    val phoneError: String? = null,
    val email: String = "",
    val emailError: String? = null,
    val password: String = "",
    val passwordError: String? = null,
    val isTermsAccepted: Boolean = false,
    val termsError: String? = null,
    val passwordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val generalError: String? = null,
    val isSuccess: Boolean = false,
    val needsPermissionOnboarding: Boolean = false,
    val needsEmailConfirmation: Boolean = false,
    val confirmationEmail: String = "",
    val snackbarMessage: String? = null
) {
    val isEmpty: Boolean
        get() = fullName.isBlank() && phone.isBlank() && email.isBlank() && password.isBlank()
}
