package id.temuin.app.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.StarHalf
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import id.temuin.app.R
import id.temuin.app.data.model.Profile
import id.temuin.app.data.repository.UserProfileData
import id.temuin.app.ui.components.ErrorStateView
import id.temuin.app.ui.components.TemuTopBar
import id.temuin.app.ui.theme.TemuBadgeFoundText
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuCardShape
import id.temuin.app.ui.theme.TemuChipShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuDivider
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuInputShape
import id.temuin.app.ui.theme.TemuOrange
import id.temuin.app.ui.theme.TemuRatingStarEmpty
import id.temuin.app.ui.theme.TemuReputationBg
import id.temuin.app.ui.theme.TemuSuccessLight
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme
import java.util.Locale

@Composable
fun UserProfileScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: UserProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    UserProfileContent(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onRefresh = viewModel::refresh,
        onRetry = viewModel::loadProfile,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileContent(
    uiState: UserProfileUiState,
    onNavigateBack: () -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = TemuBgLight,
        topBar = {
            TemuTopBar(
                title = stringResource(R.string.user_profile_title),
                onBackClick = onNavigateBack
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

                uiState.errorMessage != null && uiState.userData == null -> {
                    ErrorStateView(
                        message = uiState.errorMessage,
                        onRetry = onRetry,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                uiState.userData != null -> {
                    val data = uiState.userData
                    val scrollState = rememberScrollState()
                    val ratingFormatted = String.format(Locale.US, "%.1f", data.profile.ratingAvg)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(horizontal = TemuDimens.ScreenHorizontalPadding)
                            .navigationBarsPadding(),
                        verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing16)
                    ) {
                        Spacer(modifier = Modifier.height(TemuDimens.Spacing4))

                        // 1. Header Card Pengguna
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = TemuCardShape,
                            colors = CardDefaults.cardColors(containerColor = TemuWhite),
                            elevation = CardDefaults.cardElevation(defaultElevation = TemuDimens.ElevationLow)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(TemuDimens.Spacing20),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box {
                                    if (data.avatarUrl != null) {
                                        SubcomposeAsyncImage(
                                            model = data.avatarUrl,
                                            contentDescription = data.profile.fullName,
                                            modifier = Modifier
                                                .size(TemuDimens.UserProfileAvatarSize)
                                                .clip(CircleShape),
                                            contentScale = ContentScale.Crop,
                                            error = { AvatarPlaceholder(data.profile.fullName) },
                                            loading = { AvatarPlaceholder(data.profile.fullName) }
                                        )
                                    } else {
                                        AvatarPlaceholder(data.profile.fullName)
                                    }

                                    if (data.profile.isIdentityVerified) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .size(TemuDimens.UserProfileVerifiedBadgeSize)
                                                .background(TemuBadgeFoundText, CircleShape)
                                                .border(TemuDimens.Spacing2, TemuWhite, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = stringResource(R.string.chat_cd_verified),
                                                tint = TemuWhite,
                                                modifier = Modifier.size(TemuDimens.IconSizeXSmall)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(TemuDimens.Spacing16))

                                Column {
                                    Text(
                                        text = data.profile.fullName.ifBlank {
                                            stringResource(R.string.detail_reporter_fallback)
                                        },
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = TemuTextPrimary
                                    )

                                    Spacer(modifier = Modifier.height(TemuDimens.Spacing6))

                                    if (data.profile.isIdentityVerified) {
                                        Row(
                                            modifier = Modifier
                                                .clip(TemuChipShape)
                                                .background(TemuReputationBg)
                                                .padding(
                                                    horizontal = TemuDimens.Spacing10,
                                                    vertical = TemuDimens.Spacing4
                                                ),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.VerifiedUser,
                                                contentDescription = null,
                                                tint = TemuBlue,
                                                modifier = Modifier.size(TemuDimens.IconSizeXSmall)
                                            )
                                            Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                                            Text(
                                                text = stringResource(R.string.user_profile_verified_ktm),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = TemuBlue
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(TemuDimens.Spacing4))
                                    }

                                    Text(
                                        text = stringResource(R.string.user_profile_role_default),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TemuTextSecondary
                                    )
                                }
                            }
                        }

                        // 2. Tiga Kotak Statistik
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
                        ) {
                            StatCard(
                                value = data.reportsCount.toString(),
                                label = stringResource(R.string.user_profile_stat_reports),
                                valueColor = TemuBlue,
                                modifier = Modifier.weight(1f)
                            )
                            StatCard(
                                value = data.completedClaimsCount.toString(),
                                label = stringResource(R.string.user_profile_stat_claims),
                                valueColor = TemuBadgeFoundText,
                                modifier = Modifier.weight(1f)
                            )
                            RatingStatCard(
                                ratingText = ratingFormatted,
                                label = stringResource(R.string.profile_stat_reviews, data.profile.ratingCount),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // 3. Validasi Keamanan (terikat data aktual profil)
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
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.VerifiedUser,
                                            contentDescription = null,
                                            tint = TemuBlue,
                                            modifier = Modifier.size(TemuDimens.IconSizeMedium)
                                        )
                                        Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                                        Text(
                                            text = stringResource(R.string.user_profile_security_title),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = TemuTextPrimary
                                        )
                                    }

                                    if (data.profile.isIdentityVerified) {
                                        Row(
                                            modifier = Modifier
                                                .clip(TemuChipShape)
                                                .background(TemuSuccessLight)
                                                .padding(
                                                    horizontal = TemuDimens.Spacing10,
                                                    vertical = TemuDimens.Spacing4
                                                ),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing4)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(TemuDimens.BadgeDotSize)
                                                    .background(TemuBadgeFoundText, CircleShape)
                                            )
                                            Text(
                                                text = stringResource(R.string.user_profile_trusted_tag),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = TemuBadgeFoundText
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)
                                ) {
                                    ValidationItemBox(
                                        icon = Icons.Default.Badge,
                                        title = stringResource(R.string.user_profile_ktm),
                                        isVerified = data.profile.isIdentityVerified,
                                        modifier = Modifier.weight(1f)
                                    )
                                    ValidationItemBox(
                                        icon = Icons.AutoMirrored.Outlined.Chat,
                                        title = stringResource(R.string.user_profile_whatsapp),
                                        isVerified = false,
                                        modifier = Modifier.weight(1f)
                                    )
                                    ValidationItemBox(
                                        icon = Icons.Default.Email,
                                        title = stringResource(R.string.user_profile_email),
                                        isVerified = false,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        // 4. Ringkasan Ulasan (bintang & persentase kepuasan dihitung dinamis)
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
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Outlined.Chat,
                                            contentDescription = null,
                                            tint = TemuBlue,
                                            modifier = Modifier.size(TemuDimens.IconSizeMedium)
                                        )
                                        Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                                        Text(
                                            text = stringResource(R.string.user_profile_reviews_title),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = TemuTextPrimary
                                        )
                                    }
                                    Text(
                                        text = stringResource(
                                            R.string.user_profile_reviews_count,
                                            data.profile.ratingCount
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Normal,
                                        color = TemuTextMuted
                                    )
                                }

                                Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Sisi Kiri: Nilai Rating Besar + bintang dinamis + persentase puas
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(end = TemuDimens.Spacing14)
                                    ) {
                                        Text(
                                            text = ratingFormatted,
                                            style = MaterialTheme.typography.displayMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = TemuTextPrimary
                                        )
                                        Spacer(modifier = Modifier.height(TemuDimens.Spacing4))
                                        val effectiveRating = if (data.profile.ratingCount > 0) {
                                            data.profile.ratingAvg
                                        } else {
                                            0.0
                                        }
                                        Row {
                                            (1..5).forEach { starIndex ->
                                                val starIcon = when {
                                                    effectiveRating >= starIndex -> Icons.Filled.Star
                                                    effectiveRating >= starIndex - 0.5 -> Icons.AutoMirrored.Filled.StarHalf
                                                    else -> Icons.Outlined.StarBorder
                                                }
                                                val starTint = if (effectiveRating >= starIndex - 0.5) {
                                                    TemuOrange
                                                } else {
                                                    TemuRatingStarEmpty
                                                }
                                                Icon(
                                                    imageVector = starIcon,
                                                    contentDescription = null,
                                                    tint = starTint,
                                                    modifier = Modifier.size(TemuDimens.IconSizeXSmall)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(TemuDimens.Spacing6))
                                        if (data.profile.ratingCount > 0) {
                                            val satisfiedCount = (data.ratingDistribution[5] ?: 0) +
                                                (data.ratingDistribution[4] ?: 0)
                                            val satisfactionPercent =
                                                ((satisfiedCount * 100) / data.profile.ratingCount).coerceIn(0, 100)
                                            Text(
                                                text = stringResource(
                                                    R.string.user_profile_satisfaction_percent,
                                                    satisfactionPercent
                                                ),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = TemuBadgeFoundText
                                            )
                                        } else {
                                            Text(
                                                text = stringResource(R.string.detail_rating_none),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Normal,
                                                color = TemuTextMuted
                                            )
                                        }
                                    }

                                    VerticalDivider(
                                        modifier = Modifier
                                            .height(TemuDimens.RatingDividerHeight)
                                            .padding(end = TemuDimens.Spacing14),
                                        thickness = TemuDimens.DividerThickness,
                                        color = TemuDivider
                                    )

                                    // Sisi Kanan: Bar Distribusi Bintang 5 ke 1
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing6)
                                    ) {
                                        val total = data.profile.ratingCount.coerceAtLeast(1)
                                        (5 downTo 1).forEach { star ->
                                            val count = data.ratingDistribution[star] ?: 0
                                            val progress = if (data.profile.ratingCount > 0) {
                                                count.toFloat() / total.toFloat()
                                            } else {
                                                0f
                                            }

                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.user_profile_star_row_label, star),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TemuTextSecondary,
                                                    modifier = Modifier.width(TemuDimens.RatingStarLabelWidth)
                                                )
                                                LinearProgressIndicator(
                                                    progress = { progress },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(TemuDimens.RatingBarHeight)
                                                        .clip(TemuChipShape),
                                                    color = TemuOrange,
                                                    trackColor = TemuInputBg
                                                )
                                                Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                                                Text(
                                                    text = count.toString(),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Normal,
                                                    color = TemuTextMuted,
                                                    modifier = Modifier.width(TemuDimens.RatingCountWidth)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 5. Tips Transaksi Aman Card (latar TemuInputBg, ikon sejajar kiri)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = TemuCardShape,
                            colors = CardDefaults.cardColors(containerColor = TemuInputBg),
                            elevation = CardDefaults.cardElevation(defaultElevation = TemuDimens.ElevationNone)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(TemuDimens.Spacing16),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Shield,
                                    contentDescription = null,
                                    tint = TemuBlue,
                                    modifier = Modifier
                                        .padding(top = TemuDimens.Spacing2)
                                        .size(TemuDimens.IconSizeMedium)
                                )
                                Spacer(modifier = Modifier.width(TemuDimens.Spacing10))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.user_profile_tips_title),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = TemuTextPrimary
                                    )
                                    Spacer(modifier = Modifier.height(TemuDimens.Spacing4))
                                    Text(
                                        text = stringResource(R.string.user_profile_tips_desc),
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

@Composable
private fun StatCard(
    value: String,
    label: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = TemuCardShape,
        colors = CardDefaults.cardColors(containerColor = TemuWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = TemuDimens.ElevationLow)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = TemuDimens.Spacing16,
                    horizontal = TemuDimens.Spacing8
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
            Spacer(modifier = Modifier.height(TemuDimens.Spacing4))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Normal,
                color = TemuTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RatingStatCard(
    ratingText: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = TemuCardShape,
        colors = CardDefaults.cardColors(containerColor = TemuWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = TemuDimens.ElevationLow)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = TemuDimens.Spacing16,
                    horizontal = TemuDimens.Spacing8
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing4)
            ) {
                Text(
                    text = ratingText,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TemuTextPrimary
                )
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = TemuOrange,
                    modifier = Modifier.size(TemuDimens.IconSizeMedium)
                )
            }
            Spacer(modifier = Modifier.height(TemuDimens.Spacing4))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Normal,
                color = TemuTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ValidationItemBox(
    icon: ImageVector,
    title: String,
    isVerified: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(TemuInputShape)
            .background(TemuInputBg)
            .padding(
                horizontal = TemuDimens.Spacing8,
                vertical = TemuDimens.Spacing12
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TemuBlue,
                modifier = Modifier.size(TemuDimens.IconSizeMediumLarge)
            )
            Spacer(modifier = Modifier.height(TemuDimens.Spacing6))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = TemuTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(TemuDimens.Spacing4))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isVerified) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = TemuBadgeFoundText,
                        modifier = Modifier.size(TemuDimens.Spacing12)
                    )
                    Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                    Text(
                        text = stringResource(R.string.user_profile_status_verified),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = TemuBadgeFoundText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = stringResource(R.string.user_profile_status_unverified),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Normal,
                        color = TemuTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun AvatarPlaceholder(name: String) {
    val initial = name.firstOrNull()?.uppercaseChar()?.toString()
        ?: stringResource(R.string.chat_avatar_initial_fallback)
    Box(
        modifier = Modifier
            .size(TemuDimens.UserProfileAvatarSize)
            .clip(CircleShape)
            .background(TemuBlue),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = TemuWhite
        )
    }
}

@Preview(name = "UserProfileScreen - Preview", showBackground = true)
@Composable
private fun UserProfileScreenPreview() {
    TemuinTheme {
        UserProfileContent(
            uiState = UserProfileUiState(
                userData = UserProfileData(
                    profile = Profile(
                        id = "u1",
                        fullName = "Aris M",
                        isIdentityVerified = true,
                        ratingAvg = 4.9,
                        ratingCount = 18
                    ),
                    avatarUrl = null,
                    reportsCount = 12,
                    completedClaimsCount = 8,
                    reviews = emptyList(),
                    ratingDistribution = mapOf(5 to 17, 4 to 1, 3 to 0, 2 to 0, 1 to 0),
                    isBlocked = false
                )
            ),
            onNavigateBack = {},
            onRefresh = {},
            onRetry = {}
        )
    }
}
