package id.temuin.app.ui.chat

import id.temuin.app.data.repository.ConversationDetail
import id.temuin.app.data.repository.MessageItem

data class ChatRoomUiState(
    val isLoading: Boolean = false,
    val isSending: Boolean = false,
    val isUploadingMedia: Boolean = false,
    val isReconnecting: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val conversationDetail: ConversationDetail? = null,
    val messages: List<MessageItem> = emptyList(),
    val inputText: String = "",
    val showUserMenuSheet: Boolean = false,
    val showBlockConfirmDialog: Boolean = false,
    val showPhotoSourceDialog: Boolean = false,
    val isOtherUserOnline: Boolean = true
) {
    val isReadOnly: Boolean
        get() = conversationDetail?.conversation?.status == "archived" ||
                conversationDetail?.claim?.status == "completed"

    val isBlocked: Boolean
        get() = conversationDetail?.isBlockedByMe == true

    val canSendMessage: Boolean
        get() = !isReadOnly && !isBlocked && !isSending && !isUploadingMedia && inputText.isNotBlank()
}
