package id.temuin.app.ui.chat

import android.content.Context
import android.util.Log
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
class ConversationListViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConversationListUiState())
    val uiState: StateFlow<ConversationListUiState> = _uiState.asStateFlow()

    init {
        loadConversations()
    }

    fun loadConversations() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = chatRepository.getConversations()
            result.fold(
                onSuccess = { list ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            conversations = list,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { e ->
                    Log.e("temuin", "Gagal muat Daftar Chat: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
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
            val result = chatRepository.getConversations()
            result.fold(
                onSuccess = { list ->
                    _uiState.update {
                        it.copy(
                            isRefreshing = false,
                            conversations = list,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { e ->
                    Log.e("temuin", "Gagal muat Daftar Chat: ${e.javaClass.simpleName}: ${e.message?.take(400)}")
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

    fun onTabSelected(tab: ConversationFilterTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun dismissSecurityBanner() {
        _uiState.update { it.copy(isSecurityBannerDismissed = true) }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleSearch(isOpen: Boolean) {
        _uiState.update {
            it.copy(
                isSearchOpen = isOpen,
                searchQuery = if (!isOpen) "" else it.searchQuery
            )
        }
    }

    fun markAllAsRead() {
        viewModelScope.launch {
            chatRepository.markAllConversationsAsRead().onSuccess {
                loadConversations()
            }
        }
    }
}
