package id.temuin.app.ui.claim

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.GppGood
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import id.temuin.app.R
import id.temuin.app.data.model.Claim
import id.temuin.app.data.model.Report
import id.temuin.app.data.repository.ClaimDetail
import id.temuin.app.ui.components.ErrorStateView
import id.temuin.app.ui.components.StatusBadge
import id.temuin.app.ui.components.StatusBadgeVariant
import id.temuin.app.ui.components.TemuButton
import id.temuin.app.ui.components.TemuTopBar
import id.temuin.app.ui.theme.TemuBadgeFoundText
import id.temuin.app.ui.theme.TemuBadgeLostBg
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuCardShape
import id.temuin.app.ui.theme.TemuChipShape
import id.temuin.app.ui.theme.TemuDialogShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuInputShape
import id.temuin.app.ui.theme.TemuReputationBg
import id.temuin.app.ui.theme.TemuSuccess
import id.temuin.app.ui.theme.TemuSuccessLight
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme
import id.temuin.app.util.TimeUtils

@Composable
fun ClaimStatusScreen(
    modifier: Modifier = Modifier,
    viewModel: ClaimStatusViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    onScanQr: (claimId: String) -> Unit = {},
    onOpenChat: ((reportId: String) -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ClaimStatusContent(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onRetry = viewModel::loadClaim,
        onScanQrClick = { onScanQr(uiState.claimId) },
        onCancelClick = { viewModel.setCancelDialogVisible(true) },
        onOpenChat = onOpenChat,
        modifier = modifier
    )

    if (uiState.showCancelDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.setCancelDialogVisible(false) },
            title = { Text(text = stringResource(R.string.claim_cancel_dialog_title)) },
            text = { Text(text = stringResource(R.string.claim_cancel_dialog_desc)) },
            confirmButton = {
                TextButton(
                    onClick = viewModel::cancelClaim,
                    enabled = !uiState.isCancelling
                ) {
                    Text(
                        text = stringResource(R.string.claim_cancel_dialog_confirm),
                        color = TemuBadgeLostText,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.setCancelDialogVisible(false) }) {
                    Text(text = stringResource(R.string.claim_cancel_dialog_dismiss))
                }
            },
            shape = TemuDialogShape,
            containerColor = TemuWhite
        )
    }
}

@Composable
fun ClaimStatusContent(
    uiState: ClaimStatusUiState,
    onNavigateBack: () -> Unit,
    onRetry: () -> Unit,
    onScanQrClick: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenChat: ((String) -> Unit)? = null
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TemuTopBar(
                title = stringResource(R.string.claim_status_topbar),
                onBackClick = onNavigateBack
            )
        },
        containerColor = TemuBgLight
    ) { innerPadding ->
        when {
            uiState.isLoading && uiState.claimDetail == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = TemuBlue)
                }
            }
            uiState.errorMessage != null && uiState.claimDetail == null -> {
                ErrorStateView(
                    message = uiState.errorMessage,
                    onRetry = onRetry,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
            uiState.claimDetail != null -> {
                val detail = uiState.claimDetail
                val claim = detail.claim
                val report = detail.report
                val scrollState = rememberScrollState()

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

                    // 1. Ringkasan Barang & Status Chip
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = TemuCardShape,
                        colors = CardDefaults.cardColors(containerColor = TemuWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = TemuDimens.ElevationLow)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(TemuDimens.Spacing12),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(TemuDimens.ClaimThumbSize)
                                    .clip(TemuInputShape)
                                    .background(TemuInputBg),
                                contentAlignment = Alignment.Center
                            ) {
                                if (detail.primaryPhotoUrl != null) {
                                    AsyncImage(
                                        model = detail.primaryPhotoUrl,
                                        contentDescription = stringResource(R.string.cd_report_photo),
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

                            Column(modifier = Modifier.weight(1f)) {
                                val statusVariant = when (claim.status) {
                                    "pending" -> StatusBadgeVariant.MENUNGGU_VERIFIKASI
                                    "approved" -> StatusBadgeVariant.DIPROSES
                                    "completed" -> StatusBadgeVariant.SELESAI
                                    "rejected", "cancelled" -> StatusBadgeVariant.HILANG
                                    else -> StatusBadgeVariant.MENUNGGU_VERIFIKASI
                                }

                                val customText = when (claim.status) {
                                    "rejected" -> stringResource(R.string.claim_status_rejected)
                                    "cancelled" -> stringResource(R.string.claim_status_cancelled)
                                    "approved" -> stringResource(R.string.claim_status_approved)
                                    else -> null
                                }

                                val badgeLeadingIcon = when (claim.status) {
                                    "pending" -> Icons.Outlined.Schedule
                                    else -> null
                                }

                                StatusBadge(
                                    variant = statusVariant,
                                    customText = customText,
                                    leadingIcon = badgeLeadingIcon
                                )
                                Spacer(modifier = Modifier.height(TemuDimens.Spacing6))
                                Text(
                                    text = report.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TemuTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(TemuDimens.Spacing4))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.Place,
                                        contentDescription = null,
                                        tint = TemuTextMuted,
                                        modifier = Modifier.size(TemuDimens.IconSizeXSmall)
                                    )
                                    Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                                    Text(
                                        text = report.locationName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TemuTextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // 2. Stepper Timeline "Proses Verifikasi Kepemilikan"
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.TrendingUp,
                                    contentDescription = null,
                                    tint = TemuBlue,
                                    modifier = Modifier.size(TemuDimens.IconSizeMedium)
                                )
                                Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                                Text(
                                    text = stringResource(R.string.claim_status_stepper_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TemuTextPrimary
                                )
                            }

                            Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

                            // Step 1: Klaim Dikirim
                            StepperItem(
                                stepNumber = 1,
                                title = stringResource(R.string.claim_step_submitted_title),
                                description = stringResource(R.string.claim_step_submitted_desc),
                                timestamp = TimeUtils.formatTimeOnly(claim.createdAt),
                                isCompleted = true,
                                isLast = false
                            )

                            // Step 2: Ditinjau Penemu
                            val step2Active = claim.status == "pending"
                            val step2Completed = claim.status != "pending" && claim.status != "cancelled"
                            StepperItem(
                                stepNumber = 2,
                                title = stringResource(R.string.claim_step_reviewing_title),
                                description = stringResource(R.string.claim_step_reviewing_desc),
                                isCompleted = step2Completed,
                                isActive = step2Active,
                                badgeText = if (step2Active) stringResource(R.string.claim_step_reviewing_badge) else null,
                                isLast = false
                            )

                            // Step 3: Klaim Disetujui / Ditolak / Dibatalkan
                            when (claim.status) {
                                "rejected" -> {
                                    val fallbackReason = stringResource(R.string.claim_rejection_reason_fallback)
                                    StepperItem(
                                        stepNumber = 3,
                                        title = stringResource(R.string.claim_step_rejected_title),
                                        description = stringResource(
                                            R.string.claim_step_rejected_desc,
                                            claim.rejectionReason?.takeIf { it.isNotBlank() } ?: fallbackReason
                                        ),
                                        isCompleted = false,
                                        isError = true,
                                        isLast = true
                                    )
                                }
                                "cancelled" -> {
                                    StepperItem(
                                        stepNumber = 3,
                                        title = stringResource(R.string.claim_step_cancelled_title),
                                        description = stringResource(R.string.claim_step_cancelled_desc),
                                        isCompleted = false,
                                        isError = true,
                                        isLast = true
                                    )
                                }
                                else -> {
                                    val step3Completed = claim.status == "approved" || claim.status == "completed"
                                    val step4Active = claim.status == "approved"
                                    StepperItem(
                                        stepNumber = 3,
                                        title = stringResource(R.string.claim_step_approved_title),
                                        description = stringResource(R.string.claim_step_approved_desc),
                                        isCompleted = step3Completed,
                                        isLast = false
                                    )

                                    // Step 4: Serah Terima & Selesai
                                    StepperItem(
                                        stepNumber = 4,
                                        title = stringResource(R.string.claim_step_handover_title),
                                        description = stringResource(R.string.claim_step_handover_desc),
                                        isCompleted = claim.status == "completed",
                                        isActive = step4Active,
                                        isLast = true
                                    )
                                }
                            }
                        }
                    }

                    // 3. Card QA "Jawaban & Bukti Saya"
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
                            verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.GppGood,
                                        contentDescription = null,
                                        tint = TemuTextSecondary,
                                        modifier = Modifier.size(TemuDimens.IconSizeMedium)
                                    )
                                    Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                                    Text(
                                        text = stringResource(R.string.claim_qa_title),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = TemuTextPrimary
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.claim_qa_badge_confidential),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Normal,
                                    color = TemuTextMuted
                                )
                            }

                            // Render QA Pairs
                            detail.questions.forEach { q ->
                                val answer = detail.answers.find { it.questionId == q.id }?.answer.orEmpty()
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(TemuInputShape)
                                        .background(TemuInputBg)
                                        .padding(TemuDimens.Spacing14)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing4)) {
                                        Text(
                                            text = stringResource(R.string.claim_qa_question_label),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Normal,
                                            color = TemuTextSecondary
                                        )
                                        Text(
                                            text = "\"${q.question}\"",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = TemuTextPrimary
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(TemuInputShape)
                                        .background(TemuInputBg)
                                        .padding(TemuDimens.Spacing14)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing4)) {
                                        Text(
                                            text = stringResource(R.string.claim_qa_answer_label),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Normal,
                                            color = TemuTextSecondary
                                        )
                                        Text(
                                            text = "\"$answer\"",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = TemuTextPrimary
                                        )
                                    }
                                }
                            }

                            // Evidence (tanpa border baris, badge centang hijau di pojok kanan bawah thumbnail)
                            if (detail.evidenceUrls.isNotEmpty()) {
                                Text(
                                    text = stringResource(R.string.claim_qa_evidence_label),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Normal,
                                    color = TemuTextSecondary
                                )
                                detail.evidenceUrls.forEachIndexed { index, url ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier.size(TemuDimens.ClaimThumbSmallSize)
                                        ) {
                                            AsyncImage(
                                                model = url,
                                                contentDescription = stringResource(R.string.claim_qa_evidence_label),
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(TemuInputShape)
                                                    .background(TemuInputBg),
                                                contentScale = ContentScale.Crop
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .padding(TemuDimens.Spacing2)
                                                    .size(TemuDimens.IconSizeMedium)
                                                    .clip(CircleShape)
                                                    .background(TemuBadgeFoundText),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = TemuWhite,
                                                    modifier = Modifier.size(TemuDimens.Spacing12)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(TemuDimens.Spacing12))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = stringResource(R.string.claim_evidence_filename_format, index + 1),
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = TemuTextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(TemuDimens.Spacing2))
                                            Text(
                                                text = stringResource(R.string.claim_evidence_uploaded_badge),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TemuTextMuted
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4. Action Buttons
                    if (claim.status == "approved") {
                        TemuButton(
                            text = stringResource(R.string.claim_btn_scan_qr),
                            onClick = onScanQrClick,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.QrCodeScanner,
                                    contentDescription = null,
                                    modifier = Modifier.size(TemuDimens.IconSizeMedium)
                                )
                            }
                        )
                    }

                    if ((claim.status == "approved" || claim.status == "completed") && onOpenChat != null) {
                        TemuButton(
                            text = stringResource(R.string.chat_btn_open_chat),
                            onClick = { onOpenChat(claim.reportId) },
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

                    if (uiState.canCancel) {
                        TemuButton(
                            text = stringResource(R.string.claim_btn_cancel),
                            onClick = onCancelClick,
                            enabled = !uiState.isCancelling,
                            isLoading = uiState.isCancelling,
                            containerColor = TemuWhite,
                            contentColor = TemuBadgeLostText,
                            border = BorderStroke(TemuDimens.BorderFocused, TemuBadgeLostText),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Cancel,
                                    contentDescription = null,
                                    modifier = Modifier.size(TemuDimens.IconSizeMedium),
                                    tint = TemuBadgeLostText
                                )
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing24))
                }
            }
        }
    }
}

@Composable
private fun StepperItem(
    stepNumber: Int,
    title: String,
    description: String,
    timestamp: String? = null,
    isCompleted: Boolean = false,
    isActive: Boolean = false,
    isError: Boolean = false,
    isLast: Boolean = false,
    badgeText: String? = null
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(TemuDimens.StepperCircleSize)
                    .background(
                        color = when {
                            isError -> TemuBadgeLostBg
                            isCompleted -> TemuSuccessLight
                            isActive -> TemuBlue
                            else -> TemuInputBg
                        },
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isCompleted -> {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = TemuBadgeFoundText,
                            modifier = Modifier.size(TemuDimens.IconSizeSmall)
                        )
                    }
                    isError -> {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null,
                            tint = TemuBadgeLostText,
                            modifier = Modifier.size(TemuDimens.IconSizeSmall)
                        )
                    }
                    isActive -> {
                        Icon(
                            imageVector = Icons.Outlined.HourglassEmpty,
                            contentDescription = null,
                            tint = TemuWhite,
                            modifier = Modifier.size(TemuDimens.IconSizeSmall)
                        )
                    }
                    else -> {
                        Text(
                            text = stepNumber.toString(),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = TemuTextSecondary
                        )
                    }
                }
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(TemuDimens.StepperLineWidth)
                        .height(TemuDimens.StepperLineHeight)
                        .background(if (isCompleted) TemuBadgeFoundText else TemuBorder)
                )
            }
        }

        Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        isError -> TemuBadgeLostText
                        isActive -> TemuBlue
                        isCompleted -> TemuTextPrimary
                        else -> TemuTextSecondary
                    }
                )
                if (timestamp != null) {
                    Text(
                        text = timestamp,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Normal,
                        color = TemuTextMuted
                    )
                }
                if (badgeText != null) {
                    Box(
                        modifier = Modifier
                            .clip(TemuChipShape)
                            .background(TemuReputationBg)
                            .padding(
                                horizontal = TemuDimens.Spacing10,
                                vertical = TemuDimens.Spacing2
                            )
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = TemuBlue,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(TemuDimens.Spacing4))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = if (isCompleted || isActive || isError) TemuTextSecondary else TemuTextMuted
            )
            if (!isLast) {
                Spacer(modifier = Modifier.height(TemuDimens.Spacing16))
            }
        }
    }
}

@Preview(name = "ClaimStatusScreen - Preview", showBackground = true)
@Composable
private fun ClaimStatusScreenPreview() {
    TemuinTheme {
        ClaimStatusContent(
            uiState = ClaimStatusUiState(
                claimDetail = ClaimDetail(
                    claim = Claim(
                        id = "c-1",
                        reportId = "r-1",
                        claimantId = "u-1",
                        status = "pending",
                        createdAt = "2026-11-13T09:15:00Z",
                        updatedAt = "2026-11-13T09:15:00Z"
                    ),
                    report = Report(
                        id = "r-1",
                        reporterId = "u-2",
                        type = "found",
                        categoryId = 3,
                        title = "Dompet Kulit Cokelat",
                        locationName = "Kantin Gedung B, Lt. 1",
                        eventAt = "2026-11-13T09:00:00Z",
                        status = "active",
                        createdAt = "2026-11-13T09:00:00Z",
                        updatedAt = "2026-11-13T09:00:00Z"
                    ),
                    category = null,
                    primaryPhotoUrl = null,
                    claimant = null,
                    reporter = null,
                    questions = listOf(
                        id.temuin.app.data.model.ReportQuestion("q-1", "r-1", "Apa isi kompartemen tersembunyi dompet?", 0)
                    ),
                    answers = listOf(
                        id.temuin.app.data.model.ClaimAnswer("c-1", "q-1", "Ada foto polaroid kecil dan kartu member perpustakaan atas nama Siti.")
                    ),
                    evidence = emptyList(),
                    evidenceUrls = listOf("preview-evidence"),
                    handover = null
                )
            ),
            onNavigateBack = {},
            onRetry = {},
            onScanQrClick = {},
            onCancelClick = {}
        )
    }
}
