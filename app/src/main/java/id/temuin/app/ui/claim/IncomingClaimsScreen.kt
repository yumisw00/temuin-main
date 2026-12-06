package id.temuin.app.ui.claim

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Place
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import coil.compose.AsyncImage
import id.temuin.app.R
import id.temuin.app.data.model.Claim
import id.temuin.app.data.model.Profile
import id.temuin.app.data.model.Report
import id.temuin.app.data.repository.IncomingClaim
import id.temuin.app.ui.components.EmptyStateView
import id.temuin.app.ui.components.ErrorStateView
import id.temuin.app.ui.components.TemuButton
import id.temuin.app.ui.components.TemuTextField
import id.temuin.app.ui.components.TemuTopBar
import id.temuin.app.ui.theme.TemuBadgeFoundText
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
import id.temuin.app.ui.theme.TemuOrange
import id.temuin.app.ui.theme.TemuReputationBg
import id.temuin.app.ui.theme.TemuRequiredBadgeBg
import id.temuin.app.ui.theme.TemuSuccessLight
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme
import id.temuin.app.util.TimeUtils

@Composable
fun IncomingClaimsScreen(
    modifier: Modifier = Modifier,
    viewModel: IncomingClaimsViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateToChatRoom: ((conversationId: String) -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var previewEvidenceUrls by remember { mutableStateOf<List<String>?>(null) }

    LaunchedEffect(uiState.actionSuccessMessage) {
        uiState.actionSuccessMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(uiState.approvedConversationId) {
        uiState.approvedConversationId?.let { convId ->
            onNavigateToChatRoom?.invoke(convId)
        }
    }

    IncomingClaimsContent(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onRetry = viewModel::loadData,
        onApproveClick = viewModel::showApproveDialog,
        onRejectClick = viewModel::showRejectDialog,
        onPreviewEvidence = { urls -> previewEvidenceUrls = urls },
        modifier = modifier
    )

    // Dialog Pratinjau Foto Bukti Pengklaim
    previewEvidenceUrls?.let { urls ->
        AlertDialog(
            onDismissRequest = { previewEvidenceUrls = null },
            title = {
                Text(
                    text = stringResource(R.string.incoming_claims_evidence_dialog_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TemuTextPrimary
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
                ) {
                    urls.forEach { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = stringResource(R.string.incoming_claims_cd_evidence_photo),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(TemuDimens.EvidencePreviewImageHeight)
                                .clip(TemuInputShape)
                                .background(TemuInputBg),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { previewEvidenceUrls = null }) {
                    Text(
                        text = stringResource(R.string.btn_close),
                        color = TemuBlue,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            shape = TemuDialogShape,
            containerColor = TemuWhite
        )
    }

    // Approve Dialog
    uiState.showApproveDialogFor?.let { claimItem ->
        AlertDialog(
            onDismissRequest = { viewModel.showApproveDialog(null) },
            title = { Text(text = stringResource(R.string.incoming_claims_dialog_approve_title)) },
            text = { Text(text = stringResource(R.string.incoming_claims_dialog_approve_desc)) },
            confirmButton = {
                TextButton(onClick = { viewModel.approveClaim(claimItem.claim.id) }) {
                    Text(
                        text = stringResource(R.string.incoming_claims_dialog_approve_confirm),
                        color = TemuBlue,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.showApproveDialog(null) }) {
                    Text(text = stringResource(R.string.incoming_claims_dialog_cancel))
                }
            },
            shape = TemuDialogShape,
            containerColor = TemuWhite
        )
    }

    // Reject Dialog
    uiState.showRejectDialogFor?.let { claimItem ->
        AlertDialog(
            onDismissRequest = { viewModel.showRejectDialog(null) },
            title = { Text(text = stringResource(R.string.incoming_claims_dialog_reject_title)) },
            text = {
                Column {
                    Text(text = stringResource(R.string.incoming_claims_dialog_reject_desc))
                    Spacer(modifier = Modifier.height(TemuDimens.Spacing12))
                    TemuTextField(
                        value = uiState.rejectionReason,
                        onValueChange = viewModel::onRejectionReasonChanged,
                        placeholder = stringResource(R.string.incoming_claims_dialog_reject_reason_placeholder),
                        singleLine = false
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.rejectClaim(claimItem.claim.id) }) {
                    Text(
                        text = stringResource(R.string.incoming_claims_dialog_reject_confirm),
                        color = TemuBadgeLostText,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.showRejectDialog(null) }) {
                    Text(text = stringResource(R.string.incoming_claims_dialog_cancel))
                }
            },
            shape = TemuDialogShape,
            containerColor = TemuWhite
        )
    }
}

@Composable
fun IncomingClaimsContent(
    uiState: IncomingClaimsUiState,
    onNavigateBack: () -> Unit,
    onRetry: () -> Unit,
    onApproveClick: (IncomingClaim) -> Unit,
    onRejectClick: (IncomingClaim) -> Unit,
    modifier: Modifier = Modifier,
    onPreviewEvidence: (List<String>) -> Unit = {}
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TemuTopBar(
                title = stringResource(R.string.incoming_claims_topbar),
                onBackClick = onNavigateBack
            )
        },
        containerColor = TemuBgLight
    ) { innerPadding ->
        when {
            uiState.isLoading && uiState.claims.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = TemuBlue)
                }
            }
            uiState.errorMessage != null && uiState.claims.isEmpty() -> {
                ErrorStateView(
                    message = uiState.errorMessage,
                    onRetry = onRetry,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(
                        horizontal = TemuDimens.ScreenHorizontalPadding,
                        vertical = TemuDimens.Spacing16
                    ),
                    verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing16)
                ) {
                    // 1. Report Summary Header
                    item {
                        uiState.report?.let { report ->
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
                                            .size(TemuDimens.ClaimThumbSmallSize)
                                            .clip(TemuInputShape)
                                            .background(TemuInputBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (uiState.reportPrimaryPhotoUrl != null) {
                                            AsyncImage(
                                                model = uiState.reportPrimaryPhotoUrl,
                                                contentDescription = stringResource(R.string.cd_report_photo),
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Outlined.Description,
                                                contentDescription = null,
                                                tint = TemuTextMuted,
                                                modifier = Modifier.size(TemuDimens.IconSizeLarge)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(TemuDimens.Spacing12))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = report.title,
                                            style = MaterialTheme.typography.titleSmall,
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
                                                tint = TemuBlue,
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
                                    Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                                    Box(
                                        modifier = Modifier
                                            .clip(TemuChipShape)
                                            .background(TemuReputationBg)
                                            .padding(
                                                horizontal = TemuDimens.Spacing10,
                                                vertical = TemuDimens.Spacing4
                                            )
                                    ) {
                                        Text(
                                            text = stringResource(R.string.incoming_claims_count_badge, uiState.claims.size),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TemuBlue,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 2. Banner Info (dengan border tipis)
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(TemuInputShape)
                                .background(TemuInputBg)
                                .border(TemuDimens.BorderThin, TemuBorder, TemuInputShape)
                                .padding(TemuDimens.Spacing12),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = null,
                                tint = TemuOrange,
                                modifier = Modifier.size(TemuDimens.IconSizeMedium)
                            )
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing12))
                            Text(
                                text = stringResource(R.string.incoming_claims_banner),
                                style = MaterialTheme.typography.bodySmall,
                                color = TemuTextSecondary
                            )
                        }
                    }

                    // 3. List Title
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = stringResource(R.string.incoming_claims_list_header),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TemuTextPrimary
                                )
                                Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                                Box(
                                    modifier = Modifier
                                        .size(TemuDimens.IconSizeLarge)
                                        .background(TemuBlue, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = uiState.claims.size.toString(),
                                        color = TemuWhite,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = stringResource(R.string.incoming_claims_sort_label),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Normal,
                                color = TemuTextMuted
                            )
                        }
                    }

                    // 4. Empty State
                    if (uiState.claims.isEmpty() && !uiState.isLoading) {
                        item {
                            EmptyStateView(
                                title = stringResource(R.string.incoming_claims_empty_title),
                                description = stringResource(R.string.incoming_claims_empty_desc),
                                modifier = Modifier.padding(top = TemuDimens.Spacing24)
                            )
                        }
                    }

                    // 5. Claims List
                    items(uiState.claims, key = { it.claim.id }) { claimItem ->
                        ClaimItemRow(
                            claimItem = claimItem,
                            onApprove = { onApproveClick(claimItem) },
                            onReject = { onRejectClick(claimItem) },
                            onPreviewEvidence = { onPreviewEvidence(claimItem.evidenceUrls) }
                        )
                    }

                    item {
                        Spacer(
                            modifier = Modifier
                                .height(TemuDimens.Spacing24)
                                .navigationBarsPadding()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ClaimItemRow(
    claimItem: IncomingClaim,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onPreviewEvidence: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = TemuCardShape,
        colors = CardDefaults.cardColors(containerColor = TemuWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = TemuDimens.ElevationLow)
    ) {
        Column(modifier = Modifier.padding(TemuDimens.Spacing16)) {
            // Header: Profile & Match Score
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (claimItem.claimantAvatarUrl != null) {
                    AsyncImage(
                        model = claimItem.claimantAvatarUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .size(TemuDimens.ClaimAvatarSize)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(TemuDimens.ClaimAvatarSize)
                            .background(TemuInputBg, CircleShape)
                    )
                }
                Spacer(modifier = Modifier.width(TemuDimens.Spacing12))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = claimItem.claimant?.fullName
                                ?: stringResource(R.string.home_user_fallback),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TemuTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (claimItem.claimant?.isIdentityVerified == true) {
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = stringResource(R.string.incoming_claims_cd_verified),
                                tint = TemuBadgeFoundText,
                                modifier = Modifier.size(TemuDimens.IconSizeSmall)
                            )
                        }
                    }
                    Text(
                        text = TimeUtils.formatRelativeTime(claimItem.claim.createdAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = TemuTextMuted
                    )
                }
                Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                val isFullMatch = claimItem.matchPercentage >= 100
                Box(
                    modifier = Modifier
                        .clip(TemuChipShape)
                        .background(if (isFullMatch) TemuSuccessLight else TemuInputBg)
                        .padding(
                            horizontal = TemuDimens.Spacing10,
                            vertical = TemuDimens.Spacing4
                        )
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isFullMatch) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = TemuBadgeFoundText,
                                modifier = Modifier.size(TemuDimens.IconSizeXSmall)
                            )
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                        }
                        Text(
                            text = stringResource(R.string.incoming_claims_match_percent, claimItem.matchPercentage),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isFullMatch) TemuBadgeFoundText else TemuTextSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing14))

            // Answers Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(TemuInputShape)
                    .background(TemuInputBg)
                    .padding(TemuDimens.Spacing12)
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.incoming_claims_answer_prefix),
                        style = MaterialTheme.typography.labelSmall,
                        color = TemuTextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(TemuDimens.Spacing4))
                    claimItem.answers.forEach { (_, answer) ->
                        Text(
                            text = "\"${answer.answer}\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuTextPrimary
                        )
                    }
                    if (claimItem.evidenceUrls.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(TemuDimens.Spacing10))
                        Row(
                            modifier = Modifier
                                .clip(TemuInputShape)
                                .clickable(onClick = onPreviewEvidence)
                                .padding(vertical = TemuDimens.Spacing2),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Description,
                                contentDescription = null,
                                tint = TemuBlue,
                                modifier = Modifier.size(TemuDimens.IconSizeSmall)
                            )
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                            Text(
                                text = stringResource(R.string.incoming_claims_attachment_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = TemuBlue,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing14))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
            ) {
                TemuButton(
                    text = stringResource(R.string.incoming_claims_btn_reject),
                    onClick = onReject,
                    modifier = Modifier.weight(1f),
                    containerColor = TemuRequiredBadgeBg,
                    contentColor = TemuBadgeLostText,
                    showDefaultBorder = false,
                    height = TemuDimens.ClaimActionButtonHeight,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null,
                            modifier = Modifier.size(TemuDimens.IconSizeSmall)
                        )
                    }
                )
                TemuButton(
                    text = stringResource(R.string.incoming_claims_btn_approve),
                    onClick = onApprove,
                    modifier = Modifier.weight(1f),
                    containerColor = TemuBlue,
                    contentColor = TemuWhite,
                    showDefaultBorder = false,
                    height = TemuDimens.ClaimActionButtonHeight,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(TemuDimens.IconSizeSmall)
                        )
                    }
                )
            }
        }
    }
}

@Preview(name = "IncomingClaimsScreen - Preview", showBackground = true)
@Composable
private fun IncomingClaimsScreenPreview() {
    TemuinTheme {
        IncomingClaimsContent(
            uiState = IncomingClaimsUiState(
                report = Report(
                    id = "r-1",
                    reporterId = "u-1",
                    type = "found",
                    categoryId = 4,
                    title = "Kunci Motor Honda Vario",
                    locationName = "Pos Satpam Gedung A",
                    eventAt = "",
                    createdAt = "",
                    updatedAt = ""
                ),
                claims = listOf(
                    IncomingClaim(
                        claim = Claim(
                            id = "c-1",
                            reportId = "r-1",
                            claimantId = "u-2",
                            createdAt = "2026-11-13T10:00:00Z",
                            updatedAt = ""
                        ),
                        claimant = Profile(id = "u-2", fullName = "Siti Rahmawati", isIdentityVerified = true),
                        claimantAvatarUrl = null,
                        answers = emptyList(),
                        evidence = emptyList(),
                        evidenceUrls = listOf("dummy"),
                        matchPercentage = 100
                    )
                )
            ),
            onNavigateBack = {},
            onRetry = {},
            onApproveClick = {},
            onRejectClick = {}
        )
    }
}
