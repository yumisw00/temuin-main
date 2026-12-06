package id.temuin.app.ui.permission

data class CameraPermissionUiState(
    val isGranted: Boolean = false,
    val isPermanentlyDenied: Boolean = false,
    val shouldNavigateNext: Boolean = false
)
