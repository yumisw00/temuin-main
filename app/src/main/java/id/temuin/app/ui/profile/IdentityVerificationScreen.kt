package id.temuin.app.ui.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import id.temuin.app.R
import id.temuin.app.data.model.IdentityVerification
import id.temuin.app.data.model.Profile
import id.temuin.app.data.model.UserPrivate
import id.temuin.app.data.repository.IdentityVerificationDetail
import id.temuin.app.data.repository.VerificationStatus
import id.temuin.app.ui.components.EmptyStateView
import id.temuin.app.ui.components.ErrorStateView
import id.temuin.app.ui.components.TemuBottomSheet
import id.temuin.app.ui.components.TemuButton
import id.temuin.app.ui.components.TemuButtonVariant
import id.temuin.app.ui.components.TemuChip
import id.temuin.app.ui.components.TemuTopBar
import id.temuin.app.ui.theme.TemuBadgeFoundText
import id.temuin.app.ui.theme.TemuBadgeLostBg
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBadgePendingBg
import id.temuin.app.ui.theme.TemuBadgePendingText
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBlueDark
import id.temuin.app.ui.theme.TemuBlueLight
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuButtonShape
import id.temuin.app.ui.theme.TemuCardShape
import id.temuin.app.ui.theme.TemuChipShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuInputShape
import id.temuin.app.ui.theme.TemuSmallButtonShape
import id.temuin.app.ui.theme.TemuSuccess
import id.temuin.app.ui.theme.TemuSuccessLight
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

/**
 * Layar 39: Verifikasi Identitas
 * Menampilkan status verifikasi identitas pengguna (belum/menunggu/diverifikasi/ditolak),
 * jenis dokumen terdaftar, preview dokumen privat terverifikasi & swafoto,
 * pratinjau lencana di komunitas, serta formulir pengajuan/pembaruan dokumen.
 */
@Composable
fun IdentityVerificationScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: IdentityVerificationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadVerification(isRefresh = true)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(uiState.uploadSuccessMessage) {
        uiState.uploadSuccessMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSuccessMessage()
        }
    }

    LaunchedEffect(uiState.uploadError) {
        uiState.uploadError?.let { err ->
            snackbarHostState.showSnackbar(err)
            viewModel.clearUploadError()
        }
    }

    val docPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        viewModel.onDocPhotoSelected(uri)
    }

    val selfiePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        viewModel.onSelfiePhotoSelected(uri)
    }

    IdentityVerificationContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBackClick = onNavigateBack,
        onRefresh = { viewModel.loadVerification(isRefresh = true) },
        onRetry = { viewModel.loadVerification() },
        onHelpClick = viewModel::openHelpDialog,
        onSelectDocFilter = viewModel::selectFilterDocType,
        onOpenUploadSheet = { viewModel.openUploadSheet() },
        modifier = modifier
    )

    if (uiState.showUploadSheet) {
        UploadIdentityBottomSheet(
            uiState = uiState,
            onDismiss = viewModel::closeUploadSheet,
            onDocTypeSelected = viewModel::onDocTypeChange,
            onPickDocPhoto = {
                docPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onPickSelfiePhoto = {
                selfiePickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onSubmit = viewModel::submitVerification
        )
    }

    if (uiState.showHelpDialog) {
        IdentityHelpDialog(onDismiss = viewModel::closeHelpDialog)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdentityVerificationContent(
    uiState: IdentityVerificationUiState,
    snackbarHostState: SnackbarHostState,
    onBackClick: () -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onHelpClick: () -> Unit,
    onSelectDocFilter: (String) -> Unit,
    onOpenUploadSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = TemuBgLight,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TemuTopBar(
                title = stringResource(R.string.identity_title),
                onBackClick = onBackClick,
                actions = {
                    IconButton(
                        onClick = onHelpClick,
                        modifier = Modifier.size(TemuDimens.Spacing40)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.HelpOutline,
                            contentDescription = stringResource(R.string.identity_cd_help),
                            tint = TemuTextPrimary,
                            modifier = Modifier.size(TemuDimens.IconSizeMedium)
                        )
                    }
                }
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

                uiState.errorMessage != null && uiState.detail == null -> {
                    ErrorStateView(
                        message = uiState.errorMessage,
                        onRetry = onRetry,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                uiState.isEmpty -> {
                    EmptyStateView(
                        title = stringResource(R.string.identity_empty_title),
                        description = stringResource(R.string.identity_empty_desc),
                        primaryButtonText = stringResource(R.string.identity_btn_start_verify),
                        onPrimaryClick = onOpenUploadSheet,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                uiState.detail != null -> {
                    IdentityVerificationLoadedContent(
                        detail = uiState.detail,
                        selectedFilterDocType = uiState.selectedFilterDocType,
                        onSelectDocFilter = onSelectDocFilter,
                        onOpenUploadSheet = onOpenUploadSheet
                    )
                }
            }
        }
    }
}

@Composable
private fun IdentityVerificationLoadedContent(
    detail: IdentityVerificationDetail,
    selectedFilterDocType: String?,
    onSelectDocFilter: (String) -> Unit,
    onOpenUploadSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val activeDocType = selectedFilterDocType ?: detail.verification?.docType ?: "ktp"

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = TemuDimens.ScreenHorizontalPadding)
            .padding(top = TemuDimens.Spacing16, bottom = TemuDimens.Spacing32),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Kartu Status Utama (Akun Terverifikasi / Menunggu / Ditolak / Belum)
        MainStatusCard(
            status = detail.status,
            validUntilDate = detail.validUntilDate,
            rejectReason = detail.verification?.rejectReason
        )

        Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

        // 2. Jenis Dokumen Terdaftar (Chips)
        Text(
            text = stringResource(R.string.identity_section_doc_types),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = TemuTextPrimary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = TemuDimens.Spacing12)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)
        ) {
            TemuChip(
                label = stringResource(R.string.identity_doc_ktp),
                selected = activeDocType == "ktp",
                onClick = { onSelectDocFilter("ktp") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Badge,
                        contentDescription = null,
                        modifier = Modifier.size(TemuDimens.ChipIconSize)
                    )
                },
                showCheckmarkOnSelected = false,
                shape = TemuChipShape,
                unselectedContainerColor = TemuInputBg,
                unselectedContentColor = TemuTextSecondary,
                unselectedBorderColor = null
            )

            TemuChip(
                label = stringResource(R.string.identity_doc_ktm),
                selected = activeDocType == "ktm",
                onClick = { onSelectDocFilter("ktm") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.School,
                        contentDescription = null,
                        modifier = Modifier.size(TemuDimens.ChipIconSize)
                    )
                },
                showCheckmarkOnSelected = false,
                shape = TemuChipShape,
                unselectedContainerColor = TemuInputBg,
                unselectedContentColor = TemuTextSecondary,
                unselectedBorderColor = null
            )

            TemuChip(
                label = stringResource(R.string.identity_doc_sim),
                selected = activeDocType == "sim",
                onClick = { onSelectDocFilter("sim") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.DirectionsCar,
                        contentDescription = null,
                        modifier = Modifier.size(TemuDimens.ChipIconSize)
                    )
                },
                showCheckmarkOnSelected = false,
                shape = TemuChipShape,
                unselectedContainerColor = TemuInputBg,
                unselectedContentColor = TemuTextSecondary,
                unselectedBorderColor = null
            )
        }

        Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

        // 3. Dokumen Terverifikasi & Swafoto (Kartu Berdampingan)
        VerifiedDocumentsSection(
            detail = detail,
            displayDocType = activeDocType
        )

        Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

        // 4. Lencana di Komunitas (Pratinjau)
        CommunityBadgePreviewCard(
            profile = detail.profile,
            userPrivate = detail.userPrivate,
            isVerified = detail.status == VerificationStatus.DIVERIFIKASI
        )

        Spacer(modifier = Modifier.height(TemuDimens.Spacing24))

        // 5. Tombol Aksi Utama
        val buttonText = when (detail.status) {
            VerificationStatus.DIVERIFIKASI -> stringResource(R.string.identity_btn_update)
            VerificationStatus.MENUNGGU -> stringResource(R.string.identity_btn_update)
            VerificationStatus.DITOLAK -> stringResource(R.string.identity_btn_retry_submit)
            VerificationStatus.BELUM -> stringResource(R.string.identity_btn_submit)
        }

        TemuButton(
            text = buttonText,
            onClick = onOpenUploadSheet,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(TemuDimens.IconSizeMedium),
                    tint = TemuWhite
                )
            }
        )

        // 6. Tanggal Terakhir Diperbarui
        if (detail.lastUpdatedDate != null) {
            Spacer(modifier = Modifier.height(TemuDimens.Spacing12))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = TemuSuccess,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                Text(
                    text = stringResource(R.string.identity_last_updated, detail.lastUpdatedDate),
                    style = MaterialTheme.typography.bodySmall,
                    color = TemuTextSecondary
                )
            }
        }
    }
}

/**
 * Kartu status utama di bagian atas layar:
 * Akun Terverifikasi (Hijau), Menunggu Verifikasi (Amber), Ditolak (Merah), Belum (Netral).
 */
@Composable
private fun MainStatusCard(
    status: VerificationStatus,
    validUntilDate: String?,
    rejectReason: String?,
    modifier: Modifier = Modifier
) {
    val containerColor = when (status) {
        VerificationStatus.DIVERIFIKASI -> TemuSuccessLight
        VerificationStatus.MENUNGGU -> TemuBadgePendingBg
        VerificationStatus.DITOLAK -> TemuBadgeLostBg
        VerificationStatus.BELUM -> TemuWhite
    }

    val iconBgColor = when (status) {
        VerificationStatus.DIVERIFIKASI -> TemuSuccess
        VerificationStatus.MENUNGGU -> TemuBadgePendingText
        VerificationStatus.DITOLAK -> TemuBadgeLostText
        VerificationStatus.BELUM -> TemuBlue
    }

    val iconVector: ImageVector = when (status) {
        VerificationStatus.DIVERIFIKASI -> Icons.Filled.Verified
        VerificationStatus.MENUNGGU -> Icons.Outlined.HourglassEmpty
        VerificationStatus.DITOLAK -> Icons.Outlined.Cancel
        VerificationStatus.BELUM -> Icons.Outlined.Shield
    }

    val title = when (status) {
        VerificationStatus.DIVERIFIKASI -> stringResource(R.string.identity_status_verified_title)
        VerificationStatus.MENUNGGU -> stringResource(R.string.identity_status_pending_title)
        VerificationStatus.DITOLAK -> stringResource(R.string.identity_status_rejected_title)
        VerificationStatus.BELUM -> stringResource(R.string.identity_status_unverified_title)
    }

    val subtitle = when (status) {
        VerificationStatus.DIVERIFIKASI -> if (!validUntilDate.isNullOrBlank()) {
            stringResource(R.string.identity_status_verified_desc, validUntilDate)
        } else {
            stringResource(R.string.identity_status_verified_desc_active)
        }
        VerificationStatus.MENUNGGU -> stringResource(R.string.identity_status_pending_desc)
        VerificationStatus.DITOLAK -> stringResource(
            R.string.identity_status_rejected_desc,
            rejectReason?.takeIf { it.isNotBlank() }
                ?: stringResource(R.string.identity_status_rejected_default_reason)
        )
        VerificationStatus.BELUM -> stringResource(R.string.identity_status_unverified_desc)
    }

    val badgeLabel = when (status) {
        VerificationStatus.DIVERIFIKASI -> stringResource(R.string.identity_status_verified_badge)
        VerificationStatus.MENUNGGU -> stringResource(R.string.identity_status_pending_badge)
        VerificationStatus.DITOLAK -> stringResource(R.string.identity_status_rejected_badge)
        VerificationStatus.BELUM -> stringResource(R.string.identity_status_unverified_badge)
    }

    val badgeTextColor = when (status) {
        VerificationStatus.DIVERIFIKASI -> TemuSuccess
        VerificationStatus.MENUNGGU -> TemuBadgePendingText
        VerificationStatus.DITOLAK -> TemuBadgeLostText
        VerificationStatus.BELUM -> TemuTextMuted
    }

    val badgeBgColor = when (status) {
        VerificationStatus.DIVERIFIKASI -> TemuWhite
        VerificationStatus.MENUNGGU -> TemuWhite
        VerificationStatus.DITOLAK -> TemuWhite
        VerificationStatus.BELUM -> TemuInputBg
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = TemuCardShape,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(TemuDimens.BorderThin, TemuBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(TemuDimens.Spacing16),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Ikon Lingkaran Kiri
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconVector,
                    contentDescription = null,
                    tint = TemuWhite,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

            // Teks Status
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TemuTextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TemuTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(TemuDimens.Spacing8))

            // Badge Status Kanan
            Surface(
                shape = RoundedCornerShape(50),
                color = badgeBgColor,
                border = BorderStroke(1.dp, badgeTextColor.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (status == VerificationStatus.DIVERIFIKASI) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = badgeTextColor,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text(
                        text = badgeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = badgeTextColor
                    )
                }
            }
        }
    }
}

/**
 * Bagian Dokumen Terverifikasi dengan 2 kartu berdampingan:
 * Kartu Dokumen (KTM/KTP) dan Kartu Swafoto (Cocok / Terverifikasi).
 */
@Composable
private fun VerifiedDocumentsSection(
    detail: IdentityVerificationDetail,
    displayDocType: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isVerified = detail.status == VerificationStatus.DIVERIFIKASI
    val defaultName = stringResource(R.string.identity_default_user_name)
    val maskedId = detail.userPrivate.studentId
        ?.takeIf { it.isNotBlank() }
        ?.let { maskIdentityNumber(it) }
        ?: stringResource(R.string.identity_number_not_available)
    val upperName = detail.profile.fullName.ifBlank { defaultName }.uppercase()

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = TemuCardShape,
        colors = CardDefaults.cardColors(containerColor = TemuWhite),
        border = BorderStroke(TemuDimens.BorderThin, TemuBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(TemuDimens.Spacing16)
        ) {
            // Header Baris: "Dokumen Terverifikasi" + badge "Teruji" (hanya saat DIVERIFIKASI)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isVerified) {
                        stringResource(R.string.identity_section_verified_docs)
                    } else {
                        stringResource(R.string.identity_section_docs_unverified)
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TemuTextPrimary
                )

                if (isVerified) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = null,
                            tint = TemuBadgeFoundText,
                            modifier = Modifier.size(TemuDimens.IconSizeSmall)
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                        Text(
                            text = stringResource(R.string.identity_accuracy_badge),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = TemuBadgeFoundText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

            // Baris 2 Kartu Berdampingan dengan tinggi sejajar (IntrinsicSize.Max)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
            ) {
                // Kartu 1: Dokumen Identitas (KTM / KTP / SIM)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    shape = TemuInputShape,
                    colors = CardDefaults.cardColors(containerColor = TemuInputBg)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(TemuDimens.Spacing12)
                    ) {
                        // Label Jenis Dokumen + Gembok Biru
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = displayDocType.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = TemuBlueDark
                            )
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = stringResource(R.string.identity_cd_secure_doc),
                                tint = TemuBlueDark,
                                modifier = Modifier.size(TemuDimens.IconSizeSmall)
                            )
                        }

                        Spacer(modifier = Modifier.height(TemuDimens.Spacing10))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Thumbnail Dokumen dari Signed URL Privat
                            Box(
                                modifier = Modifier
                                    .size(TemuDimens.IdentityDocThumbSize)
                                    .clip(TemuSmallButtonShape)
                                    .background(TemuWhite),
                                contentAlignment = Alignment.Center
                            ) {
                                if (detail.docSignedUrl != null) {
                                    val imageRequest = remember(detail.docSignedUrl) {
                                        ImageRequest.Builder(context)
                                            .data(detail.docSignedUrl)
                                            .crossfade(true)
                                            .diskCachePolicy(CachePolicy.DISABLED)
                                            .memoryCachePolicy(CachePolicy.ENABLED)
                                            .build()
                                    }
                                    SubcomposeAsyncImage(
                                        model = imageRequest,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                        loading = {
                                            Box(
                                                modifier = Modifier.fillMaxSize(),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                CircularProgressIndicator(
                                                    strokeWidth = TemuDimens.CircularProgressStroke,
                                                    color = TemuBlue,
                                                    modifier = Modifier.size(TemuDimens.ChipIconSize)
                                                )
                                            }
                                        },
                                        error = {
                                            Icon(
                                                imageVector = Icons.Outlined.Badge,
                                                contentDescription = null,
                                                tint = TemuBlueDark,
                                                modifier = Modifier.size(TemuDimens.IconSizeLarge)
                                            )
                                        }
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Outlined.Badge,
                                        contentDescription = null,
                                        tint = TemuBlueDark,
                                        modifier = Modifier.size(TemuDimens.IconSizeLarge)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(TemuDimens.Spacing8))

                            // Nama & Nomor Identitas Disamarkan (Masked)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = upperName,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TemuTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(TemuDimens.Spacing2))
                                Text(
                                    text = maskedId,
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

                // Kartu 2: Swafoto (Cocok / Terverifikasi)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    shape = TemuInputShape,
                    colors = CardDefaults.cardColors(containerColor = TemuInputBg)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(TemuDimens.Spacing12)
                    ) {
                        // Label SWAFOTO + Ikon Status (centang hijau hanya saat DIVERIFIKASI)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.identity_doc_swafoto),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = TemuTextSecondary
                            )
                            when (detail.status) {
                                VerificationStatus.DIVERIFIKASI -> {
                                    Icon(
                                        imageVector = Icons.Outlined.CheckCircle,
                                        contentDescription = stringResource(R.string.identity_cd_verified_face),
                                        tint = TemuBadgeFoundText,
                                        modifier = Modifier.size(TemuDimens.IconSizeSmall)
                                    )
                                }
                                VerificationStatus.MENUNGGU -> {
                                    Icon(
                                        imageVector = Icons.Outlined.HourglassEmpty,
                                        contentDescription = null,
                                        tint = TemuBadgePendingText,
                                        modifier = Modifier.size(TemuDimens.IconSizeSmall)
                                    )
                                }
                                VerificationStatus.DITOLAK -> {
                                    Icon(
                                        imageVector = Icons.Outlined.Cancel,
                                        contentDescription = null,
                                        tint = TemuBadgeLostText,
                                        modifier = Modifier.size(TemuDimens.IconSizeSmall)
                                    )
                                }
                                VerificationStatus.BELUM -> Unit
                            }
                        }

                        Spacer(modifier = Modifier.height(TemuDimens.Spacing10))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Thumbnail Swafoto dari Signed URL Privat
                            Box(
                                modifier = Modifier
                                    .size(TemuDimens.IdentityDocThumbSize)
                                    .clip(TemuSmallButtonShape)
                                    .background(TemuWhite),
                                contentAlignment = Alignment.Center
                            ) {
                                if (detail.selfieSignedUrl != null) {
                                    val imageRequest = remember(detail.selfieSignedUrl) {
                                        ImageRequest.Builder(context)
                                            .data(detail.selfieSignedUrl)
                                            .crossfade(true)
                                            .diskCachePolicy(CachePolicy.DISABLED)
                                            .memoryCachePolicy(CachePolicy.ENABLED)
                                            .build()
                                    }
                                    SubcomposeAsyncImage(
                                        model = imageRequest,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                        loading = {
                                            Box(
                                                modifier = Modifier.fillMaxSize(),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                CircularProgressIndicator(
                                                    strokeWidth = TemuDimens.CircularProgressStroke,
                                                    color = TemuBlue,
                                                    modifier = Modifier.size(TemuDimens.ChipIconSize)
                                                )
                                            }
                                        },
                                        error = {
                                            Icon(
                                                imageVector = Icons.Outlined.Face,
                                                contentDescription = null,
                                                tint = if (isVerified) TemuSuccess else TemuTextMuted,
                                                modifier = Modifier.size(TemuDimens.IconSizeLarge)
                                            )
                                        }
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Outlined.Face,
                                        contentDescription = null,
                                        tint = if (isVerified) TemuSuccess else TemuTextMuted,
                                        modifier = Modifier.size(TemuDimens.IconSizeLarge)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(TemuDimens.Spacing8))

                            // Status Kecocokan Wajah
                            Column(modifier = Modifier.weight(1f)) {
                                val matchTitle = when (detail.status) {
                                    VerificationStatus.DIVERIFIKASI -> stringResource(R.string.identity_swafoto_match)
                                    VerificationStatus.DITOLAK -> stringResource(R.string.identity_swafoto_rejected)
                                    VerificationStatus.MENUNGGU -> stringResource(R.string.identity_status_pending_badge)
                                    VerificationStatus.BELUM -> stringResource(R.string.identity_swafoto_not_uploaded)
                                }

                                val matchSubtitle = when (detail.status) {
                                    VerificationStatus.DIVERIFIKASI -> stringResource(R.string.identity_swafoto_verified)
                                    VerificationStatus.MENUNGGU -> stringResource(R.string.identity_swafoto_pending)
                                    VerificationStatus.DITOLAK -> stringResource(R.string.identity_status_rejected_badge)
                                    VerificationStatus.BELUM -> stringResource(R.string.identity_status_unverified_badge)
                                }

                                Text(
                                    text = matchTitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TemuTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(TemuDimens.Spacing2))
                                Text(
                                    text = matchSubtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isVerified) FontWeight.Medium else FontWeight.Normal,
                                    color = if (isVerified) TemuBadgeFoundText else TemuTextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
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
 * Kartu Pratinjau "Lencana di Komunitas"
 * Menampilkan bagaimana profil pengguna akan terlihat oleh pengguna lain di komunitas temu.in.
 */
@Composable
private fun CommunityBadgePreviewCard(
    profile: Profile,
    userPrivate: UserPrivate,
    isVerified: Boolean,
    modifier: Modifier = Modifier
) {
    val defaultUserName = stringResource(R.string.identity_default_user_name)
    val displayName = profile.fullName.ifBlank { defaultUserName }
    val initials = getInitials(displayName)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = TemuCardShape,
        colors = CardDefaults.cardColors(containerColor = TemuInputBg),
        border = BorderStroke(TemuDimens.BorderThin, TemuBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(TemuDimens.Spacing16)
        ) {
            // Header Baris: "Lencana di Komunitas" + "Pratinjau"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.identity_section_community_badge),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TemuTextPrimary
                )
                Text(
                    text = stringResource(R.string.identity_preview_label),
                    style = MaterialTheme.typography.bodySmall,
                    color = TemuTextMuted
                )
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing12))

            // Kartu Putih Internal dengan Avatar Monogram & Badge
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = TemuInputShape,
                colors = CardDefaults.cardColors(containerColor = TemuWhite),
                border = BorderStroke(TemuDimens.BorderThin, TemuBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(TemuDimens.Spacing14),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Lingkaran Avatar Monogram
                    Box(
                        modifier = Modifier
                            .size(TemuDimens.IdentityAvatarSize)
                            .clip(CircleShape)
                            .background(TemuBlueLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TemuBlue
                        )
                    }

                    Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Text(
                                text = displayName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = TemuTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )

                            Spacer(modifier = Modifier.width(TemuDimens.Spacing6))

                            // Badge Terverifikasi Hijau
                            if (isVerified) {
                                Surface(
                                    shape = TemuChipShape,
                                    color = TemuSuccessLight
                                ) {
                                    Row(
                                        modifier = Modifier.padding(
                                            horizontal = TemuDimens.Spacing8,
                                            vertical = TemuDimens.Spacing2
                                        ),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Verified,
                                            contentDescription = null,
                                            tint = TemuBadgeFoundText,
                                            modifier = Modifier.size(TemuDimens.Spacing12)
                                        )
                                        Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                                        Text(
                                            text = stringResource(R.string.identity_badge_verified),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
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
                                        text = stringResource(R.string.identity_badge_unverified),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Medium,
                                        color = TemuTextMuted,
                                        modifier = Modifier.padding(
                                            horizontal = TemuDimens.Spacing8,
                                            vertical = TemuDimens.Spacing2
                                        )
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(TemuDimens.Spacing2))

                        // Peran Kampus / NIM Mahasiswa
                        val roleText = if (!userPrivate.studentId.isNullOrBlank()) {
                            "${stringResource(R.string.identity_default_campus_role)} • ${userPrivate.studentId}"
                        } else {
                            stringResource(R.string.identity_default_campus_role)
                        }

                        Text(
                            text = roleText,
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Bottom Sheet untuk Mengunggah / Memperbarui Dokumen Identitas & Swafoto.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UploadIdentityBottomSheet(
    uiState: IdentityVerificationUiState,
    onDismiss: () -> Unit,
    onDocTypeSelected: (String) -> Unit,
    onPickDocPhoto: () -> Unit,
    onPickSelfiePhoto: () -> Unit,
    onSubmit: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TemuWhite
    ) {
        TemuBottomSheet(
            title = stringResource(R.string.identity_sheet_title),
            subtitle = stringResource(R.string.identity_sheet_subtitle),
            headerIcon = Icons.Outlined.Badge,
            onCloseClick = onDismiss
        ) {
            val scrollState = rememberScrollState()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
            ) {
                // 1. Pemilihan Jenis Dokumen
                Text(
                    text = stringResource(R.string.identity_section_doc_types),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TemuTextPrimary,
                    modifier = Modifier.padding(bottom = TemuDimens.Spacing8)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)
                ) {
                    val docTypes = listOf(
                        "ktp" to stringResource(R.string.identity_doc_ktp),
                        "ktm" to stringResource(R.string.identity_doc_ktm),
                        "sim" to stringResource(R.string.identity_doc_sim),
                        "paspor" to stringResource(R.string.identity_doc_paspor)
                    )

                    docTypes.forEach { (type, label) ->
                        TemuChip(
                            label = label,
                            selected = uiState.selectedDocType == type,
                            onClick = { onDocTypeSelected(type) },
                            showCheckmarkOnSelected = false,
                            shape = TemuChipShape,
                            unselectedContainerColor = TemuInputBg,
                            unselectedContentColor = TemuTextSecondary,
                            unselectedBorderColor = null
                        )
                    }
                }

                Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

                // 2. Kotak Unggah Foto Dokumen Asli (Wajib)
                UploadPhotoBox(
                    title = stringResource(R.string.identity_upload_doc_title),
                    hint = stringResource(R.string.identity_upload_doc_hint),
                    icon = Icons.Outlined.UploadFile,
                    uri = uiState.selectedDocUri,
                    hasCompressedBytes = uiState.compressedDocBytes != null,
                    onPickPhoto = onPickDocPhoto
                )

                Spacer(modifier = Modifier.height(TemuDimens.Spacing12))

                // 3. Kotak Unggah Swafoto dengan Dokumen (Disarankan)
                UploadPhotoBox(
                    title = stringResource(R.string.identity_upload_selfie_title),
                    hint = stringResource(R.string.identity_upload_selfie_hint),
                    icon = Icons.Outlined.Face,
                    uri = uiState.selectedSelfieUri,
                    hasCompressedBytes = uiState.compressedSelfieBytes != null,
                    onPickPhoto = onPickSelfiePhoto
                )

                Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

                // 4. Catatan Edukasi Privasi & Enkripsi
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = TemuInputBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(TemuDimens.Spacing12),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = null,
                            tint = TemuBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing10))
                        Text(
                            text = stringResource(R.string.identity_privacy_note),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                            color = TemuTextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

                // 5. Tombol Kirim Pengajuan Dokumen
                val submitText = if (uiState.isUploading) {
                    stringResource(R.string.identity_btn_sending_docs)
                } else {
                    stringResource(R.string.identity_btn_send_docs)
                }

                TemuButton(
                    text = submitText,
                    onClick = onSubmit,
                    enabled = uiState.canSubmit,
                    isLoading = uiState.isUploading
                )
            }
        }
    }
}

/**
 * Komponen kotak pemilihan dan preview foto dokumen/selfie.
 */
@Composable
private fun UploadPhotoBox(
    title: String,
    hint: String,
    icon: ImageVector,
    uri: Uri?,
    hasCompressedBytes: Boolean,
    onPickPhoto: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onPickPhoto),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = TemuWhite),
        border = BorderStroke(
            1.dp,
            if (hasCompressedBytes) TemuSuccess else TemuBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(TemuDimens.Spacing14),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (hasCompressedBytes) TemuSuccessLight else TemuBlueLight),
                contentAlignment = Alignment.Center
            ) {
                if (uri != null && hasCompressedBytes) {
                    SubcomposeAsyncImage(
                        model = uri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (hasCompressedBytes) TemuSuccess else TemuBlue,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TemuTextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = hint,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                    color = TemuTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(TemuDimens.Spacing8))

            OutlinedButton(
                onClick = onPickPhoto,
                shape = TemuButtonShape,
                border = BorderStroke(TemuDimens.BorderThin, TemuBorder),
                modifier = Modifier.height(34.dp)
            ) {
                Text(
                    text = if (hasCompressedBytes) {
                        stringResource(R.string.identity_btn_change_photo)
                    } else {
                        stringResource(R.string.identity_btn_choose_photo)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = TemuBlue
                )
            }
        }
    }
}

/**
 * Dialog Bantuan & Edukasi Keamanan Dokumen Identitas.
 */
@Composable
private fun IdentityHelpDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Outlined.Shield,
                contentDescription = null,
                tint = TemuBlue,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = stringResource(R.string.identity_dialog_help_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Text(
                text = stringResource(R.string.identity_dialog_help_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = TemuTextSecondary,
                textAlign = TextAlign.Center
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.identity_dialog_help_close),
                    fontWeight = FontWeight.Bold,
                    color = TemuBlue
                )
            }
        },
        containerColor = TemuWhite,
        shape = TemuCardShape
    )
}

/**
 * Helper untuk menyamarkan nomor identitas (misal "3172••••0041").
 */
private fun maskIdentityNumber(raw: String): String {
    val clean = raw.trim()
    if (clean.length <= 6) return clean
    val prefix = clean.take(4)
    val suffix = clean.takeLast(4)
    return "$prefix••••$suffix"
}

/**
 * Helper untuk mengambil 1-2 huruf inisial nama.
 */
private fun getInitials(fullName: String): String {
    val parts = fullName.trim().split("\\s+".toRegex()).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "U"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts[0].first()}${parts[1].first()}".uppercase()
    }
}

// ==========================================
// PREVIEWS
// ==========================================

@Preview(name = "Layar 39: Akun Terverifikasi (Figma 39)", showBackground = true)
@Composable
private fun IdentityVerificationVerifiedPreview() {
    val sampleDetail = IdentityVerificationDetail(
        verification = IdentityVerification(
            id = "verif-123",
            userId = "user-1",
            docType = "ktp",
            docPath = "user-1/doc_sample.jpg",
            selfiePath = "user-1/selfie_sample.jpg",
            status = "approved",
            createdAt = "2026-01-14T08:00:00Z",
            reviewedAt = "2026-01-14T10:00:00Z"
        ),
        profile = Profile(
            id = "user-1",
            fullName = "Raihan Ardianto",
            isIdentityVerified = true
        ),
        userPrivate = UserPrivate(
            userId = "user-1",
            studentId = "3172021509980041"
        ),
        status = VerificationStatus.DIVERIFIKASI,
        docSignedUrl = null,
        selfieSignedUrl = null,
        validUntilDate = "14 Jan 2027",
        lastUpdatedDate = "14 Jan 2026"
    )

    TemuinTheme {
        IdentityVerificationContent(
            uiState = IdentityVerificationUiState(
                isLoading = false,
                detail = sampleDetail,
                selectedFilterDocType = "ktp"
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onBackClick = {},
            onRefresh = {},
            onRetry = {},
            onHelpClick = {},
            onSelectDocFilter = {},
            onOpenUploadSheet = {}
        )
    }
}

@Preview(name = "Layar 39: Menunggu Verifikasi", showBackground = true)
@Composable
private fun IdentityVerificationPendingPreview() {
    val sampleDetail = IdentityVerificationDetail(
        verification = IdentityVerification(
            id = "verif-124",
            userId = "user-1",
            docType = "ktm",
            docPath = "user-1/doc_sample.jpg",
            status = "pending",
            createdAt = "2026-11-15T12:00:00Z"
        ),
        profile = Profile(
            id = "user-1",
            fullName = "Budi Santoso",
            isIdentityVerified = false
        ),
        userPrivate = UserPrivate(
            userId = "user-1",
            studentId = "2006512345"
        ),
        status = VerificationStatus.MENUNGGU,
        docSignedUrl = null,
        selfieSignedUrl = null,
        validUntilDate = null,
        lastUpdatedDate = "15 Nov 2026"
    )

    TemuinTheme {
        IdentityVerificationContent(
            uiState = IdentityVerificationUiState(
                isLoading = false,
                detail = sampleDetail,
                selectedFilterDocType = "ktm"
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onBackClick = {},
            onRefresh = {},
            onRetry = {},
            onHelpClick = {},
            onSelectDocFilter = {},
            onOpenUploadSheet = {}
        )
    }
}

@Preview(name = "Layar 39: Verifikasi Ditolak", showBackground = true)
@Composable
private fun IdentityVerificationRejectedPreview() {
    val sampleDetail = IdentityVerificationDetail(
        verification = IdentityVerification(
            id = "verif-125",
            userId = "user-1",
            docType = "sim",
            docPath = "user-1/doc_sample.jpg",
            status = "rejected",
            rejectReason = "Foto SIM buram dan teks nomor SIM tidak terbaca jelas.",
            createdAt = "2026-11-10T09:00:00Z"
        ),
        profile = Profile(
            id = "user-1",
            fullName = "Siti Aisyah",
            isIdentityVerified = false
        ),
        userPrivate = UserPrivate(
            userId = "user-1",
            studentId = "2006123456"
        ),
        status = VerificationStatus.DITOLAK,
        docSignedUrl = null,
        selfieSignedUrl = null,
        validUntilDate = null,
        lastUpdatedDate = "10 Nov 2026"
    )

    TemuinTheme {
        IdentityVerificationContent(
            uiState = IdentityVerificationUiState(
                isLoading = false,
                detail = sampleDetail,
                selectedFilterDocType = "sim"
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onBackClick = {},
            onRefresh = {},
            onRetry = {},
            onHelpClick = {},
            onSelectDocFilter = {},
            onOpenUploadSheet = {}
        )
    }
}

@Preview(name = "Layar 39: Status Kosong / Belum Terverifikasi", showBackground = true)
@Composable
private fun IdentityVerificationEmptyPreview() {
    TemuinTheme {
        IdentityVerificationContent(
            uiState = IdentityVerificationUiState(
                isLoading = false,
                isEmpty = true
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onBackClick = {},
            onRefresh = {},
            onRetry = {},
            onHelpClick = {},
            onSelectDocFilter = {},
            onOpenUploadSheet = {}
        )
    }
}

@Preview(name = "Layar 39: Loading State", showBackground = true)
@Composable
private fun IdentityVerificationLoadingPreview() {
    TemuinTheme {
        IdentityVerificationContent(
            uiState = IdentityVerificationUiState(isLoading = true),
            snackbarHostState = remember { SnackbarHostState() },
            onBackClick = {},
            onRefresh = {},
            onRetry = {},
            onHelpClick = {},
            onSelectDocFilter = {},
            onOpenUploadSheet = {}
        )
    }
}

@Preview(name = "Layar 39: Error State", showBackground = true)
@Composable
private fun IdentityVerificationErrorPreview() {
    TemuinTheme {
        IdentityVerificationContent(
            uiState = IdentityVerificationUiState(
                isLoading = false,
                errorMessage = "Gagal memuat status verifikasi. Periksa koneksi internet Anda."
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onBackClick = {},
            onRefresh = {},
            onRetry = {},
            onHelpClick = {},
            onSelectDocFilter = {},
            onOpenUploadSheet = {}
        )
    }
}
