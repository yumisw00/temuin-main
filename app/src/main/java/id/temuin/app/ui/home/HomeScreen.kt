package id.temuin.app.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material.icons.outlined.Watch
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.temuin.app.R
import id.temuin.app.data.model.Category
import id.temuin.app.data.model.ReportItem
import id.temuin.app.ui.components.CategoryTile
import id.temuin.app.ui.components.EmptyStateView
import id.temuin.app.ui.components.ErrorStateView
import id.temuin.app.ui.components.ReportCard
import id.temuin.app.ui.components.ReportCardSkeleton
import id.temuin.app.ui.components.TemuBottomNav
import id.temuin.app.ui.components.TemuChip
import id.temuin.app.ui.components.TemuNavTab
import id.temuin.app.ui.components.TemuNotificationAction
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBlueLight
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuCardShape
import id.temuin.app.ui.theme.TemuCategoryAksesorisBg
import id.temuin.app.ui.theme.TemuCategoryAksesorisIcon
import id.temuin.app.ui.theme.TemuCategoryDokumenBg
import id.temuin.app.ui.theme.TemuCategoryDokumenIcon
import id.temuin.app.ui.theme.TemuCategoryDompetBg
import id.temuin.app.ui.theme.TemuCategoryDompetIcon
import id.temuin.app.ui.theme.TemuCategoryElektronikBg
import id.temuin.app.ui.theme.TemuCategoryElektronikIcon
import id.temuin.app.ui.theme.TemuCategoryHewanBg
import id.temuin.app.ui.theme.TemuCategoryHewanIcon
import id.temuin.app.ui.theme.TemuCategoryKunciBg
import id.temuin.app.ui.theme.TemuCategoryKunciIcon
import id.temuin.app.ui.theme.TemuCategoryLainnyaBg
import id.temuin.app.ui.theme.TemuCategoryLainnyaIcon
import id.temuin.app.ui.theme.TemuChipShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuInputShape
import id.temuin.app.ui.theme.TemuReputationBorder
import id.temuin.app.ui.theme.TemuSmallButtonShape
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
    onNavigateToExplore: () -> Unit = {},
    onNavigateToSearchResult: (query: String?, categoryId: Int?, categoryName: String?) -> Unit = { _, _, _ -> },
    onNavigateToItemDetail: (reportId: String) -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToTab: (TemuNavTab) -> Unit = {},
    onNavigateToLogin: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isNotAuthenticated) {
        if (uiState.isNotAuthenticated) {
            onNavigateToLogin()
        }
    }

    HomeContent(
        uiState = uiState,
        onSelectType = viewModel::selectType,
        onSelectAreaFilter = viewModel::selectAreaFilter,
        onRefresh = viewModel::refresh,
        onRetry = viewModel::loadInitialData,
        onSearchClick = onNavigateToExplore,
        onCategoryClick = { category ->
            onNavigateToSearchResult(null, category.id, category.name)
        },
        onSeeAllClick = onNavigateToExplore,
        onItemClick = onNavigateToItemDetail,
        onNotificationsClick = onNavigateToNotifications,
        onTabSelected = onNavigateToTab,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    uiState: HomeUiState,
    onSelectType: (String) -> Unit,
    onSelectAreaFilter: (String) -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onSearchClick: () -> Unit,
    onCategoryClick: (Category) -> Unit,
    onSeeAllClick: () -> Unit,
    onItemClick: (String) -> Unit,
    onNotificationsClick: () -> Unit,
    onTabSelected: (TemuNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val userFallback = stringResource(id = R.string.home_user_fallback)
    val lainnyaCategory = uiState.categories.find { it.slug == "lainnya" }
    val primaryCategories = uiState.categories
        .filterNot { it.slug == "lainnya" }
        .take(6)
        .ifEmpty {
            listOf(
                Category(id = 1, slug = "elektronik", name = stringResource(id = R.string.category_elektronik)),
                Category(id = 2, slug = "dokumen", name = stringResource(id = R.string.category_dokumen)),
                Category(id = 3, slug = "dompet", name = stringResource(id = R.string.category_dompet)),
                Category(id = 4, slug = "kunci", name = stringResource(id = R.string.category_kunci)),
                Category(id = 5, slug = "aksesoris", name = stringResource(id = R.string.category_tas)),
                Category(id = 6, slug = "hewan", name = stringResource(id = R.string.category_lainnya))
            )
        }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            TemuBottomNav(
                selectedTab = TemuNavTab.BERANDA,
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
                // 1. Header Lokasi + Sapaan sejajar dengan Tombol Lonceng Notifikasi
                item {
                    Spacer(modifier = Modifier.height(TemuDimens.Spacing8))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(TemuChipShape)
                                    .background(TemuBlueLight)
                                    .border(
                                        width = TemuDimens.BorderThin,
                                        color = TemuReputationBorder,
                                        shape = TemuChipShape
                                    )
                                    .padding(
                                        horizontal = TemuDimens.Spacing10,
                                        vertical = TemuDimens.Spacing6
                                    )
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Place,
                                    contentDescription = null,
                                    tint = TemuBlue,
                                    modifier = Modifier.size(TemuDimens.IconSizeSmall)
                                )
                                Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                                Text(
                                    text = stringResource(id = R.string.home_location_default),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = TemuBlue,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = TemuBlue,
                                    modifier = Modifier.size(TemuDimens.IconSizeSmall)
                                )
                            }

                            Spacer(modifier = Modifier.height(TemuDimens.Spacing10))

                            Text(
                                text = stringResource(
                                    id = R.string.home_greeting,
                                    uiState.userName.ifBlank { userFallback }
                                ),
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = TemuTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

                        TemuNotificationAction(
                            hasUnread = true,
                            onClick = onNotificationsClick
                        )
                    }
                }

                // 2. Search Bar (Clickable)
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onSearchClick),
                        shape = TemuInputShape,
                        colors = CardDefaults.cardColors(containerColor = TemuInputBg)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(TemuDimens.InputHeight)
                                .padding(horizontal = TemuDimens.Spacing16),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = null,
                                tint = TemuBlue,
                                modifier = Modifier.size(TemuDimens.IconSizeMedium)
                            )
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing12))
                            Text(
                                text = stringResource(id = R.string.home_search_placeholder),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TemuTextMuted
                            )
                        }
                    }
                }

                // 3. Grid Kategori (2x3 tanpa duplikasi Lainnya + kartu penuh Lainnya di bawah)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing10)) {
                        primaryCategories.chunked(3).forEach { rowList ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing10)
                            ) {
                                rowList.forEach { category ->
                                    val (icon, bg, tint) = getCategoryVisual(category.slug)
                                    CategoryTile(
                                        label = category.name,
                                        icon = icon,
                                        iconContainerBg = bg,
                                        iconTint = tint,
                                        onClick = { onCategoryClick(category) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (rowList.size < 3) {
                                    repeat(3 - rowList.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }

                        // Kartu Kategori Lainnya (lebar penuh, ikon dalam kotak abu lembut)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (lainnyaCategory != null) {
                                        onCategoryClick(lainnyaCategory)
                                    } else {
                                        onSearchClick()
                                    }
                                },
                            shape = TemuCardShape,
                            colors = CardDefaults.cardColors(containerColor = TemuWhite),
                            border = BorderStroke(TemuDimens.BorderThin, TemuBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(TemuDimens.SearchBarHeight),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(TemuDimens.SmallAvatarSize)
                                        .clip(TemuSmallButtonShape)
                                        .background(TemuCategoryLainnyaBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Apps,
                                        contentDescription = null,
                                        tint = TemuCategoryLainnyaIcon,
                                        modifier = Modifier.size(TemuDimens.ChipIconSize)
                                    )
                                }
                                Spacer(modifier = Modifier.width(TemuDimens.Spacing10))
                                Text(
                                    text = lainnyaCategory?.name ?: stringResource(id = R.string.category_lainnya),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TemuTextPrimary
                                )
                            }
                        }
                    }
                }

                // 4. Header Section Terbaru
                item {
                    Spacer(modifier = Modifier.height(TemuDimens.Spacing4))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(id = R.string.home_section_latest),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = TemuTextPrimary
                            )
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                            Box(
                                modifier = Modifier
                                    .clip(TemuChipShape)
                                    .background(TemuBlueLight)
                                    .padding(
                                        horizontal = TemuDimens.Spacing10,
                                        vertical = TemuDimens.Spacing4
                                    )
                            ) {
                                Text(
                                    text = stringResource(id = R.string.home_count_reports, uiState.reports.size),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TemuBlue
                                )
                            }
                        }

                        TextButton(onClick = onSeeAllClick) {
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

                // 5. Dua Tab Pil Terpisah: Barang Hilang (count) & Barang Temuan (count)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing10)
                    ) {
                        HomeTypePillTab(
                            label = stringResource(id = R.string.home_tab_lost),
                            count = uiState.lostCount,
                            selected = uiState.selectedType == "lost",
                            onClick = { onSelectType("lost") },
                            modifier = Modifier.weight(1f)
                        )
                        HomeTypePillTab(
                            label = stringResource(id = R.string.home_tab_found),
                            count = uiState.foundCount,
                            selected = uiState.selectedType == "found",
                            onClick = { onSelectType("found") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 6. Filter Chip Area (pil penuh, aktif hitam tanpa centang, nonaktif putih ber-border tipis)
                item {
                    val scrollState = rememberScrollState()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(scrollState),
                        horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)
                    ) {
                        val areaChips = listOf(
                            "all" to R.string.home_filter_all,
                            "nearest" to R.string.home_filter_nearest,
                            "today" to R.string.home_filter_today,
                            "campus" to R.string.home_filter_campus
                        )
                        areaChips.forEach { (id, labelRes) ->
                            TemuChip(
                                label = stringResource(id = labelRes),
                                selected = uiState.selectedAreaFilter == id,
                                onClick = { onSelectAreaFilter(id) },
                                shape = TemuChipShape,
                                showCheckmarkOnSelected = false,
                                selectedContainerColor = TemuTextPrimary,
                                unselectedContainerColor = TemuWhite,
                                unselectedBorderColor = TemuBorder
                            )
                        }
                    }
                }

                // 7. List Laporan
                when {
                    uiState.isLoading && !uiState.isRefreshing -> {
                        items(3) {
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
                                primaryButtonText = stringResource(id = R.string.btn_create_lost_report),
                                onPrimaryClick = { onTabSelected(TemuNavTab.LAPOR) },
                                primaryIcon = Icons.Outlined.AddCircleOutline
                            )
                        }
                    }
                    else -> {
                        items(uiState.reports, key = { it.id }) { item ->
                            ReportCard(
                                item = item,
                                onClick = { onItemClick(item.id) }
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
}

@Composable
private fun HomeTypePillTab(
    label: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(TemuDimens.SegmentedControlHeight)
            .clip(TemuChipShape)
            .clickable(onClick = onClick),
        shape = TemuChipShape,
        color = if (selected) TemuBlue else TemuWhite,
        border = if (selected) null else BorderStroke(TemuDimens.BorderThin, TemuBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = TemuDimens.Spacing12),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (selected) TemuWhite else TemuTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (selected) TemuWhite.copy(alpha = 0.22f) else TemuInputBg)
                    .padding(horizontal = TemuDimens.Spacing8, vertical = TemuDimens.Spacing2),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) TemuWhite else TemuTextSecondary
                )
            }
        }
    }
}

private fun getCategoryVisual(slug: String): Triple<ImageVector, Color, Color> {
    return when (slug) {
        "elektronik" -> Triple(Icons.Outlined.Devices, TemuCategoryElektronikBg, TemuCategoryElektronikIcon)
        "dokumen" -> Triple(Icons.Outlined.Description, TemuCategoryDokumenBg, TemuCategoryDokumenIcon)
        "dompet" -> Triple(Icons.Outlined.AccountBalanceWallet, TemuCategoryDompetBg, TemuCategoryDompetIcon)
        "kunci" -> Triple(Icons.Outlined.VpnKey, TemuCategoryKunciBg, TemuCategoryKunciIcon)
        "aksesoris" -> Triple(Icons.Outlined.Watch, TemuCategoryAksesorisBg, TemuCategoryAksesorisIcon)
        "hewan" -> Triple(Icons.Outlined.Pets, TemuCategoryHewanBg, TemuCategoryHewanIcon)
        else -> Triple(Icons.Outlined.Apps, TemuCategoryLainnyaBg, TemuCategoryLainnyaIcon)
    }
}

@Preview(name = "HomeScreen", showBackground = true)
@Composable
private fun HomeScreenPreview() {
    TemuinTheme {
        HomeContent(
            uiState = HomeUiState(
                userName = "Aris M",
                lostCount = 18,
                foundCount = 6,
                selectedType = "lost",
                reports = listOf(
                    ReportItem(
                        id = "1",
                        reporterId = "u1",
                        type = "lost",
                        categoryId = 1,
                        title = "Kunci Motor Honda Vario",
                        locationName = "Pos Satpam Gedung A",
                        eventAt = "2023-10-24T08:30:00Z",
                        createdAt = "2023-10-24T08:30:00Z",
                        updatedAt = "2023-10-24T08:30:00Z",
                        reporterName = "Aris M"
                    )
                )
            ),
            onSelectType = {},
            onSelectAreaFilter = {},
            onRefresh = {},
            onRetry = {},
            onSearchClick = {},
            onCategoryClick = {},
            onSeeAllClick = {},
            onItemClick = {},
            onNotificationsClick = {},
            onTabSelected = {}
        )
    }
}
