package id.temuin.app.ui.chat

import id.temuin.app.data.repository.ConversationItem

enum class ConversationFilterTab {
    ALL,
    ACTIVE,
    COMPLETED
}

data class ConversationListUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val conversations: List<ConversationItem> = emptyList(),
    val selectedTab: ConversationFilterTab = ConversationFilterTab.ALL,
    val isSecurityBannerDismissed: Boolean = false,
    val searchQuery: String = "",
    val isSearchOpen: Boolean = false
) {
    val filteredConversations: List<ConversationItem>
        get() {
            var list = when (selectedTab) {
                ConversationFilterTab.ALL -> conversations
                ConversationFilterTab.ACTIVE -> conversations.filter { it.conversation.status == "active" }
                ConversationFilterTab.COMPLETED -> conversations.filter { it.conversation.status == "archived" || it.claimStatus == "completed" }
            }
            if (searchQuery.isNotBlank()) {
                val query = searchQuery.trim().lowercase()
                list = list.filter {
                    it.otherUser.fullName.lowercase().contains(query) ||
                    it.report.title.lowercase().contains(query) ||
                    it.lastMessage?.body?.lowercase()?.contains(query) == true
                }
            }
            return list
        }

    val allCount: Int get() = conversations.size
    val activeCount: Int get() = conversations.count { it.conversation.status == "active" }
    val completedCount: Int get() = conversations.count { it.conversation.status == "archived" || it.claimStatus == "completed" }
    val totalUnreadCount: Int get() = conversations.sumOf { it.unreadCount }
}
