package id.temuin.app.ui.profile

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import id.temuin.app.R
import id.temuin.app.data.repository.AuthRepository
import id.temuin.app.data.repository.NotificationRepository
import id.temuin.app.data.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val authRepository: AuthRepository,
    private val notificationRepository: NotificationRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState(isLoading = true))
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = profileRepository.getMyProfile()
            val unreadCount = fetchUnreadNotificationsCount()
            result.fold(
                onSuccess = { data ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            profileData = data,
                            unreadNotificationsCount = unreadCount,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { e ->
                    Log.e("temuin", "Gagal muat Profil: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            unreadNotificationsCount = unreadCount,
                            errorMessage = context.getString(R.string.error_load_failed)
                        )
                    }
                }
            )
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, errorMessage = null) }
            val result = profileRepository.getMyProfile()
            val unreadCount = fetchUnreadNotificationsCount()
            result.fold(
                onSuccess = { data ->
                    _uiState.update {
                        it.copy(
                            isRefreshing = false,
                            profileData = data,
                            unreadNotificationsCount = unreadCount,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { e ->
                    Log.e("temuin", "Gagal muat Profil: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                    _uiState.update {
                        it.copy(
                            isRefreshing = false,
                            unreadNotificationsCount = unreadCount,
                            errorMessage = context.getString(R.string.error_load_failed)
                        )
                    }
                }
            )
        }
    }

    private suspend fun fetchUnreadNotificationsCount(): Int {
        return notificationRepository
            .getNotifications(limit = 1, offset = 0, unreadOnly = true)
            .map { it.unreadCount }
            .getOrDefault(_uiState.value.unreadNotificationsCount)
    }

    fun showLogoutDialog() {
        _uiState.update { it.copy(showLogoutDialog = true) }
    }

    fun dismissLogoutDialog() {
        if (!_uiState.value.isLoggingOut) {
            _uiState.update { it.copy(showLogoutDialog = false) }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoggingOut = true) }
            val result = authRepository.signOut()
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoggingOut = false,
                            showLogoutDialog = false,
                            logoutSuccess = true
                        )
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            isLoggingOut = false,
                            showLogoutDialog = false,
                            errorMessage = context.getString(R.string.error_load_failed)
                        )
                    }
                }
            )
        }
    }

    fun onLogoutNavigated() {
        _uiState.update { it.copy(logoutSuccess = false) }
    }
}
