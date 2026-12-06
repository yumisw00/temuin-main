package id.temuin.app.ui.explore

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.temuin.app.R
import id.temuin.app.data.model.ReportItem
import id.temuin.app.ui.components.EmptyStateView
import id.temuin.app.ui.components.ErrorStateView
import id.temuin.app.ui.components.ReportCard
import id.temuin.app.ui.components.ReportCardSkeleton
import id.temuin.app.ui.components.TemuBottomNav
import id.temuin.app.ui.components.TemuNavTab
import id.temuin.app.ui.components.TemuNotificationAction
import id.temuin.app.ui.theme.TemuBadgeFoundText
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuCardShape
import id.temuin.app.ui.theme.TemuChipShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuInputShape
import id.temuin.app.ui.theme.TemuSuccess
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme
import kotlinx.coroutines.launch

@Composable
fun ExploreScreen(
    modifier: Modifier = Modifier,
    viewModel: ExploreViewModel = hiltViewModel(),
    onNavigateToItemDetail: (reportId: String) -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToComingSoon: (title: String) -> Unit = {},
    onNavigateToTab: (TemuNavTab) -> Unit = {},
    onNavigateToLogin: () -> Unit = {},
    onNavigateToMap: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val radarTitle = stringResource(id = R.string.explore_radar_screen_title)

    LaunchedEffect(uiState.isNotAuthenticated) {
        if (uiState.isNotAuthenticated) {
            onNavigateToLogin()
        }
    }

    ExploreContent(
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onSelectType = viewModel::selectType,
        onOpenFilter = viewModel::showFilterSheet,
        onCloseFilter = viewModel::hideFilterSheet,
        onApplyFilter = viewModel::applyFilter,
        onResetFilter = viewModel::resetFilter,
        onRefresh = viewModel::refresh,
        onRetry = viewModel::loadInitialData,
        onItemClick = onNavigateToItemDetail,
        onNotificationsClick = onNavigateToNotifications,
        onRadarClick = { onNavigateToComingSoon(radarTitle) },
        onTabSelected = onNavigateToTab,
        onMapClick = onNavigateToMap,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreContent(
    uiState: ExploreUiState,
    onQueryChange: (String) -> Unit,
    onSelectType: (String) -> Unit,
    onOpenFilter: () -> Unit,
    onCloseFilter: () -> Unit,
    onApplyFilter: (FilterCriteria) -> Unit,
    onResetFilter: () -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onItemClick: (String) -> Unit,
    onNotificationsClick: () -> Unit,
    onRadarClick: () -> Unit,
    onTabSelected: (TemuNavTab) -> Unit,
    modifier: Modifier = Modifier,
    onMapClick: () -> Unit = {}
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val comingSoonMsg = stringResource(id = R.string.feature_coming_soon)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            // Top bar putih tetap di atas (pinned) dengan ikon squircle biru & TemuNotificationAction
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = TemuWhite
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .height(TemuDimens.TopBarHeight)
                        .padding(horizontal = TemuDimens.ScreenHorizontalPadding),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(TemuDimens.IconButtonSize)
                                .clip(TemuInputShape)
                                .background(TemuBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = null,
                                tint = TemuWhite,
                                modifier = Modifier.size(TemuDimens.IconSizeMedium)
                            )
                        }
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing12))
                        Text(
                            text = stringResource(id = R.string.explore_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TemuTextPrimary
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)
                    ) {
                        // Tombol Peta (menuju 14 Jelajah Peta)
                        Surface(
                            modifier = Modifier
                                .clip(TemuChipShape)
                                .clickable(onClick = onMapClick),
                            shape = TemuChipShape,
                            color = TemuInputBg,
                            border = BorderStroke(TemuDimens.BorderThin, TemuBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = TemuDimens.Spacing10,
                                    vertical = TemuDimens.Spacing6
                                ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Map,
                                    contentDescription = stringResource(id = R.string.explore_view_map),
                                    tint = TemuBlue,
                                    modifier = Modifier.size(TemuDimens.IconSizeSmall)
                                )
                                Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                                Text(
                                    text = stringResource(id = R.string.explore_view_map),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TemuBlue
                                )
                            }
                        }

                        TemuNotificationAction(
                            hasUnread = false,
                            onClick = onNotificationsClick
                        )
                    }
                }
            }
        },
        bottomBar = {
            TemuBottomNav(
                selectedTab = TemuNavTab.JELAJAH,
                onTabSelected = onTabSelected
            )
        },
        containerColor = TemuBgLight
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = TemuDimens.ScreenHorizontalPadding),
                verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing16)
            ) {
                // 1. Search Bar Pil (BasicTextField, tanpa terpotong vertikal) & Tombol Filter ber-border tipis
                item {
                    Spacer(modifier = Modifier.height(TemuDimens.Spacing12))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(TemuDimens.SearchBarHeight),
                            shape = TemuChipShape,
                            color = TemuInputBg,
                            border = BorderStroke(TemuDimens.BorderThin, TemuBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = TemuDimens.Spacing14),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = null,
                                    tint = TemuBlue,
                                    modifier = Modifier.size(TemuDimens.IconSizeMedium)
                                )
                                Spacer(modifier = Modifier.width(TemuDimens.Spacing10))
                                BasicTextField(
                                    value = uiState.query,
                                    onValueChange = onQueryChange,
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = TemuTextPrimary),
                                    cursorBrush = SolidColor(TemuBlue),
                                    modifier = Modifier.weight(1f),
                                    decorationBox = { innerTextField ->
                                        Box(contentAlignment = Alignment.CenterStart) {
                                            if (uiState.query.isEmpty()) {
                                                Text(
                                                    text = stringResource(id = R.string.explore_search_placeholder),
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = TemuTextMuted,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            innerTextField()
                                        }
                                    }
                                )
                                if (uiState.query.isNotEmpty()) {
                                    IconButton(
                                        onClick = { onQueryChange("") },
                                        modifier = Modifier.size(TemuDimens.Spacing28)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = stringResource(id = R.string.cd_clear_search),
                                            tint = TemuTextMuted,
                                            modifier = Modifier.size(TemuDimens.ChipIconSize)
                                        )
                                    }
                                } else {
                                    IconButton(
                                        onClick = {
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar(comingSoonMsg)
                                            }
                                        },
                                        modifier = Modifier.size(TemuDimens.Spacing28)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Mic,
                                            contentDescription = stringResource(id = R.string.explore_voice_search_cd),
                                            tint = TemuTextMuted,
                                            modifier = Modifier.size(TemuDimens.IconSizeMedium)
                                        )
                                    }
                                }
                            }
                        }

                        // Tombol Filter kotak membulat ber-border tipis
                        val isFilterActive = uiState.selectedCategoryId != null ||
                            uiState.dateFromMillis != null ||
                            uiState.dateToMillis != null ||
                            !uiState.sortDescending
                        Box(
                            modifier = Modifier
                                .size(TemuDimens.SearchBarHeight)
                                .clip(TemuInputShape)
                                .background(if (isFilterActive) TemuBlue else TemuInputBg)
                                .border(
                                    width = TemuDimens.BorderThin,
                                    color = if (isFilterActive) TemuBlue else TemuBorder,
                                    shape = TemuInputShape
                                )
                                .clickable(onClick = onOpenFilter),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Tune,
                                contentDescription = stringResource(id = R.string.filter_sheet_title),
                                tint = if (isFilterActive) TemuWhite else TemuBlue,
                                modifier = Modifier.size(TemuDimens.IconSizeMedium)
                            )
                        }
                    }
                }

                // 2. Tiga Chip Pil Terpisah: Semua / • Hilang / ✓ Ditemukan
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ExploreStatusPillChip(
                            label = stringResource(id = R.string.filter_status_all),
                            selected = uiState.selectedType == "all",
                            onClick = { onSelectType("all") }
                        )
                        ExploreStatusPillChip(
                            label = stringResource(id = R.string.filter_status_lost),
                            selected = uiState.selectedType == "lost",
                            onClick = { onSelectType("lost") },
                            unselectedContentColor = TemuBadgeLostText,
                            leadingDotColor = TemuBadgeLostText
                        )
                        ExploreStatusPillChip(
                            label = stringResource(id = R.string.filter_status_found),
                            selected = uiState.selectedType == "found",
                            onClick = { onSelectType("found") },
                            unselectedContentColor = TemuBadgeFoundText,
                            showCheckCircle = true
                        )
                    }
                }

                // 3. Banner Radar Kampus Aktif (biru sangat lembut, ikon target/radar, elipsis)
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onRadarClick),
                        shape = TemuCardShape,
                        colors = CardDefaults.cardColors(containerColor = TemuInputBg),
                        border = BorderStroke(TemuDimens.BorderThin, TemuBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(TemuDimens.Spacing16),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(TemuDimens.RadarIconBoxSize)
                                    .clip(TemuInputShape)
                                    .background(TemuBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.TrackChanges,
                                    contentDescription = null,
                                    tint = TemuWhite,
                                    modifier = Modifier.size(TemuDimens.IconSizeLarge)
                                )
                            }

                            Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(TemuDimens.Spacing8)
                                            .background(TemuSuccess, shape = CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                                    Text(
                                        text = stringResource(id = R.string.explore_radar_title),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = TemuTextPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.height(TemuDimens.Spacing2))
                                Text(
                                    text = stringResource(id = R.string.explore_radar_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TemuTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = TemuTextSecondary
                            )
                        }
                    }
                }

                // 4. Section Laporan Terbaru
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(id = R.string.explore_section_latest),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TemuTextPrimary
                        )

                        TextButton(onClick = onResetFilter) {
                            Text(
                                text = stringResource(id = R.string.home_see_all),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = TemuBlue
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = TemuBlue,
                                modifier = Modifier.size(TemuDimens.IconSizeSmall)
                            )
                        }
                    }
                }

                // 5. List Hasil Laporan (varian ringkas dengan badge mengambang di foto & chevron >)
                when {
                    uiState.isLoading && !uiState.isRefreshing -> {
                        items(4) {
                            ReportCardSkeleton()
                        }
                    }
                    uiState.errorMessage != null -> {
                        item {
                            ErrorStateView(
                                message = uiState.errorMessage,
                                onRetry = onRetry
                            )
                        }
                    }
                    uiState.reports.isEmpty() -> {
                        item {
                            EmptyStateView(
                                title = stringResource(id = R.string.search_empty_title),
                                description = stringResource(id = R.string.search_empty_subtitle),
                                secondaryButtonText = stringResource(id = R.string.btn_reset_filter),
                                onSecondaryClick = onResetFilter,
                                secondaryIcon = Icons.Default.Refresh
                            )
                        }
                    }
                    else -> {
                        items(uiState.reports, key = { it.id }) { item ->
                            ReportCard(
                                item = item,
                                onClick = { onItemClick(item.id) },
                                compact = true
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(TemuDimens.Spacing16))
                }
            }
        }
    }

    if (uiState.isFilterSheetVisible) {
        FilterSheet(
            initialCriteria = FilterCriteria(
                type = uiState.selectedType,
                categoryId = uiState.selectedCategoryId,
                sortDescending = uiState.sortDescending,
                dateFromMillis = uiState.dateFromMillis,
                dateToMillis = uiState.dateToMillis
            ),
            categories = uiState.categories,
            onApply = onApplyFilter,
            onDismiss = onCloseFilter,
            matchedCount = uiState.reports.size
        )
    }
}

@Composable
private fun ExploreStatusPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    unselectedContentColor: androidx.compose.ui.graphics.Color = TemuTextPrimary,
    leadingDotColor: androidx.compose.ui.graphics.Color? = null,
    showCheckCircle: Boolean = false
) {
    val contentColor = if (selected) TemuWhite else unselectedContentColor
    Surface(
        modifier = Modifier
            .height(TemuDimens.ChipHeight)
            .clip(TemuChipShape)
            .clickable(onClick = onClick),
        shape = TemuChipShape,
        color = if (selected) TemuBlue else TemuInputBg,
        border = if (selected) null else BorderStroke(TemuDimens.BorderThin, TemuBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = TemuDimens.Spacing14),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (showCheckCircle) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(TemuDimens.IconSizeSmall)
                )
                Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
            } else if (leadingDotColor != null) {
                Box(
                    modifier = Modifier
                        .size(TemuDimens.SegmentedDotSize)
                        .background(
                            color = if (selected) TemuWhite else leadingDotColor,
                            shape = CircleShape
                        )
                )
                Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = contentColor
            )
        }
    }
}

@Preview(name = "ExploreScreen", showBackground = true)
@Composable
private fun ExploreScreenPreview() {
    TemuinTheme {
        ExploreContent(
            uiState = ExploreUiState(
                reports = listOf(
                    ReportItem(
                        id = "1",
                        reporterId = "u1",
                        type = "lost",
                        categoryId = 1,
                        title = "Dompet Kulit Bifold Cokelat",
                        locationName = "Lobby Gedung Utama Rektorat",
                        eventAt = "2023-10-24T08:30:00Z",
                        createdAt = "2023-10-24T08:30:00Z",
                        updatedAt = "2023-10-24T08:30:00Z",
                        reporterName = "Daniswara"
                    )
                )
            ),
            onQueryChange = {},
            onSelectType = {},
            onOpenFilter = {},
            onCloseFilter = {},
            onApplyFilter = {},
            onResetFilter = {},
            onRefresh = {},
            onRetry = {},
            onItemClick = {},
            onNotificationsClick = {},
            onRadarClick = {},
            onTabSelected = {}
        )
    }
}
