package id.temuin.app.ui.explore

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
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
import id.temuin.app.data.model.ReportItem
import id.temuin.app.ui.components.EmptyStateView
import id.temuin.app.ui.components.ErrorStateView
import id.temuin.app.ui.components.ReportCardSkeleton
import id.temuin.app.ui.components.StatusBadge
import id.temuin.app.ui.components.StatusBadgeVariant
import id.temuin.app.ui.components.TemuBottomNav
import id.temuin.app.ui.components.TemuNavTab
import id.temuin.app.ui.components.TemuTopBar
import id.temuin.app.ui.theme.TemuBadgeFoundBg
import id.temuin.app.ui.theme.TemuBadgeFoundText
import id.temuin.app.ui.theme.TemuBadgeLostBg
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBadgeProcessingBg
import id.temuin.app.ui.theme.TemuBadgeProcessingText
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuCardShape
import id.temuin.app.ui.theme.TemuChipShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuInputShape
import id.temuin.app.ui.theme.TemuOrange
import id.temuin.app.ui.theme.TemuRadarGradientEnd
import id.temuin.app.ui.theme.TemuRadarGradientStart
import id.temuin.app.ui.theme.TemuScrimDark
import id.temuin.app.ui.theme.TemuSmallButtonShape
import id.temuin.app.ui.theme.TemuSuccess
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme
import id.temuin.app.util.TimeUtils

@Composable
fun SearchResultScreen(
    modifier: Modifier = Modifier,
    viewModel: SearchResultViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateToItemDetail: (reportId: String) -> Unit = {},
    onNavigateToReport: () -> Unit = {},
    onNavigateToComingSoon: (title: String) -> Unit = {},
    onNavigateToTab: (TemuNavTab) -> Unit = {},
    onNavigateToLogin: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val radarBtnTitle = stringResource(id = R.string.search_radar_btn)

    LaunchedEffect(uiState.isNotAuthenticated) {
        if (uiState.isNotAuthenticated) {
            onNavigateToLogin()
        }
    }

    SearchResultContent(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onQueryChange = viewModel::onQueryChange,
        onRemoveType = viewModel::removeTypeFilter,
        onRemoveCategory = viewModel::removeCategoryFilter,
        onToggleSort = viewModel::toggleSortOrder,
        onOpenFilter = viewModel::showFilterSheet,
        onCloseFilter = viewModel::hideFilterSheet,
        onApplyFilter = viewModel::applyFilter,
        onResetFilter = viewModel::resetFilter,
        onRefresh = viewModel::refresh,
        onRetry = viewModel::loadInitialData,
        onItemClick = onNavigateToItemDetail,
        onCreateReportClick = onNavigateToReport,
        onRadarClick = { onNavigateToComingSoon(radarBtnTitle) },
        onTabSelected = onNavigateToTab,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchResultContent(
    uiState: SearchResultUiState,
    onNavigateBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onRemoveType: () -> Unit,
    onRemoveCategory: () -> Unit,
    onToggleSort: () -> Unit,
    onOpenFilter: () -> Unit,
    onCloseFilter: () -> Unit,
    onApplyFilter: (FilterCriteria) -> Unit,
    onResetFilter: () -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onItemClick: (String) -> Unit,
    onCreateReportClick: () -> Unit,
    onRadarClick: () -> Unit,
    onTabSelected: (TemuNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val isCategoryMode = uiState.categoryId != null
    val activeFilterCount = listOf(
        uiState.selectedType != "all",
        uiState.categoryId != null,
        uiState.dateFromMillis != null || uiState.dateToMillis != null
    ).count { it }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0),
        topBar = {
            if (isCategoryMode) {
                // Mode 16 (Kategori): Top bar putih pinned dengan search bar pil inline + tombol filter ber-badge + strip chip aktif
                CategorySearchPinnedHeader(
                    uiState = uiState,
                    activeFilterCount = activeFilterCount,
                    onNavigateBack = onNavigateBack,
                    onQueryChange = onQueryChange,
                    onOpenFilter = onOpenFilter,
                    onRemoveType = onRemoveType,
                    onRemoveCategory = onRemoveCategory
                )
            } else {
                // Mode 15 (Kata kunci): Top bar putih dengan aksi profil lingkaran biru + search bar putih menyatu + chip pil
                KeywordSearchPinnedHeader(
                    uiState = uiState,
                    hasActiveFilters = activeFilterCount > 0,
                    onNavigateBack = onNavigateBack,
                    onProfileClick = { onTabSelected(TemuNavTab.PROFIL) },
                    onQueryChange = onQueryChange,
                    onOpenFilter = onOpenFilter,
                    onRemoveType = onRemoveType
                )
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
                // Baris info hasil & urutkan
                item {
                    Spacer(modifier = Modifier.height(TemuDimens.Spacing8))
                    if (isCategoryMode) {
                        CategoryResultInfoRow(
                            uiState = uiState,
                            onToggleSort = onToggleSort
                        )
                    } else {
                        KeywordResultInfoRow(
                            uiState = uiState,
                            onToggleSort = onToggleSort
                        )
                    }
                }

                // Daftar Laporan / Empty State (Layar 18)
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
                        // Layar 18: Barang Tidak Ditemukan
                        item {
                            EmptyStateView(
                                title = stringResource(id = R.string.search_empty_title),
                                description = stringResource(id = R.string.search_empty_subtitle),
                                primaryButtonText = stringResource(id = R.string.btn_create_lost_report),
                                onPrimaryClick = onCreateReportClick,
                                secondaryButtonText = stringResource(id = R.string.btn_reset_filter),
                                onSecondaryClick = onResetFilter,
                                primaryIcon = Icons.Outlined.AddCircleOutline,
                                secondaryIcon = Icons.Default.Refresh
                            )
                        }
                    }
                    else -> {
                        if (isCategoryMode) {
                            items(uiState.reports, key = { it.id }) { item ->
                                SearchHorizontalReportCard(
                                    item = item,
                                    onClick = { onItemClick(item.id) }
                                )
                            }
                        } else {
                            items(uiState.reports, key = { it.id }) { item ->
                                VerticalSearchReportCard(
                                    item = item,
                                    onClick = { onItemClick(item.id) }
                                )
                            }
                        }

                        // Banner CTA Pasang Radar horizontal dengan gradasi lembut
                        item {
                            Spacer(modifier = Modifier.height(TemuDimens.Spacing4))
                            SearchRadarBanner(onRadarClick = onRadarClick)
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
                categoryId = uiState.categoryId,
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
private fun CategorySearchPinnedHeader(
    uiState: SearchResultUiState,
    activeFilterCount: Int,
    onNavigateBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onOpenFilter: () -> Unit,
    onRemoveType: () -> Unit,
    onRemoveCategory: () -> Unit
) {
    val activeCategorySlug = uiState.categories.find { it.id == uiState.categoryId }?.slug.orEmpty()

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
                    horizontal = TemuDimens.Spacing16,
                    vertical = TemuDimens.Spacing10
                ),
            verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing10)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing10)
            ) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.size(TemuDimens.IconButtonSize)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(id = R.string.cd_back),
                        tint = TemuTextPrimary
                    )
                }

                // Search bar pil inline
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(TemuDimens.SearchBarHeight),
                    shape = TemuChipShape,
                    color = TemuInputBg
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
                            modifier = Modifier.size(TemuDimens.ChipIconSize)
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                        BasicTextField(
                            value = uiState.query,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = TemuTextPrimary,
                                fontWeight = FontWeight.Medium
                            ),
                            cursorBrush = SolidColor(TemuBlue),
                            modifier = Modifier.weight(1f),
                            decorationBox = { innerTextField ->
                                Box(contentAlignment = Alignment.CenterStart) {
                                    if (uiState.query.isEmpty()) {
                                        Text(
                                            text = uiState.categoryName
                                                ?: stringResource(id = R.string.home_search_placeholder),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (uiState.categoryName != null) TemuTextPrimary else TemuTextMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    innerTextField()
                                }
                            }
                        )
                        if (uiState.query.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(TemuDimens.Spacing24)
                                    .clip(CircleShape)
                                    .background(TemuBorder)
                                    .clickable { onQueryChange("") },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = stringResource(id = R.string.cd_clear_search),
                                    tint = TemuTextSecondary,
                                    modifier = Modifier.size(TemuDimens.Spacing14)
                                )
                            }
                        }
                    }
                }

                // Tombol filter lingkaran ber-badge angka oranye
                Box(modifier = Modifier.size(TemuDimens.SearchBarHeight)) {
                    Box(
                        modifier = Modifier
                            .size(TemuDimens.SearchBarHeight)
                            .clip(CircleShape)
                            .background(TemuInputBg)
                            .border(
                                width = TemuDimens.BorderThin,
                                color = TemuBorder,
                                shape = CircleShape
                            )
                            .clickable(onClick = onOpenFilter),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = stringResource(id = R.string.filter_sheet_title),
                            tint = TemuBlue,
                            modifier = Modifier.size(TemuDimens.IconSizeMedium)
                        )
                    }
                    if (activeFilterCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(TemuDimens.Spacing20)
                                .clip(CircleShape)
                                .background(TemuOrange),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = activeFilterCount.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = TemuWhite
                            )
                        }
                    }
                }
            }

            // Strip chip filter aktif ber-border tipis warna status/kategori
            if (uiState.selectedType != "all" || (uiState.categoryId != null && !uiState.categoryName.isNullOrBlank())) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)
                ) {
                    if (uiState.selectedType != "all") {
                        val isLost = uiState.selectedType == "lost"
                        val bg = if (isLost) TemuBadgeLostBg else TemuBadgeFoundBg
                        val fg = if (isLost) TemuBadgeLostText else TemuBadgeFoundText
                        Row(
                            modifier = Modifier
                                .clip(TemuChipShape)
                                .background(bg)
                                .border(TemuDimens.BorderThin, fg.copy(alpha = 0.35f), TemuChipShape)
                                .clickable(onClick = onRemoveType)
                                .padding(horizontal = TemuDimens.Spacing12, vertical = TemuDimens.Spacing6),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(TemuDimens.BadgeDotSize)
                                    .background(fg, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                            Text(
                                text = stringResource(
                                    id = if (isLost) R.string.search_chip_status_lost else R.string.search_chip_status_found
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = fg
                            )
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = null,
                                tint = fg,
                                modifier = Modifier.size(TemuDimens.Spacing14)
                            )
                        }
                    }

                    if (uiState.categoryId != null && !uiState.categoryName.isNullOrBlank()) {
                        Row(
                            modifier = Modifier
                                .clip(TemuChipShape)
                                .background(TemuBadgeProcessingBg)
                                .border(
                                    TemuDimens.BorderThin,
                                    TemuBadgeProcessingText.copy(alpha = 0.35f),
                                    TemuChipShape
                                )
                                .clickable(onClick = onRemoveCategory)
                                .padding(horizontal = TemuDimens.Spacing12, vertical = TemuDimens.Spacing6),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = getFilterCategoryIcon(activeCategorySlug),
                                contentDescription = null,
                                tint = TemuBadgeProcessingText,
                                modifier = Modifier.size(TemuDimens.Spacing14)
                            )
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                            Text(
                                text = stringResource(id = R.string.search_chip_category, uiState.categoryName),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = TemuBadgeProcessingText
                            )
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = null,
                                tint = TemuBadgeProcessingText,
                                modifier = Modifier.size(TemuDimens.Spacing14)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KeywordSearchPinnedHeader(
    uiState: SearchResultUiState,
    hasActiveFilters: Boolean,
    onNavigateBack: () -> Unit,
    onProfileClick: () -> Unit,
    onQueryChange: (String) -> Unit,
    onOpenFilter: () -> Unit,
    onRemoveType: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = TemuWhite,
        shadowElevation = TemuDimens.ElevationLow
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            TemuTopBar(
                title = stringResource(id = R.string.search_result_title),
                onBackClick = onNavigateBack,
                backgroundColor = TemuWhite,
                actions = {
                    Box(
                        modifier = Modifier
                            .size(TemuDimens.IconButtonSize)
                            .clip(CircleShape)
                            .background(TemuBlue)
                            .clickable(onClick = onProfileClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = stringResource(id = R.string.cd_profile),
                            tint = TemuWhite,
                            modifier = Modifier.size(TemuDimens.IconSizeMedium)
                        )
                    }
                }
            )

            // Satu container search bar putih + dot oranye + ikon filter di dalam
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = TemuDimens.ScreenHorizontalPadding)
                    .height(TemuDimens.SearchBarHeight),
                shape = TemuInputShape,
                color = TemuWhite,
                shadowElevation = TemuDimens.ElevationLow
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
                                        text = stringResource(id = R.string.home_search_placeholder),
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
                    if (hasActiveFilters) {
                        Box(
                            modifier = Modifier
                                .size(TemuDimens.Spacing8)
                                .clip(CircleShape)
                                .background(TemuOrange)
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                    }
                    IconButton(
                        onClick = onOpenFilter,
                        modifier = Modifier.size(TemuDimens.Spacing32)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = stringResource(id = R.string.filter_sheet_title),
                            tint = TemuTextSecondary,
                            modifier = Modifier.size(TemuDimens.IconSizeMedium)
                        )
                    }
                }
            }

            if (uiState.selectedType != "all") {
                Spacer(modifier = Modifier.height(TemuDimens.Spacing10))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = TemuDimens.ScreenHorizontalPadding)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)
                ) {
                    val isFound = uiState.selectedType == "found"
                    Row(
                        modifier = Modifier
                            .clip(TemuChipShape)
                            .background(TemuBlue)
                            .clickable(onClick = onRemoveType)
                            .padding(horizontal = TemuDimens.Spacing14, vertical = TemuDimens.Spacing6),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = TemuWhite,
                            modifier = Modifier.size(TemuDimens.IconSizeSmall)
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                        Text(
                            text = stringResource(
                                id = if (isFound) R.string.filter_status_found else R.string.filter_status_lost
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TemuWhite
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing12))
        }
    }
}

@Composable
private fun KeywordResultInfoRow(
    uiState: SearchResultUiState,
    onToggleSort: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(id = R.string.search_result_count_similar, uiState.reports.size),
            style = MaterialTheme.typography.bodyMedium,
            color = TemuTextSecondary
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable(onClick = onToggleSort)
        ) {
            val orderLabel = if (uiState.sortDescending) {
                stringResource(id = R.string.filter_order_latest)
            } else {
                stringResource(id = R.string.filter_order_oldest)
            }
            Text(
                text = orderLabel,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = TemuBlue
            )
            Icon(
                imageVector = if (uiState.sortDescending) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                contentDescription = null,
                tint = TemuBlue,
                modifier = Modifier.size(TemuDimens.ChipIconSize)
            )
        }
    }
}

@Composable
private fun CategoryResultInfoRow(
    uiState: SearchResultUiState,
    onToggleSort: () -> Unit
) {
    val countText = when (uiState.selectedType) {
        "lost" -> stringResource(id = R.string.search_result_count_lost, uiState.reports.size)
        "found" -> stringResource(id = R.string.search_result_count_found, uiState.reports.size)
        else -> stringResource(id = R.string.search_result_count_all, uiState.reports.size)
    }
    val orderLabel = if (uiState.sortDescending) {
        stringResource(id = R.string.filter_order_latest)
    } else {
        stringResource(id = R.string.filter_order_oldest)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = countText,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = TemuTextPrimary,
            modifier = Modifier.weight(1f)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = TemuDimens.Spacing6)
        ) {
            Box(
                modifier = Modifier
                    .size(TemuDimens.BadgeDotSize)
                    .background(TemuSuccess, CircleShape)
            )
            Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
            Text(
                text = stringResource(id = R.string.search_area_campus),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Normal,
                color = TemuTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Surface(
            modifier = Modifier
                .clip(TemuChipShape)
                .clickable(onClick = onToggleSort),
            shape = TemuChipShape,
            color = TemuWhite,
            border = BorderStroke(TemuDimens.BorderThin, TemuBorder)
        ) {
            Row(
                modifier = Modifier.padding(
                    horizontal = TemuDimens.Spacing10,
                    vertical = TemuDimens.Spacing6
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(id = R.string.search_order_label) + " ",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Normal,
                    color = TemuTextSecondary
                )
                Text(
                    text = orderLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = TemuBlue
                )
                Icon(
                    imageVector = if (uiState.sortDescending) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                    contentDescription = null,
                    tint = TemuBlue,
                    modifier = Modifier.size(TemuDimens.IconSizeSmall)
                )
            }
        }
    }
}

/**
 * Kartu hasil vertikal foto lebar penuh (sesuai gambar 15_hasil_kategori.png).
 */
@Composable
private fun VerticalSearchReportCard(
    item: ReportItem,
    onClick: () -> Unit
) {
    val isFound = item.type == "found"
    val isProcessing = item.status == "processing"
    val badgeVariant = if (isFound) StatusBadgeVariant.DITEMUKAN else StatusBadgeVariant.HILANG
    val reporterName = item.reporterName.ifBlank { stringResource(id = R.string.report_anonymous) }
    val initials = reporterName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "?" }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = TemuCardShape,
        colors = CardDefaults.cardColors(containerColor = TemuWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = TemuDimens.ElevationLow)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(TemuDimens.Spacing12)
        ) {
            // Foto lebar penuh + overlay status & pill waktu gelap
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(TemuDimens.VerticalCardPhotoHeight)
                    .clip(TemuInputShape)
                    .background(TemuInputBg)
            ) {
                if (item.primaryPhotoUrl != null) {
                    SubcomposeAsyncImage(
                        model = item.primaryPhotoUrl,
                        contentDescription = stringResource(id = R.string.cd_report_photo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        loading = { VerticalPhotoPlaceholder() },
                        error = { VerticalPhotoPlaceholder() }
                    )
                } else {
                    VerticalPhotoPlaceholder()
                }

                StatusBadge(
                    variant = badgeVariant,
                    showDot = true,
                    modifier = Modifier
                        .align(if (isProcessing) Alignment.TopEnd else Alignment.TopStart)
                        .padding(TemuDimens.Spacing10)
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(TemuDimens.Spacing10)
                        .clip(TemuChipShape)
                        .background(TemuScrimDark)
                        .padding(horizontal = TemuDimens.Spacing10, vertical = TemuDimens.Spacing4)
                ) {
                    Text(
                        text = TimeUtils.formatRelativeTime(item.eventAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = TemuWhite
                    )
                }
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing12))

            // Judul & badge Proses Verifikasi bila status processing
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TemuTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (isProcessing) {
                    Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                    StatusBadge(
                        variant = StatusBadgeVariant.DIPROSES,
                        customText = stringResource(id = R.string.search_card_verifying_badge)
                    )
                }
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing6))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Place,
                    contentDescription = null,
                    tint = TemuBlue,
                    modifier = Modifier.size(TemuDimens.IconSizeSmall)
                )
                Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                Text(
                    text = item.locationName,
                    style = MaterialTheme.typography.bodySmall,
                    color = TemuTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (isProcessing) {
                Spacer(modifier = Modifier.height(TemuDimens.Spacing10))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(TemuInputShape)
                        .background(TemuInputBg)
                        .padding(horizontal = TemuDimens.Spacing12, vertical = TemuDimens.Spacing8),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = TemuOrange,
                        modifier = Modifier.size(TemuDimens.IconSizeSmall)
                    )
                    Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                    Text(
                        text = stringResource(id = R.string.search_card_claim_open_info),
                        style = MaterialTheme.typography.bodySmall,
                        color = TemuTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing12))

            // Footer: avatar inisial + nama & tombol Detail / Cek Klaim
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(TemuDimens.SmallAvatarSize)
                            .clip(CircleShape)
                            .background(TemuInputBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = TemuBlue
                        )
                    }
                    Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                    Column {
                        Text(
                            text = reporterName,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = TemuTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isFound) {
                            Text(
                                text = stringResource(id = R.string.search_card_finder_role),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Normal,
                                color = TemuTextMuted
                            )
                        }
                    }
                }

                if (isProcessing) {
                    Button(
                        onClick = onClick,
                        shape = TemuChipShape,
                        colors = ButtonDefaults.buttonColors(containerColor = TemuBlue),
                        contentPadding = PaddingValues(
                            horizontal = TemuDimens.Spacing16,
                            vertical = TemuDimens.Spacing8
                        )
                    ) {
                        Text(
                            text = stringResource(id = R.string.search_card_btn_check_claim),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TemuWhite
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = TemuWhite,
                            modifier = Modifier.size(TemuDimens.IconSizeSmall)
                        )
                    }
                } else {
                    Button(
                        onClick = onClick,
                        shape = TemuSmallButtonShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TemuInputBg,
                            contentColor = TemuBlue
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = TemuDimens.ElevationNone),
                        contentPadding = PaddingValues(
                            horizontal = TemuDimens.Spacing16,
                            vertical = TemuDimens.Spacing8
                        )
                    ) {
                        Text(
                            text = stringResource(id = R.string.card_detail),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TemuBlue
                        )
                    }
                }
            }
        }
    }
}

/**
 * Kartu hasil horizontal lengkap (sesuai gambar 16_hasil_pencarian.png).
 */
@Composable
private fun SearchHorizontalReportCard(
    item: ReportItem,
    onClick: () -> Unit
) {
    val isFound = item.type == "found"
    val badgeVariant = if (isFound) StatusBadgeVariant.DITEMUKAN else StatusBadgeVariant.HILANG
    val reporterName = item.reporterName.ifBlank { stringResource(id = R.string.report_anonymous) }
    val custodianOrReporter = if (isFound && !item.custodyNote.isNullOrBlank()) {
        stringResource(id = R.string.search_card_entrusted_at) to item.custodyNote
    } else if (isFound) {
        stringResource(id = R.string.search_card_reported_by) to reporterName
    } else {
        stringResource(id = R.string.search_card_searched_by) to reporterName
    }
    val initial = custodianOrReporter.second.firstOrNull()?.uppercase() ?: "?"
    var isBookmarked by remember(item.id) { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = TemuCardShape,
        colors = CardDefaults.cardColors(containerColor = TemuWhite),
        border = BorderStroke(TemuDimens.BorderThin, TemuBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = TemuDimens.ElevationNone)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(TemuDimens.ReportCardPadding),
            verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing10)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(TemuDimens.CompactReportImageSize)
                        .clip(TemuInputShape)
                        .background(TemuInputBg)
                ) {
                    if (item.primaryPhotoUrl != null) {
                        SubcomposeAsyncImage(
                            model = item.primaryPhotoUrl,
                            contentDescription = stringResource(id = R.string.cd_report_photo),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                            loading = { VerticalPhotoPlaceholder() },
                            error = { VerticalPhotoPlaceholder() }
                        )
                    } else {
                        VerticalPhotoPlaceholder()
                    }

                    StatusBadge(
                        variant = badgeVariant,
                        showDot = !isFound,
                        leadingIcon = if (isFound) Icons.Outlined.CheckCircle else null,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(TemuDimens.Spacing6)
                    )
                }

                Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing4)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = TimeUtils.formatRelativeTime(item.eventAt),
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuTextMuted
                        )
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = stringResource(id = R.string.detail_cd_bookmark),
                            tint = if (isBookmarked) TemuBlue else TemuTextMuted,
                            modifier = Modifier
                                .size(TemuDimens.ChipIconSize)
                                .clickable { isBookmarked = !isBookmarked }
                        )
                    }

                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TemuTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (!item.description.isNullOrBlank()) {
                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuTextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Place,
                                contentDescription = null,
                                tint = TemuBlue,
                                modifier = Modifier.size(TemuDimens.Spacing14)
                            )
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                            Text(
                                text = item.locationName,
                                style = MaterialTheme.typography.bodySmall,
                                color = TemuTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = TemuTextMuted,
                            modifier = Modifier.size(TemuDimens.ChipIconSize)
                        )
                    }
                }
            }

            // Strip footer konteks & tautan Klaim / Hubungi
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(TemuInputShape)
                    .background(TemuInputBg)
                    .padding(horizontal = TemuDimens.Spacing10, vertical = TemuDimens.Spacing8),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(TemuDimens.Spacing24)
                            .clip(CircleShape)
                            .background(if (isFound) TemuBadgeFoundBg else TemuBadgeLostBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initial,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isFound) TemuBadgeFoundText else TemuBadgeLostText
                        )
                    }
                    Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                    Text(
                        text = buildAnnotatedString {
                            append(custodianOrReporter.first)
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = TemuTextPrimary)) {
                                append(custodianOrReporter.second)
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = TemuTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(TemuDimens.Spacing8))

                Text(
                    text = stringResource(
                        id = if (isFound) R.string.search_card_btn_claim else R.string.search_card_btn_contact
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = TemuBlue
                )
            }
        }
    }
}

@Composable
private fun SearchRadarBanner(onRadarClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TemuCardShape)
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(TemuRadarGradientStart, TemuRadarGradientEnd)
                )
            )
            .padding(TemuDimens.Spacing16)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
        ) {
            Box(
                modifier = Modifier
                    .size(TemuDimens.IconButtonSize)
                    .clip(CircleShape)
                    .background(TemuBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.NotificationsActive,
                    contentDescription = null,
                    tint = TemuWhite,
                    modifier = Modifier.size(TemuDimens.IconSizeMedium)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(id = R.string.search_radar_banner_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TemuTextPrimary
                )
                Spacer(modifier = Modifier.height(TemuDimens.Spacing4))
                Text(
                    text = stringResource(id = R.string.search_radar_banner_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = TemuTextSecondary
                )
            }

            Button(
                onClick = onRadarClick,
                shape = TemuChipShape,
                colors = ButtonDefaults.buttonColors(containerColor = TemuBlue),
                contentPadding = PaddingValues(
                    horizontal = TemuDimens.Spacing14,
                    vertical = TemuDimens.Spacing8
                )
            ) {
                Text(
                    text = stringResource(id = R.string.search_radar_btn),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TemuWhite
                )
            }
        }
    }
}

@Composable
private fun VerticalPhotoPlaceholder() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TemuInputBg),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Image,
            contentDescription = null,
            tint = TemuTextMuted,
            modifier = Modifier.size(TemuDimens.Spacing36)
        )
    }
}

@Preview(name = "SearchResultScreen - Keyword", showBackground = true)
@Composable
private fun SearchResultScreenPreview() {
    TemuinTheme {
        SearchResultContent(
            uiState = SearchResultUiState(
                query = "Kunci Motor",
                selectedType = "found",
                reports = listOf(
                    ReportItem(
                        id = "1",
                        reporterId = "u1",
                        type = "found",
                        categoryId = 4,
                        title = "Kunci Motor Honda Beat",
                        locationName = "Parkiran Timur Mall, Blok C2",
                        eventAt = "2023-10-24T08:30:00Z",
                        createdAt = "2023-10-24T08:30:00Z",
                        updatedAt = "2023-10-24T08:30:00Z",
                        reporterName = "Rian M."
                    )
                )
            ),
            onNavigateBack = {},
            onQueryChange = {},
            onRemoveType = {},
            onRemoveCategory = {},
            onToggleSort = {},
            onOpenFilter = {},
            onCloseFilter = {},
            onApplyFilter = {},
            onResetFilter = {},
            onRefresh = {},
            onRetry = {},
            onItemClick = {},
            onCreateReportClick = {},
            onRadarClick = {},
            onTabSelected = {}
        )
    }
}
