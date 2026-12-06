package id.temuin.app.ui.chat

import android.content.Context
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import id.temuin.app.data.remote.ChatErrorParser
import id.temuin.app.data.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserProfileViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    savedStateHandle: SavedStateHandle,
    @ApplicationContext private val context: Context
) : ViewModel() {

    val userId: String = checkNotNull(savedStateHandle["userId"]) {
        "userId is required"
    }

    private val _uiState = MutableStateFlow(UserProfileUiState())
    val uiState: StateFlow<UserProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = chatRepository.getUserProfile(userId)
            result.fold(
                onSuccess = { data ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            userData = data,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { e ->
                    Log.e("temuin", "Gagal muat Profil Pengguna: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                    val errorRes = ChatErrorParser.parseErrorMessage(e)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = context.getString(errorRes)
                        )
                    }
                }
            )
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, errorMessage = null) }
            val result = chatRepository.getUserProfile(userId)
            result.fold(
                onSuccess = { data ->
                    _uiState.update {
                        it.copy(
                            isRefreshing = false,
                            userData = data,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { e ->
                    Log.e("temuin", "Gagal muat Profil Pengguna: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                    val errorRes = ChatErrorParser.parseErrorMessage(e)
                    _uiState.update {
                        it.copy(
                            isRefreshing = false,
                            errorMessage = context.getString(errorRes)
                        )
                    }
                }
            )
        }
    }
}
