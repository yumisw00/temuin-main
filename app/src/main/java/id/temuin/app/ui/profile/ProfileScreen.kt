package id.temuin.app.ui.profile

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import id.temuin.app.BuildConfig
import id.temuin.app.R
import id.temuin.app.data.model.Profile
import id.temuin.app.data.repository.MyProfileData
import id.temuin.app.ui.components.EmptyStateView
import id.temuin.app.ui.components.ErrorStateView
import id.temuin.app.ui.components.TemuBottomNav
import id.temuin.app.ui.components.TemuNavTab
import id.temuin.app.ui.components.TemuNotificationAction
import id.temuin.app.ui.components.TemuTopBar
import id.temuin.app.ui.theme.TemuBadgeFoundText
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBannerShape
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBlueDark
import id.temuin.app.ui.theme.TemuBlueLight
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuCardShape
import id.temuin.app.ui.theme.TemuChipShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuDivider
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuLogoutIconBg
import id.temuin.app.ui.theme.TemuOrange
import id.temuin.app.ui.theme.TemuReputationBg
import id.temuin.app.ui.theme.TemuReputationBorder
import id.temuin.app.ui.theme.TemuSmallButtonShape
import id.temuin.app.ui.theme.TemuSuccess
import id.temuin.app.ui.theme.TemuSuccessLight
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme
import java.util.Locale

/**
 * Layar 37: Profil Saya
 * Menampilkan ringkasan profil pengguna yang sedang login, statistik laporan & klaim,
 * reputasi, menu pengaturan, serta tombol Keluar Akun.
 */
@Composable
fun ProfileScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToHistory: () -> Unit = {},
    onNavigateToEditProfile: () -> Unit = {},
    onNavigateToIdentityVerification: () -> Unit = {},
    onNavigateToSecurity: () -> Unit = {},
    onNavigateToComingSoon: (String) -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToTab: (TemuNavTab) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(uiState.logoutSuccess) {
        if (uiState.logoutSuccess) {
            viewModel.onLogoutNavigated()
            onNavigateToLogin()
        }
    }

    if (uiState.showLogoutDialog) {
        LogoutDialog(
            isLoading = uiState.isLoggingOut,
            onConfirm = viewModel::logout,
            onDismiss = viewModel::dismissLogoutDialog
        )
    }

    ProfileContent(
        uiState = uiState,
        onRefresh = viewModel::refresh,
        onRetry = viewModel::loadProfile,
        onNotificationsClick = onNavigateToNotifications,
        onNavigateToHistory = onNavigateToHistory,
        onNavigateToEditProfile = onNavigateToEditProfile,
        onNavigateToIdentityVerification = onNavigateToIdentityVerification,
        onNavigateToSecurity = onNavigateToSecurity,
        onNavigateToComingSoon = onNavigateToComingSoon,
        onLogoutClick = viewModel::showLogoutDialog,
        onTabSelected = onNavigateToTab,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileContent(
    uiState: ProfileUiState,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onNotificationsClick: () -> Unit,
    onNavigateToHistory: () -> Unit = {},
    onNavigateToEditProfile: () -> Unit = {},
    onNavigateToIdentityVerification: () -> Unit = {},
    onNavigateToSecurity: () -> Unit = {},
    onNavigateToComingSoon: (String) -> Unit,
    onLogoutClick: () -> Unit,
    onTabSelected: (TemuNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = TemuBgLight,
        topBar = {
            TemuTopBar(
                title = stringResource(R.string.profile_title),
                actions = {
                    TemuNotificationAction(
                        hasUnread = uiState.hasUnreadNotifications,
                        onClick = onNotificationsClick
                    )
                }
            )
        },
        bottomBar = {
            TemuBottomNav(
                selectedTab = TemuNavTab.PROFIL,
                onTabSelected = onTabSelected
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
            when {
                uiState.isLoading && !uiState.isRefreshing -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = TemuBlue)
                    }
                }

                uiState.errorMessage != null && uiState.profileData == null -> {
                    ErrorStateView(
                        message = uiState.errorMessage,
                        onRetry = onRetry,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                uiState.isEmpty -> {
                    EmptyStateView(
                        title = stringResource(R.string.profile_empty_title),
                        description = stringResource(R.string.profile_empty_desc),
                        primaryButtonText = stringResource(R.string.btn_retry),
                        onPrimaryClick = onRetry,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                uiState.profileData != null -> {
                    ProfileLoadedContent(
                        data = uiState.profileData,
                        onNavigateToHistory = onNavigateToHistory,
                        onNavigateToEditProfile = onNavigateToEditProfile,
                        onNavigateToIdentityVerification = onNavigateToIdentityVerification,
                        onNavigateToSecurity = onNavigateToSecurity,
                        onNavigateToComingSoon = onNavigateToComingSoon,
                        onLogoutClick = onLogoutClick
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileLoadedContent(
    data: MyProfileData,
    onNavigateToHistory: () -> Unit,
    onNavigateToEditProfile: () -> Unit,
    onNavigateToIdentityVerification: () -> Unit,
    onNavigateToSecurity: () -> Unit,
    onNavigateToComingSoon: (String) -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    val reputationScreenTitle = stringResource(R.string.profile_reputation_screen_title)
    val defaultUserName = stringResource(R.string.profile_default_name)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = TemuDimens.ScreenHorizontalPadding)
            .padding(top = TemuDimens.Spacing16, bottom = TemuDimens.Spacing32),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Kartu 1: Profil Pengguna (Header)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = TemuCardShape,
            colors = CardDefaults.cardColors(containerColor = TemuWhite),
            border = BorderStroke(TemuDimens.BorderThin, TemuBorder)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Dekorasi latar lembut
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(TemuDimens.ProfileDecorLargeSize)
                        .background(TemuBlueLight, CircleShape)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .size(TemuDimens.ProfileDecorSmallSize)
                        .background(TemuReputationBg, CircleShape)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(TemuDimens.Spacing20),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Foto Profil Avatar
                    Box(
                        modifier = Modifier
                            .size(TemuDimens.ProfileAvatarSize)
                            .clip(CircleShape)
                            .background(TemuInputBg, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (data.avatarUrl != null) {
                            SubcomposeAsyncImage(
                                model = data.avatarUrl,
                                contentDescription = stringResource(R.string.profile_cd_avatar),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape),
                                loading = {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            color = TemuBlue,
                                            modifier = Modifier.size(TemuDimens.IconSizeLarge),
                                            strokeWidth = TemuDimens.CircularProgressStroke
                                        )
                                    }
                                },
                                error = {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = null,
                                        tint = TemuBlue,
                                        modifier = Modifier.size(TemuDimens.ProfileAvatarIconSize)
                                    )
                                }
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = stringResource(R.string.profile_cd_avatar),
                                tint = TemuBlue,
                                modifier = Modifier.size(TemuDimens.ProfileAvatarIconSize)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing12))

                    // Nama Pengguna + Lencana Verifikasi
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = data.profile.fullName.ifBlank { defaultUserName },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TemuTextPrimary
                        )

                        if (data.profile.isIdentityVerified) {
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                            Surface(
                                shape = TemuChipShape,
                                color = TemuSuccessLight
                            ) {
                                Row(
                                    modifier = Modifier.padding(
                                        horizontal = TemuDimens.Spacing8,
                                        vertical = TemuDimens.Spacing4
                                    ),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Verified,
                                        contentDescription = null,
                                        tint = TemuBadgeFoundText,
                                        modifier = Modifier.size(TemuDimens.Spacing14)
                                    )
                                    Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                                    Text(
                                        text = stringResource(R.string.profile_verified),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TemuBadgeFoundText
                                    )
                                }
                            }
                        }
                    }

                    if (data.email.isNotBlank()) {
                        Spacer(modifier = Modifier.height(TemuDimens.Spacing4))

                        // Email Pengguna (hanya data nyata dari sesi login)
                        Text(
                            text = data.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuTextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing10))

                    // Pill Status Keanggotaan Kampus
                    Surface(
                        shape = TemuChipShape,
                        color = TemuBlueLight
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = TemuDimens.Spacing12,
                                vertical = TemuDimens.Spacing6
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.School,
                                contentDescription = null,
                                tint = TemuBlue,
                                modifier = Modifier.size(TemuDimens.IconSizeSmall)
                            )
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                            Text(
                                text = stringResource(
                                    R.string.profile_member_since,
                                    data.memberSinceYear
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = TemuBlueDark
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

        // Baris Statistik: Laporan Dibuat, Klaim Sukses, Ulasan
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing10)
        ) {
            // Laporan Dibuat
            Card(
                modifier = Modifier.weight(1f),
                shape = TemuBannerShape,
                colors = CardDefaults.cardColors(containerColor = TemuWhite),
                border = BorderStroke(TemuDimens.BorderThin, TemuBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = TemuDimens.Spacing14),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = data.reportsCount.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = TemuBlue
                    )
                    Spacer(modifier = Modifier.height(TemuDimens.Spacing2))
                    Text(
                        text = stringResource(R.string.profile_stat_reports),
                        style = MaterialTheme.typography.labelSmall,
                        color = TemuTextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Klaim Sukses
            Card(
                modifier = Modifier.weight(1f),
                shape = TemuBannerShape,
                colors = CardDefaults.cardColors(containerColor = TemuWhite),
                border = BorderStroke(TemuDimens.BorderThin, TemuBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = TemuDimens.Spacing14),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = data.completedClaimsCount.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = TemuSuccess
                    )
                    Spacer(modifier = Modifier.height(TemuDimens.Spacing2))
                    Text(
                        text = stringResource(R.string.profile_stat_claims),
                        style = MaterialTheme.typography.labelSmall,
                        color = TemuTextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Ulasan
            Card(
                modifier = Modifier.weight(1f),
                shape = TemuBannerShape,
                colors = CardDefaults.cardColors(containerColor = TemuWhite),
                border = BorderStroke(TemuDimens.BorderThin, TemuBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = TemuDimens.Spacing14),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val ratingFormatted = if (data.profile.ratingCount > 0) {
                            String.format(Locale.US, "%.1f", data.profile.ratingAvg)
                        } else {
                            "0.0"
                        }
                        Text(
                            text = ratingFormatted,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = TemuTextPrimary
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = TemuOrange,
                            modifier = Modifier.size(TemuDimens.IconSizeSmall)
                        )
                    }
                    Spacer(modifier = Modifier.height(TemuDimens.Spacing2))
                    Text(
                        text = stringResource(
                            R.string.profile_stat_reviews,
                            data.profile.ratingCount
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = TemuTextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

        // Banner Skor Reputasi (dihitung dari data aktual rating & ulasan)
        val hasRatings = data.profile.ratingCount > 0
        val reputationPercent = ((data.profile.ratingAvg / 5.0) * 100.0).toInt().coerceIn(0, 100)
        val reputationTitle = when {
            !hasRatings -> stringResource(R.string.profile_reputation_title_new)
            data.profile.ratingAvg >= 4.5 -> stringResource(R.string.profile_reputation_title)
            else -> stringResource(R.string.profile_reputation_title_good)
        }
        val reputationSubtitle = if (hasRatings) {
            stringResource(
                R.string.profile_reputation_subtitle_rated,
                reputationPercent,
                data.profile.ratingCount
            )
        } else {
            stringResource(R.string.profile_reputation_subtitle_empty)
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigateToComingSoon(reputationScreenTitle) },
            shape = TemuBannerShape,
            colors = CardDefaults.cardColors(containerColor = TemuReputationBg),
            border = BorderStroke(TemuDimens.BorderThin, TemuReputationBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(TemuDimens.Spacing16),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(TemuDimens.ProfileReputationIconSize)
                        .background(TemuBlue, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WorkspacePremium,
                        contentDescription = null,
                        tint = TemuWhite,
                        modifier = Modifier.size(TemuDimens.IconSizeMediumLarge)
                    )
                }

                Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = reputationTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TemuTextPrimary
                    )
                    Spacer(modifier = Modifier.height(TemuDimens.Spacing2))
                    Text(
                        text = reputationSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TemuBlueDark
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = TemuBlueDark,
                    modifier = Modifier.size(TemuDimens.IconSizeMedium)
                )
            }
        }

        Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

        // Judul Bagian: Pengaturan & Data Akun
        Text(
            text = stringResource(R.string.profile_section_account_settings),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = TemuTextPrimary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = TemuDimens.Spacing10)
        )

        // Menu Pengaturan Akun
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = TemuCardShape,
            colors = CardDefaults.cardColors(containerColor = TemuWhite),
            border = BorderStroke(TemuDimens.BorderThin, TemuBorder)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Item 1: Edit Informasi Pribadi
                ProfileMenuItem(
                    icon = Icons.Outlined.Badge,
                    iconBgColor = TemuBlueLight,
                    iconTintColor = TemuBlue,
                    title = stringResource(R.string.profile_menu_edit_profile),
                    onClick = onNavigateToEditProfile
                )

                HorizontalDivider(color = TemuDivider, thickness = TemuDimens.DividerThickness)

                // Item 2: Verifikasi Identitas
                ProfileMenuItem(
                    icon = Icons.Outlined.Shield,
                    iconBgColor = TemuSuccessLight,
                    iconTintColor = TemuSuccess,
                    title = stringResource(R.string.profile_menu_identity_verification),
                    onClick = onNavigateToIdentityVerification,
                    trailingBadge = {
                        if (data.profile.isIdentityVerified) {
                            Surface(
                                shape = TemuChipShape,
                                color = TemuSuccessLight
                            ) {
                                Row(
                                    modifier = Modifier.padding(
                                        horizontal = TemuDimens.Spacing8,
                                        vertical = TemuDimens.Spacing4
                                    ),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = TemuBadgeFoundText,
                                        modifier = Modifier.size(TemuDimens.Spacing14)
                                    )
                                    Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                                    Text(
                                        text = stringResource(R.string.profile_verified),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TemuBadgeFoundText
                                    )
                                }
                            }
                        } else {
                            Surface(
                                shape = TemuChipShape,
                                color = TemuInputBg
                            ) {
                                Text(
                                    text = stringResource(R.string.profile_unverified),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = TemuTextMuted,
                                    modifier = Modifier.padding(
                                        horizontal = TemuDimens.Spacing8,
                                        vertical = TemuDimens.Spacing4
                                    )
                                )
                            }
                        }
                    }
                )

                HorizontalDivider(color = TemuDivider, thickness = TemuDimens.DividerThickness)

                // Item 3: Riwayat Aktivitas
                ProfileMenuItem(
                    icon = Icons.Outlined.History,
                    iconBgColor = TemuBlueLight,
                    iconTintColor = TemuBlue,
                    title = stringResource(R.string.profile_menu_activity_history),
                    onClick = onNavigateToHistory,
                    trailingBadge = {
                        Text(
                            text = stringResource(
                                R.string.profile_activity_count,
                                data.reportsCount + data.completedClaimsCount
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuTextSecondary
                        )
                    }
                )

                HorizontalDivider(color = TemuDivider, thickness = TemuDimens.DividerThickness)

                // Item 4: Keamanan & Privasi
                ProfileMenuItem(
                    icon = Icons.Outlined.Lock,
                    iconBgColor = TemuBlueLight,
                    iconTintColor = TemuBlue,
                    title = stringResource(R.string.profile_menu_security_privacy),
                    onClick = onNavigateToSecurity
                )
            }
        }

        Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

        // Kartu Keluar Akun (Terpisah)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onLogoutClick),
            shape = TemuCardShape,
            colors = CardDefaults.cardColors(containerColor = TemuWhite),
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
                        .size(TemuDimens.ProfileMenuIconBoxSize)
                        .background(TemuLogoutIconBg, TemuSmallButtonShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        tint = TemuBadgeLostText,
                        modifier = Modifier.size(TemuDimens.IconSizeMedium)
                    )
                }

                Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

                Text(
                    text = stringResource(R.string.profile_menu_logout),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = TemuBadgeLostText,
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = TemuBadgeLostText,
                    modifier = Modifier.size(TemuDimens.IconSizeMedium)
                )
            }
        }

        Spacer(modifier = Modifier.height(TemuDimens.Spacing24))

        // Info Versi & Hak Cipta (menggunakan BuildConfig nyata)
        Text(
            text = stringResource(
                R.string.profile_app_version,
                BuildConfig.VERSION_NAME,
                BuildConfig.VERSION_CODE
            ),
            style = MaterialTheme.typography.bodySmall,
            color = TemuTextMuted,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(TemuDimens.Spacing2))

        Text(
            text = stringResource(R.string.profile_app_legal),
            style = MaterialTheme.typography.bodySmall,
            color = TemuTextMuted,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(TemuDimens.Spacing24))
    }
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    iconBgColor: Color,
    iconTintColor: Color,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingBadge: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = TemuDimens.Spacing16, vertical = TemuDimens.Spacing14),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(TemuDimens.ProfileMenuIconBoxSize)
                .background(iconBgColor, TemuSmallButtonShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTintColor,
                modifier = Modifier.size(TemuDimens.IconSizeMedium)
            )
        }

        Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = TemuTextPrimary,
            modifier = Modifier.weight(1f)
        )

        if (trailingBadge != null) {
            trailingBadge()
            Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = TemuTextMuted,
            modifier = Modifier.size(TemuDimens.IconSizeMedium)
        )
    }
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(showBackground = true, heightDp = 900)
@Composable
fun ProfileScreenSuccessPreview() {
    val sampleData = MyProfileData(
        profile = Profile(
            id = "user-1",
            fullName = "Aris M",
            avatarPath = null,
            isIdentityVerified = true,
            ratingAvg = 4.9,
            ratingCount = 18,
            createdAt = "2024-01-01T00:00:00Z"
        ),
        email = "aris.m@gmail.com",
        avatarUrl = null,
        reportsCount = 12,
        completedClaimsCount = 8,
        memberSinceYear = "2024"
    )

    TemuinTheme {
        ProfileContent(
            uiState = ProfileUiState(
                isLoading = false,
                profileData = sampleData,
                unreadNotificationsCount = 2
            ),
            onRefresh = {},
            onRetry = {},
            onNotificationsClick = {},
            onNavigateToComingSoon = {},
            onLogoutClick = {},
            onTabSelected = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenLoadingPreview() {
    TemuinTheme {
        ProfileContent(
            uiState = ProfileUiState(isLoading = true),
            onRefresh = {},
            onRetry = {},
            onNotificationsClick = {},
            onNavigateToComingSoon = {},
            onLogoutClick = {},
            onTabSelected = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenErrorPreview() {
    TemuinTheme {
        ProfileContent(
            uiState = ProfileUiState(
                isLoading = false,
                errorMessage = "Gagal memuat profil. Silakan coba lagi."
            ),
            onRefresh = {},
            onRetry = {},
            onNotificationsClick = {},
            onNavigateToComingSoon = {},
            onLogoutClick = {},
            onTabSelected = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenEmptyPreview() {
    TemuinTheme {
        ProfileContent(
            uiState = ProfileUiState(
                isLoading = false,
                profileData = null
            ),
            onRefresh = {},
            onRetry = {},
            onNotificationsClick = {},
            onNavigateToComingSoon = {},
            onLogoutClick = {},
            onTabSelected = {}
        )
    }
}
