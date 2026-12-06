package id.temuin.app.ui.chat

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.ChatBubble
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import id.temuin.app.R
import id.temuin.app.data.model.Conversation
import id.temuin.app.data.model.Message
import id.temuin.app.data.model.Profile
import id.temuin.app.data.model.Report
import id.temuin.app.data.repository.ConversationItem
import id.temuin.app.ui.components.EmptyStateView
import id.temuin.app.ui.components.ErrorStateView
import id.temuin.app.ui.components.StatusBadge
import id.temuin.app.ui.components.StatusBadgeVariant
import id.temuin.app.ui.components.TemuBottomNav
import id.temuin.app.ui.components.TemuNavTab
import id.temuin.app.ui.components.TemuTextField
import id.temuin.app.ui.theme.TemuBadgeCompletedBg
import id.temuin.app.ui.theme.TemuBadgeFoundText
import id.temuin.app.ui.theme.TemuBadgeShape
import id.temuin.app.ui.theme.TemuBannerIconShape
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBlueLight
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuCardShape
import id.temuin.app.ui.theme.TemuChipShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuInputShape
import id.temuin.app.ui.theme.TemuSmallButtonShape
import id.temuin.app.ui.theme.TemuSuccess
import id.temuin.app.ui.theme.TemuSuccessLight
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme
import id.temuin.app.util.TimeUtils
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ARCHIVE_SHORT_DATE_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMM", Locale("id", "ID"))
private val JAKARTA_ZONE: ZoneId = ZoneId.of("Asia/Jakarta")

@Composable
fun ConversationListScreen(
    onNavigateToChatRoom: (conversationId: String) -> Unit,
    onNavigateToTab: (TemuNavTab) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ConversationListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ConversationListContent(
        uiState = uiState,
        onConversationClick = onNavigateToChatRoom,
        onTabSelected = viewModel::onTabSelected,
        onRefresh = viewModel::refresh,
        onRetry = viewModel::loadConversations,
        onDismissSecurityBanner = viewModel::dismissSecurityBanner,
        onMarkAllAsRead = viewModel::markAllAsRead,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onToggleSearch = viewModel::toggleSearch,
        onBottomTabSelected = onNavigateToTab,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationListContent(
    uiState: ConversationListUiState,
    onConversationClick: (String) -> Unit,
    onTabSelected: (ConversationFilterTab) -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onDismissSecurityBanner: () -> Unit,
    onMarkAllAsRead: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleSearch: (Boolean) -> Unit,
    onBottomTabSelected: (TemuNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    var showMenu by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = TemuBgLight,
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = TemuWhite,
                shadowElevation = TemuDimens.ElevationLow
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(
                            horizontal = TemuDimens.ScreenHorizontalPadding,
                            vertical = TemuDimens.Spacing12
                        )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(TemuDimens.ChatHeaderIconSize)
                                .clip(TemuInputShape)
                                .background(TemuBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ChatBubble,
                                contentDescription = null,
                                tint = TemuWhite,
                                modifier = Modifier.size(TemuDimens.IconSizeLarge)
                            )
                        }

                        Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.chat_list_title),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = TemuTextPrimary
                            )
                            Text(
                                text = stringResource(R.string.chat_list_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = TemuTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(onClick = { onToggleSearch(!uiState.isSearchOpen) }) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = stringResource(R.string.chat_cd_search),
                                tint = TemuTextPrimary
                            )
                        }

                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = stringResource(R.string.chat_cd_menu),
                                    tint = TemuTextPrimary
                                )
                            }

                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.chat_list_mark_all_read)) },
                                    onClick = {
                                        showMenu = false
                                        onMarkAllAsRead()
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.DoneAll,
                                            contentDescription = null,
                                            tint = TemuBlue
                                        )
                                    }
                                )
                            }
                        }
                    }

                    if (uiState.isSearchOpen) {
                        Spacer(modifier = Modifier.height(TemuDimens.Spacing10))
                        TemuTextField(
                            value = uiState.searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = stringResource(R.string.chat_search_placeholder),
                            containerColor = TemuInputBg,
                            trailingIcon = if (uiState.searchQuery.isNotBlank()) {
                                {
                                    IconButton(onClick = { onSearchQueryChange("") }) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = stringResource(R.string.chat_cd_clear),
                                            tint = TemuTextMuted
                                        )
                                    }
                                }
                            } else {
                                null
                            }
                        )
                    }
                }
            }
        },
        bottomBar = {
            TemuBottomNav(
                selectedTab = TemuNavTab.CHAT,
                onTabSelected = onBottomTabSelected,
                hasChatBadge = uiState.totalUnreadCount > 0
            )
        }
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = TemuDimens.ScreenHorizontalPadding)
            ) {
                Spacer(modifier = Modifier.height(TemuDimens.Spacing8))

                // 2. Kotak Masuk & Tandai Dibaca
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.chat_list_inbox_header),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = TemuTextPrimary
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                        Box(
                            modifier = Modifier
                                .size(TemuDimens.BadgeDotSize)
                                .background(TemuBlue, CircleShape)
                        )
                    }

                    TextButton(onClick = onMarkAllAsRead) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing4)
                        ) {
                            Text(
                                text = stringResource(R.string.chat_list_mark_all_read),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = TemuBlue
                            )
                            Icon(
                                imageVector = Icons.Default.DoneAll,
                                contentDescription = null,
                                tint = TemuBlue,
                                modifier = Modifier.size(TemuDimens.IconSizeSmall)
                            )
                        }
                    }
                }

                // 3. Segmented Control Filter Tabs (tanpa border pada tab tidak terpilih)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(TemuInputShape)
                        .background(TemuInputBg)
                        .padding(TemuDimens.Spacing4),
                    horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing4)
                ) {
                    ChatFilterTabButton(
                        text = stringResource(R.string.chat_tab_all),
                        count = uiState.allCount,
                        isSelected = uiState.selectedTab == ConversationFilterTab.ALL,
                        onClick = { onTabSelected(ConversationFilterTab.ALL) },
                        modifier = Modifier.weight(1f)
                    )

                    ChatFilterTabButton(
                        text = stringResource(R.string.chat_tab_active),
                        count = uiState.activeCount,
                        isSelected = uiState.selectedTab == ConversationFilterTab.ACTIVE,
                        onClick = { onTabSelected(ConversationFilterTab.ACTIVE) },
                        modifier = Modifier.weight(1f)
                    )

                    ChatFilterTabButton(
                        text = stringResource(R.string.chat_tab_completed),
                        count = if (uiState.completedCount > 0) uiState.completedCount else null,
                        isSelected = uiState.selectedTab == ConversationFilterTab.COMPLETED,
                        onClick = { onTabSelected(ConversationFilterTab.COMPLETED) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(TemuDimens.Spacing12))

                // 4. Banner Keamanan (Dismissible)
                if (!uiState.isSecurityBannerDismissed) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = TemuInputShape,
                        colors = CardDefaults.cardColors(containerColor = TemuBlueLight),
                        border = BorderStroke(TemuDimens.BorderThin, TemuBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(TemuDimens.Spacing12),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.VerifiedUser,
                                contentDescription = null,
                                tint = TemuBlue,
                                modifier = Modifier.size(TemuDimens.IconSizeMedium)
                            )
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing10))
                            Text(
                                text = stringResource(R.string.chat_security_banner),
                                style = MaterialTheme.typography.bodySmall,
                                color = TemuBlue,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = onDismissSecurityBanner,
                                modifier = Modifier.size(TemuDimens.IconSizeLarge)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = stringResource(R.string.chat_cd_close_banner),
                                    tint = TemuTextSecondary,
                                    modifier = Modifier.size(TemuDimens.IconSizeSmall)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(TemuDimens.Spacing12))
                }

                // 5. Daftar Pesan atau State
                when {
                    uiState.isLoading && !uiState.isRefreshing -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = TemuBlue)
                        }
                    }

                    uiState.errorMessage != null -> {
                        ErrorStateView(
                            message = uiState.errorMessage,
                            onRetry = onRetry,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }

                    uiState.filteredConversations.isEmpty() -> {
                        EmptyStateView(
                            title = stringResource(R.string.chat_empty_title),
                            description = stringResource(R.string.chat_empty_desc),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
                        ) {
                            items(
                                items = uiState.filteredConversations,
                                key = { it.conversation.id }
                            ) { item ->
                                ConversationCard(
                                    item = item,
                                    onClick = { onConversationClick(item.conversation.id) }
                                )
                            }
                            item {
                                Spacer(modifier = Modifier.height(TemuDimens.Spacing16))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatFilterTabButton(
    text: String,
    count: Int?,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (isSelected) TemuBlue else Color.Transparent
    val textColor = if (isSelected) TemuWhite else TemuTextSecondary

    Box(
        modifier = modifier
            .clip(TemuBannerIconShape)
            .background(bg)
            .clickable(onClick = onClick)
            .padding(vertical = TemuDimens.Spacing10),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = textColor
            )
            if (count != null && count > 0) {
                Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                Box(
                    modifier = Modifier
                        .size(TemuDimens.ChatTabBadgeSize)
                        .background(
                            if (isSelected) TemuWhite.copy(alpha = 0.25f) else TemuBadgeCompletedBg,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) TemuWhite else TemuTextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun ConversationCard(
    item: ConversationItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = TemuCardShape,
        colors = CardDefaults.cardColors(containerColor = TemuWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = TemuDimens.ElevationLow)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(TemuDimens.Spacing16),
            verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing10)
        ) {
            // Header Row: Avatar, Name, Role, Time
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    if (item.otherUserAvatarUrl != null) {
                        SubcomposeAsyncImage(
                            model = item.otherUserAvatarUrl,
                            contentDescription = item.otherUser.fullName,
                            modifier = Modifier
                                .size(TemuDimens.ChatAvatarSize)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop,
                            error = { UserAvatarFallback(item.otherUser.fullName) },
                            loading = { UserAvatarFallback(item.otherUser.fullName) }
                        )
                    } else {
                        UserAvatarFallback(item.otherUser.fullName)
                    }

                    if (item.otherUser.isIdentityVerified) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(TemuDimens.ChatVerifiedBadgeSize)
                                .background(TemuWhite, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = stringResource(R.string.chat_cd_verified),
                                tint = TemuBlue,
                                modifier = Modifier.size(TemuDimens.IconSizeXSmall)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = item.otherUser.fullName.ifBlank {
                                stringResource(R.string.detail_reporter_fallback)
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TemuTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                        Box(
                            modifier = Modifier
                                .clip(TemuChipShape)
                                .background(TemuInputBg)
                                .padding(
                                    horizontal = TemuDimens.Spacing8,
                                    vertical = TemuDimens.Spacing2
                                )
                        ) {
                            Text(
                                text = item.otherUserRole,
                                style = MaterialTheme.typography.labelSmall,
                                color = TemuTextSecondary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing2))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Inventory2,
                            contentDescription = null,
                            tint = TemuBlue,
                            modifier = Modifier.size(TemuDimens.IconSizeXSmall)
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                        Text(
                            text = "${item.report.title}${stringResource(R.string.detail_separator_dot)}${item.report.locationName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(TemuDimens.Spacing8))

                // Waktu relatif
                val timeString = item.lastMessage?.createdAt ?: item.conversation.lastMessageAt ?: item.conversation.createdAt
                if (timeString.isNotBlank()) {
                    Text(
                        text = TimeUtils.formatRelativeTime(timeString),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (item.unreadCount > 0) TemuBlue else TemuTextMuted,
                        fontWeight = if (item.unreadCount > 0) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }

            // Pesan Terakhir Preview Bubble
            val messageText = item.lastMessage?.body
            val hasMedia = item.lastMessage?.mediaPath != null
            if (messageText != null || hasMedia) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(TemuSmallButtonShape)
                        .background(TemuInputBg)
                        .padding(
                            horizontal = TemuDimens.Spacing12,
                            vertical = TemuDimens.Spacing8
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (item.reportThumbnailUrl != null) {
                        SubcomposeAsyncImage(
                            model = item.reportThumbnailUrl,
                            contentDescription = stringResource(R.string.cd_report_photo),
                            modifier = Modifier
                                .size(TemuDimens.ChatPreviewThumbSize)
                                .clip(TemuBadgeShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing10))
                    }

                    Text(
                        text = when {
                            messageText != null -> "\"$messageText\""
                            hasMedia -> stringResource(R.string.chat_media_preview_label)
                            else -> ""
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TemuTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Status & Unread Count Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Status Badge berbentuk pil + ikon spesifik
                when {
                    item.conversation.status == "archived" || item.claimStatus == "completed" -> {
                        StatusBadge(
                            variant = StatusBadgeVariant.SELESAI,
                            customText = stringResource(R.string.chat_status_completed),
                            leadingIcon = Icons.Outlined.Archive
                        )
                    }
                    item.claimStatus == "approved" -> {
                        StatusBadge(
                            variant = StatusBadgeVariant.DITEMUKAN,
                            customText = stringResource(R.string.chat_status_claim_approved),
                            leadingIcon = Icons.Filled.CheckCircle,
                            containerColor = TemuSuccessLight,
                            contentColor = TemuBadgeFoundText
                        )
                    }
                    else -> {
                        StatusBadge(
                            variant = StatusBadgeVariant.DIPROSES,
                            customText = stringResource(R.string.chat_status_waiting_confirm),
                            leadingIcon = Icons.Outlined.HourglassEmpty
                        )
                    }
                }

                // Right indicator: unread badge / arsip tanggal aktual / dibaca dengan ikon DoneAll hijau
                if (item.unreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .size(TemuDimens.ChatUnreadBadgeSize)
                            .background(TemuBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.unreadCount.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = TemuWhite
                        )
                    }
                } else if (item.conversation.status == "archived") {
                    val archiveTimestamp = item.conversation.lastMessageAt
                        ?: item.lastMessage?.createdAt
                        ?: item.conversation.updatedAt.ifBlank { item.conversation.createdAt }
                    val formattedArchiveDate = formatArchiveShortDate(archiveTimestamp)
                    Text(
                        text = if (formattedArchiveDate != null) {
                            stringResource(R.string.chat_archive_status, formattedArchiveDate)
                        } else {
                            stringResource(R.string.chat_archive_fallback)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Normal,
                        color = TemuTextMuted
                    )
                } else if (item.lastMessage?.readAt != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing4)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DoneAll,
                            contentDescription = null,
                            tint = TemuSuccess,
                            modifier = Modifier.size(TemuDimens.IconSizeSmall)
                        )
                        Text(
                            text = stringResource(R.string.chat_read_receipt),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Normal,
                            color = TemuTextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UserAvatarFallback(name: String) {
    val initial = name.firstOrNull()?.uppercaseChar()?.toString()
        ?: stringResource(R.string.chat_avatar_initial_fallback)
    Box(
        modifier = Modifier
            .size(TemuDimens.ChatAvatarSize)
            .clip(CircleShape)
            .background(TemuBlueLight),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TemuBlue
        )
    }
}

private fun formatArchiveShortDate(isoString: String?): String? {
    if (isoString.isNullOrBlank()) return null
    val instant = TimeUtils.parseInstant(isoString) ?: return null
    return instant.atZone(JAKARTA_ZONE).format(ARCHIVE_SHORT_DATE_FORMATTER)
}

@Preview(name = "ConversationListScreen - Preview", showBackground = true)
@Composable
private fun ConversationListScreenPreview() {
    TemuinTheme {
        ConversationListContent(
            uiState = ConversationListUiState(
                conversations = listOf(
                    ConversationItem(
                        conversation = Conversation(
                            id = "c1",
                            claimId = "cl1",
                            reportId = "r1",
                            reporterId = "u1",
                            claimantId = "u2",
                            status = "active",
                            createdAt = "2026-10-28T10:24:00Z"
                        ),
                        otherUser = Profile(
                            id = "u1",
                            fullName = "Aris M",
                            isIdentityVerified = true
                        ),
                        otherUserAvatarUrl = null,
                        otherUserRole = "Penemu",
                        report = Report(
                            id = "r1",
                            reporterId = "u1",
                            type = "found",
                            categoryId = 4,
                            title = "Kunci Honda Vario",
                            locationName = "Gedung A",
                            eventAt = "2026-10-28T10:00:00Z",
                            createdAt = "2026-10-28T10:00:00Z",
                            updatedAt = "2026-10-28T10:00:00Z"
                        ),
                        reportThumbnailUrl = null,
                        lastMessage = Message(
                            id = "m1",
                            conversationId = "c1",
                            senderId = "u1",
                            body = "Saya di pos satpam Gedung A, ditunggu ya",
                            createdAt = "2026-10-28T10:24:00Z"
                        ),
                        unreadCount = 2,
                        claimStatus = "approved"
                    )
                )
            ),
            onConversationClick = {},
            onTabSelected = {},
            onRefresh = {},
            onRetry = {},
            onDismissSecurityBanner = {},
            onMarkAllAsRead = {},
            onSearchQueryChange = {},
            onToggleSearch = {},
            onBottomTabSelected = {}
        )
    }
}

@Preview(name = "ChatFilterTabButton - Terpilih & Tidak Terpilih", showBackground = true)
@Composable
private fun ChatFilterTabButtonPreview() {
    TemuinTheme {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(TemuInputBg, TemuInputShape)
                .padding(TemuDimens.Spacing4),
            horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing4)
        ) {
            ChatFilterTabButton(
                text = "Semua",
                count = 3,
                isSelected = true,
                onClick = {},
                modifier = Modifier.weight(1f)
            )
            ChatFilterTabButton(
                text = "Aktif",
                count = 2,
                isSelected = false,
                onClick = {},
                modifier = Modifier.weight(1f)
            )
            ChatFilterTabButton(
                text = "Selesai",
                count = null,
                isSelected = false,
                onClick = {},
                modifier = Modifier.weight(1f)
            )
        }
    }
}
