package id.temuin.app.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.SubcomposeAsyncImage
import id.temuin.app.R
import id.temuin.app.data.model.Profile
import id.temuin.app.ui.components.TemuButton
import id.temuin.app.ui.components.TemuButtonVariant
import id.temuin.app.ui.theme.TemuBadgeFoundText
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBottomSheetShape
import id.temuin.app.ui.theme.TemuCardShape
import id.temuin.app.ui.theme.TemuChipShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuInputShape
import id.temuin.app.ui.theme.TemuOrange
import id.temuin.app.ui.theme.TemuRatingStar
import id.temuin.app.ui.theme.TemuReputationBg
import id.temuin.app.ui.theme.TemuRequiredBadgeBg
import id.temuin.app.ui.theme.TemuSuccess
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserMenuSheet(
    profile: Profile,
    avatarUrl: String?,
    role: String,
    isBlocked: Boolean,
    onViewProfile: () -> Unit,
    onReportUser: () -> Unit,
    onBlockUser: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = TemuBottomSheetShape,
        containerColor = TemuWhite,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = TemuDimens.ScreenHorizontalPadding)
                .navigationBarsPadding()
                .padding(bottom = TemuDimens.Spacing24)
        ) {
            // 1. Header Card Profil Pengguna (latar TemuInputBg datar tanpa border)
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
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box {
                        if (avatarUrl != null) {
                            SubcomposeAsyncImage(
                                model = avatarUrl,
                                contentDescription = profile.fullName,
                                modifier = Modifier
                                    .size(TemuDimens.UserMenuAvatarSize)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop,
                                error = { FallbackAvatar(profile.fullName) },
                                loading = { FallbackAvatar(profile.fullName) }
                            )
                        } else {
                            FallbackAvatar(profile.fullName)
                        }

                        if (profile.isIdentityVerified) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(TemuDimens.UserMenuVerifiedBadgeSize)
                                    .background(TemuWhite, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = stringResource(R.string.chat_cd_verified),
                                    tint = TemuBlue,
                                    modifier = Modifier.size(TemuDimens.IconSizeSmall)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(TemuDimens.Spacing14))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = profile.fullName.ifBlank {
                                    stringResource(R.string.detail_reporter_fallback)
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TemuTextPrimary
                            )
                            if (profile.isIdentityVerified) {
                                Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                                Box(
                                    modifier = Modifier
                                        .clip(TemuChipShape)
                                        .background(TemuReputationBg)
                                        .padding(
                                            horizontal = TemuDimens.Spacing8,
                                            vertical = TemuDimens.Spacing2
                                        )
                                ) {
                                    Text(
                                        text = stringResource(R.string.user_menu_verified),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = TemuBlue
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(TemuDimens.Spacing4))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = TemuRatingStar,
                                modifier = Modifier.size(TemuDimens.IconSizeSmall)
                            )
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                            val dotSeparator = stringResource(R.string.detail_separator_dot)
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(
                                        SpanStyle(
                                            color = TemuOrange,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    ) {
                                        append("${profile.ratingAvg}")
                                    }
                                    withStyle(SpanStyle(color = TemuTextSecondary)) {
                                        append(" (${profile.ratingCount})$dotSeparator")
                                    }
                                    withStyle(
                                        SpanStyle(
                                            color = TemuBadgeFoundText,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    ) {
                                        append(role)
                                    }
                                },
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

            // 2. Menu Item 1: Lihat Profil
            UserMenuItemRow(
                icon = Icons.Outlined.AccountCircle,
                iconTint = TemuBlue,
                iconBg = TemuReputationBg,
                title = stringResource(R.string.user_menu_view_profile),
                subtitle = stringResource(R.string.user_menu_view_profile_desc),
                onClick = onViewProfile
            )

            Spacer(modifier = Modifier.height(TemuDimens.Spacing12))

            // 3. Menu Item 2: Laporkan Pengguna (judul, subjudul, dan chevron merah)
            UserMenuItemRow(
                icon = Icons.Default.Flag,
                iconTint = TemuBadgeLostText,
                iconBg = TemuRequiredBadgeBg,
                title = stringResource(R.string.user_menu_report),
                subtitle = stringResource(R.string.user_menu_report_desc),
                titleColor = TemuBadgeLostText,
                subtitleColor = TemuBadgeLostText,
                chevronTint = TemuBadgeLostText,
                onClick = onReportUser
            )

            Spacer(modifier = Modifier.height(TemuDimens.Spacing12))

            // 4. Menu Item 3: Blokir / Buka Blokir
            UserMenuItemRow(
                icon = if (isBlocked) Icons.Default.CheckCircle else Icons.Default.Block,
                iconTint = if (isBlocked) TemuSuccess else TemuTextSecondary,
                iconBg = TemuInputBg,
                title = if (isBlocked) {
                    stringResource(R.string.user_menu_unblock)
                } else {
                    stringResource(R.string.user_menu_block)
                },
                subtitle = if (isBlocked) {
                    stringResource(R.string.user_menu_unblock_desc)
                } else {
                    stringResource(R.string.user_menu_block_desc)
                },
                onClick = onBlockUser
            )

            Spacer(modifier = Modifier.height(TemuDimens.Spacing24))

            // 5. Tombol Tutup memakai TemuButton
            TemuButton(
                text = stringResource(R.string.user_menu_close),
                onClick = onDismiss,
                variant = TemuButtonVariant.SECONDARY,
                containerColor = TemuInputBg,
                contentColor = TemuBlue,
                showDefaultBorder = false
            )
        }
    }
}

@Composable
private fun UserMenuItemRow(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    titleColor: Color = TemuTextPrimary,
    subtitleColor: Color = TemuTextSecondary,
    chevronTint: Color = TemuTextMuted
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(TemuInputShape)
            .clickable(onClick = onClick)
            .padding(TemuDimens.Spacing8),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(TemuDimens.UserMenuIconBoxSize)
                .clip(TemuInputShape)
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(TemuDimens.IconSizeMediumLarge)
            )
        }

        Spacer(modifier = Modifier.width(TemuDimens.Spacing16))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = titleColor
            )
            Spacer(modifier = Modifier.height(TemuDimens.Spacing2))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = subtitleColor
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = chevronTint,
            modifier = Modifier.size(TemuDimens.IconSizeMedium)
        )
    }
}

@Composable
private fun FallbackAvatar(name: String) {
    val initial = name.firstOrNull()?.uppercaseChar()?.toString()
        ?: stringResource(R.string.chat_avatar_initial_fallback)
    Box(
        modifier = Modifier
            .size(TemuDimens.UserMenuAvatarSize)
            .clip(CircleShape)
            .background(TemuBlue),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TemuWhite
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(name = "UserMenuSheet - Preview", showBackground = true)
@Composable
private fun UserMenuSheetPreview() {
    TemuinTheme {
        UserMenuSheet(
            profile = Profile(
                id = "u1",
                fullName = "Aris M",
                isIdentityVerified = true,
                ratingAvg = 4.9,
                ratingCount = 18
            ),
            avatarUrl = null,
            role = "Penemu Barang",
            isBlocked = false,
            onViewProfile = {},
            onReportUser = {},
            onBlockUser = {},
            onDismiss = {}
        )
    }
}
