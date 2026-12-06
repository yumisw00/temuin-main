package id.temuin.app.ui.chat

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import id.temuin.app.R
import id.temuin.app.data.model.Conversation
import id.temuin.app.data.model.Message
import id.temuin.app.data.model.Profile
import id.temuin.app.data.model.Report
import id.temuin.app.data.repository.ConversationDetail
import id.temuin.app.data.repository.MessageItem
import id.temuin.app.ui.components.ErrorStateView
import id.temuin.app.ui.components.StatusBadge
import id.temuin.app.ui.components.StatusBadgeVariant
import id.temuin.app.ui.components.TemuButton
import id.temuin.app.ui.theme.TemuBadgeCompletedBg
import id.temuin.app.ui.theme.TemuBadgeCompletedText
import id.temuin.app.ui.theme.TemuBadgeFoundText
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBadgeShape
import id.temuin.app.ui.theme.TemuBannerIconShape
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBlueLight
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuBubbleIncomingShape
import id.temuin.app.ui.theme.TemuBubbleOutgoingShape
import id.temuin.app.ui.theme.TemuButtonDisabledBg
import id.temuin.app.ui.theme.TemuButtonDisabledText
import id.temuin.app.ui.theme.TemuCardShape
import id.temuin.app.ui.theme.TemuChipShape
import id.temuin.app.ui.theme.TemuDialogShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuInputShape
import id.temuin.app.ui.theme.TemuRatingStar
import id.temuin.app.ui.theme.TemuReputationBg
import id.temuin.app.ui.theme.TemuScrimDark
import id.temuin.app.ui.theme.TemuSmallButtonShape
import id.temuin.app.ui.theme.TemuSuccess
import id.temuin.app.ui.theme.TemuSuccessLight
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme
import id.temuin.app.util.TimeUtils
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val CHAT_JAKARTA_ZONE: ZoneId = ZoneId.of("Asia/Jakarta")
private val CHAT_ID_LOCALE: Locale = Locale("id", "ID")
private val CHAT_DAY_MONTH_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMM", CHAT_ID_LOCALE)
private val CHAT_FULL_DAY_DATE_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("EEEE, d MMM yyyy", CHAT_ID_LOCALE)
private val CHAT_HANDOVER_DATE_TIME_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMM yyyy, 'pukul' HH:mm 'WIB'", CHAT_ID_LOCALE)

private sealed interface ChatTimelineEntry {
    data class DateHeader(val key: String, val localDate: LocalDate) : ChatTimelineEntry
    data class MessageEntry(val item: MessageItem) : ChatTimelineEntry
}

@Composable
fun ChatRoomScreen(
    onNavigateBack: () -> Unit,
    onNavigateToItemDetail: (reportId: String) -> Unit,
    onNavigateToUserProfile: (userId: String) -> Unit,
    onNavigateToReportUser: (userId: String, conversationId: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ChatRoomViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(uiState.infoMessage) {
        uiState.infoMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearInfoMessage()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearErrorMessage()
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.sendPhotoMessage(it) }
    }

    ChatRoomContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onNavigateBack = onNavigateBack,
        onNavigateToItemDetail = onNavigateToItemDetail,
        onNavigateToUserProfile = {
            uiState.conversationDetail?.otherUser?.id?.let(onNavigateToUserProfile)
        },
        onNavigateToReportUser = {
            val otherUserId = uiState.conversationDetail?.otherUser?.id
            if (otherUserId != null) {
                onNavigateToReportUser(otherUserId, viewModel.conversationId)
            }
        },
        onInputTextChanged = viewModel::onInputTextChanged,
        onSendMessage = viewModel::sendMessage,
        onPickPhoto = { photoPickerLauncher.launch("image/*") },
        onOpenMaps = { lat, lng, query -> openGoogleMaps(context, lat, lng, query) },
        onShowUserMenu = viewModel::showUserMenu,
        onShowBlockDialog = viewModel::showBlockConfirmDialog,
        onBlockUser = viewModel::blockUser,
        onUnblockUser = viewModel::unblockUser,
        onShowBeritaAcaraComingSoon = {
            scope.launch {
                val featureName = context.getString(R.string.chat_room_berita_acara_feature)
                snackbarHostState.showSnackbar(context.getString(R.string.coming_soon_subtitle, featureName))
            }
        },
        onRetry = viewModel::loadData,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatRoomContent(
    uiState: ChatRoomUiState,
    snackbarHostState: SnackbarHostState,
    onNavigateBack: () -> Unit,
    onNavigateToItemDetail: (String) -> Unit,
    onNavigateToUserProfile: () -> Unit,
    onNavigateToReportUser: () -> Unit,
    onInputTextChanged: (String) -> Unit,
    onSendMessage: () -> Unit,
    onPickPhoto: () -> Unit,
    onOpenMaps: (Double?, Double?, String) -> Unit,
    onShowUserMenu: (Boolean) -> Unit,
    onShowBlockDialog: (Boolean) -> Unit,
    onBlockUser: () -> Unit,
    onUnblockUser: () -> Unit,
    onShowBeritaAcaraComingSoon: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    val timelineEntries = remember(uiState.messages) {
        buildChatTimelineEntries(uiState.messages)
    }

    // Auto-scroll akurat hingga item terakhir (memperhitungkan header tanggal & kartu bawah)
    LaunchedEffect(timelineEntries.size, uiState.isReadOnly) {
        if (timelineEntries.isNotEmpty()) {
            val totalCount = listState.layoutInfo.totalItemsCount
            val targetIndex = maxOf(totalCount - 1, timelineEntries.size - 1).coerceAtLeast(0)
            listState.animateScrollToItem(targetIndex)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = TemuBgLight,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(TemuSmallButtonShape)
                            .clickable(onClick = onNavigateToUserProfile)
                            .padding(end = TemuDimens.Spacing8)
                    ) {
                        val avatarUrl = uiState.conversationDetail?.otherUserAvatarUrl
                        val name = uiState.conversationDetail?.otherUser?.fullName.orEmpty()

                        if (avatarUrl != null) {
                            SubcomposeAsyncImage(
                                model = avatarUrl,
                                contentDescription = name,
                                modifier = Modifier
                                    .size(TemuDimens.ChatHeaderAvatarSize)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop,
                                error = { HeaderAvatarFallback(name) },
                                loading = { HeaderAvatarFallback(name) }
                            )
                        } else {
                            HeaderAvatarFallback(name)
                        }

                        Spacer(modifier = Modifier.width(TemuDimens.Spacing10))

                        Column {
                            Text(
                                text = name.ifBlank { stringResource(R.string.home_user_fallback) },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TemuTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val subtitleText = when {
                                uiState.isReconnecting -> stringResource(R.string.chat_room_reconnecting)
                                uiState.isReadOnly -> stringResource(R.string.chat_room_status_archived)
                                else -> uiState.conversationDetail?.otherUserRole.orEmpty()
                            }
                            if (subtitleText.isNotBlank()) {
                                Text(
                                    text = subtitleText,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Normal,
                                    color = if (uiState.isReconnecting) TemuBlue else TemuTextSecondary
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = TemuTextPrimary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { onShowUserMenu(true) }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = stringResource(R.string.chat_room_cd_menu),
                            tint = TemuTextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TemuWhite)
            )
        },
        bottomBar = {
            ChatBottomBar(
                uiState = uiState,
                onInputTextChanged = onInputTextChanged,
                onSendMessage = onSendMessage,
                onPickPhoto = onPickPhoto
            )
        }
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = TemuBlue)
                }
            }

            uiState.errorMessage != null && uiState.conversationDetail == null -> {
                ErrorStateView(
                    message = uiState.errorMessage,
                    onRetry = onRetry,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    // 1. Kartu Header Barang
                    val detail = uiState.conversationDetail
                    if (detail != null) {
                        ItemHeaderCard(
                            detail = detail,
                            isReadOnly = uiState.isReadOnly,
                            onDetailClick = { onNavigateToItemDetail(detail.report.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = TemuDimens.ScreenHorizontalPadding,
                                    vertical = TemuDimens.Spacing8
                                )
                        )
                    }

                    // Mode Hanya-Baca Banner Pill jika Diarsipkan (berikon Archive)
                    if (uiState.isReadOnly) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .clip(TemuChipShape)
                                .background(TemuBadgeCompletedBg)
                                .padding(
                                    horizontal = TemuDimens.Spacing14,
                                    vertical = TemuDimens.Spacing6
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing6)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Archive,
                                contentDescription = null,
                                tint = TemuBadgeCompletedText,
                                modifier = Modifier.size(TemuDimens.IconSizeXSmall)
                            )
                            Text(
                                text = stringResource(R.string.chat_room_archive_pill),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = TemuBadgeCompletedText
                            )
                        }
                        Spacer(modifier = Modifier.height(TemuDimens.Spacing8))
                    } else {
                        // Tips Keamanan Banner (kapsul putih ber-border tipis dengan "Tips:" tebal gelap)
                        val tipsPrefix = stringResource(R.string.chat_room_safety_tips_prefix)
                        val tipsBody = stringResource(R.string.chat_room_safety_tips_body)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = TemuDimens.ScreenHorizontalPadding),
                            shape = TemuChipShape,
                            color = TemuWhite,
                            border = BorderStroke(TemuDimens.BorderThin, TemuBorder),
                            shadowElevation = TemuDimens.ElevationLow
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        horizontal = TemuDimens.Spacing14,
                                        vertical = TemuDimens.Spacing8
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.VerifiedUser,
                                    contentDescription = null,
                                    tint = TemuBlue,
                                    modifier = Modifier.size(TemuDimens.IconSizeSmall)
                                )
                                Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(
                                            SpanStyle(
                                                fontWeight = FontWeight.Bold,
                                                color = TemuTextPrimary
                                            )
                                        ) {
                                            append(tipsPrefix)
                                        }
                                        withStyle(SpanStyle(color = TemuTextSecondary)) {
                                            append(tipsBody)
                                        }
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing8))

                    // 2. Daftar Pesan Chat (dikelompokkan berdasarkan tanggal aktual)
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = TemuDimens.ScreenHorizontalPadding),
                        verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12),
                        contentPadding = PaddingValues(vertical = TemuDimens.Spacing8)
                    ) {
                        items(
                            items = timelineEntries,
                            key = { entry ->
                                when (entry) {
                                    is ChatTimelineEntry.DateHeader -> entry.key
                                    is ChatTimelineEntry.MessageEntry -> entry.item.message.id
                                }
                            }
                        ) { entry ->
                            when (entry) {
                                is ChatTimelineEntry.DateHeader -> {
                                    DateSeparatorPill(dateLabel = formatChatDateHeader(entry.localDate))
                                }
                                is ChatTimelineEntry.MessageEntry -> {
                                    MessageBubble(
                                        item = entry.item,
                                        otherUserName = uiState.conversationDetail?.otherUser?.fullName.orEmpty(),
                                        otherUserAvatarUrl = uiState.conversationDetail?.otherUserAvatarUrl
                                    )
                                }
                            }
                        }

                        // Kartu Titik Temu Aman (jika ada titik temu yang ditentukan)
                        val meetingName = uiState.conversationDetail?.conversation?.meetingName
                        if (meetingName != null) {
                            item(key = "safe_meeting_point") {
                                SafeMeetingPointCard(
                                    meetingName = meetingName,
                                    lat = uiState.conversationDetail?.conversation?.meetingLat,
                                    lng = uiState.conversationDetail?.conversation?.meetingLng,
                                    onOpenMaps = onOpenMaps
                                )
                            }
                        }

                        // Kartu Serah Terima Berhasil (Mode Diarsipkan)
                        if (uiState.isReadOnly) {
                            item(key = "handover_completed") {
                                HandoverCompletedCard(
                                    detail = uiState.conversationDetail,
                                    onViewBeritaAcara = onShowBeritaAcaraComingSoon
                                )
                            }

                            item(key = "community_kindness") {
                                CommunityKindnessCard()
                            }
                        }
                    }
                }
            }
        }

        // Bottom Sheet: Menu Pengguna
        if (uiState.showUserMenuSheet && uiState.conversationDetail != null) {
            UserMenuSheet(
                profile = uiState.conversationDetail.otherUser,
                avatarUrl = uiState.conversationDetail.otherUserAvatarUrl,
                role = uiState.conversationDetail.otherUserRole,
                isBlocked = uiState.conversationDetail.isBlockedByMe,
                onViewProfile = {
                    onShowUserMenu(false)
                    onNavigateToUserProfile()
                },
                onReportUser = {
                    onShowUserMenu(false)
                    onNavigateToReportUser()
                },
                onBlockUser = {
                    if (uiState.conversationDetail.isBlockedByMe) {
                        onUnblockUser()
                    } else {
                        onShowUserMenu(false)
                        onShowBlockDialog(true)
                    }
                },
                onDismiss = { onShowUserMenu(false) }
            )
        }

        // Dialog Konfirmasi Blokir
        if (uiState.showBlockConfirmDialog) {
            AlertDialog(
                onDismissRequest = { onShowBlockDialog(false) },
                title = {
                    Text(
                        text = stringResource(R.string.user_block_dialog_title),
                        fontWeight = FontWeight.Bold
                    )
                },
                text = { Text(text = stringResource(R.string.user_block_dialog_desc)) },
                confirmButton = {
                    Button(
                        onClick = onBlockUser,
                        colors = ButtonDefaults.buttonColors(containerColor = TemuBadgeLostText)
                    ) {
                        Text(stringResource(R.string.user_block_dialog_confirm))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { onShowBlockDialog(false) }) {
                        Text(stringResource(R.string.user_block_dialog_cancel))
                    }
                },
                shape = TemuDialogShape,
                containerColor = TemuWhite
            )
        }
    }
}

@Composable
private fun DateSeparatorPill(dateLabel: String) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .clip(TemuChipShape)
                .background(TemuInputBg)
                .padding(
                    horizontal = TemuDimens.Spacing12,
                    vertical = TemuDimens.Spacing4
                )
        ) {
            Text(
                text = dateLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = TemuTextSecondary
            )
        }
    }
}

@Composable
private fun ItemHeaderCard(
    detail: ConversationDetail,
    isReadOnly: Boolean,
    onDetailClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = if (isReadOnly) TemuInputBg else TemuWhite
    val elevation = if (isReadOnly) TemuDimens.ElevationNone else TemuDimens.ElevationLow

    Card(
        modifier = modifier,
        shape = TemuCardShape,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(TemuDimens.Spacing12),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(TemuDimens.ChatAvatarSize)) {
                if (detail.reportThumbnailUrl != null) {
                    SubcomposeAsyncImage(
                        model = detail.reportThumbnailUrl,
                        contentDescription = detail.report.title,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(TemuSmallButtonShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(TemuSmallButtonShape)
                            .background(if (isReadOnly) TemuWhite else TemuInputBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Image,
                            contentDescription = null,
                            tint = TemuTextMuted,
                            modifier = Modifier.size(TemuDimens.IconSizeLarge)
                        )
                    }
                }

                if (isReadOnly) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(TemuDimens.ChatVerifiedBadgeSize)
                            .clip(CircleShape)
                            .background(TemuBadgeFoundText),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = TemuWhite,
                            modifier = Modifier.size(TemuDimens.Spacing10)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

            if (isReadOnly) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = detail.report.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TemuTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(TemuDimens.Spacing4))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Verified,
                            contentDescription = null,
                            tint = TemuBadgeFoundText,
                            modifier = Modifier.size(TemuDimens.IconSizeXSmall)
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                        Text(
                            text = "${detail.report.locationName}${stringResource(R.string.detail_separator_dot)}${stringResource(R.string.chat_room_status_closed)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(TemuDimens.Spacing8))

                StatusBadge(
                    variant = StatusBadgeVariant.DITEMUKAN,
                    customText = stringResource(R.string.chat_tab_completed),
                    leadingIcon = Icons.Outlined.CheckCircle,
                    containerColor = TemuSuccessLight,
                    contentColor = TemuBadgeFoundText
                )
            } else {
                Column(modifier = Modifier.weight(1f)) {
                    val typeLabel = if (detail.report.type == "found") {
                        stringResource(R.string.chat_room_type_found)
                    } else {
                        stringResource(R.string.chat_room_type_lost)
                    }
                    val timeLabel = TimeUtils.formatTimeOnly(detail.report.eventAt)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing6)
                    ) {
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
                                text = "$typeLabel${stringResource(R.string.detail_separator_dot)}${detail.report.locationName}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = TemuBlue,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (timeLabel.isNotBlank()) {
                            Text(
                                text = timeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Normal,
                                color = TemuTextMuted,
                                maxLines = 1
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(TemuDimens.Spacing4))
                    Text(
                        text = detail.report.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TemuTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(TemuDimens.Spacing8))

                Row(
                    modifier = Modifier
                        .height(TemuDimens.ChatDetailButtonHeight)
                        .clip(TemuSmallButtonShape)
                        .background(TemuInputBg)
                        .clickable(onClick = onDetailClick)
                        .padding(horizontal = TemuDimens.Spacing10),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing4)
                ) {
                    Text(
                        text = stringResource(R.string.chat_room_btn_detail),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = TemuBlue
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = TemuBlue,
                        modifier = Modifier.size(TemuDimens.IconSizeXSmall)
                    )
                }
            }
        }
    }
}

@Composable
private fun MessageBubble(
    item: MessageItem,
    otherUserName: String,
    otherUserAvatarUrl: String?,
    modifier: Modifier = Modifier
) {
    val isFromMe = item.isFromMe

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = if (isFromMe) Alignment.End else Alignment.Start
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = if (isFromMe) Arrangement.End else Arrangement.Start,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (!isFromMe) {
                if (otherUserAvatarUrl != null) {
                    SubcomposeAsyncImage(
                        model = otherUserAvatarUrl,
                        contentDescription = otherUserName,
                        modifier = Modifier
                            .size(TemuDimens.ChatBubbleAvatarSize)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop,
                        error = { BubbleAvatarFallback(otherUserName) },
                        loading = { BubbleAvatarFallback(otherUserName) }
                    )
                } else {
                    BubbleAvatarFallback(otherUserName)
                }
                Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
            }

            val bubbleShape = if (isFromMe) TemuBubbleOutgoingShape else TemuBubbleIncomingShape

            Card(
                shape = bubbleShape,
                colors = CardDefaults.cardColors(
                    containerColor = if (isFromMe) TemuBlue else TemuWhite
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = if (isFromMe) TemuDimens.ElevationNone else TemuDimens.ElevationLow
                ),
                modifier = Modifier.widthIn(max = TemuDimens.ChatBubbleMaxWidth)
            ) {
                Column(modifier = Modifier.padding(TemuDimens.Spacing12)) {
                    // Tampilkan gambar jika ada
                    if (item.mediaUrl != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(TemuDimens.ChatMediaHeight)
                                .clip(TemuSmallButtonShape)
                        ) {
                            SubcomposeAsyncImage(
                                model = item.mediaUrl,
                                contentDescription = stringResource(R.string.chat_room_cd_photo),
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                                loading = {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(TemuInputBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(color = TemuBlue)
                                    }
                                }
                            )

                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(TemuDimens.Spacing8)
                                    .clip(TemuBadgeShape)
                                    .background(TemuScrimDark)
                                    .padding(
                                        horizontal = TemuDimens.Spacing6,
                                        vertical = TemuDimens.Spacing2
                                    )
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CameraAlt,
                                        contentDescription = null,
                                        tint = TemuWhite,
                                        modifier = Modifier.size(TemuDimens.Spacing12)
                                    )
                                    Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                                    Text(
                                        text = stringResource(R.string.chat_room_physical_proof),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TemuWhite
                                    )
                                }
                            }
                        }

                        if (!item.message.body.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(TemuDimens.Spacing8))
                        }
                    }

                    // Teks Pesan
                    if (!item.message.body.isNullOrBlank()) {
                        Text(
                            text = item.message.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isFromMe) TemuWhite else TemuTextPrimary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(TemuDimens.Spacing2))

        // Baris Waktu & Centang
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(
                start = if (!isFromMe) TemuDimens.Spacing36 else TemuDimens.ElevationNone,
                end = if (isFromMe) TemuDimens.Spacing4 else TemuDimens.ElevationNone
            )
        ) {
            val timeText = TimeUtils.formatChatTime(item.message.createdAt)
            Text(
                text = timeText,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Normal,
                color = TemuTextMuted
            )

            if (isFromMe) {
                Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                if (item.message.readAt != null) {
                    Icon(
                        imageVector = Icons.Default.DoneAll,
                        contentDescription = stringResource(R.string.chat_room_status_read),
                        tint = TemuBlue,
                        modifier = Modifier.size(TemuDimens.IconSizeXSmall)
                    )
                } else if (item.isDelivered) {
                    Icon(
                        imageVector = Icons.Default.DoneAll,
                        contentDescription = stringResource(R.string.chat_room_status_delivered),
                        tint = TemuTextMuted,
                        modifier = Modifier.size(TemuDimens.IconSizeXSmall)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = stringResource(R.string.chat_room_status_sending),
                        tint = TemuTextMuted,
                        modifier = Modifier.size(TemuDimens.Spacing12)
                    )
                }
            }
        }
    }
}

@Composable
private fun SafeMeetingPointCard(
    meetingName: String,
    lat: Double?,
    lng: Double?,
    onOpenMaps: (Double?, Double?, String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = TemuCardShape,
        colors = CardDefaults.cardColors(containerColor = TemuWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = TemuDimens.ElevationLow)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header peta preview ilustratif
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(TemuDimens.ChatMapPreviewHeight)
                    .background(TemuBlueLight),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Place,
                        contentDescription = null,
                        tint = TemuBlue,
                        modifier = Modifier.size(TemuDimens.IconSizeLarge)
                    )
                    Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                    Text(
                        text = stringResource(R.string.chat_room_safe_meeting_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TemuBlue
                    )
                }
            }

            Column(modifier = Modifier.padding(TemuDimens.Spacing16)) {
                Text(
                    text = meetingName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TemuTextPrimary
                )
                Spacer(modifier = Modifier.height(TemuDimens.Spacing4))
                Text(
                    text = stringResource(R.string.chat_room_safe_meeting_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = TemuTextSecondary
                )

                Spacer(modifier = Modifier.height(TemuDimens.Spacing12))

                TemuButton(
                    text = stringResource(R.string.chat_room_btn_maps),
                    onClick = { onOpenMaps(lat, lng, meetingName) },
                    containerColor = TemuInputBg,
                    contentColor = TemuBlue,
                    showDefaultBorder = false,
                    height = TemuDimens.ClaimActionButtonHeight,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Map,
                            contentDescription = null,
                            modifier = Modifier.size(TemuDimens.IconSizeMedium)
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun HandoverCompletedCard(
    detail: ConversationDetail?,
    onViewBeritaAcara: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = TemuCardShape,
        colors = CardDefaults.cardColors(containerColor = TemuSuccessLight),
        border = BorderStroke(TemuDimens.BorderThin, TemuSuccess.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(TemuDimens.Spacing16),
            verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(TemuDimens.Spacing40)
                        .background(TemuBadgeFoundText, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Verified,
                        contentDescription = null,
                        tint = TemuWhite,
                        modifier = Modifier.size(TemuDimens.IconSizeMedium)
                    )
                }
                Spacer(modifier = Modifier.width(TemuDimens.Spacing12))
                Column {
                    Text(
                        text = stringResource(R.string.chat_room_handover_success_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TemuBadgeFoundText
                    )
                    val idSuffix = detail?.handover?.id?.takeLast(4)?.uppercase()
                        ?: detail?.conversation?.id?.takeLast(4)?.uppercase()
                    Text(
                        text = if (!idSuffix.isNullOrBlank()) {
                            stringResource(R.string.chat_room_handover_success_sub, idSuffix)
                        } else {
                            stringResource(R.string.chat_room_handover_success_sub_no_id)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Normal,
                        color = TemuBadgeFoundText
                    )
                }
            }

            // Tanggal serah terima aktual (bukan System.currentTimeMillis())
            val handoverTimestamp = detail?.handover?.completedAt?.takeIf { it.isNotBlank() }
                ?: detail?.conversation?.updatedAt?.takeIf { it.isNotBlank() }
                ?: detail?.conversation?.lastMessageAt?.takeIf { it.isNotBlank() }
                ?: detail?.conversation?.createdAt
            val dateStr = formatHandoverTimestamp(handoverTimestamp)
                ?: stringResource(R.string.chat_room_handover_date_fallback)
            val locationStr = detail?.report?.locationName?.takeIf { it.isNotBlank() }
                ?: stringResource(R.string.chat_room_handover_location_fallback)

            Text(
                text = stringResource(R.string.chat_room_handover_desc, dateStr, locationStr),
                style = MaterialTheme.typography.bodySmall,
                color = TemuBadgeFoundText
            )

            // Subkartu Rating & Ulasan jika ada (dengan ikon hati hijau di kanan)
            if (detail?.review != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = TemuInputShape,
                    colors = CardDefaults.cardColors(containerColor = TemuWhite)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(TemuDimens.Spacing12),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.chat_room_rating_label),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Normal,
                                color = TemuTextSecondary
                            )
                            Spacer(modifier = Modifier.height(TemuDimens.Spacing4))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${detail.review.rating}.0",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TemuTextPrimary
                                )
                                Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                                repeat(detail.review.rating.coerceIn(0, 5)) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = TemuRatingStar,
                                        modifier = Modifier.size(TemuDimens.IconSizeXSmall)
                                    )
                                }
                                if (!detail.review.comment.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                                    Text(
                                        text = "\"${detail.review.comment}\"",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = TemuBadgeFoundText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(TemuDimens.Spacing8))

                        Box(
                            modifier = Modifier
                                .size(TemuDimens.Spacing36)
                                .background(TemuSuccessLight, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FavoriteBorder,
                                contentDescription = null,
                                tint = TemuBadgeFoundText,
                                modifier = Modifier.size(TemuDimens.IconSizeSmall)
                            )
                        }
                    }
                }
            }

            // Tombol Berita Acara memakai TemuButton
            TemuButton(
                text = stringResource(R.string.chat_room_btn_view_report_doc),
                onClick = onViewBeritaAcara,
                height = TemuDimens.ClaimActionButtonHeight,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Description,
                        contentDescription = null,
                        modifier = Modifier.size(TemuDimens.IconSizeMedium)
                    )
                }
            )
        }
    }
}

@Composable
private fun CommunityKindnessCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = TemuCardShape,
        colors = CardDefaults.cardColors(containerColor = TemuInputBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(TemuDimens.Spacing16),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(TemuDimens.Spacing40)
                    .clip(TemuBannerIconShape)
                    .background(TemuReputationBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Handshake,
                    contentDescription = null,
                    tint = TemuBlue,
                    modifier = Modifier.size(TemuDimens.IconSizeMedium)
                )
            }
            Spacer(modifier = Modifier.width(TemuDimens.Spacing12))
            Column {
                Text(
                    text = stringResource(R.string.chat_room_kindness_title_generic),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TemuTextPrimary
                )
                Text(
                    text = stringResource(R.string.chat_room_kindness_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = TemuTextSecondary
                )
            }
        }
    }
}

@Composable
private fun ChatBottomBar(
    uiState: ChatRoomUiState,
    onInputTextChanged: (String) -> Unit,
    onSendMessage: () -> Unit,
    onPickPhoto: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = TemuWhite,
        shadowElevation = TemuDimens.ElevationBottomBar
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(
                    horizontal = TemuDimens.ScreenHorizontalPadding,
                    vertical = TemuDimens.Spacing10
                )
        ) {
            if (uiState.isReadOnly) {
                // Mode Terkunci / Arsip (ikon gembok kotak + teks + tombol kirim disabled)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(TemuInputShape)
                            .background(TemuInputBg)
                            .padding(
                                horizontal = TemuDimens.Spacing10,
                                vertical = TemuDimens.Spacing8
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(TemuDimens.ChatLockedIconBoxSize)
                                .clip(TemuBannerIconShape)
                                .background(TemuBadgeCompletedBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = TemuTextSecondary,
                                modifier = Modifier.size(TemuDimens.IconSizeSmall)
                            )
                        }
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing10))
                        Text(
                            text = stringResource(R.string.chat_room_input_archived),
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuTextMuted,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing10))
                        Box(
                            modifier = Modifier
                                .size(TemuDimens.ChatLockedIconBoxSize)
                                .clip(TemuBannerIconShape)
                                .background(TemuBadgeCompletedBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Send,
                                contentDescription = null,
                                tint = TemuButtonDisabledText,
                                modifier = Modifier.size(TemuDimens.IconSizeSmall)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(TemuDimens.Spacing8))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = null,
                            tint = TemuTextMuted,
                            modifier = Modifier.size(TemuDimens.Spacing12)
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                        Text(
                            text = stringResource(R.string.chat_room_audit_footer),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Normal,
                            color = TemuTextMuted
                        )
                    }
                }
            } else if (uiState.isBlocked) {
                // Notifikasi Diblokir
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(TemuInputShape)
                        .background(TemuBadgeCompletedBg)
                        .padding(TemuDimens.Spacing12),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.chat_room_user_blocked_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = TemuTextSecondary
                    )
                }
            } else {
                // Input Bar Aktif
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Tombol Tambah Lampiran Foto (+)
                    IconButton(
                        onClick = onPickPhoto,
                        modifier = Modifier
                            .size(TemuDimens.IconButtonSize)
                            .background(TemuInputBg, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(R.string.chat_room_attach_photo),
                            tint = TemuTextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.width(TemuDimens.Spacing8))

                    // Kotak Input Teks berbentuk pil
                    TextField(
                        value = uiState.inputText,
                        onValueChange = onInputTextChanged,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.chat_room_input_placeholder),
                                color = TemuTextMuted,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = onPickPhoto) {
                                Icon(
                                    imageVector = Icons.Outlined.PhotoCamera,
                                    contentDescription = stringResource(R.string.chat_room_cd_camera),
                                    tint = TemuTextSecondary
                                )
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .clip(TemuChipShape),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = TemuInputBg,
                            unfocusedContainerColor = TemuInputBg,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent
                        ),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = TemuTextPrimary),
                        maxLines = 4,
                        singleLine = false
                    )

                    Spacer(modifier = Modifier.width(TemuDimens.Spacing8))

                    // Tombol Kirim Pesan
                    val sendEnabled = uiState.canSendMessage
                    IconButton(
                        onClick = onSendMessage,
                        enabled = sendEnabled,
                        modifier = Modifier
                            .size(TemuDimens.ChatSendButtonSize)
                            .background(
                                color = if (sendEnabled) TemuBlue else TemuButtonDisabledBg,
                                shape = CircleShape
                            )
                    ) {
                        if (uiState.isSending || uiState.isUploadingMedia) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(TemuDimens.IconSizeMedium),
                                color = TemuWhite,
                                strokeWidth = TemuDimens.CircularProgressStroke
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = stringResource(R.string.chat_room_send),
                                tint = if (sendEnabled) TemuWhite else TemuButtonDisabledText,
                                modifier = Modifier.size(TemuDimens.IconSizeMedium)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderAvatarFallback(name: String) {
    val initial = name.firstOrNull()?.uppercaseChar()?.toString()
        ?: stringResource(R.string.chat_avatar_initial_fallback)
    Box(
        modifier = Modifier
            .size(TemuDimens.ChatHeaderAvatarSize)
            .clip(CircleShape)
            .background(TemuBlue),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = TemuWhite
        )
    }
}

@Composable
private fun BubbleAvatarFallback(name: String) {
    val initial = name.firstOrNull()?.uppercaseChar()?.toString()
        ?: stringResource(R.string.chat_avatar_initial_fallback)
    Box(
        modifier = Modifier
            .size(TemuDimens.ChatBubbleAvatarSize)
            .clip(CircleShape)
            .background(TemuBlueLight),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = TemuBlue
        )
    }
}

private fun buildChatTimelineEntries(messages: List<MessageItem>): List<ChatTimelineEntry> {
    if (messages.isEmpty()) return emptyList()
    val result = mutableListOf<ChatTimelineEntry>()
    var lastDate: LocalDate? = null
    for (msg in messages) {
        val instant = TimeUtils.parseInstant(msg.message.createdAt)
        val localDate = instant?.atZone(CHAT_JAKARTA_ZONE)?.toLocalDate()
        if (localDate != null && localDate != lastDate) {
            result.add(ChatTimelineEntry.DateHeader(key = "date_$localDate", localDate = localDate))
            lastDate = localDate
        }
        result.add(ChatTimelineEntry.MessageEntry(msg))
    }
    return result
}

@Composable
private fun formatChatDateHeader(date: LocalDate): String {
    val today = Instant.now().atZone(CHAT_JAKARTA_ZONE).toLocalDate()
    return when (date) {
        today -> stringResource(
            R.string.chat_room_date_today_format,
            date.format(CHAT_DAY_MONTH_FORMATTER)
        )
        today.minusDays(1) -> stringResource(
            R.string.chat_room_date_yesterday_format,
            date.format(CHAT_DAY_MONTH_FORMATTER)
        )
        else -> date.format(CHAT_FULL_DAY_DATE_FORMATTER)
            .replaceFirstChar { it.titlecase(CHAT_ID_LOCALE) }
    }
}

private fun formatHandoverTimestamp(isoString: String?): String? {
    if (isoString.isNullOrBlank()) return null
    val instant = TimeUtils.parseInstant(isoString) ?: return null
    return instant.atZone(CHAT_JAKARTA_ZONE).format(CHAT_HANDOVER_DATE_TIME_FORMATTER)
}

private fun openGoogleMaps(context: Context, lat: Double?, lng: Double?, query: String) {
    val uri = if (lat != null && lng != null) {
        Uri.parse("geo:$lat,$lng?q=$lat,$lng($query)")
    } else {
        Uri.parse("geo:0,0?q=" + Uri.encode(query))
    }
    val mapIntent = Intent(Intent.ACTION_VIEW, uri)
    try {
        context.startActivity(mapIntent)
    } catch (_: Exception) {
        val browserUri = if (lat != null && lng != null) {
            Uri.parse("https://www.google.com/maps/search/?api=1&query=$lat,$lng")
        } else {
            Uri.parse("https://www.google.com/maps/search/?api=1&query=" + Uri.encode(query))
        }
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, browserUri))
        } catch (_: Exception) {}
    }
}

@Preview(name = "ChatRoomScreen - Aktif", showBackground = true)
@Composable
private fun ChatRoomScreenActivePreview() {
    TemuinTheme {
        ChatRoomContent(
            uiState = ChatRoomUiState(
                conversationDetail = ConversationDetail(
                    conversation = Conversation(
                        id = "c1",
                        claimId = "cl1",
                        reportId = "r1",
                        reporterId = "u1",
                        claimantId = "u2",
                        status = "active",
                        meetingName = "Pos Satpam Gedung A"
                    ),
                    otherUser = Profile(
                        id = "u1",
                        fullName = "Aris M",
                        isIdentityVerified = true,
                        ratingAvg = 4.9,
                        ratingCount = 18
                    ),
                    otherUserAvatarUrl = null,
                    otherUserRole = "Penemu",
                    report = Report(
                        id = "r1",
                        reporterId = "u1",
                        type = "found",
                        categoryId = 4,
                        title = "Kunci Motor Honda Vario",
                        locationName = "Gedung A",
                        eventAt = "2026-10-28T10:00:00Z",
                        createdAt = "2026-10-28T10:00:00Z",
                        updatedAt = "2026-10-28T10:00:00Z"
                    ),
                    reportCategoryName = "Kendaraan",
                    reportThumbnailUrl = null,
                    claim = null,
                    handover = null,
                    review = null,
                    isBlockedByMe = false,
                    currentUserId = "u2"
                ),
                messages = listOf(
                    MessageItem(
                        message = Message(
                            id = "m1",
                            conversationId = "c1",
                            senderId = "u1",
                            body = "Halo mas, apakah benar ini gantungan kunci motor yang hilang tadi siang?",
                            createdAt = "2026-10-28T10:15:00Z"
                        ),
                        isFromMe = false
                    ),
                    MessageItem(
                        message = Message(
                            id = "m2",
                            conversationId = "c1",
                            senderId = "u2",
                            body = "Iya betul sekali mas Budi! Ada gantungan karet warna merah hitam kan ya?",
                            createdAt = "2026-10-28T10:18:00Z"
                        ),
                        isFromMe = true
                    )
                )
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onNavigateBack = {},
            onNavigateToItemDetail = {},
            onNavigateToUserProfile = {},
            onNavigateToReportUser = {},
            onInputTextChanged = {},
            onSendMessage = {},
            onPickPhoto = {},
            onOpenMaps = { _, _, _ -> },
            onShowUserMenu = {},
            onShowBlockDialog = {},
            onBlockUser = {},
            onUnblockUser = {},
            onShowBeritaAcaraComingSoon = {},
            onRetry = {}
        )
    }
}
