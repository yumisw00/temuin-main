package id.temuin.app.ui.notification

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PanTool
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.temuin.app.R
import id.temuin.app.data.model.Notification
import id.temuin.app.ui.components.EmptyStateView
import id.temuin.app.ui.components.ErrorStateView
import id.temuin.app.ui.theme.TemuBadgeCompletedBg
import id.temuin.app.ui.theme.TemuBadgeCompletedText
import id.temuin.app.ui.theme.TemuBadgeLostBg
import id.temuin.app.ui.theme.StrokeThin
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBlueLight
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuCardShape
import id.temuin.app.ui.theme.TemuCategoryDokumenBg
import id.temuin.app.ui.theme.TemuCategoryDokumenIcon
import id.temuin.app.ui.theme.TemuCategoryElektronikBg
import id.temuin.app.ui.theme.TemuCategoryElektronikIcon
import id.temuin.app.ui.theme.TemuChipShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuOrange
import id.temuin.app.ui.theme.TemuOrangeLight
import id.temuin.app.ui.theme.TemuSuccess
import id.temuin.app.ui.theme.TemuSuccessLight
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme
import id.temuin.app.util.TimeUtils
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * Layar 44: Notifikasi
 */
@Composable
fun NotificationScreen(
    onNavigateBack: () -> Unit,
    onNavigateToIncomingClaims: (reportId: String) -> Unit = {},
    onNavigateToClaimStatus: (claimId: String) -> Unit = {},
    onNavigateToManageReport: (reportId: String) -> Unit = {},
    onNavigateToItemDetail: (reportId: String) -> Unit = {},
    onNavigateToChatRoom: (conversationId: String) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: NotificationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    NotificationContent(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onFilterSelected = viewModel::setFilter,
        onMarkAllAsRead = viewModel::markAllAsRead,
        onNotificationClick = { notification ->
            if (!notification.isRead) {
                viewModel.markAsRead(notification.id)
            }
            // Arahkan ke layar terkait hanya bila skema menyimpan tujuannya
            when {
                notification.type == "claim_received" && notification.reportId != null -> {
                    onNavigateToIncomingClaims(notification.reportId!!)
                }
                notification.type in listOf("claim_approved", "claim_rejected") && notification.claimId != null -> {
                    onNavigateToClaimStatus(notification.claimId!!)
                }
                notification.type == "handover_completed" -> {
                    if (notification.claimId != null) {
                        onNavigateToClaimStatus(notification.claimId!!)
                    } else if (notification.reportId != null) {
                        onNavigateToManageReport(notification.reportId!!)
                    }
                }
                notification.conversationId != null -> {
                    onNavigateToChatRoom(notification.conversationId!!)
                }
                notification.reportId != null -> {
                    onNavigateToItemDetail(notification.reportId!!)
                }
                else -> {
                    // Cukup ditandai dibaca
                }
            }
        },
        onRetry = { viewModel.loadNotifications() },
        onRefresh = { viewModel.loadNotifications(isRefresh = true) },
        onLoadMore = viewModel::loadMore,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationContent(
    uiState: NotificationUiState,
    onNavigateBack: () -> Unit,
    onFilterSelected: (NotificationFilter) -> Unit,
    onMarkAllAsRead: () -> Unit,
    onNotificationClick: (Notification) -> Unit,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = TemuBgLight,
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = TemuWhite
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .height(TemuDimens.TopBarHeight)
                        .padding(horizontal = TemuDimens.Spacing16),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onNavigateBack,
                            modifier = Modifier.size(TemuDimens.Spacing40)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(id = R.string.cd_back),
                                tint = TemuTextPrimary,
                                modifier = Modifier.size(TemuDimens.IconSizeLarge)
                            )
                        }
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                        Text(
                            text = stringResource(id = R.string.notification_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TemuTextPrimary
                        )
                    }

                    // Tombol Aksi: Tandai dibaca
                    val canMarkAll = uiState.unreadCount > 0 && !uiState.isMarkingAllRead
                    TextButton(
                        onClick = onMarkAllAsRead,
                        enabled = canMarkAll,
                        contentPadding = PaddingValues(
                            horizontal = TemuDimens.Spacing8,
                            vertical = TemuDimens.Spacing4
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = null,
                            tint = if (canMarkAll) TemuBlue else TemuTextMuted,
                            modifier = Modifier.size(TemuDimens.IconSizeMedium)
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                        Text(
                            text = stringResource(id = R.string.notification_mark_all_read),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = if (canMarkAll) TemuBlue else TemuTextMuted
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Filter Pills Row (Semua / Belum Dibaca)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TemuBgLight)
                    .padding(
                        horizontal = TemuDimens.Spacing16,
                        vertical = TemuDimens.Spacing12
                    ),
                horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NotificationFilterChip(
                    label = stringResource(id = R.string.notification_filter_all),
                    selected = uiState.filter == NotificationFilter.ALL,
                    onClick = { onFilterSelected(NotificationFilter.ALL) }
                )
                NotificationFilterChip(
                    label = stringResource(id = R.string.notification_filter_unread),
                    selected = uiState.filter == NotificationFilter.UNREAD,
                    onClick = { onFilterSelected(NotificationFilter.UNREAD) }
                )
            }

            // Konten Utama
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = TemuBlue)
                    }
                }

                uiState.errorMessage != null && uiState.notifications.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        ErrorStateView(
                            message = uiState.errorMessage,
                            onRetry = onRetry
                        )
                    }
                }

                uiState.isEmpty -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        if (uiState.filter == NotificationFilter.UNREAD) {
                            EmptyStateView(
                                title = stringResource(id = R.string.notification_empty_unread_title),
                                description = stringResource(id = R.string.notification_empty_unread_desc)
                            )
                        } else {
                            EmptyStateView(
                                title = stringResource(id = R.string.notification_empty_title),
                                description = stringResource(id = R.string.notification_empty_desc)
                            )
                        }
                    }
                }

                else -> {
                    val listState = rememberLazyListState()

                    // Deteksi scroll ke bawah untuk pagination
                    val shouldLoadMore by remember {
                        derivedStateOf {
                            val totalItems = listState.layoutInfo.totalItemsCount
                            val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                            totalItems > 0 && lastVisibleItem >= totalItems - 2
                        }
                    }

                    LaunchedEffect(shouldLoadMore) {
                        if (shouldLoadMore && uiState.hasMore && !uiState.isLoadingMore) {
                            onLoadMore()
                        }
                    }

                    PullToRefreshBox(
                        isRefreshing = uiState.isRefreshing,
                        onRefresh = onRefresh,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = TemuDimens.Spacing16,
                                end = TemuDimens.Spacing16,
                                top = TemuDimens.Spacing4,
                                bottom = TemuDimens.Spacing24
                            ),
                            verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)
                        ) {
                            items(
                                items = uiState.notifications,
                                key = { it.id }
                            ) { item ->
                                NotificationCard(
                                    notification = item,
                                    onClick = { onNotificationClick(item) }
                                )
                            }

                            if (uiState.isLoadingMore) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = TemuDimens.Spacing16),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(TemuDimens.Spacing24),
                                            color = TemuBlue
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Chip filter untuk tab "Semua" dan "Belum Dibaca"
 */
@Composable
private fun NotificationFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (selected) TemuBlue else TemuWhite
    val contentColor = if (selected) TemuWhite else TemuTextPrimary
    val borderColor = if (selected) TemuBlue else TemuBorder
    val border = BorderStroke(StrokeThin, borderColor)

    Surface(
        modifier = modifier
            .clip(TemuChipShape)
            .clickable(onClick = onClick),
        shape = TemuChipShape,
        color = backgroundColor,
        border = border
    ) {
        Box(
            modifier = Modifier.padding(
                horizontal = TemuDimens.ChipPaddingHorizontal,
                vertical = TemuDimens.ChipPaddingVertical
            ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = contentColor
            )
        }
    }
}

/**
 * Kartu item notifikasi sesuai desain 44_notifikasi.png
 */
@Composable
private fun NotificationCard(
    notification: Notification,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visuals = remember(notification.type) {
        getNotificationVisuals(notification.type)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = TemuCardShape,
        colors = CardDefaults.cardColors(containerColor = TemuWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = TemuDimens.ElevationNone)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(TemuDimens.Spacing16),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon bundar di sisi kiri
            Box(
                modifier = Modifier
                    .size(TemuDimens.Spacing48)
                    .background(color = visuals.containerColor, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = visuals.icon,
                    contentDescription = null,
                    tint = visuals.iconTint,
                    modifier = Modifier.size(TemuDimens.IconSizeLarge)
                )
            }

            Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

            // Kolom Teks: Judul, Waktu, Isi, dan Titik Merah
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Baris Atas: Judul & Waktu Relatif Singkat
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = notification.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TemuTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    Spacer(modifier = Modifier.width(TemuDimens.Spacing8))

                    Text(
                        text = TimeUtils.formatShortRelativeTime(notification.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = TemuTextMuted
                    )
                }

                Spacer(modifier = Modifier.height(TemuDimens.Spacing4))

                // Baris Bawah: Isi Pesan & Titik Indikator Belum Dibaca
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = notification.body.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = TemuTextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    if (!notification.isRead) {
                        val unreadCd = stringResource(id = R.string.notification_unread_indicator)
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                        Box(
                            modifier = Modifier
                                .size(TemuDimens.Spacing8)
                                .background(color = TemuBadgeLostText, shape = CircleShape)
                                .semantics { contentDescription = unreadCd }
                        )
                    }
                }
            }
        }
    }
}

private data class NotificationVisuals(
    val icon: ImageVector,
    val iconTint: Color,
    val containerColor: Color
)

private fun getNotificationVisuals(type: String): NotificationVisuals {
    return when (type) {
        "claim_received" -> NotificationVisuals(
            icon = Icons.Outlined.PanTool,
            iconTint = TemuOrange,
            containerColor = TemuOrangeLight
        )
        "ai_match" -> NotificationVisuals(
            icon = Icons.Outlined.AutoAwesome,
            iconTint = TemuCategoryDokumenIcon,
            containerColor = TemuCategoryDokumenBg
        )
        "message", "chat" -> NotificationVisuals(
            icon = Icons.AutoMirrored.Outlined.Chat,
            iconTint = TemuCategoryElektronikIcon,
            containerColor = TemuCategoryElektronikBg
        )
        "claim_approved" -> NotificationVisuals(
            icon = Icons.Outlined.CheckCircle,
            iconTint = TemuSuccess,
            containerColor = TemuSuccessLight
        )
        "claim_rejected" -> NotificationVisuals(
            icon = Icons.Outlined.Cancel,
            iconTint = TemuBadgeLostText,
            containerColor = TemuBadgeLostBg
        )
        "handover_completed" -> NotificationVisuals(
            icon = Icons.Outlined.Handshake,
            iconTint = TemuBadgeCompletedText,
            containerColor = TemuBadgeCompletedBg
        )
        else -> NotificationVisuals(
            icon = Icons.Outlined.Notifications,
            iconTint = TemuBlue,
            containerColor = TemuBlueLight
        )
    }
}

// ==========================================
// PREVIEWS
// ==========================================

private val previewDummyNotifications = listOf(
    Notification(
        id = "1",
        userId = "user_1",
        type = "claim_received",
        title = "Klaim Baru: Dompet Cokelat",
        body = "Dimas Wardhana mengajukan klaim kepemilikan.",
        data = JsonObject(mapOf("report_id" to JsonPrimitive("rep_1"))),
        isRead = false,
        createdAt = "2026-11-16T07:41:00Z" // ~15m
    ),
    Notification(
        id = "2",
        userId = "user_1",
        type = "ai_match",
        title = "Kecocokan AI: Kunci Motor",
        body = "Kecocokan 96% terdeteksi di Parkiran Gl.",
        data = JsonObject(mapOf("report_id" to JsonPrimitive("rep_2"))),
        isRead = false,
        createdAt = "2026-11-16T07:14:00Z" // ~42m
    ),
    Notification(
        id = "3",
        userId = "user_1",
        type = "message",
        title = "Pesan Baru dari Rian",
        body = "\"Halo kak, saya sudah di pos satpam...\"",
        data = JsonObject(mapOf("conversation_id" to JsonPrimitive("conv_1"))),
        isRead = false,
        createdAt = "2026-11-16T06:56:00Z" // ~1j
    ),
    Notification(
        id = "4",
        userId = "user_1",
        type = "claim_approved",
        title = "Klaim Jam Tangan Disetujui",
        body = "Penemu telah menyetujui klaim Jam Tangan.",
        data = JsonObject(mapOf("claim_id" to JsonPrimitive("clm_1"))),
        isRead = true,
        createdAt = "2026-11-16T05:56:00Z" // ~2h / 2 jam
    ),
    Notification(
        id = "5",
        userId = "user_1",
        type = "handover_completed",
        title = "Serah Terima Berhasil",
        body = "Kasus KTP a.n. Maya resmi ditutup.",
        data = JsonObject(mapOf("claim_id" to JsonPrimitive("clm_2"))),
        isRead = true,
        createdAt = "2026-11-16T04:56:00Z" // ~3h / 3 jam
    )
)

@Preview(showBackground = true)
@Composable
private fun NotificationScreenPreview_Success() {
    TemuinTheme {
        NotificationContent(
            uiState = NotificationUiState(
                filter = NotificationFilter.ALL,
                isLoading = false,
                notifications = previewDummyNotifications,
                totalCount = 5,
                unreadCount = 3
            ),
            onNavigateBack = {},
            onFilterSelected = {},
            onMarkAllAsRead = {},
            onNotificationClick = {},
            onRetry = {},
            onRefresh = {},
            onLoadMore = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun NotificationScreenPreview_Empty() {
    TemuinTheme {
        NotificationContent(
            uiState = NotificationUiState(
                filter = NotificationFilter.ALL,
                isLoading = false,
                notifications = emptyList(),
                totalCount = 0,
                unreadCount = 0
            ),
            onNavigateBack = {},
            onFilterSelected = {},
            onMarkAllAsRead = {},
            onNotificationClick = {},
            onRetry = {},
            onRefresh = {},
            onLoadMore = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun NotificationScreenPreview_Error() {
    TemuinTheme {
        NotificationContent(
            uiState = NotificationUiState(
                filter = NotificationFilter.ALL,
                isLoading = false,
                notifications = emptyList(),
                errorMessage = "Terjadi kendala saat mengambil data notifikasi. Silakan coba lagi."
            ),
            onNavigateBack = {},
            onFilterSelected = {},
            onMarkAllAsRead = {},
            onNotificationClick = {},
            onRetry = {},
            onRefresh = {},
            onLoadMore = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun NotificationScreenPreview_Loading() {
    TemuinTheme {
        NotificationContent(
            uiState = NotificationUiState(
                filter = NotificationFilter.ALL,
                isLoading = true
            ),
            onNavigateBack = {},
            onFilterSelected = {},
            onMarkAllAsRead = {},
            onNotificationClick = {},
            onRetry = {},
            onRefresh = {},
            onLoadMore = {}
        )
    }
}

@Preview(name = "NotificationFilterChip - Terpilih & Tidak Terpilih", showBackground = true)
@Composable
private fun NotificationFilterChipPreview() {
    TemuinTheme {
        Row(
            modifier = Modifier.padding(TemuDimens.Spacing16),
            horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)
        ) {
            NotificationFilterChip(
                label = "Semua",
                selected = true,
                onClick = {}
            )
            NotificationFilterChip(
                label = "Belum Dibaca",
                selected = false,
                onClick = {}
            )
        }
    }
}
