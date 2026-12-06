package id.temuin.app.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.layout.ContentScale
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
import id.temuin.app.data.repository.MyClaimHistoryItem
import id.temuin.app.data.repository.MyReportHistoryItem
import id.temuin.app.ui.components.EmptyStateView
import id.temuin.app.ui.components.ErrorStateView
import id.temuin.app.ui.components.StatusBadge
import id.temuin.app.ui.components.StatusBadgeVariant
import id.temuin.app.ui.components.TemuTopBar
import id.temuin.app.ui.theme.TemuBadgeFoundText
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBadgeShape
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuButtonShape
import id.temuin.app.ui.theme.TemuCardShape
import id.temuin.app.ui.theme.TemuChipShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuDivider
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuInputShape
import id.temuin.app.ui.theme.TemuOrange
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

/**
 * Layar 40 & 41: Riwayat Aktivitas (satu layar, dua tab: Laporan & Klaim)
 */
@Composable
fun ActivityHistoryScreen(
    onNavigateBack: () -> Unit,
    onNavigateToManageReport: (reportId: String) -> Unit,
    onNavigateToClaimStatus: (claimId: String) -> Unit,
    onNavigateToScanQr: (claimId: String) -> Unit = {},
    onNavigateToChatRoom: (conversationId: String) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: ActivityHistoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearSnackbarMessage()
        }
    }

    LaunchedEffect(uiState.pendingChatConversationId) {
        uiState.pendingChatConversationId?.let { conversationId ->
            viewModel.onChatNavigated()
            onNavigateToChatRoom(conversationId)
        }
    }

    ActivityHistoryContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onNavigateBack = onNavigateBack,
        onTabSelected = viewModel::setTab,
        onRefresh = viewModel::refresh,
        onRetry = viewModel::retry,
        onReportClick = onNavigateToManageReport,
        onArchiveReportClick = { viewModel.showArchiveComingSoon() },
        onClaimClick = onNavigateToClaimStatus,
        onCancelClaimClick = viewModel::requestCancelClaim,
        onDismissCancelDialog = viewModel::dismissCancelClaimDialog,
        onConfirmCancelClaim = viewModel::confirmCancelClaim,
        onScanQrClick = onNavigateToScanQr,
        onContactFinderClick = viewModel::openChatForReport,
        onLoadMoreReports = viewModel::loadMoreReports,
        onLoadMoreClaims = viewModel::loadMoreClaims,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityHistoryContent(
    uiState: ActivityHistoryUiState,
    onNavigateBack: () -> Unit,
    onTabSelected: (Int) -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onReportClick: (String) -> Unit,
    onClaimClick: (String) -> Unit,
    onLoadMoreReports: () -> Unit,
    onLoadMoreClaims: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onArchiveReportClick: (String) -> Unit = {},
    onCancelClaimClick: (MyClaimHistoryItem) -> Unit = {},
    onDismissCancelDialog: () -> Unit = {},
    onConfirmCancelClaim: () -> Unit = {},
    onScanQrClick: (String) -> Unit = {},
    onContactFinderClick: (String) -> Unit = {}
) {
    if (uiState.claimToCancel != null) {
        AlertDialog(
            onDismissRequest = onDismissCancelDialog,
            title = {
                Text(
                    text = stringResource(R.string.history_cancel_claim_dialog_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TemuTextPrimary
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.history_cancel_claim_dialog_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TemuTextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = onConfirmCancelClaim,
                    colors = ButtonDefaults.buttonColors(containerColor = TemuBadgeLostText),
                    shape = TemuButtonShape
                ) {
                    Text(
                        text = stringResource(R.string.history_cancel_claim_dialog_confirm),
                        color = TemuWhite
                    )
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = onDismissCancelDialog,
                    shape = TemuButtonShape,
                    border = BorderStroke(TemuDimens.BorderThin, TemuBorder)
                ) {
                    Text(
                        text = stringResource(R.string.history_cancel_claim_dialog_cancel),
                        color = TemuTextPrimary
                    )
                }
            },
            containerColor = TemuWhite,
            shape = TemuCardShape
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = TemuBgLight,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                TemuTopBar(
                    title = stringResource(R.string.history_title),
                    onBackClick = onNavigateBack
                )
                HorizontalDivider(
                    color = TemuDivider,
                    thickness = TemuDimens.DividerThickness
                )

                // Segmented Tabs: Laporan & Klaim di atas latar TemuBgLight
                Surface(
                    color = TemuBgLight,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = TemuDimens.ScreenHorizontalPadding,
                                vertical = TemuDimens.Spacing12
                            )
                            .background(TemuReputationBg, TemuInputShape)
                            .padding(TemuDimens.Spacing4)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            HistoryTabItem(
                                label = stringResource(R.string.history_tab_reports),
                                count = uiState.totalReportsCount,
                                isSelected = uiState.selectedTab == 0,
                                onClick = { onTabSelected(0) },
                                modifier = Modifier.weight(1f)
                            )

                            HistoryTabItem(
                                label = stringResource(R.string.history_tab_claims),
                                count = uiState.totalClaimsCount,
                                isSelected = uiState.selectedTab == 1,
                                onClick = { onTabSelected(1) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.selectedTab == 0) {
                // Tab Laporan (Layar 40)
                when {
                    uiState.isReportsLoading && !uiState.isRefreshing -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = TemuBlue)
                        }
                    }

                    uiState.reportsErrorMessage != null && uiState.reports.isEmpty() -> {
                        ErrorStateView(
                            message = uiState.reportsErrorMessage,
                            onRetry = onRetry,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    uiState.isReportsEmpty -> {
                        EmptyStateView(
                            title = stringResource(R.string.history_reports_empty_title),
                            description = stringResource(R.string.history_reports_empty_desc),
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    else -> {
                        val listState = rememberLazyListState()

                        val shouldLoadMore by remember {
                            derivedStateOf {
                                val totalItems = listState.layoutInfo.totalItemsCount
                                val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                                totalItems > 0 && lastVisibleItem >= totalItems - 2
                            }
                        }

                        LaunchedEffect(shouldLoadMore) {
                            if (shouldLoadMore && uiState.hasMoreReports && !uiState.isLoadingMoreReports) {
                                onLoadMoreReports()
                            }
                        }

                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = TemuDimens.ScreenHorizontalPadding,
                                end = TemuDimens.ScreenHorizontalPadding,
                                top = TemuDimens.Spacing4,
                                bottom = TemuDimens.Spacing24
                            ),
                            verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
                        ) {
                            items(
                                items = uiState.reports,
                                key = { it.id }
                            ) { reportItem ->
                                ReportHistoryCard(
                                    item = reportItem,
                                    onClick = { onReportClick(reportItem.id) },
                                    onArchiveClick = { onArchiveReportClick(reportItem.id) }
                                )
                            }

                            if (uiState.isLoadingMoreReports) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(TemuDimens.Spacing16),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            color = TemuBlue,
                                            modifier = Modifier.size(TemuDimens.IconSizeLarge),
                                            strokeWidth = TemuDimens.CircularProgressStroke
                                        )
                                    }
                                }
                            } else if (uiState.hasMoreReports) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(TemuDimens.Spacing8),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        TextButton(onClick = onLoadMoreReports) {
                                            Text(
                                                text = stringResource(R.string.history_load_more),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = TemuBlue
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Tab Klaim (Layar 41)
                when {
                    uiState.isClaimsLoading && !uiState.isRefreshing -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = TemuBlue)
                        }
                    }

                    uiState.claimsErrorMessage != null && uiState.claims.isEmpty() -> {
                        ErrorStateView(
                            message = uiState.claimsErrorMessage,
                            onRetry = onRetry,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    uiState.isClaimsEmpty -> {
                        EmptyStateView(
                            title = stringResource(R.string.history_claims_empty_title),
                            description = stringResource(R.string.history_claims_empty_desc),
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    else -> {
                        val listState = rememberLazyListState()

                        val shouldLoadMore by remember {
                            derivedStateOf {
                                val totalItems = listState.layoutInfo.totalItemsCount
                                val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                                totalItems > 0 && lastVisibleItem >= totalItems - 2
                            }
                        }

                        LaunchedEffect(shouldLoadMore) {
                            if (shouldLoadMore && uiState.hasMoreClaims && !uiState.isLoadingMoreClaims) {
                                onLoadMoreClaims()
                            }
                        }

                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = TemuDimens.ScreenHorizontalPadding,
                                end = TemuDimens.ScreenHorizontalPadding,
                                top = TemuDimens.Spacing4,
                                bottom = TemuDimens.Spacing24
                            ),
                            verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
                        ) {
                            items(
                                items = uiState.claims,
                                key = { it.id }
                            ) { claimItem ->
                                ClaimHistoryCard(
                                    item = claimItem,
                                    isCancelling = uiState.cancellingClaimId == claimItem.id,
                                    isOpeningChat = uiState.openingChatReportId == claimItem.reportId,
                                    onClick = { onClaimClick(claimItem.id) },
                                    onCancelClick = { onCancelClaimClick(claimItem) },
                                    onScanQrClick = { onScanQrClick(claimItem.id) },
                                    onContactFinderClick = { onContactFinderClick(claimItem.reportId) }
                                )
                            }

                            if (uiState.isLoadingMoreClaims) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(TemuDimens.Spacing16),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            color = TemuBlue,
                                            modifier = Modifier.size(TemuDimens.IconSizeLarge),
                                            strokeWidth = TemuDimens.CircularProgressStroke
                                        )
                                    }
                                }
                            } else if (uiState.hasMoreClaims) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(TemuDimens.Spacing8),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        TextButton(onClick = onLoadMoreClaims) {
                                            Text(
                                                text = stringResource(R.string.history_load_more),
                                                style = MaterialTheme.typography.labelMedium,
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
}

@Composable
private fun HistoryTabItem(
    label: String,
    count: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = TemuSmallButtonShape,
        color = if (isSelected) TemuWhite else Color.Transparent,
        border = null,
        shadowElevation = if (isSelected) TemuDimens.ElevationLow else TemuDimens.ElevationNone,
        modifier = modifier.height(TemuDimens.Spacing40)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) TemuBlue else TemuTextPrimary
            )

            Spacer(modifier = Modifier.width(TemuDimens.Spacing6))

            Box(
                modifier = Modifier
                    .defaultMinSize(
                        minWidth = TemuDimens.HistoryTabBadgeMinSize,
                        minHeight = TemuDimens.HistoryTabBadgeMinSize
                    )
                    .background(
                        color = if (isSelected) TemuReputationBg else TemuBorder,
                        shape = CircleShape
                    )
                    .padding(horizontal = TemuDimens.Spacing6, vertical = TemuDimens.Spacing2),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (isSelected) TemuBlue else TemuTextSecondary
                )
            }
        }
    }
}

/**
 * Kartu Riwayat Laporan (Layar 40)
 */
@Composable
private fun ReportHistoryCard(
    item: MyReportHistoryItem,
    onClick: () -> Unit,
    onArchiveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = TemuCardShape,
        colors = CardDefaults.cardColors(containerColor = TemuWhite),
        border = BorderStroke(TemuDimens.BorderThin, TemuBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(TemuDimens.Spacing14)
        ) {
            // Bagian Atas: Foto, Judul, Status, Lokasi, Kode
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Foto Thumbnail
                Box(
                    modifier = Modifier
                        .size(TemuDimens.HistoryThumbSize)
                        .clip(TemuInputShape)
                        .background(TemuInputBg),
                    contentAlignment = Alignment.Center
                ) {
                    if (item.primaryPhotoUrl != null) {
                        SubcomposeAsyncImage(
                            model = item.primaryPhotoUrl,
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                            loading = {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = TemuBlue,
                                        modifier = Modifier.size(TemuDimens.IconSizeMedium),
                                        strokeWidth = TemuDimens.CircularProgressStroke
                                    )
                                }
                            },
                            error = {
                                Icon(
                                    imageVector = Icons.Outlined.PhotoCamera,
                                    contentDescription = null,
                                    tint = TemuTextMuted,
                                    modifier = Modifier.size(TemuDimens.Spacing28)
                                )
                            }
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.PhotoCamera,
                            contentDescription = null,
                            tint = TemuTextMuted,
                            modifier = Modifier.size(TemuDimens.Spacing28)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TemuTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(TemuDimens.Spacing6))

                        // Status Badge (bentuk pil + ikon sesuai desain 40)
                        when (item.status) {
                            "completed" -> {
                                if (item.type == "found") {
                                    StatusBadge(
                                        variant = StatusBadgeVariant.SELESAI,
                                        customText = stringResource(R.string.status_diserahkan),
                                        shape = TemuChipShape,
                                        leadingIcon = Icons.Filled.Verified,
                                        containerColor = TemuReputationBg,
                                        contentColor = TemuBlue
                                    )
                                } else {
                                    StatusBadge(
                                        variant = StatusBadgeVariant.DITEMUKAN,
                                        customText = stringResource(R.string.status_kembali),
                                        shape = TemuChipShape,
                                        leadingIcon = Icons.Outlined.CheckCircle,
                                        containerColor = TemuSuccessLight,
                                        contentColor = TemuBadgeFoundText
                                    )
                                }
                            }
                            "processing" -> {
                                StatusBadge(
                                    variant = StatusBadgeVariant.DIPROSES,
                                    shape = TemuChipShape,
                                    leadingIcon = Icons.Filled.Refresh
                                )
                            }
                            "active" -> {
                                if (item.type == "lost") {
                                    StatusBadge(
                                        variant = StatusBadgeVariant.HILANG,
                                        shape = TemuChipShape,
                                        showDot = true
                                    )
                                } else {
                                    StatusBadge(
                                        variant = StatusBadgeVariant.DITEMUKAN,
                                        shape = TemuChipShape,
                                        showDot = true
                                    )
                                }
                            }
                            "cancelled" -> {
                                StatusBadge(
                                    variant = StatusBadgeVariant.SELESAI,
                                    customText = stringResource(R.string.status_batal),
                                    shape = TemuChipShape
                                )
                            }
                            else -> {
                                StatusBadge(
                                    variant = StatusBadgeVariant.MENUNGGU_VERIFIKASI,
                                    shape = TemuChipShape
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing4))

                    val relativeTime = TimeUtils.formatRelativeTime(item.createdAt)
                    val timeColor = if (item.status == "processing" || item.pendingClaimsCount > 0) {
                        TemuOrange
                    } else {
                        TemuTextMuted
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Place,
                            contentDescription = null,
                            tint = TemuTextMuted,
                            modifier = Modifier.size(TemuDimens.IconSizeXSmall)
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                        Text(
                            text = buildAnnotatedString {
                                append(item.locationName)
                                append(" • ")
                                withStyle(
                                    SpanStyle(
                                        color = timeColor,
                                        fontWeight = if (timeColor == TemuOrange) {
                                            FontWeight.SemiBold
                                        } else {
                                            FontWeight.Normal
                                        }
                                    )
                                ) {
                                    append(relativeTime)
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing4))

                    Text(
                        text = stringResource(
                            R.string.history_report_code_format,
                            item.id.take(5).uppercase()
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = TemuTextMuted,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing12))
            HorizontalDivider(color = TemuDivider, thickness = TemuDimens.DividerThickness)
            Spacer(modifier = Modifier.height(TemuDimens.Spacing8))

            // Bagian Bawah: Status akurat sesuai item.status & Tombol aksi
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (item.pendingClaimsCount > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(TemuDimens.DotSizeSmall)
                                .background(TemuOrange, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                        Text(
                            text = stringResource(
                                R.string.history_pending_claims_notice,
                                item.pendingClaimsCount
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = TemuTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(TemuDimens.Spacing8))

                    Button(
                        onClick = onClick,
                        shape = TemuSmallButtonShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TemuBlue,
                            contentColor = TemuWhite
                        ),
                        contentPadding = PaddingValues(
                            horizontal = TemuDimens.Spacing14,
                            vertical = TemuDimens.Spacing6
                        ),
                        modifier = Modifier.height(TemuDimens.HistoryActionBtnHeight)
                    ) {
                        Text(
                            text = stringResource(R.string.history_btn_review_claims),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(TemuDimens.IconSizeXSmall)
                        )
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        when {
                            item.status == "completed" && !item.custodyNote.isNullOrBlank() -> {
                                Icon(
                                    imageVector = Icons.Outlined.Shield,
                                    contentDescription = null,
                                    tint = TemuBlue,
                                    modifier = Modifier.size(TemuDimens.IconSizeSmall)
                                )
                                Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                                Text(
                                    text = item.custodyNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TemuTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            item.status == "completed" -> {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = TemuBadgeFoundText,
                                    modifier = Modifier.size(TemuDimens.IconSizeSmall)
                                )
                                Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                                Text(
                                    text = stringResource(R.string.history_delivered_to_owner),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = TemuBadgeFoundText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            item.status == "cancelled" -> {
                                Icon(
                                    imageVector = Icons.Outlined.Cancel,
                                    contentDescription = null,
                                    tint = TemuTextMuted,
                                    modifier = Modifier.size(TemuDimens.IconSizeSmall)
                                )
                                Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                                Text(
                                    text = stringResource(R.string.history_report_cancelled),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TemuTextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            item.status == "processing" -> {
                                Icon(
                                    imageVector = Icons.Outlined.HourglassEmpty,
                                    contentDescription = null,
                                    tint = TemuOrange,
                                    modifier = Modifier.size(TemuDimens.IconSizeSmall)
                                )
                                Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                                Text(
                                    text = stringResource(R.string.history_report_processing),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TemuTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            !item.custodyNote.isNullOrBlank() -> {
                                Icon(
                                    imageVector = Icons.Outlined.Shield,
                                    contentDescription = null,
                                    tint = TemuBlue,
                                    modifier = Modifier.size(TemuDimens.IconSizeSmall)
                                )
                                Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                                Text(
                                    text = item.custodyNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TemuTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            else -> {
                                Icon(
                                    imageVector = Icons.Outlined.Schedule,
                                    contentDescription = null,
                                    tint = TemuTextSecondary,
                                    modifier = Modifier.size(TemuDimens.IconSizeSmall)
                                )
                                Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                                Text(
                                    text = stringResource(R.string.history_report_active),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TemuTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(TemuDimens.Spacing8))

                    Button(
                        onClick = onClick,
                        shape = TemuSmallButtonShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TemuInputBg,
                            contentColor = TemuTextPrimary
                        ),
                        contentPadding = PaddingValues(
                            horizontal = TemuDimens.Spacing16,
                            vertical = TemuDimens.Spacing6
                        ),
                        modifier = Modifier.height(TemuDimens.HistoryActionBtnHeight)
                    ) {
                        Text(
                            text = stringResource(R.string.history_btn_detail),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (item.status == "completed") {
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                        Surface(
                            onClick = onArchiveClick,
                            shape = TemuSmallButtonShape,
                            color = TemuInputBg,
                            modifier = Modifier.size(TemuDimens.HistoryArchiveBtnSize)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Inventory2,
                                    contentDescription = stringResource(R.string.history_cd_archive),
                                    tint = TemuTextSecondary,
                                    modifier = Modifier.size(TemuDimens.ChipIconSize)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Kartu Riwayat Klaim (Layar 41)
 */
@Composable
private fun ClaimHistoryCard(
    item: MyClaimHistoryItem,
    isCancelling: Boolean,
    isOpeningChat: Boolean,
    onClick: () -> Unit,
    onCancelClick: () -> Unit,
    onScanQrClick: () -> Unit,
    onContactFinderClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isVerifiedOrReady = item.status == "approved" || item.status == "completed"

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = TemuCardShape,
        colors = CardDefaults.cardColors(containerColor = TemuWhite),
        border = BorderStroke(TemuDimens.BorderThin, TemuBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(TemuDimens.Spacing14)
        ) {
            // Bagian Atas: Foto, Kode, Status, Judul, Lokasi
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Foto Thumbnail dengan Lencana Overlay
                Box(
                    modifier = Modifier
                        .size(TemuDimens.HistoryThumbSize)
                        .clip(TemuInputShape)
                        .background(TemuInputBg),
                    contentAlignment = Alignment.Center
                ) {
                    if (item.primaryPhotoUrl != null) {
                        SubcomposeAsyncImage(
                            model = item.primaryPhotoUrl,
                            contentDescription = item.reportTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                            loading = {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = TemuBlue,
                                        modifier = Modifier.size(TemuDimens.IconSizeMedium),
                                        strokeWidth = TemuDimens.CircularProgressStroke
                                    )
                                }
                            },
                            error = {
                                Icon(
                                    imageVector = Icons.Outlined.PhotoCamera,
                                    contentDescription = null,
                                    tint = TemuTextMuted,
                                    modifier = Modifier.size(TemuDimens.Spacing28)
                                )
                            }
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.PhotoCamera,
                            contentDescription = null,
                            tint = TemuTextMuted,
                            modifier = Modifier.size(TemuDimens.Spacing28)
                        )
                    }

                    if (isVerifiedOrReady) {
                        // Overlay pil hijau VERIFIED di sudut kiri atas foto (sesuai desain 41)
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(TemuDimens.Spacing4)
                                .background(TemuBadgeFoundText, TemuChipShape)
                                .padding(
                                    horizontal = TemuDimens.Spacing6,
                                    vertical = TemuDimens.Spacing2
                                )
                        ) {
                            Text(
                                text = stringResource(R.string.history_badge_verified),
                                color = TemuWhite,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else if (item.photosCount > 0) {
                        // Overlay ikon kamera + jumlah foto di sudut kanan bawah foto
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(TemuDimens.Spacing4)
                                .background(TemuScrimDark, TemuBadgeShape)
                                .padding(
                                    horizontal = TemuDimens.Spacing4,
                                    vertical = TemuDimens.Spacing2
                                )
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.PhotoCamera,
                                    contentDescription = null,
                                    tint = TemuWhite,
                                    modifier = Modifier.size(TemuDimens.Spacing10)
                                )
                                Spacer(modifier = Modifier.width(TemuDimens.Spacing2))
                                Text(
                                    text = item.photosCount.toString(),
                                    color = TemuWhite,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(
                                R.string.history_claim_code_format,
                                item.id.take(4).uppercase()
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuTextMuted,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.weight(1f))

                        // Status Badge Klaim (warna & bentuk pil sesuai desain 41)
                        when (item.status) {
                            "pending" -> {
                                StatusBadge(
                                    variant = StatusBadgeVariant.DIPROSES,
                                    customText = stringResource(R.string.status_menunggu),
                                    shape = TemuChipShape,
                                    showDot = true
                                )
                            }
                            "approved" -> {
                                StatusBadge(
                                    variant = StatusBadgeVariant.DITEMUKAN,
                                    customText = stringResource(R.string.status_siap_ambil),
                                    shape = TemuChipShape,
                                    showDot = true,
                                    containerColor = TemuSuccessLight,
                                    contentColor = TemuBadgeFoundText
                                )
                            }
                            "completed" -> {
                                StatusBadge(
                                    variant = StatusBadgeVariant.SELESAI,
                                    shape = TemuChipShape
                                )
                            }
                            "rejected" -> {
                                StatusBadge(
                                    variant = StatusBadgeVariant.HILANG,
                                    customText = stringResource(R.string.status_ditolak),
                                    shape = TemuChipShape,
                                    showDot = true
                                )
                            }
                            "cancelled" -> {
                                StatusBadge(
                                    variant = StatusBadgeVariant.SELESAI,
                                    customText = stringResource(R.string.status_batal),
                                    shape = TemuChipShape
                                )
                            }
                            else -> {
                                StatusBadge(
                                    variant = StatusBadgeVariant.DIPROSES,
                                    shape = TemuChipShape
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing4))

                    Text(
                        text = item.reportTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TemuTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing4))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Place,
                            contentDescription = null,
                            tint = if (item.status == "approved") TemuSuccess else TemuTextMuted,
                            modifier = Modifier.size(TemuDimens.IconSizeXSmall)
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                        Text(
                            text = item.reportLocationName,
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing12))
            HorizontalDivider(color = TemuDivider, thickness = TemuDimens.DividerThickness)
            Spacer(modifier = Modifier.height(TemuDimens.Spacing8))

            // Bagian Bawah: Aksi cepat sesuai status klaim (desain 41)
            when (item.status) {
                "approved" -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(TemuSmallButtonShape)
                                .clickable(
                                    enabled = !isOpeningChat,
                                    onClick = onContactFinderClick
                                )
                                .padding(
                                    horizontal = TemuDimens.Spacing4,
                                    vertical = TemuDimens.Spacing6
                                )
                        ) {
                            if (isOpeningChat) {
                                CircularProgressIndicator(
                                    color = TemuBlue,
                                    modifier = Modifier.size(TemuDimens.IconSizeXSmall),
                                    strokeWidth = TemuDimens.CircularProgressStroke
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.Chat,
                                    contentDescription = null,
                                    tint = TemuBlue,
                                    modifier = Modifier.size(TemuDimens.IconSizeSmall)
                                )
                            }
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                            Text(
                                text = stringResource(R.string.history_contact_finder),
                                style = MaterialTheme.typography.bodySmall,
                                color = TemuBlue,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.width(TemuDimens.Spacing8))

                        Button(
                            onClick = onScanQrClick,
                            shape = TemuSmallButtonShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TemuBlue,
                                contentColor = TemuWhite
                            ),
                            contentPadding = PaddingValues(
                                horizontal = TemuDimens.Spacing14,
                                vertical = TemuDimens.Spacing6
                            ),
                            modifier = Modifier.height(TemuDimens.HistoryActionBtnHeight)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.QrCodeScanner,
                                contentDescription = null,
                                modifier = Modifier.size(TemuDimens.IconSizeSmall)
                            )
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                            Text(
                                text = stringResource(R.string.history_btn_scan_qr),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                "pending" -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(
                                R.string.history_claim_submitted_time,
                                TimeUtils.formatRelativeTime(item.createdAt)
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(TemuDimens.Spacing8))

                        Button(
                            onClick = onCancelClick,
                            enabled = !isCancelling,
                            shape = TemuSmallButtonShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TemuInputBg,
                                contentColor = TemuBadgeLostText
                            ),
                            contentPadding = PaddingValues(
                                horizontal = TemuDimens.Spacing12,
                                vertical = TemuDimens.Spacing6
                            ),
                            modifier = Modifier.height(TemuDimens.HistoryActionBtnHeight)
                        ) {
                            if (isCancelling) {
                                CircularProgressIndicator(
                                    color = TemuBadgeLostText,
                                    modifier = Modifier.size(TemuDimens.IconSizeXSmall),
                                    strokeWidth = TemuDimens.CircularProgressStroke
                                )
                            } else {
                                Text(
                                    text = stringResource(R.string.history_btn_cancel_claim),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(TemuDimens.Spacing8))

                        Button(
                            onClick = onClick,
                            shape = TemuSmallButtonShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TemuBlue,
                                contentColor = TemuWhite
                            ),
                            contentPadding = PaddingValues(
                                horizontal = TemuDimens.Spacing12,
                                vertical = TemuDimens.Spacing6
                            ),
                            modifier = Modifier.height(TemuDimens.HistoryActionBtnHeight)
                        ) {
                            Text(
                                text = stringResource(R.string.history_btn_view_status),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(TemuDimens.IconSizeXSmall)
                            )
                        }
                    }
                }

                else -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(
                                R.string.history_claim_submitted_time,
                                TimeUtils.formatRelativeTime(item.createdAt)
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(TemuDimens.Spacing8))

                        Button(
                            onClick = onClick,
                            shape = TemuSmallButtonShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TemuBlue,
                                contentColor = TemuWhite
                            ),
                            contentPadding = PaddingValues(
                                horizontal = TemuDimens.Spacing14,
                                vertical = TemuDimens.Spacing6
                            ),
                            modifier = Modifier.height(TemuDimens.HistoryActionBtnHeight)
                        ) {
                            Text(
                                text = stringResource(R.string.history_btn_view_status),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(TemuDimens.IconSizeXSmall)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "Tab Laporan - Sukses", showBackground = true, heightDp = 700)
@Composable
fun ActivityHistoryReportsPreview() {
    val sampleReports = listOf(
        MyReportHistoryItem(
            id = "03891-abc",
            title = "Kunci Motor Vespa Primavera",
            type = "lost",
            status = "completed",
            locationName = "Parkiran Utama Barat",
            custodyNote = null,
            createdAt = "2026-11-14T10:00:00Z",
            primaryPhotoUrl = null,
            pendingClaimsCount = 0
        ),
        MyReportHistoryItem(
            id = "02104-def",
            title = "KTM Mahasiswa UI – Raihan",
            type = "found",
            status = "completed",
            locationName = "Kantin Pujasera",
            custodyNote = "Via Pos Satpam",
            createdAt = "2026-11-12T10:00:00Z",
            primaryPhotoUrl = null,
            pendingClaimsCount = 0
        ),
        MyReportHistoryItem(
            id = "04218-ghi",
            title = "Dompet Kulit Bifold Cokelat",
            type = "found",
            status = "processing",
            locationName = "Gedung Kuliah R.302",
            custodyNote = null,
            createdAt = "2026-11-15T09:00:00Z",
            primaryPhotoUrl = null,
            pendingClaimsCount = 1
        )
    )

    TemuinTheme {
        ActivityHistoryContent(
            uiState = ActivityHistoryUiState(
                selectedTab = 0,
                reports = sampleReports,
                totalReportsCount = 3,
                totalClaimsCount = 2
            ),
            onNavigateBack = {},
            onTabSelected = {},
            onRefresh = {},
            onRetry = {},
            onReportClick = {},
            onClaimClick = {},
            onLoadMoreReports = {},
            onLoadMoreClaims = {}
        )
    }
}

@Preview(name = "Tab Klaim - Sukses", showBackground = true, heightDp = 700)
@Composable
fun ActivityHistoryClaimsPreview() {
    val sampleClaims = listOf(
        MyClaimHistoryItem(
            id = "0921-xyz",
            reportId = "rep-1",
            status = "pending",
            createdAt = "2026-11-15T08:00:00Z",
            reportTitle = "Laptop Sleeve Hitam Targus",
            reportLocationName = "Perpustakaan Pusat Lt. 2",
            reportType = "found",
            primaryPhotoUrl = null,
            photosCount = 1
        ),
        MyClaimHistoryItem(
            id = "0884-uvw",
            reportId = "rep-2",
            status = "approved",
            createdAt = "2026-11-14T12:00:00Z",
            reportTitle = "Payung Lipat Otomatis Navy",
            reportLocationName = "Pos Pengamanan Pintu Timur",
            reportType = "found",
            primaryPhotoUrl = null,
            photosCount = 2
        )
    )

    TemuinTheme {
        ActivityHistoryContent(
            uiState = ActivityHistoryUiState(
                selectedTab = 1,
                claims = sampleClaims,
                totalReportsCount = 3,
                totalClaimsCount = 2
            ),
            onNavigateBack = {},
            onTabSelected = {},
            onRefresh = {},
            onRetry = {},
            onReportClick = {},
            onClaimClick = {},
            onLoadMoreReports = {},
            onLoadMoreClaims = {}
        )
    }
}

@Preview(name = "Riwayat - Loading", showBackground = true)
@Composable
fun ActivityHistoryLoadingPreview() {
    TemuinTheme {
        ActivityHistoryContent(
            uiState = ActivityHistoryUiState(
                selectedTab = 0,
                isReportsLoading = true
            ),
            onNavigateBack = {},
            onTabSelected = {},
            onRefresh = {},
            onRetry = {},
            onReportClick = {},
            onClaimClick = {},
            onLoadMoreReports = {},
            onLoadMoreClaims = {}
        )
    }
}

@Preview(name = "Riwayat - Kosong", showBackground = true)
@Composable
fun ActivityHistoryEmptyPreview() {
    TemuinTheme {
        ActivityHistoryContent(
            uiState = ActivityHistoryUiState(
                selectedTab = 0,
                reports = emptyList()
            ),
            onNavigateBack = {},
            onTabSelected = {},
            onRefresh = {},
            onRetry = {},
            onReportClick = {},
            onClaimClick = {},
            onLoadMoreReports = {},
            onLoadMoreClaims = {}
        )
    }
}

@Preview(name = "Riwayat - Galat", showBackground = true)
@Composable
fun ActivityHistoryErrorPreview() {
    TemuinTheme {
        ActivityHistoryContent(
            uiState = ActivityHistoryUiState(
                selectedTab = 0,
                reportsErrorMessage = "Gagal memuat data riwayat. Silakan coba lagi."
            ),
            onNavigateBack = {},
            onTabSelected = {},
            onRefresh = {},
            onRetry = {},
            onReportClick = {},
            onClaimClick = {},
            onLoadMoreReports = {},
            onLoadMoreClaims = {}
        )
    }
}

@Preview(name = "HistoryTabItem - Terpilih & Tidak Terpilih", showBackground = true)
@Composable
private fun HistoryTabItemPreview() {
    TemuinTheme {
        Row(
            modifier = Modifier
                .background(TemuReputationBg, TemuInputShape)
                .padding(TemuDimens.Spacing4),
            horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing4)
        ) {
            HistoryTabItem(
                label = "Laporan",
                count = 3,
                isSelected = true,
                onClick = {},
                modifier = Modifier.weight(1f)
            )
            HistoryTabItem(
                label = "Klaim",
                count = 2,
                isSelected = false,
                onClick = {},
                modifier = Modifier.weight(1f)
            )
        }
    }
}
