package id.temuin.app.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.temuin.app.R
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuCategoryElektronikBg
import id.temuin.app.ui.theme.TemuCategoryElektronikIcon
import id.temuin.app.ui.theme.TemuCategoryHewanBg
import id.temuin.app.ui.theme.TemuCategoryHewanIcon
import id.temuin.app.ui.theme.TemuCategoryKunciBg
import id.temuin.app.ui.theme.TemuCategoryKunciIcon
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuDivider
import id.temuin.app.ui.theme.TemuSuccess
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

@Composable
fun ComponentGallery(
    modifier: Modifier = Modifier
) {
    var textValue by remember { mutableStateOf("aris.m@mahasiswa.ui.ac.id") }
    var passwordValue by remember { mutableStateOf("password123") }
    var passwordVisible by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(true) }
    var otpValue by remember { mutableStateOf("492") }
    var chipSelected by remember { mutableStateOf("kunci") }
    var segmentSelected by remember { mutableStateOf("ditemukan") }
    var navTabSelected by remember { mutableStateOf(TemuNavTab.BERANDA) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TemuTopBar(
                title = stringResource(id = R.string.gallery_title),
                actions = {
                    TemuNotificationAction(hasUnread = true, onClick = {})
                }
            )
        },
        bottomBar = {
            TemuBottomNav(
                selectedTab = navTabSelected,
                onTabSelected = { navTabSelected = it },
                hasChatBadge = true
            )
        },
        containerColor = TemuWhite
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = TemuDimens.ScreenHorizontalPadding)
        ) {
            Spacer(modifier = Modifier.height(TemuDimens.Spacing8))
            Text(
                text = stringResource(id = R.string.gallery_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = TemuTextSecondary
            )

            // 1. BRAND & WORDMARK
            GallerySectionTitle(title = "Brand & Wordmark (TemuWordmark)")
            Row(horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing16)) {
                TemuWordmark(showPin = true, darkText = true)
            }
            Spacer(modifier = Modifier.height(TemuDimens.Spacing8))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = TemuBlue)
                    .padding(TemuDimens.Spacing12)
            ) {
                TemuWordmark(showPin = true, darkText = false)
            }

            // 2. TOMBOL
            GallerySectionTitle(title = stringResource(id = R.string.gallery_section_buttons))
            TemuButton(
                text = stringResource(id = R.string.login_btn_submit),
                onClick = {},
                trailingIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(TemuDimens.IconSizeMedium)
                    )
                }
            )
            Spacer(modifier = Modifier.height(TemuDimens.Spacing10))
            TemuButton(
                text = stringResource(id = R.string.btn_loading),
                onClick = {},
                isLoading = true
            )
            Spacer(modifier = Modifier.height(TemuDimens.Spacing10))
            TemuButton(
                text = stringResource(id = R.string.btn_disabled),
                onClick = {},
                enabled = false
            )
            Spacer(modifier = Modifier.height(TemuDimens.Spacing10))
            TemuGoogleButton(onClick = {})

            // 3. INPUT
            GallerySectionTitle(title = stringResource(id = R.string.gallery_section_inputs))
            TemuTextField(
                value = textValue,
                onValueChange = { textValue = it },
                label = stringResource(id = R.string.login_label_email),
                badge = stringResource(id = R.string.login_badge_required),
                placeholder = stringResource(id = R.string.login_placeholder_email),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.AlternateEmail,
                        contentDescription = null,
                        modifier = Modifier.size(TemuDimens.IconSizeMedium),
                        tint = TemuBlue
                    )
                }
            )
            Spacer(modifier = Modifier.height(TemuDimens.Spacing12))
            TemuPasswordField(
                value = passwordValue,
                onValueChange = { passwordValue = it },
                passwordVisible = passwordVisible,
                onPasswordVisibilityToggle = { passwordVisible = !passwordVisible },
                label = stringResource(id = R.string.login_label_password),
                placeholder = stringResource(id = R.string.login_placeholder_password)
            )
            Spacer(modifier = Modifier.height(TemuDimens.Spacing12))
            TemuCheckbox(
                checked = rememberMe,
                onCheckedChange = { rememberMe = it },
                label = stringResource(id = R.string.login_remember_me)
            )
            Spacer(modifier = Modifier.height(TemuDimens.Spacing12))
            TemuDividerWithText(text = stringResource(id = R.string.login_divider_text))

            // 4. KODE OTP
            GallerySectionTitle(title = stringResource(id = R.string.gallery_section_otp))
            OtpInput(
                value = otpValue,
                onValueChange = { otpValue = it }
            )
            Spacer(modifier = Modifier.height(TemuDimens.Spacing12))
            OtpResendTimer(remainingSeconds = 44, onResendClick = {})
            Spacer(modifier = Modifier.height(TemuDimens.Spacing8))
            OtpResendTimer(remainingSeconds = 0, onResendClick = {})

            // 5. CHIP & SEGMENTED CONTROL
            GallerySectionTitle(title = stringResource(id = R.string.gallery_section_chips))
            Row(horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)) {
                TemuChip(
                    label = "Elektronik",
                    selected = chipSelected == "elektronik",
                    onClick = { chipSelected = "elektronik" },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Devices,
                            contentDescription = null,
                            modifier = Modifier.size(TemuDimens.ChipIconSize)
                        )
                    }
                )
                TemuChip(
                    label = "Kunci & Kendaraan",
                    selected = chipSelected == "kunci",
                    onClick = { chipSelected = "kunci" },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.VpnKey,
                            contentDescription = null,
                            modifier = Modifier.size(TemuDimens.ChipIconSize)
                        )
                    }
                )
            }
            Spacer(modifier = Modifier.height(TemuDimens.Spacing12))
            FilterSegmentedControl(
                options = listOf(
                    FilterSegmentOption(id = "semua", label = stringResource(id = R.string.filter_status_all)),
                    FilterSegmentOption(id = "hilang", label = stringResource(id = R.string.filter_status_lost), dotColor = TemuBadgeLostText),
                    FilterSegmentOption(id = "ditemukan", label = stringResource(id = R.string.filter_status_found), dotColor = TemuSuccess)
                ),
                selectedOptionId = segmentSelected,
                onOptionSelected = { segmentSelected = it }
            )

            // 6. LENCANA STATUS
            GallerySectionTitle(title = stringResource(id = R.string.gallery_section_badges))
            Row(horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)) {
                StatusBadge(variant = StatusBadgeVariant.HILANG)
                StatusBadge(variant = StatusBadgeVariant.DITEMUKAN)
                StatusBadge(variant = StatusBadgeVariant.DIPROSES)
            }
            Spacer(modifier = Modifier.height(TemuDimens.Spacing8))
            Row(horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)) {
                StatusBadge(variant = StatusBadgeVariant.SELESAI)
                StatusBadge(variant = StatusBadgeVariant.MENUNGGU_VERIFIKASI)
            }

            // 7. KATEGORI
            GallerySectionTitle(title = stringResource(id = R.string.gallery_section_categories))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
            ) {
                CategoryTile(
                    label = "Elektronik",
                    icon = Icons.Outlined.Devices,
                    iconContainerBg = TemuCategoryElektronikBg,
                    iconTint = TemuCategoryElektronikIcon,
                    onClick = {},
                    modifier = Modifier.weight(1f)
                )
                CategoryTile(
                    label = "Kunci & Kendaraan",
                    icon = Icons.Outlined.VpnKey,
                    iconContainerBg = TemuCategoryKunciBg,
                    iconTint = TemuCategoryKunciIcon,
                    onClick = {},
                    modifier = Modifier.weight(1f)
                )
                CategoryTile(
                    label = "Hewan",
                    icon = Icons.Outlined.Pets,
                    iconContainerBg = TemuCategoryHewanBg,
                    iconTint = TemuCategoryHewanIcon,
                    onClick = {},
                    modifier = Modifier.weight(1f)
                )
            }

            // 8. KARTU LAPORAN
            GallerySectionTitle(title = stringResource(id = R.string.gallery_section_report_card))
            ReportCard(
                title = "Dompet Kulit Bifold",
                location = "Gedung A, Lt. 2",
                timeAgo = "2 jam lalu",
                badgeVariant = StatusBadgeVariant.HILANG,
                reporterName = "Daniswara",
                isFinder = false
            )
            Spacer(modifier = Modifier.height(TemuDimens.Spacing12))
            ReportCard(
                title = "KTM Mahasiswa (NIM 210...)",
                location = "Kantin Pusat",
                timeAgo = "Kemarin",
                badgeVariant = StatusBadgeVariant.DITEMUKAN,
                reporterName = "Satpam B",
                isFinder = true
            )

            // 9. BANNER INFORMASI
            GallerySectionTitle(title = stringResource(id = R.string.gallery_section_banner))
            InfoBanner(
                title = stringResource(id = R.string.login_banner_title),
                description = stringResource(id = R.string.login_banner_desc),
                iconContentDescription = stringResource(id = R.string.cd_verified_security)
            )

            // 10. LEMBAR BAWAH (BOTTOM SHEET)
            GallerySectionTitle(title = stringResource(id = R.string.gallery_section_sheet))
            TemuBottomSheet(
                title = stringResource(id = R.string.gallery_sheet_title),
                subtitle = stringResource(id = R.string.gallery_sheet_desc),
                headerIcon = Icons.Outlined.Tune,
                onCloseClick = {}
            ) {
                Text(
                    text = stringResource(id = R.string.banner_info_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TemuTextSecondary
                )
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing48))
        }
    }
}

@Composable
private fun GallerySectionTitle(title: String) {
    Spacer(modifier = Modifier.height(TemuDimens.Spacing24))
    HorizontalDivider(thickness = TemuDimens.DividerThickness, color = TemuDivider)
    Spacer(modifier = Modifier.height(TemuDimens.Spacing12))
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = TemuTextPrimary
    )
    Spacer(modifier = Modifier.height(TemuDimens.Spacing12))
}

@Preview(name = "ComponentGallery", showBackground = true, heightDp = 1600)
@Composable
private fun ComponentGalleryPreview() {
    TemuinTheme {
        ComponentGallery()
    }
}
