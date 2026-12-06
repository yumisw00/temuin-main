package id.temuin.app.ui.profile

import id.temuin.app.data.repository.MyProfileData

/**
 * State untuk Layar 37 (Profil Saya)
 * Memuat kondisi: loading, isRefreshing, error, kosong, dan sukses.
 */
data class ProfileUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val profileData: MyProfileData? = null,
    val unreadNotificationsCount: Int = 0,
    val showLogoutDialog: Boolean = false,
    val isLoggingOut: Boolean = false,
    val logoutSuccess: Boolean = false
) {
    val isEmpty: Boolean
        get() = !isLoading && errorMessage == null && profileData == null

    val hasUnreadNotifications: Boolean
        get() = unreadNotificationsCount > 0
}
