package id.temuin.app.ui.claim

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import id.temuin.app.R
import id.temuin.app.data.model.Report
import id.temuin.app.data.repository.ManageReportData
import id.temuin.app.ui.components.ErrorStateView
import id.temuin.app.ui.components.TemuButton
import id.temuin.app.ui.components.TemuTopBar
import id.temuin.app.ui.theme.TemuBadgeFoundText
import id.temuin.app.ui.theme.TemuBadgeLostBg
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBadgeShape
import id.temuin.app.ui.theme.TemuBannerIconShape
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBlueLight
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuCardShape
import id.temuin.app.ui.theme.TemuChipShape
import id.temuin.app.ui.theme.TemuDialogShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuDivider
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuInputShape
import id.temuin.app.ui.theme.TemuOrange
import id.temuin.app.ui.theme.TemuRequiredBadgeBg
import id.temuin.app.ui.theme.TemuScrimDark
import id.temuin.app.ui.theme.TemuSuccessLight
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme
import id.temuin.app.util.QrCodeGenerator

private const val MAX_MANAGE_DESC_LENGTH = 300
private const val MAX_MANAGE_PHOTOS = 3

@Composable
fun ManageReportScreen(
    modifier: Modifier = Modifier,
    viewModel: ManageReportViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    onViewClaims: (reportId: String) -> Unit = {},
    onOpenChat: ((reportId: String) -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    LaunchedEffect(uiState.cancelSuccess) {
        if (uiState.cancelSuccess) {
            Toast.makeText(context, R.string.manage_report_cancel_success, Toast.LENGTH_SHORT).show()
            onNavigateBack()
        }
    }

    ManageReportContent(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onRetry = viewModel::loadData,
        onCreateQrToken = viewModel::createHandoverToken,
        onViewClaims = { onViewClaims(uiState.reportId) },
        onCopyToken = { token ->
            clipboardManager.setText(AnnotatedString(token))
            Toast.makeText(context, R.string.manage_report_code_copied, Toast.LENGTH_SHORT).show()
        },
        onCancelClick = { viewModel.setCancelDialogVisible(true) },
        onOpenChat = onOpenChat,
        modifier = modifier
    )

    if (uiState.showCancelDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.setCancelDialogVisible(false) },
            title = { Text(text = stringResource(R.string.manage_report_cancel_dialog_title)) },
            text = { Text(text = stringResource(R.string.manage_report_cancel_dialog_desc)) },
            confirmButton = {
                TextButton(
                    onClick = viewModel::cancelReport,
                    enabled = !uiState.isCancelling
                ) {
                    Text(
                        text = stringResource(R.string.manage_report_cancel_dialog_confirm),
                        color = TemuBadgeLostText,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.setCancelDialogVisible(false) }) {
                    Text(text = stringResource(R.string.manage_report_cancel_dialog_dismiss))
                }
            },
            shape = TemuDialogShape,
            containerColor = TemuWhite
        )
    }
}

@Composable
fun ManageReportContent(
    uiState: ManageReportUiState,
    onNavigateBack: () -> Unit,
    onRetry: () -> Unit,
    onCreateQrToken: () -> Unit,
    onViewClaims: () -> Unit,
    onCopyToken: (String) -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenChat: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    var showHelpDialog by remember { mutableStateOf(false) }
    var showLockedDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TemuTopBar(
                title = stringResource(R.string.manage_report_topbar),
                onBackClick = onNavigateBack,
                actions = {
                    IconButton(onClick = { showHelpDialog = true }) {
                        Icon(
                            imageVector = Icons.Outlined.HelpOutline,
                            contentDescription = stringResource(R.string.cd_help),
                            tint = TemuTextPrimary
                        )
                    }
                }
            )
        },
        containerColor = TemuBgLight
    ) { innerPadding ->
        when {
            uiState.isLoading && uiState.data == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = TemuBlue)
                }
            }
            uiState.errorMessage != null && uiState.data == null -> {
                ErrorStateView(
                    message = uiState.errorMessage,
                    onRetry = onRetry,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
            uiState.data != null -> {
                val data = uiState.data
                val report = data.report
                val scrollState = rememberScrollState()

                val isTokenActive = uiState.qrToken != null && uiState.remainingSeconds > 0
                val isTokenExpired = (uiState.qrToken != null && uiState.remainingSeconds <= 0) ||
                    (uiState.qrToken == null && uiState.qrExpiresAt != null && uiState.remainingSeconds <= 0)

                val qrBitmap = remember(uiState.qrToken) {
                    uiState.qrToken?.let { QrCodeGenerator.generateQrBitmap(it) }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(scrollState)
                        .padding(horizontal = TemuDimens.ScreenHorizontalPadding)
                        .navigationBarsPadding(),
                    verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing16)
                ) {
                    Spacer(modifier = Modifier.height(TemuDimens.Spacing4))

                    // 1. Badge Siap Serah Terima
                    if (uiState.isProcessing) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = TemuInputShape,
                            colors = CardDefaults.cardColors(containerColor = TemuWhite),
                            elevation = CardDefaults.cardElevation(defaultElevation = TemuDimens.ElevationLow)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        horizontal = TemuDimens.Spacing14,
                                        vertical = TemuDimens.Spacing12
                                    ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(TemuDimens.DotSizeSmall)
                                        .background(TemuBadgeFoundText, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                                Text(
                                    text = stringResource(R.string.manage_report_ready_badge),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TemuBadgeFoundText
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                Text(
                                    text = stringResource(
                                        R.string.manage_report_id_format,
                                        report.id.take(4).uppercase()
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TemuTextSecondary,
                                    modifier = Modifier
                                        .clip(TemuBadgeShape)
                                        .background(TemuInputBg)
                                        .padding(
                                            horizontal = TemuDimens.Spacing8,
                                            vertical = TemuDimens.Spacing4
                                        )
                                )
                            }
                        }
                    }

                    // 2. Token QR Section
                    if (data.approvedClaim != null) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = TemuCardShape,
                            colors = CardDefaults.cardColors(containerColor = TemuWhite),
                            elevation = CardDefaults.cardElevation(defaultElevation = TemuDimens.ElevationLow)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(TemuDimens.Spacing16),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(TemuDimens.Spacing40)
                                            .clip(TemuBannerIconShape)
                                            .background(TemuInputBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.VerifiedUser,
                                            contentDescription = null,
                                            tint = TemuBlue,
                                            modifier = Modifier.size(TemuDimens.IconSizeMedium)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(TemuDimens.Spacing12))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = stringResource(R.string.manage_report_qr_section_title),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = TemuTextPrimary
                                        )
                                        Text(
                                            text = stringResource(R.string.manage_report_qr_section_sub),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TemuTextSecondary
                                        )
                                    }
                                    when {
                                        isTokenActive -> {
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
                                                    text = stringResource(R.string.manage_report_qr_badge_active),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TemuBadgeFoundText,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        isTokenExpired -> {
                                            Box(
                                                modifier = Modifier
                                                    .clip(TemuChipShape)
                                                    .background(TemuRequiredBadgeBg)
                                                    .padding(
                                                        horizontal = TemuDimens.Spacing10,
                                                        vertical = TemuDimens.Spacing4
                                                    )
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.manage_report_qr_expired_badge),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TemuBadgeLostText,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(TemuDimens.Spacing14))
                                HorizontalDivider(color = TemuDivider, thickness = TemuDimens.DividerThickness)
                                Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

                                when {
                                    isTokenActive && uiState.qrToken != null -> {
                                        // Bingkai luar garis putus-putus mencakup QR + bar token
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = TemuDimens.Spacing8)
                                                .drawBehind {
                                                    val strokePx = TemuDimens.BorderThin.toPx()
                                                    val dashPx = TemuDimens.DashedBorderDashLength.toPx()
                                                    val gapPx = TemuDimens.DashedBorderGapLength.toPx()
                                                    val radiusPx = TemuDimens.Spacing16.toPx()
                                                    drawRoundRect(
                                                        color = TemuBorder,
                                                        topLeft = Offset(strokePx / 2f, strokePx / 2f),
                                                        size = Size(size.width - strokePx, size.height - strokePx),
                                                        cornerRadius = CornerRadius(radiusPx, radiusPx),
                                                        style = Stroke(
                                                            width = strokePx,
                                                            pathEffect = PathEffect.dashPathEffect(
                                                                floatArrayOf(dashPx, gapPx),
                                                                0f
                                                            )
                                                        )
                                                    )
                                                }
                                                .padding(TemuDimens.Spacing16),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Box(
                                                modifier = Modifier.size(TemuDimens.QrCodeSize),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (qrBitmap != null) {
                                                    Image(
                                                        bitmap = qrBitmap,
                                                        contentDescription = stringResource(R.string.manage_report_cd_qr_code),
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                    // Logo tengah: lingkaran biru solid + ikon Verified putih
                                                    Box(
                                                        modifier = Modifier
                                                            .size(TemuDimens.QrCenterLogoSize)
                                                            .clip(CircleShape)
                                                            .background(TemuBlue)
                                                            .border(
                                                                width = TemuDimens.Spacing2,
                                                                color = TemuWhite,
                                                                shape = CircleShape
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Outlined.Verified,
                                                            contentDescription = null,
                                                            tint = TemuWhite,
                                                            modifier = Modifier.size(TemuDimens.IconSizeMedium)
                                                        )
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

                                            // Bar kode token + tombol salin di dalam bingkai dashed
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(TemuInputShape)
                                                    .background(TemuInputBg)
                                                    .clickable { onCopyToken(uiState.qrToken) }
                                                    .padding(
                                                        horizontal = TemuDimens.Spacing14,
                                                        vertical = TemuDimens.Spacing10
                                                    ),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = uiState.qrToken.take(16).uppercase(),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = TemuTextPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                                                Icon(
                                                    imageVector = Icons.Outlined.ContentCopy,
                                                    contentDescription = stringResource(R.string.manage_report_cd_copy_token),
                                                    tint = TemuBlue,
                                                    modifier = Modifier.size(TemuDimens.IconSizeSmall)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

                                        // Countdown pill
                                        val minutes = uiState.remainingSeconds / 60
                                        val seconds = uiState.remainingSeconds % 60
                                        Row(
                                            modifier = Modifier
                                                .clip(TemuChipShape)
                                                .background(TemuRequiredBadgeBg)
                                                .padding(
                                                    horizontal = TemuDimens.Spacing14,
                                                    vertical = TemuDimens.Spacing6
                                                ),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.AccessTime,
                                                contentDescription = null,
                                                tint = TemuBadgeLostText,
                                                modifier = Modifier.size(TemuDimens.IconSizeXSmall)
                                            )
                                            Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                                            Text(
                                                text = stringResource(R.string.manage_report_qr_expires_in, minutes, seconds),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TemuBadgeLostText,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    isTokenExpired -> {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
                                        ) {
                                            Text(
                                                text = stringResource(R.string.manage_report_qr_expired_desc),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TemuBadgeLostText,
                                                textAlign = TextAlign.Center
                                            )
                                            TemuButton(
                                                text = if (uiState.isCreatingToken) {
                                                    stringResource(R.string.manage_report_creating_qr)
                                                } else {
                                                    stringResource(R.string.manage_report_btn_recreate_qr)
                                                },
                                                onClick = onCreateQrToken,
                                                enabled = !uiState.isCreatingToken,
                                                isLoading = uiState.isCreatingToken
                                            )
                                        }
                                    }
                                    else -> {
                                        TemuButton(
                                            text = if (uiState.isCreatingToken) {
                                                stringResource(R.string.manage_report_creating_qr)
                                            } else {
                                                stringResource(R.string.manage_report_btn_create_qr)
                                            },
                                            onClick = onCreateQrToken,
                                            enabled = !uiState.isCreatingToken,
                                            isLoading = uiState.isCreatingToken
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(TemuDimens.Spacing14))
                                Text(
                                    text = stringResource(R.string.manage_report_qr_instructions),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TemuTextSecondary,
                                    textAlign = TextAlign.Center
                                )

                                if (onOpenChat != null) {
                                    Spacer(modifier = Modifier.height(TemuDimens.Spacing12))
                                    TemuButton(
                                        text = stringResource(R.string.chat_btn_open_chat),
                                        onClick = { onOpenChat(data.report.id) },
                                        containerColor = TemuWhite,
                                        contentColor = TemuBlue,
                                        border = BorderStroke(TemuDimens.BorderThin, TemuBlue),
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Outlined.ChatBubbleOutline,
                                                contentDescription = null,
                                                modifier = Modifier.size(TemuDimens.IconSizeMedium)
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // 3. Tombol Lihat Klaim Masuk
                    TemuButton(
                        text = stringResource(R.string.manage_report_btn_view_claims, data.incomingClaimsCount),
                        onClick = onViewClaims,
                        containerColor = TemuWhite,
                        contentColor = TemuBlue,
                        border = BorderStroke(TemuDimens.BorderThin, TemuBorder),
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(TemuDimens.IconSizeMedium)
                            )
                        }
                    )

                    // 4. Data Laporan Barang
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = TemuCardShape,
                        colors = CardDefaults.cardColors(containerColor = TemuWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = TemuDimens.ElevationLow)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(TemuDimens.Spacing16),
                            verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing14)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Description,
                                    contentDescription = null,
                                    tint = TemuBlue,
                                    modifier = Modifier.size(TemuDimens.IconSizeMedium)
                                )
                                Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                                Text(
                                    text = stringResource(R.string.manage_report_data_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TemuTextPrimary
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                if (uiState.isProcessing) {
                                    Text(
                                        text = stringResource(R.string.manage_report_status_verified),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Normal,
                                        color = TemuTextMuted
                                    )
                                }
                            }

                            HorizontalDivider(color = TemuDivider, thickness = TemuDimens.DividerThickness)

                            // Judul Barang
                            Column(verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing6)) {
                                Text(
                                    text = stringResource(R.string.manage_report_item_title_label),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TemuTextPrimary
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(TemuDimens.BorderThin, TemuBorder, TemuInputShape)
                                        .padding(TemuDimens.Spacing14)
                                ) {
                                    Text(
                                        text = report.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TemuTextPrimary
                                    )
                                }
                            }

                            // Kategori
                            Column(verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing6)) {
                                Text(
                                    text = stringResource(R.string.manage_report_category_label),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TemuTextPrimary
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(TemuDimens.BorderThin, TemuBorder, TemuInputShape)
                                        .padding(TemuDimens.Spacing14)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = data.category?.name
                                                ?: stringResource(R.string.detail_category_default),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TemuTextPrimary
                                        )
                                        Spacer(modifier = Modifier.weight(1f))
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowDown,
                                            contentDescription = null,
                                            modifier = Modifier.size(TemuDimens.IconSizeMedium),
                                            tint = TemuTextSecondary
                                        )
                                    }
                                }
                            }

                            // Deskripsi Detail + counter
                            val descriptionText = report.description.orEmpty()
                            Column(verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing6)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.manage_report_desc_label),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TemuTextPrimary
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.claim_char_counter,
                                            descriptionText.length,
                                            MAX_MANAGE_DESC_LENGTH
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Normal,
                                        color = TemuTextMuted
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(TemuDimens.BorderThin, TemuBorder, TemuInputShape)
                                        .padding(TemuDimens.Spacing14)
                                ) {
                                    Text(
                                        text = descriptionText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TemuTextPrimary
                                    )
                                }
                            }

                            // Foto Barang (maks 3 foto, label Utama + tombol x + slot dashed Tambah)
                            Column(verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.manage_report_photos_label),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TemuTextPrimary
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.manage_report_photos_count,
                                            data.photoUrls.size,
                                            MAX_MANAGE_PHOTOS
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Normal,
                                        color = TemuTextMuted
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)
                                ) {
                                    data.photoUrls.take(MAX_MANAGE_PHOTOS).forEachIndexed { index, url ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .clip(TemuInputShape)
                                                .background(TemuInputBg)
                                        ) {
                                            AsyncImage(
                                                model = url,
                                                contentDescription = stringResource(R.string.cd_report_photo),
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(TemuDimens.Spacing6)
                                                    .size(TemuDimens.Spacing20)
                                                    .clip(CircleShape)
                                                    .background(TemuScrimDark)
                                                    .clickable {
                                                        Toast.makeText(
                                                            context,
                                                            R.string.feature_coming_soon,
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = stringResource(
                                                        R.string.report_photo_delete_cd,
                                                        index + 1
                                                    ),
                                                    tint = TemuWhite,
                                                    modifier = Modifier.size(TemuDimens.Spacing12)
                                                )
                                            }
                                            if (index == 0) {
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.BottomStart)
                                                        .padding(TemuDimens.Spacing6)
                                                        .clip(TemuBadgeShape)
                                                        .background(TemuScrimDark)
                                                        .padding(
                                                            horizontal = TemuDimens.Spacing6,
                                                            vertical = TemuDimens.Spacing2
                                                        )
                                                ) {
                                                    Text(
                                                        text = stringResource(R.string.manage_report_photo_primary),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = TemuWhite
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    if (data.photoUrls.size < MAX_MANAGE_PHOTOS) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .clip(TemuInputShape)
                                                .background(TemuInputBg)
                                                .drawBehind {
                                                    val strokePx = TemuDimens.BorderThin.toPx()
                                                    val dashPx = TemuDimens.DashedBorderDashLength.toPx()
                                                    val gapPx = TemuDimens.DashedBorderGapLength.toPx()
                                                    val radiusPx = TemuDimens.Spacing12.toPx()
                                                    drawRoundRect(
                                                        color = TemuBorder,
                                                        topLeft = Offset(strokePx / 2f, strokePx / 2f),
                                                        size = Size(size.width - strokePx, size.height - strokePx),
                                                        cornerRadius = CornerRadius(radiusPx, radiusPx),
                                                        style = Stroke(
                                                            width = strokePx,
                                                            pathEffect = PathEffect.dashPathEffect(
                                                                floatArrayOf(dashPx, gapPx),
                                                                0f
                                                            )
                                                        )
                                                    )
                                                }
                                                .clickable {
                                                    Toast.makeText(
                                                        context,
                                                        R.string.feature_coming_soon,
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing4)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.AddAPhoto,
                                                    contentDescription = null,
                                                    tint = TemuBlue,
                                                    modifier = Modifier.size(TemuDimens.IconSizeMedium)
                                                )
                                                Text(
                                                    text = stringResource(R.string.manage_report_photo_add),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = TemuBlue
                                                )
                                            }
                                        }
                                    }

                                    val remainingEmptySlots = (MAX_MANAGE_PHOTOS - data.photoUrls.size - 1).coerceAtLeast(0)
                                    repeat(remainingEmptySlots) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }

                            // Lokasi Terakhir Dilihat + tombol "Ubah" terpisah di kanan
                            Column(verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing6)) {
                                Text(
                                    text = stringResource(R.string.manage_report_location_label),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TemuTextPrimary
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .border(TemuDimens.BorderThin, TemuBorder, TemuInputShape)
                                            .padding(TemuDimens.Spacing12),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Place,
                                            contentDescription = null,
                                            modifier = Modifier.size(TemuDimens.IconSizeMedium),
                                            tint = TemuOrange
                                        )
                                        Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                                        Text(
                                            text = report.locationName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TemuTextPrimary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row(
                                        modifier = Modifier
                                            .clip(TemuInputShape)
                                            .background(TemuBlueLight)
                                            .clickable {
                                                Toast.makeText(
                                                    context,
                                                    R.string.feature_coming_soon,
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                            .padding(
                                                horizontal = TemuDimens.Spacing14,
                                                vertical = TemuDimens.Spacing14
                                            ),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing4)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Map,
                                            contentDescription = null,
                                            tint = TemuBlue,
                                            modifier = Modifier.size(TemuDimens.IconSizeSmall)
                                        )
                                        Text(
                                            text = stringResource(R.string.manage_report_btn_change_location),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TemuBlue,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 5. Banner Pertanyaan Keamanan Terkunci
                    if (uiState.isProcessing) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(TemuInputShape)
                                .background(TemuInputBg)
                                .border(TemuDimens.BorderThin, TemuBorder, TemuInputShape)
                                .clickable { showLockedDialog = true }
                                .padding(
                                    horizontal = TemuDimens.Spacing14,
                                    vertical = TemuDimens.Spacing12
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = TemuOrange,
                                modifier = Modifier.size(TemuDimens.IconSizeMedium)
                            )
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing10))
                            Text(
                                text = stringResource(R.string.manage_report_questions_locked),
                                style = MaterialTheme.typography.labelMedium,
                                color = TemuTextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                            Icon(
                                imageVector = Icons.Outlined.HelpOutline,
                                contentDescription = stringResource(R.string.cd_help),
                                tint = TemuTextSecondary,
                                modifier = Modifier.size(TemuDimens.IconSizeMedium)
                            )
                        }
                    }

                    // 6. Action Buttons (Simpan nonaktif pada mode read-only)
                    TemuButton(
                        text = stringResource(R.string.manage_report_btn_save),
                        onClick = {},
                        enabled = false,
                        isLoading = uiState.isSaving,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Save,
                                contentDescription = null,
                                modifier = Modifier.size(TemuDimens.IconSizeMedium)
                            )
                        }
                    )

                    TemuButton(
                        text = stringResource(R.string.manage_report_btn_cancel_report),
                        onClick = onCancelClick,
                        enabled = !uiState.isCancelling,
                        isLoading = uiState.isCancelling,
                        containerColor = TemuBadgeLostBg,
                        contentColor = TemuBadgeLostText,
                        border = BorderStroke(TemuDimens.BorderThin, TemuBorder),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Archive,
                                contentDescription = null,
                                modifier = Modifier.size(TemuDimens.IconSizeMedium),
                                tint = TemuBadgeLostText
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing24))
                }
            }
        }
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text(text = stringResource(R.string.manage_report_help_dialog_title)) },
            text = { Text(text = stringResource(R.string.manage_report_help_dialog_desc)) },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text(
                        text = stringResource(R.string.btn_ok),
                        color = TemuBlue,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            shape = TemuDialogShape,
            containerColor = TemuWhite
        )
    }

    if (showLockedDialog) {
        AlertDialog(
            onDismissRequest = { showLockedDialog = false },
            title = { Text(text = stringResource(R.string.manage_report_locked_dialog_title)) },
            text = { Text(text = stringResource(R.string.manage_report_locked_dialog_desc)) },
            confirmButton = {
                TextButton(onClick = { showLockedDialog = false }) {
                    Text(
                        text = stringResource(R.string.btn_ok),
                        color = TemuBlue,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            shape = TemuDialogShape,
            containerColor = TemuWhite
        )
    }
}

@Preview(name = "ManageReportScreen - Preview", showBackground = true)
@Composable
private fun ManageReportScreenPreview() {
    TemuinTheme {
        ManageReportContent(
            uiState = ManageReportUiState(
                data = ManageReportData(
                    report = Report(
                        id = "9842-report",
                        reporterId = "u-1",
                        type = "found",
                        categoryId = 3,
                        title = "Dompet Kulit Cokelat Braun Buffel",
                        locationName = "Kantin Gedung B, Lt. 1, Kampus Depok",
                        description = "Warna cokelat tua dengan goresan kecil di sudut kanan. Berisi kartu perpustakaan dan foto kecil.",
                        eventAt = "2026-11-13T10:00:00Z",
                        status = "processing",
                        createdAt = "2026-11-13T10:00:00Z",
                        updatedAt = "2026-11-13T10:00:00Z"
                    ),
                    category = id.temuin.app.data.model.Category(3, "dompet", "Dompet & Tas", "wallet", 3),
                    photos = emptyList(),
                    photoUrls = listOf("photo-1", "photo-2"),
                    approvedClaim = id.temuin.app.data.model.Claim("c-1", "r-1", "u-2", status = "approved", createdAt = "", updatedAt = ""),
                    approvedClaimant = null,
                    handover = null,
                    incomingClaimsCount = 3
                ),
                qrToken = "TMU-8821-KLM",
                remainingSeconds = 386
            ),
            onNavigateBack = {},
            onRetry = {},
            onCreateQrToken = {},
            onViewClaims = {},
            onCopyToken = {},
            onCancelClick = {}
        )
    }
}
