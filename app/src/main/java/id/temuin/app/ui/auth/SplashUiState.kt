package id.temuin.app.ui.auth

sealed interface SplashDestination {
    data object None : SplashDestination
    data object Home : SplashDestination
    data object Login : SplashDestination
}

data class SplashUiState(
    val destination: SplashDestination = SplashDestination.None,
    val isLoading: Boolean = true
) {
    val isEmpty: Boolean
        get() = destination is SplashDestination.None
}
