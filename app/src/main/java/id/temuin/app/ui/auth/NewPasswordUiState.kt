package id.temuin.app.ui.auth

enum class PasswordStrength {
    EMPTY,
    WEAK,
    MEDIUM,
    STRONG
}

data class NewPasswordUiState(
    val password: String = "",
    val passwordError: String? = null,
    val confirmPassword: String = "",
    val confirmPasswordError: String? = null,
    val passwordVisible: Boolean = false,
    val confirmPasswordVisible: Boolean = false,
    val hasMinLength: Boolean = false,
    val hasUpperAndLower: Boolean = false,
    val hasNumberOrSymbol: Boolean = false,
    val passwordsMatch: Boolean = false,
    val strength: PasswordStrength = PasswordStrength.EMPTY,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false,
    val snackbarMessage: String? = null
) {
    val isEmpty: Boolean
        get() = password.isBlank() && confirmPassword.isBlank()

    val isFormValid: Boolean
        get() = hasMinLength && hasUpperAndLower && hasNumberOrSymbol && passwordsMatch
}
