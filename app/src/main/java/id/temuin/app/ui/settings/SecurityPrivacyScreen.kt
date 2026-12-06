package id.temuin.app.ui.settings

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Password
import androidx.compose.material.icons.outlined.PersonOff
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.temuin.app.R
import id.temuin.app.ui.components.EmptyStateView
import id.temuin.app.ui.components.ErrorStateView
import id.temuin.app.ui.components.InfoBanner
import id.temuin.app.ui.components.TemuButton
import id.temuin.app.ui.components.TemuPasswordField
import id.temuin.app.ui.components.TemuTopBar
import id.temuin.app.ui.theme.TemuBadgeCompletedBg
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBlueDark
import id.temuin.app.ui.theme.TemuBlueLight
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuBottomSheetShape
import id.temuin.app.ui.theme.TemuButtonDisabledBg
import id.temuin.app.ui.theme.TemuButtonShape
import id.temuin.app.ui.theme.TemuCardShape
import id.temuin.app.ui.theme.TemuChipShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuDivider
import id.temuin.app.ui.theme.TemuReputationBg
import id.temuin.app.ui.theme.TemuReputationBorder
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme
import id.temuin.app.util.TimeUtils

/**
 * Layar 42: Keamanan & Privasi
 * Menampilkan pengaturan privasi nomor telepon dan profil publik, preferensi notifikasi (push/email),
 * keamanan akun (2FA, ganti kata sandi, daftar perangkat, pengaturan blokir),
 * serta banner edukasi keamanan temu.in.
 */
@Composable
fun SecurityPrivacyScreen(
    onNavigateBack: () -> Unit,
    onNavigateToComingSoon: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: SecurityPrivacyViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissSnackbar()
        }
    }

    val devicesComingSoonTitle = stringResource(R.string.security_devices_screen_title)
    val blockComingSoonTitle = stringResource(R.string.security_block_screen_title)

    SecurityPrivacyContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBackClick = onNavigateBack,
        onNotifyPushChange = viewModel::onNotifyPushChange,
        onNotifyEmailChange = viewModel::onNotifyEmailChange,
        onPhoneVisibilityChange = viewModel::onPhoneVisibilityChange,
        onPublicProfileChange = viewModel::onPublicProfileChange,
        onTwoFactorChange = viewModel::onTwoFactorChange,
        onChangePasswordClick = viewModel::openChangePasswordSheet,
        onDevicesClick = { onNavigateToComingSoon(devicesComingSoonTitle) },
        onBlockClick = { onNavigateToComingSoon(blockComingSoonTitle) },
        onSaveClick = viewModel::saveSettings,
        onRetryClick = viewModel::loadData,
        modifier = modifier
    )

    if (uiState.showChangePasswordSheet) {
        ChangePasswordBottomSheet(
            newPassword = uiState.newPassword,
            confirmPassword = uiState.confirmPassword,
            isNewPasswordVisible = uiState.isNewPasswordVisible,
            isConfirmPasswordVisible = uiState.isConfirmPasswordVisible,
            newPasswordError = uiState.newPasswordError,
            confirmPasswordError = uiState.confirmPasswordError,
            isChangingPassword = uiState.isChangingPassword,
            changePasswordError = uiState.changePasswordError,
            onNewPasswordChange = viewModel::onNewPasswordChange,
            onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
            onToggleNewPasswordVisibility = viewModel::toggleNewPasswordVisibility,
            onToggleConfirmPasswordVisibility = viewModel::toggleConfirmPasswordVisibility,
            onSubmit = viewModel::submitChangePassword,
            onDismiss = viewModel::dismissChangePasswordSheet
        )
    }
}

@Composable
fun SecurityPrivacyContent(
    uiState: SecurityPrivacyUiState,
    snackbarHostState: SnackbarHostState,
    onBackClick: () -> Unit,
    onNotifyPushChange: (Boolean) -> Unit,
    onNotifyEmailChange: (Boolean) -> Unit,
    onPhoneVisibilityChange: (Boolean) -> Unit,
    onPublicProfileChange: (Boolean) -> Unit,
    onTwoFactorChange: (Boolean) -> Unit,
    onChangePasswordClick: () -> Unit,
    onDevicesClick: () -> Unit,
    onBlockClick: () -> Unit,
    onSaveClick: () -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = TemuBgLight,
        topBar = {
            TemuTopBar(
                title = stringResource(R.string.security_title),
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = TemuWhite,
                border = BorderStroke(TemuDimens.DividerThickness, TemuDivider)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(
                            horizontal = TemuDimens.ScreenHorizontalPadding,
                            vertical = TemuDimens.Spacing16
                        )
                ) {
                    TemuButton(
                        text = if (uiState.isSaving) {
                            stringResource(R.string.security_btn_saving)
                        } else {
                            stringResource(R.string.security_btn_save)
                        },
                        onClick = onSaveClick,
                        enabled = uiState.canSave,
                        isLoading = uiState.isSaving,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = TemuWhite,
                                modifier = Modifier.size(TemuDimens.IconSizeMedium)
                            )
                        }
                    )
                }
            }
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { innerPadding ->
        when {
            uiState.isLoading && !uiState.hasLoadedData -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = TemuBlue)
                }
            }

            uiState.errorMessage != null && !uiState.hasLoadedData -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    ErrorStateView(
                        message = uiState.errorMessage,
                        onRetry = onRetryClick
                    )
                }
            }

            uiState.isEmpty -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyStateView(
                        title = stringResource(R.string.security_empty_title),
                        description = stringResource(R.string.security_empty_desc),
                        primaryButtonText = stringResource(R.string.security_btn_retry),
                        onPrimaryClick = onRetryClick
                    )
                }
            }

            else -> {
                val scrollState = rememberScrollState()

                // Hitung teks relatif perubahan kata sandi
                val relativeTime = if (!uiState.passwordChangedAt.isNullOrBlank()) {
                    TimeUtils.formatRelativeTimeDescriptive(uiState.passwordChangedAt)
                } else if (uiState.accountCreatedAt.isNotBlank()) {
                    TimeUtils.formatRelativeTimeDescriptive(uiState.accountCreatedAt)
                } else {
                    stringResource(R.string.security_last_changed_fallback)
                }
                val passwordSubtitle = stringResource(
                    R.string.security_item_change_password_subtitle,
                    relativeTime
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(innerPadding)
                        .padding(
                            horizontal = TemuDimens.ScreenHorizontalPadding,
                            vertical = TemuDimens.Spacing16
                        ),
                    verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing16)
                ) {
                    // 1. Banner Proteksi Data (Header)
                    InfoBanner(
                        title = stringResource(R.string.security_banner_protected_title),
                        description = stringResource(R.string.security_banner_protected_desc),
                        icon = Icons.Filled.VerifiedUser,
                        iconContainerColor = TemuReputationBg,
                        iconContainerShape = CircleShape
                    )

                    // 2. Kartu Pengaturan Privasi
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = TemuCardShape,
                        colors = CardDefaults.cardColors(containerColor = TemuWhite),
                        border = BorderStroke(TemuDimens.BorderThin, TemuBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(TemuDimens.Spacing16)
                        ) {
                            SectionHeader(
                                icon = Icons.Outlined.Shield,
                                title = stringResource(R.string.security_section_privacy)
                            )

                            Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

                            // Switch Visibilitas Nomor Telepon
                            SettingSwitchItem(
                                title = stringResource(R.string.security_item_phone_visibility_title),
                                subtitle = stringResource(R.string.security_item_phone_visibility_desc),
                                checked = uiState.phoneVisibilityHidden,
                                onCheckedChange = onPhoneVisibilityChange
                            )

                            HorizontalDivider(
                                color = TemuDivider,
                                thickness = TemuDimens.DividerThickness,
                                modifier = Modifier.padding(vertical = TemuDimens.Spacing12)
                            )

                            // Switch Tampilkan Profil Publik
                            SettingSwitchItem(
                                title = stringResource(R.string.security_item_public_profile_title),
                                subtitle = stringResource(R.string.security_item_public_profile_desc),
                                checked = uiState.publicProfileVisible,
                                onCheckedChange = onPublicProfileChange
                            )
                        }
                    }

                    // 3. Kartu Preferensi Notifikasi (Push & Email ke user_private)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = TemuCardShape,
                        colors = CardDefaults.cardColors(containerColor = TemuWhite),
                        border = BorderStroke(TemuDimens.BorderThin, TemuBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(TemuDimens.Spacing16)
                        ) {
                            SectionHeader(
                                icon = Icons.Outlined.Notifications,
                                title = stringResource(R.string.security_section_notification)
                            )

                            Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

                            // Switch Notifikasi Push
                            SettingSwitchItem(
                                title = stringResource(R.string.security_item_notify_push_title),
                                subtitle = stringResource(R.string.security_item_notify_push_desc),
                                checked = uiState.notifyPush,
                                onCheckedChange = onNotifyPushChange
                            )

                            HorizontalDivider(
                                color = TemuDivider,
                                thickness = TemuDimens.DividerThickness,
                                modifier = Modifier.padding(vertical = TemuDimens.Spacing12)
                            )

                            // Switch Notifikasi Email
                            SettingSwitchItem(
                                title = stringResource(R.string.security_item_notify_email_title),
                                subtitle = stringResource(R.string.security_item_notify_email_desc),
                                checked = uiState.notifyEmail,
                                onCheckedChange = onNotifyEmailChange
                            )
                        }
                    }

                    // 4. Kartu Keamanan Akun
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = TemuCardShape,
                        colors = CardDefaults.cardColors(containerColor = TemuWhite),
                        border = BorderStroke(TemuDimens.BorderThin, TemuBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(TemuDimens.Spacing16)
                        ) {
                            SectionHeader(
                                icon = Icons.Outlined.Lock,
                                title = stringResource(R.string.security_section_account)
                            )

                            Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

                            // Verifikasi Dua Langkah / OTP
                            SettingSwitchItem(
                                title = stringResource(R.string.security_item_2fa_title),
                                subtitle = stringResource(R.string.security_item_2fa_desc),
                                checked = uiState.twoFactorEnabled,
                                onCheckedChange = onTwoFactorChange,
                                leadingIcon = Icons.Filled.Security,
                                leadingIconTint = TemuBlue
                            )

                            HorizontalDivider(
                                color = TemuDivider,
                                thickness = TemuDimens.DividerThickness,
                                modifier = Modifier.padding(vertical = TemuDimens.Spacing12)
                            )

                            // Ganti Kata Sandi
                            SettingActionItem(
                                icon = Icons.Outlined.Password,
                                title = stringResource(R.string.security_item_change_password_title),
                                subtitle = passwordSubtitle,
                                onClick = onChangePasswordClick
                            )

                            HorizontalDivider(
                                color = TemuDivider,
                                thickness = TemuDimens.DividerThickness,
                                modifier = Modifier.padding(vertical = TemuDimens.Spacing12)
                            )

                            // Daftar Perangkat Aktif (Segera hadir)
                            SettingActionItem(
                                icon = Icons.Outlined.Devices,
                                title = stringResource(R.string.security_item_devices_title),
                                subtitle = stringResource(R.string.security_item_devices_desc),
                                badgeText = if (uiState.activeDevicesCount > 0) {
                                    stringResource(
                                        R.string.security_item_devices_badge,
                                        uiState.activeDevicesCount
                                    )
                                } else {
                                    null
                                },
                                badgeBg = TemuBlueLight,
                                badgeTextColor = TemuBlue,
                                onClick = onDevicesClick
                            )

                            HorizontalDivider(
                                color = TemuDivider,
                                thickness = TemuDimens.DividerThickness,
                                modifier = Modifier.padding(vertical = TemuDimens.Spacing12)
                            )

                            // Pengaturan Blokir & Laporkan Pengguna (Segera hadir)
                            SettingActionItem(
                                icon = Icons.Outlined.PersonOff,
                                title = stringResource(R.string.security_item_block_title),
                                subtitle = stringResource(R.string.security_item_block_desc),
                                badgeText = if (uiState.blockedUsersCount > 0) {
                                    stringResource(
                                        R.string.security_item_block_badge,
                                        uiState.blockedUsersCount
                                    )
                                } else {
                                    null
                                },
                                badgeBg = TemuBadgeCompletedBg,
                                badgeTextColor = TemuTextSecondary,
                                onClick = onBlockClick
                            )
                        }
                    }

                    // 5. Banner Edukasi Keamanan
                    InfoBanner(
                        title = stringResource(R.string.security_banner_education_title),
                        description = stringResource(R.string.security_banner_education_desc),
                        icon = Icons.Outlined.PrivacyTip,
                        iconContainerColor = TemuReputationBg,
                        iconContainerShape = CircleShape,
                        titleColor = TemuBlueDark,
                        border = BorderStroke(TemuDimens.BorderThin, TemuReputationBorder)
                    )

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing8))
                }
            }
        }
    }
}

/**
 * Header bagian kartu dengan ikon kotak biru lembut
 */
@Composable
private fun SectionHeader(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(TemuBlueLight, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TemuBlue,
                modifier = Modifier.size(TemuDimens.IconSizeMedium)
            )
        }

        Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TemuTextPrimary
        )
    }
}

/**
 * Baris item saklar (switch) dengan judul dan deskripsi
 */
@Composable
private fun SettingSwitchItem(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    leadingIconTint: Color = TemuTextSecondary
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = leadingIconTint,
                modifier = Modifier
                    .size(TemuDimens.IconSizeMedium)
                    .padding(end = TemuDimens.Spacing4)
            )
            Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = TemuTextPrimary
            )
            Spacer(modifier = Modifier.height(TemuDimens.Spacing2))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TemuTextSecondary
            )
        }

        Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            thumbContent = {
                if (checked) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        modifier = Modifier.size(TemuDimens.IconSizeSmall),
                        tint = TemuBlue
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = null,
                        modifier = Modifier.size(TemuDimens.IconSizeSmall),
                        tint = TemuTextMuted
                    )
                }
            },
            colors = SwitchDefaults.colors(
                checkedThumbColor = TemuWhite,
                checkedTrackColor = TemuBlue,
                uncheckedThumbColor = TemuWhite,
                uncheckedTrackColor = TemuButtonDisabledBg,
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}

/**
 * Baris item aksi dengan chevron dan opsional badge pill
 */
@Composable
private fun SettingActionItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    badgeBg: Color = TemuBlueLight,
    badgeTextColor: Color = TemuBlue
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = TemuDimens.Spacing4),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TemuTextSecondary,
            modifier = Modifier.size(TemuDimens.IconSizeMedium)
        )

        Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = TemuTextPrimary
            )
            Spacer(modifier = Modifier.height(TemuDimens.Spacing2))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TemuTextSecondary
            )
        }

        if (badgeText != null) {
            Box(
                modifier = Modifier
                    .background(badgeBg, TemuChipShape)
                    .padding(horizontal = TemuDimens.Spacing8, vertical = TemuDimens.Spacing2)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = badgeTextColor
                )
            }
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

/**
 * Bottom Sheet Ubah Kata Sandi (kata sandi baru + konfirmasi, min 8 karakter)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangePasswordBottomSheet(
    newPassword: String,
    confirmPassword: String,
    isNewPasswordVisible: Boolean,
    isConfirmPasswordVisible: Boolean,
    newPasswordError: String?,
    confirmPasswordError: String?,
    isChangingPassword: Boolean,
    changePasswordError: String?,
    onNewPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onToggleNewPasswordVisibility: () -> Unit,
    onToggleConfirmPasswordVisibility: () -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = {
            if (!isChangingPassword) {
                onDismiss()
            }
        },
        sheetState = sheetState,
        containerColor = TemuWhite,
        shape = TemuBottomSheetShape,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(TemuDimens.DragHandleWidth)
                    .height(TemuDimens.DragHandleHeight)
                    .background(TemuBorder, CircleShape)
            )
        },
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = TemuDimens.ScreenHorizontalPadding)
                .padding(bottom = TemuDimens.Spacing24)
        ) {
            // Header Sheet
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(TemuBlueLight, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = TemuBlue,
                        modifier = Modifier.size(TemuDimens.IconSizeLarge)
                    )
                }

                Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

                Column {
                    Text(
                        text = stringResource(R.string.security_dialog_change_password_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TemuTextPrimary
                    )
                    Text(
                        text = stringResource(R.string.security_dialog_change_password_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = TemuTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

            // Kolom Kata Sandi Baru
            TemuPasswordField(
                value = newPassword,
                onValueChange = onNewPasswordChange,
                passwordVisible = isNewPasswordVisible,
                onPasswordVisibilityToggle = onToggleNewPasswordVisibility,
                label = stringResource(R.string.security_input_new_password_label),
                placeholder = stringResource(R.string.security_input_new_password_placeholder),
                errorMessage = newPasswordError,
                enabled = !isChangingPassword,
                imeAction = ImeAction.Next
            )

            Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

            // Kolom Konfirmasi Kata Sandi Baru
            TemuPasswordField(
                value = confirmPassword,
                onValueChange = onConfirmPasswordChange,
                passwordVisible = isConfirmPasswordVisible,
                onPasswordVisibilityToggle = onToggleConfirmPasswordVisibility,
                label = stringResource(R.string.security_input_confirm_password_label),
                placeholder = stringResource(R.string.security_input_confirm_password_placeholder),
                errorMessage = confirmPasswordError,
                enabled = !isChangingPassword,
                imeAction = ImeAction.Done,
                onImeAction = onSubmit
            )

            if (changePasswordError != null) {
                Spacer(modifier = Modifier.height(TemuDimens.Spacing12))
                Text(
                    text = changePasswordError,
                    style = MaterialTheme.typography.bodySmall,
                    color = TemuBadgeLostText
                )
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing24))

            // Tombol Aksi
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(TemuDimens.ButtonHeight),
                    shape = TemuButtonShape,
                    border = BorderStroke(TemuDimens.BorderThin, TemuBorder),
                    enabled = !isChangingPassword
                ) {
                    Text(
                        text = stringResource(R.string.security_btn_cancel),
                        color = TemuTextPrimary,
                        fontWeight = FontWeight.Medium
                    )
                }

                TemuButton(
                    text = if (isChangingPassword) {
                        stringResource(R.string.security_btn_submitting_password)
                    } else {
                        stringResource(R.string.security_btn_submit_password)
                    },
                    onClick = onSubmit,
                    isLoading = isChangingPassword,
                    enabled = !isChangingPassword && newPassword.isNotBlank() && confirmPassword.isNotBlank(),
                    modifier = Modifier.weight(1.5f)
                )
            }
        }
    }
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "Layar 42 - Sukses", showBackground = true, heightDp = 900)
@Composable
fun SecurityPrivacyScreenSuccessPreview() {
    TemuinTheme {
        SecurityPrivacyContent(
            uiState = SecurityPrivacyUiState(
                isLoading = false,
                hasLoadedData = true,
                notifyPush = true,
                notifyEmail = true,
                phoneVisibilityHidden = false,
                publicProfileVisible = true,
                twoFactorEnabled = true,
                passwordChangedAt = "2024-08-16T00:00:00Z",
                accountCreatedAt = "2024-01-01T00:00:00Z",
                activeDevicesCount = 2,
                blockedUsersCount = 1
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onBackClick = {},
            onNotifyPushChange = {},
            onNotifyEmailChange = {},
            onPhoneVisibilityChange = {},
            onPublicProfileChange = {},
            onTwoFactorChange = {},
            onChangePasswordClick = {},
            onDevicesClick = {},
            onBlockClick = {},
            onSaveClick = {},
            onRetryClick = {}
        )
    }
}

@Preview(name = "Layar 42 - Loading", showBackground = true)
@Composable
fun SecurityPrivacyScreenLoadingPreview() {
    TemuinTheme {
        SecurityPrivacyContent(
            uiState = SecurityPrivacyUiState(
                isLoading = true,
                hasLoadedData = false
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onBackClick = {},
            onNotifyPushChange = {},
            onNotifyEmailChange = {},
            onPhoneVisibilityChange = {},
            onPublicProfileChange = {},
            onTwoFactorChange = {},
            onChangePasswordClick = {},
            onDevicesClick = {},
            onBlockClick = {},
            onSaveClick = {},
            onRetryClick = {}
        )
    }
}

@Preview(name = "Layar 42 - Error", showBackground = true)
@Composable
fun SecurityPrivacyScreenErrorPreview() {
    TemuinTheme {
        SecurityPrivacyContent(
            uiState = SecurityPrivacyUiState(
                isLoading = false,
                hasLoadedData = false,
                errorMessage = "Terjadi kendala saat memuat data keamanan akun. Silakan coba lagi."
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onBackClick = {},
            onNotifyPushChange = {},
            onNotifyEmailChange = {},
            onPhoneVisibilityChange = {},
            onPublicProfileChange = {},
            onTwoFactorChange = {},
            onChangePasswordClick = {},
            onDevicesClick = {},
            onBlockClick = {},
            onSaveClick = {},
            onRetryClick = {}
        )
    }
}

@Preview(name = "Layar 42 - Kosong", showBackground = true)
@Composable
fun SecurityPrivacyScreenEmptyPreview() {
    TemuinTheme {
        SecurityPrivacyContent(
            uiState = SecurityPrivacyUiState(
                isLoading = false,
                hasLoadedData = true,
                isEmpty = true
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onBackClick = {},
            onNotifyPushChange = {},
            onNotifyEmailChange = {},
            onPhoneVisibilityChange = {},
            onPublicProfileChange = {},
            onTwoFactorChange = {},
            onChangePasswordClick = {},
            onDevicesClick = {},
            onBlockClick = {},
            onSaveClick = {},
            onRetryClick = {}
        )
    }
}

@Preview(name = "Layar 42 - Sheet Ubah Kata Sandi", showBackground = true)
@Composable
fun SecurityPrivacyChangePasswordSheetPreview() {
    TemuinTheme {
        ChangePasswordBottomSheet(
            newPassword = "password123",
            confirmPassword = "password123",
            isNewPasswordVisible = false,
            isConfirmPasswordVisible = false,
            newPasswordError = null,
            confirmPasswordError = null,
            isChangingPassword = false,
            changePasswordError = null,
            onNewPasswordChange = {},
            onConfirmPasswordChange = {},
            onToggleNewPasswordVisibility = {},
            onToggleConfirmPasswordVisibility = {},
            onSubmit = {},
            onDismiss = {}
        )
    }
}
