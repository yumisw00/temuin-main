package id.temuin.app.ui.permission

data class NotificationPermissionUiState(
    val isGranted: Boolean = false,
    val isPermanentlyDenied: Boolean = false,
    val shouldNavigateNext: Boolean = false
)
