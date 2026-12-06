package id.temuin.app.ui.auth

data class OtpRegisterUiState(
    val email: String = "",
    val otp: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isOtpError: Boolean = false,
    val isVerified: Boolean = false,
    val remainingSeconds: Int = 60
) {
    val isEmpty: Boolean
        get() = otp.isBlank()
}
