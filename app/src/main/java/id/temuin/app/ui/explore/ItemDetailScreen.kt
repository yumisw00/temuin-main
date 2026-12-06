package id.temuin.app.ui.explore

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NearMe
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import id.temuin.app.R
import id.temuin.app.data.model.Category
import id.temuin.app.data.model.Profile
import id.temuin.app.data.model.Report
import id.temuin.app.data.model.ReportDetail
import id.temuin.app.ui.components.ErrorStateView
import id.temuin.app.ui.components.StatusBadge
import id.temuin.app.ui.components.StatusBadgeVariant
import id.temuin.app.ui.components.TemuButton
import id.temuin.app.ui.components.TemuTopBar
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBlueLight
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuCardShape
import id.temuin.app.ui.theme.TemuChipShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuInputShape
import id.temuin.app.ui.theme.TemuRatingStar
import id.temuin.app.ui.theme.TemuScrimDark
import id.temuin.app.ui.theme.TemuSmallButtonShape
import id.temuin.app.ui.theme.TemuSuccess
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme
import id.temuin.app.util.TimeUtils
import kotlinx.coroutines.launch

@Composable
fun ItemDetailScreen(
    modifier: Modifier = Modifier,
    viewModel: ItemDetailViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    onClaimClick: (reportId: String) -> Unit = {},
    onManageClick: (reportId: String) -> Unit = {},
    onChatClick: (String) -> Unit = {},
    onNavigateToLogin: () -> Unit = {},
    onNavigateToChatRoom: ((conversationId: String) -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(uiState.isNotAuthenticated) {
        if (uiState.isNotAuthenticated) {
            onNavigateToLogin()
        }
    }

    ItemDetailContent(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onShareClick = { detail ->
            shareReport(context, detail)
        },
        onClaimClick = onClaimClick,
        onManageClick = onManageClick,
        onChatClick = onChatClick,
        onNavigateToChatRoom = onNavigateToChatRoom,
        onRefresh = viewModel::refresh,
        onRetry = viewModel::loadDetail,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailContent(
    uiState: ItemDetailUiState,
    onNavigateBack: () -> Unit,
    onShareClick: (ReportDetail) -> Unit,
    onClaimClick: (String) -> Unit,
    onManageClick: (String) -> Unit,
    onChatClick: (String) -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToChatRoom: ((String) -> Unit)? = null
) {
    val detail = uiState.detail
    val isFound = detail?.report?.type == "found"
    val isOwner = uiState.currentUserId != null && detail?.report?.reporterId == uiState.currentUserId
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val noConvMessage = stringResource(R.string.chat_notice_no_conversation)
    val comingSoonMessage = stringResource(R.string.feature_coming_soon)
    val chatFallbackTitle = stringResource(R.string.detail_btn_chat)
    var isBookmarked by remember { mutableStateOf(false) }

    val handleChatAction = {
        if (uiState.conversationId != null && onNavigateToChatRoom != null) {
            onNavigateToChatRoom(uiState.conversationId)
        } else if (onNavigateToChatRoom != null) {
            scope.launch {
                snackbarHostState.showSnackbar(noConvMessage)
            }
        } else {
            onChatClick(chatFallbackTitle)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TemuTopBar(
                title = stringResource(id = R.string.detail_title),
                onBackClick = onNavigateBack,
                backgroundColor = TemuWhite,
                actions = {
                    if (detail != null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)) {
                            Box(
                                modifier = Modifier
                                    .size(TemuDimens.IconButtonSize)
                                    .clip(CircleShape)
                                    .background(TemuInputBg)
                                    .clickable {
                                        isBookmarked = !isBookmarked
                                        scope.launch {
                                            snackbarHostState.showSnackbar(comingSoonMessage)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = stringResource(id = R.string.detail_cd_bookmark),
                                    tint = if (isBookmarked) TemuBlue else TemuTextPrimary,
                                    modifier = Modifier.size(TemuDimens.IconSizeMedium)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(TemuDimens.IconButtonSize)
                                    .clip(CircleShape)
                                    .background(TemuInputBg)
                                    .clickable { onShareClick(detail) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Share,
                                    contentDescription = stringResource(id = R.string.detail_cd_share),
                                    tint = TemuTextPrimary,
                                    modifier = Modifier.size(TemuDimens.IconSizeMedium)
                                )
                            }
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (detail != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = TemuWhite,
                    shadowElevation = TemuDimens.ElevationBottomBar
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(
                                horizontal = TemuDimens.ScreenHorizontalPadding,
                                vertical = TemuDimens.Spacing12
                            )
                    ) {
                        if (isOwner) {
                            TemuButton(
                                text = stringResource(id = R.string.detail_btn_manage),
                                onClick = { onManageClick(detail.report.id) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Shield,
                                        contentDescription = null,
                                        modifier = Modifier.size(TemuDimens.IconSizeMedium)
                                    )
                                }
                            )
                        } else {
                            TemuButton(
                                text = stringResource(
                                    id = if (isFound) R.string.detail_btn_claim else R.string.detail_btn_contact
                                ),
                                onClick = {
                                    if (isFound) {
                                        onClaimClick(detail.report.id)
                                    } else {
                                        handleChatAction()
                                    }
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (isFound) Icons.Outlined.Verified else Icons.Outlined.ChatBubbleOutline,
                                        contentDescription = null,
                                        modifier = Modifier.size(TemuDimens.IconSizeMedium)
                                    )
                                },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = stringResource(id = R.string.cd_arrow_forward),
                                        modifier = Modifier.size(TemuDimens.ChipIconSize)
                                    )
                                }
                            )
                        }
                    }
                }
            }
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
            when {
                uiState.isLoading && !uiState.isRefreshing -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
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
                            .align(Alignment.Center)
                            .padding(horizontal = TemuDimens.ScreenHorizontalPadding)
                    )
                }
                detail != null -> {
                    val context = LocalContext.current
                    val scrollState = rememberScrollState()
                    val isVerifiedReporter = detail.reporter?.isIdentityVerified == true
                    val ratingCount = detail.reporter?.ratingCount ?: 0
                    val ratingAvg = detail.reporter?.ratingAvg ?: 0.0

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                    ) {
                        // 1. Galeri Foto Full-Bleed (tepi ke tepi, badge verifikasi, dots indikator, counter)
                        ItemPhotoGallery(
                            photoUrls = detail.photoUrls,
                            showVerifiedBadge = isVerifiedReporter
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = TemuDimens.ScreenHorizontalPadding),
                            verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing16)
                        ) {
                            Spacer(modifier = Modifier.height(TemuDimens.Spacing4))

                            // 2. Blok Info Utama langsung di atas latar halaman (tanpa Card pembungkus)
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusBadge(
                                        variant = if (isFound) StatusBadgeVariant.DITEMUKAN else StatusBadgeVariant.HILANG,
                                        customText = stringResource(
                                            id = if (isFound) R.string.status_overlay_ditemukan else R.string.status_overlay_hilang
                                        ),
                                        showDot = true
                                    )

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Outlined.AccessTime,
                                            contentDescription = null,
                                            tint = TemuTextSecondary,
                                            modifier = Modifier.size(TemuDimens.Spacing14)
                                        )
                                        Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                                        Text(
                                            text = TimeUtils.formatDateTime(detail.report.eventAt),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TemuTextSecondary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(TemuDimens.Spacing12))

                                Text(
                                    text = detail.report.title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TemuTextPrimary
                                )

                                Spacer(modifier = Modifier.height(TemuDimens.Spacing8))

                                val categoryName = detail.category?.name
                                    ?: stringResource(id = R.string.detail_category_default)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.NearMe,
                                        contentDescription = null,
                                        tint = TemuBlue,
                                        modifier = Modifier.size(TemuDimens.IconSizeSmall)
                                    )
                                    Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                                    Text(
                                        text = stringResource(id = R.string.detail_category_prefix, categoryName),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TemuTextSecondary
                                    )
                                }
                            }

                            // 3. Seksi Lokasi (Header di LUAR kartu + Kartu putih)
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing10)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Outlined.Place,
                                            contentDescription = null,
                                            tint = TemuBlue,
                                            modifier = Modifier.size(TemuDimens.ChipIconSize)
                                        )
                                        Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                                        Text(
                                            text = stringResource(
                                                id = if (isFound) R.string.detail_location_section else R.string.detail_location_section_lost
                                            ),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = TemuTextPrimary
                                        )
                                    }

                                    Text(
                                        text = stringResource(id = R.string.detail_accuracy_high),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TemuBlue
                                    )
                                }

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = TemuCardShape,
                                    colors = CardDefaults.cardColors(containerColor = TemuWhite),
                                    elevation = CardDefaults.cardElevation(defaultElevation = TemuDimens.ElevationLow)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(TemuDimens.Spacing16)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = detail.report.locationName,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = TemuTextPrimary,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (detail.report.lat != null && detail.report.lng != null) {
                                                Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                                                Box(
                                                    modifier = Modifier
                                                        .clip(TemuChipShape)
                                                        .background(TemuBlueLight)
                                                        .padding(
                                                            horizontal = TemuDimens.Spacing8,
                                                            vertical = TemuDimens.Spacing2
                                                        )
                                                ) {
                                                    Text(
                                                        text = stringResource(id = R.string.detail_accuracy_meters),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = TemuBlue
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(TemuDimens.Spacing4))

                                        Text(
                                            text = stringResource(
                                                id = R.string.detail_location_area_subtitle,
                                                stringResource(id = R.string.detail_accuracy_high)
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TemuTextSecondary
                                        )

                                        Spacer(modifier = Modifier.height(TemuDimens.Spacing12))

                                        // Mini Map + Bar putih mengambang di bagian bawah kotak peta
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(TemuDimens.DetailMapHeight)
                                                .clip(TemuInputShape)
                                                .background(TemuInputBg)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.Center)
                                                    .padding(bottom = TemuDimens.Spacing24)
                                                    .size(TemuDimens.RadarIconBoxSize)
                                                    .clip(CircleShape)
                                                    .background(TemuBlue),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Place,
                                                    contentDescription = null,
                                                    tint = TemuWhite,
                                                    modifier = Modifier.size(TemuDimens.IconSizeLarge)
                                                )
                                            }

                                            Surface(
                                                modifier = Modifier
                                                    .align(Alignment.BottomCenter)
                                                    .fillMaxWidth()
                                                    .padding(TemuDimens.Spacing8),
                                                shape = TemuSmallButtonShape,
                                                color = TemuWhite,
                                                shadowElevation = TemuDimens.ElevationLow
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(
                                                            horizontal = TemuDimens.Spacing12,
                                                            vertical = TemuDimens.Spacing8
                                                        ),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(TemuDimens.Spacing8)
                                                                .background(TemuSuccess, CircleShape)
                                                        )
                                                        Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                                                        Text(
                                                            text = stringResource(id = R.string.detail_radius_safe),
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = TemuTextPrimary
                                                        )
                                                    }

                                                    Row(
                                                        modifier = Modifier.clickable {
                                                            openGoogleMaps(
                                                                context = context,
                                                                lat = detail.report.lat,
                                                                lng = detail.report.lng,
                                                                query = detail.report.locationName
                                                            )
                                                        },
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = stringResource(id = R.string.detail_get_directions),
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = TemuBlue
                                                        )
                                                        Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                                                        Icon(
                                                            imageVector = Icons.Outlined.Directions,
                                                            contentDescription = null,
                                                            tint = TemuBlue,
                                                            modifier = Modifier.size(TemuDimens.IconSizeSmall)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // 4. Seksi Deskripsi & Ciri-Ciri Barang (Header di LUAR + 1 kotak gabungan 2 kolom)
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing10)
                            ) {
                                Text(
                                    text = stringResource(id = R.string.detail_desc_section),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TemuTextPrimary
                                )

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = TemuCardShape,
                                    colors = CardDefaults.cardColors(containerColor = TemuWhite),
                                    elevation = CardDefaults.cardElevation(defaultElevation = TemuDimens.ElevationLow)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(TemuDimens.Spacing16)
                                    ) {
                                        val desc = detail.report.description.orEmpty()
                                        if (desc.isNotBlank()) {
                                            Text(
                                                text = desc,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TemuTextSecondary
                                            )
                                            Spacer(modifier = Modifier.height(TemuDimens.Spacing16))
                                        }

                                        // Satu kotak TemuInputBg gabungan 2 kolom
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(TemuInputShape)
                                                .background(TemuInputBg)
                                                .padding(TemuDimens.Spacing12),
                                            horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = stringResource(id = R.string.detail_physical_condition),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Normal,
                                                    color = TemuTextSecondary
                                                )
                                                Spacer(modifier = Modifier.height(TemuDimens.Spacing4))
                                                Text(
                                                    text = stringResource(id = R.string.detail_condition_value),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = TemuTextPrimary
                                                )
                                            }

                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = stringResource(id = R.string.detail_storage_location),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Normal,
                                                    color = TemuTextSecondary
                                                )
                                                Spacer(modifier = Modifier.height(TemuDimens.Spacing4))
                                                Text(
                                                    text = detail.report.custodyNote?.ifBlank { null }
                                                        ?: stringResource(id = R.string.detail_storage_empty),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = TemuTextPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // 5. Seksi Pelapor & Penemu (Header di LUAR, data aktual tanpa dummy/statis)
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing10)
                            ) {
                                Text(
                                    text = stringResource(id = R.string.detail_reporter_section),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TemuTextPrimary
                                )

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = TemuCardShape,
                                    colors = CardDefaults.cardColors(containerColor = TemuWhite),
                                    elevation = CardDefaults.cardElevation(defaultElevation = TemuDimens.ElevationLow)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(TemuDimens.Spacing16)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Avatar dengan badge perisai biru kecil bila terverifikasi
                                            Box(modifier = Modifier.size(TemuDimens.MediumAvatarSize)) {
                                                if (detail.reporterAvatarUrl != null) {
                                                    SubcomposeAsyncImage(
                                                        model = detail.reporterAvatarUrl,
                                                        contentDescription = null,
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .clip(CircleShape),
                                                        contentScale = ContentScale.Crop,
                                                        error = { AvatarPlaceholder() },
                                                        loading = { AvatarPlaceholder() }
                                                    )
                                                } else {
                                                    AvatarPlaceholder()
                                                }

                                                if (isVerifiedReporter) {
                                                    Box(
                                                        modifier = Modifier
                                                            .align(Alignment.BottomEnd)
                                                            .size(TemuDimens.Spacing20)
                                                            .clip(CircleShape)
                                                            .background(TemuBlue),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Filled.Shield,
                                                            contentDescription = null,
                                                            tint = TemuWhite,
                                                            modifier = Modifier.size(TemuDimens.Spacing12)
                                                        )
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = detail.reporter?.fullName.orEmpty()
                                                            .ifBlank { stringResource(id = R.string.detail_reporter_fallback) },
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = TemuTextPrimary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f, fill = false)
                                                    )
                                                    if (isVerifiedReporter) {
                                                        Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                                                        Icon(
                                                            imageVector = Icons.Outlined.Verified,
                                                            contentDescription = null,
                                                            tint = TemuBlue,
                                                            modifier = Modifier.size(TemuDimens.IconSizeSmall)
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = stringResource(
                                                        id = if (isVerifiedReporter) {
                                                            R.string.detail_role_verified_member
                                                        } else {
                                                            R.string.detail_role_member
                                                        }
                                                    ),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TemuTextSecondary
                                                )
                                            }

                                            Spacer(modifier = Modifier.width(TemuDimens.Spacing8))

                                            Button(
                                                onClick = { handleChatAction() },
                                                shape = TemuSmallButtonShape,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = TemuInputBg,
                                                    contentColor = TemuBlue
                                                ),
                                                elevation = ButtonDefaults.buttonElevation(
                                                    defaultElevation = TemuDimens.ElevationNone
                                                ),
                                                contentPadding = PaddingValues(
                                                    horizontal = TemuDimens.Spacing12,
                                                    vertical = TemuDimens.Spacing6
                                                )
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.ChatBubbleOutline,
                                                    contentDescription = null,
                                                    tint = TemuBlue,
                                                    modifier = Modifier.size(TemuDimens.IconSizeSmall)
                                                )
                                                Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                                                Text(
                                                    text = stringResource(id = R.string.detail_btn_chat),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = TemuBlue
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(TemuDimens.Spacing12))

                                        // Strip rating & jumlah barang dikembalikan (data aktual)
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
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = null,
                                                tint = TemuRatingStar,
                                                modifier = Modifier.size(TemuDimens.IconSizeSmall)
                                            )
                                            Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                                            Text(
                                                text = if (ratingCount > 0) {
                                                    stringResource(
                                                        id = R.string.detail_rating_reviews,
                                                        ratingAvg,
                                                        ratingCount
                                                    )
                                                } else {
                                                    stringResource(id = R.string.detail_rating_none)
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = TemuTextPrimary
                                            )
                                            Text(
                                                text = stringResource(id = R.string.detail_separator_dot),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TemuTextSecondary
                                            )
                                            Text(
                                                text = stringResource(
                                                    id = R.string.detail_returned_count,
                                                    detail.returnedItemsCount
                                                ),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TemuTextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(TemuDimens.Spacing10))

                                        // Baris kecepatan balas
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Outlined.Bolt,
                                                contentDescription = null,
                                                tint = TemuSuccess,
                                                modifier = Modifier.size(TemuDimens.IconSizeSmall)
                                            )
                                            Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                                            Text(
                                                text = stringResource(id = R.string.detail_reply_speed),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TemuTextSecondary
                                            )
                                        }
                                    }
                                }
                            }

                            // 6. Prosedur Keamanan Banner
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = TemuCardShape,
                                colors = CardDefaults.cardColors(containerColor = TemuInputBg),
                                border = BorderStroke(TemuDimens.BorderThin, TemuBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(TemuDimens.Spacing16),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(TemuDimens.BannerIconBoxSize)
                                            .background(TemuWhite, shape = CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Lock,
                                            contentDescription = null,
                                            tint = TemuBlue,
                                            modifier = Modifier.size(TemuDimens.ChipIconSize)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = stringResource(id = R.string.detail_security_title),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = TemuTextPrimary
                                        )
                                        Spacer(modifier = Modifier.height(TemuDimens.Spacing4))
                                        Text(
                                            text = stringResource(id = R.string.detail_security_desc),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TemuTextSecondary
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(TemuDimens.Spacing24))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemPhotoGallery(
    photoUrls: List<String>,
    showVerifiedBadge: Boolean
) {
    if (photoUrls.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(TemuDimens.DetailPhotoHeight)
                .background(TemuInputBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Image,
                contentDescription = null,
                tint = TemuTextMuted,
                modifier = Modifier.size(TemuDimens.MediumAvatarSize)
            )
        }
    } else {
        val pagerState = rememberPagerState(pageCount = { photoUrls.size })
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(TemuDimens.DetailPhotoHeight)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                SubcomposeAsyncImage(
                    model = photoUrls[page],
                    contentDescription = stringResource(id = R.string.cd_report_photo),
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
                    },
                    error = {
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
                                modifier = Modifier.size(TemuDimens.MediumAvatarSize)
                            )
                        }
                    }
                )
            }

            // Badge verifikasi di pojok kiri atas (bila pelapor terverifikasi)
            if (showVerifiedBadge) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(TemuDimens.Spacing12),
                    shape = TemuChipShape,
                    color = TemuWhite.copy(alpha = 0.92f)
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = TemuDimens.Spacing10,
                            vertical = TemuDimens.Spacing6
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VerifiedUser,
                            contentDescription = null,
                            tint = TemuSuccess,
                            modifier = Modifier.size(TemuDimens.IconSizeSmall)
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                        Text(
                            text = stringResource(id = R.string.detail_verified_photo),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = TemuTextPrimary
                        )
                    }
                }
            }

            // Dots indikator halaman di pojok kiri bawah
            if (photoUrls.size > 1) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(TemuDimens.Spacing12),
                    horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing6),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(photoUrls.size) { index ->
                        val isCurrent = index == pagerState.currentPage
                        Box(
                            modifier = Modifier
                                .height(TemuDimens.PagerDotHeight)
                                .width(if (isCurrent) TemuDimens.PagerDotActiveWidth else TemuDimens.PagerDotHeight)
                                .clip(TemuChipShape)
                                .background(
                                    if (isCurrent) TemuWhite else TemuWhite.copy(alpha = 0.55f)
                                )
                        )
                    }
                }
            }

            // Indikator nomor foto (pojok kanan bawah)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(TemuDimens.Spacing12)
                    .clip(TemuChipShape)
                    .background(TemuScrimDark)
                    .padding(horizontal = TemuDimens.Spacing10, vertical = TemuDimens.Spacing4)
            ) {
                Text(
                    text = stringResource(
                        id = R.string.detail_photo_counter,
                        pagerState.currentPage + 1,
                        photoUrls.size
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = TemuWhite,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun AvatarPlaceholder() {
    Box(
        modifier = Modifier
            .size(TemuDimens.MediumAvatarSize)
            .clip(CircleShape)
            .background(TemuInputBg),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Shield,
            contentDescription = null,
            tint = TemuBlue,
            modifier = Modifier.size(TemuDimens.IconSizeLarge)
        )
    }
}

private fun shareReport(context: Context, detail: ReportDetail) {
    val shareText = context.getString(
        R.string.detail_share_text,
        detail.report.title,
        detail.report.locationName
    )
    val chooserTitle = context.getString(R.string.detail_share_chooser)
    val shareIntent = Intent().apply {
        action = Intent.ACTION_SEND
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(shareIntent, chooserTitle))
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
        // Fallback jika tidak ada app maps
    }
}

@Preview(name = "ItemDetailScreen", showBackground = true)
@Composable
private fun ItemDetailScreenPreview() {
    TemuinTheme {
        ItemDetailContent(
            uiState = ItemDetailUiState(
                detail = ReportDetail(
                    report = Report(
                        id = "1",
                        reporterId = "u1",
                        type = "found",
                        categoryId = 1,
                        title = "Kunci Motor Honda Vario Smartkey",
                        description = "Ditemukan di bangku tunggu dekat pintu masuk utama. Kunci motor Honda Vario dengan smartkey hitam.",
                        locationName = "Pos Satpam Gedung Utama, Kampus UI",
                        lat = -6.3606,
                        lng = 106.8272,
                        eventAt = "2023-10-20T08:30:00Z",
                        custodyNote = "Pos Satpam Utama",
                        createdAt = "2023-10-20T08:30:00Z",
                        updatedAt = "2023-10-20T08:30:00Z"
                    ),
                    category = Category(id = 1, slug = "kunci", name = "Kendaraan • Aksesoris Kunci"),
                    reporter = Profile(
                        id = "u1",
                        fullName = "Aris M",
                        isIdentityVerified = true,
                        ratingAvg = 4.9,
                        ratingCount = 18
                    ),
                    returnedItemsCount = 14
                )
            ),
            onNavigateBack = {},
            onShareClick = {},
            onClaimClick = {},
            onManageClick = {},
            onChatClick = {},
            onRefresh = {},
            onRetry = {}
        )
    }
}
