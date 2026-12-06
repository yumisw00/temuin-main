package id.temuin.app.ui.settings

/**
 * State UI untuk Layar 42: Keamanan & Privasi
 */
data class SecurityPrivacyUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val isEmpty: Boolean = false,
    val errorMessage: String? = null,
    val hasLoadedData: Boolean = false,

    // Preferensi Notifikasi (disimpan ke user_private.notify_push dan notify_email)
    val notifyPush: Boolean = true,
    val notifyEmail: Boolean = true,
    val initialNotifyPush: Boolean = true,
    val initialNotifyEmail: Boolean = true,

    // Pengaturan Privasi (UI toggle dari desain)
    val phoneVisibilityHidden: Boolean = false,
    val publicProfileVisible: Boolean = true,

    // Keamanan Akun
    val twoFactorEnabled: Boolean = true,
    val passwordChangedAt: String? = null,
    val accountCreatedAt: String = "",
    val activeDevicesCount: Int = 0,
    val blockedUsersCount: Int = 0,

    // Pesan feedback (Snackbar)
    val snackbarMessage: String? = null,

    // Sheet Ubah Kata Sandi
    val showChangePasswordSheet: Boolean = false,
    val newPassword: String = "",
    val confirmPassword: String = "",
    val isNewPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val newPasswordError: String? = null,
    val confirmPasswordError: String? = null,
    val isChangingPassword: Boolean = false,
    val changePasswordError: String? = null
) {
    val hasChanges: Boolean
        get() = notifyPush != initialNotifyPush || notifyEmail != initialNotifyEmail

    val canSave: Boolean
        get() = !isLoading && !isSaving && hasLoadedData
}
