package id.temuin.app.ui.chat

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import id.temuin.app.R
import id.temuin.app.data.model.Message
import id.temuin.app.data.remote.ChatErrorParser
import id.temuin.app.data.repository.ChatRepository
import id.temuin.app.data.repository.MessageItem
import id.temuin.app.util.ImageCompressor
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ChatRoomViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    savedStateHandle: SavedStateHandle,
    @ApplicationContext private val context: Context
) : ViewModel() {

    val conversationId: String = checkNotNull(savedStateHandle["conversationId"]) {
        "conversationId is required"
    }

    private val _uiState = MutableStateFlow(ChatRoomUiState())
    val uiState: StateFlow<ChatRoomUiState> = _uiState.asStateFlow()

    private var realtimeJob: Job? = null

    init {
        loadData()
        startRealtimeSubscription()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val detailResult = chatRepository.getConversationDetail(conversationId)
            val messagesResult = chatRepository.getMessages(conversationId)

            if (detailResult.isSuccess && messagesResult.isSuccess) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        conversationDetail = detailResult.getOrNull(),
                        messages = messagesResult.getOrDefault(emptyList()),
                        errorMessage = null
                    )
                }
                // Tandai pesan sudah dibaca
                chatRepository.markConversationAsRead(conversationId)
            } else {
                val error = detailResult.exceptionOrNull() ?: messagesResult.exceptionOrNull()
                if (error != null) {
                    Log.e("temuin", "Gagal muat Ruang Chat: ${error.javaClass.simpleName}: ${error.message?.take(400)}")
                }
                val errorRes = error?.let { ChatErrorParser.parseErrorMessage(it) } ?: R.string.error_load_failed
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = context.getString(errorRes)
                    )
                }
            }
        }
    }

    private fun startRealtimeSubscription() {
        realtimeJob?.cancel()
        realtimeJob = viewModelScope.launch {
            chatRepository.subscribeMessages(conversationId)
                .catch { e ->
                    Log.e("temuin", "Gagal muat Ruang Chat (Realtime): ${e.javaClass.simpleName}: ${e.message?.take(400)}")
                    _uiState.update { it.copy(isReconnecting = true) }
                }
                .collect { incomingItem ->
                    _uiState.update { state ->
                        // Deduplikasi berdasarkan ID pesan
                        val exists = state.messages.any { it.message.id == incomingItem.message.id }
                        if (exists) {
                            state.copy(isReconnecting = false)
                        } else {
                            state.copy(
                                messages = state.messages + incomingItem,
                                isReconnecting = false
                            )
                        }
                    }

                    // Jika pesan dari lawan bicara, tandai sudah dibaca
                    if (!incomingItem.isFromMe) {
                        chatRepository.markConversationAsRead(conversationId)
                    }
                }
        }
    }

    fun onInputTextChanged(text: String) {
        _uiState.update { it.copy(inputText = text) }
    }

    fun sendMessage() {
        val text = _uiState.value.inputText.trim()
        if (text.isBlank() || _uiState.value.isSending) return

        val clientTempId = UUID.randomUUID().toString()
        val currentUserId = _uiState.value.conversationDetail?.currentUserId.orEmpty()

        // Tambahkan pesan optimis ke state lokal
        val optimisticMessage = MessageItem(
            message = Message(
                id = clientTempId,
                conversationId = conversationId,
                senderId = currentUserId,
                kind = "text",
                body = text,
                createdAt = Instant.now().toString()
            ),
            isFromMe = true,
            isDelivered = false
        )

        _uiState.update {
            it.copy(
                inputText = "",
                isSending = true,
                messages = it.messages + optimisticMessage
            )
        }

        viewModelScope.launch {
            val result = chatRepository.sendMessage(
                conversationId = conversationId,
                body = text,
                clientTempId = clientTempId
            )

            result.fold(
                onSuccess = { deliveredItem ->
                    _uiState.update { state ->
                        val updatedList = state.messages.map { item ->
                            if (item.message.id == clientTempId) deliveredItem else item
                        }
                        state.copy(isSending = false, messages = updatedList)
                    }
                },
                onFailure = { throwable ->
                    val errorRes = ChatErrorParser.parseErrorMessage(throwable)
                    _uiState.update { state ->
                        // Hapus pesan optimis jika gagal kirim
                        val updatedList = state.messages.filterNot { it.message.id == clientTempId }
                        state.copy(
                            isSending = false,
                            messages = updatedList,
                            errorMessage = context.getString(errorRes)
                        )
                    }
                }
            )
        }
    }

    fun sendPhotoMessage(uri: Uri) {
        if (_uiState.value.isUploadingMedia) return

        viewModelScope.launch {
            _uiState.update { it.copy(isUploadingMedia = true, showPhotoSourceDialog = false) }

            val compressedBytes = ImageCompressor.compressFromUri(context, uri)
            if (compressedBytes == null) {
                _uiState.update {
                    it.copy(
                        isUploadingMedia = false,
                        errorMessage = context.getString(R.string.report_error_save_failed)
                    )
                }
                return@launch
            }

            val fileName = "${UUID.randomUUID()}.jpg"
            val uploadResult = chatRepository.uploadChatMedia(conversationId, compressedBytes, fileName)

            uploadResult.fold(
                onSuccess = { storagePath ->
                    val clientTempId = UUID.randomUUID().toString()
                    val sendResult = chatRepository.sendMessage(
                        conversationId = conversationId,
                        body = null,
                        mediaPath = storagePath,
                        clientTempId = clientTempId
                    )

                    sendResult.fold(
                        onSuccess = { deliveredItem ->
                            _uiState.update { state ->
                                val exists = state.messages.any { it.message.id == deliveredItem.message.id }
                                state.copy(
                                    isUploadingMedia = false,
                                    messages = if (exists) state.messages else state.messages + deliveredItem
                                )
                            }
                        },
                        onFailure = { throwable ->
                            Log.e("ChatRoomViewModel", "Kirim pesan media gagal: ${throwable.javaClass.simpleName}")
                            val errorRes = ChatErrorParser.parseErrorMessage(throwable)
                            _uiState.update {
                                it.copy(
                                    isUploadingMedia = false,
                                    errorMessage = context.getString(errorRes)
                                )
                            }
                        }
                    )
                },
                onFailure = { throwable ->
                    Log.e("ChatRoomViewModel", "Unggah media chat gagal: ${throwable.javaClass.simpleName}")
                    _uiState.update {
                        it.copy(
                            isUploadingMedia = false,
                            errorMessage = context.getString(R.string.error_upload_photo)
                        )
                    }
                }
            )
        }
    }

    fun showUserMenu(show: Boolean) {
        _uiState.update { it.copy(showUserMenuSheet = show) }
    }

    fun showBlockConfirmDialog(show: Boolean) {
        _uiState.update { it.copy(showBlockConfirmDialog = show) }
    }

    fun showPhotoSourceDialog(show: Boolean) {
        _uiState.update { it.copy(showPhotoSourceDialog = show) }
    }

    fun blockUser() {
        val otherUserId = _uiState.value.conversationDetail?.otherUser?.id ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(showBlockConfirmDialog = false, showUserMenuSheet = false) }
            val result = chatRepository.blockUser(otherUserId)
            result.fold(
                onSuccess = {
                    _uiState.update { state ->
                        state.copy(
                            conversationDetail = state.conversationDetail?.copy(isBlockedByMe = true),
                            infoMessage = context.getString(R.string.user_block_success)
                        )
                    }
                },
                onFailure = { throwable ->
                    val errorRes = ChatErrorParser.parseErrorMessage(throwable)
                    _uiState.update { it.copy(errorMessage = context.getString(errorRes)) }
                }
            )
        }
    }

    fun unblockUser() {
        val otherUserId = _uiState.value.conversationDetail?.otherUser?.id ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(showUserMenuSheet = false) }
            val result = chatRepository.unblockUser(otherUserId)
            result.fold(
                onSuccess = {
                    _uiState.update { state ->
                        state.copy(
                            conversationDetail = state.conversationDetail?.copy(isBlockedByMe = false),
                            infoMessage = context.getString(R.string.user_unblock_success)
                        )
                    }
                },
                onFailure = { throwable ->
                    val errorRes = ChatErrorParser.parseErrorMessage(throwable)
                    _uiState.update { it.copy(errorMessage = context.getString(errorRes)) }
                }
            )
        }
    }

    fun clearInfoMessage() {
        _uiState.update { it.copy(infoMessage = null) }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        realtimeJob?.cancel()
    }
}
