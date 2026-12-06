package id.temuin.app.ui.chat

import id.temuin.app.data.repository.UserProfileData

data class UserProfileUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val userData: UserProfileData? = null
)
