package id.temuin.app.ui.claim

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.QuestionAnswer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import id.temuin.app.R
import id.temuin.app.data.model.Report
import id.temuin.app.data.model.ReportDetail
import id.temuin.app.data.model.ReportQuestion
import id.temuin.app.ui.components.ErrorStateView
import id.temuin.app.ui.components.InfoBanner
import id.temuin.app.ui.components.TemuButton
import id.temuin.app.ui.components.TemuCheckboxBox
import id.temuin.app.ui.components.TemuTopBar
import id.temuin.app.ui.theme.TemuBadgeFoundText
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBlueLight
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuButtonShape
import id.temuin.app.ui.theme.TemuCardShape
import id.temuin.app.ui.theme.TemuChipShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuInputShape
import id.temuin.app.ui.theme.TemuReputationBg
import id.temuin.app.ui.theme.TemuRequiredBadgeBg
import id.temuin.app.ui.theme.TemuSmallButtonShape
import id.temuin.app.ui.theme.TemuSuccess
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme
import id.temuin.app.util.TimeUtils
import java.io.File

private const val MAX_CLAIM_ANSWER_LENGTH = 300

@Composable
fun SubmitClaimScreen(
    modifier: Modifier = Modifier,
    viewModel: SubmitClaimViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    onClaimSubmitted: (claimId: String) -> Unit = {},
    onNavigateToLogin: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isNotAuthenticated) {
        if (uiState.isNotAuthenticated) {
            onNavigateToLogin()
        }
    }

    LaunchedEffect(uiState.submitSuccessClaimId) {
        val claimId = uiState.submitSuccessClaimId
        if (claimId != null) {
            onClaimSubmitted(claimId)
        }
    }

    SubmitClaimContent(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onAnswerChanged = viewModel::onAnswerChanged,
        onEvidenceSelected = viewModel::onEvidenceSelected,
        onAgreementToggled = viewModel::onAgreementToggled,
        onSubmitClaim = viewModel::submitClaim,
        onRetry = viewModel::loadReport,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubmitClaimContent(
    uiState: SubmitClaimUiState,
    onNavigateBack: () -> Unit,
    onAnswerChanged: (questionId: String, answer: String) -> Unit,
    onEvidenceSelected: (Uri?) -> Unit,
    onAgreementToggled: (Boolean) -> Unit,
    onSubmitClaim: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showSourcePickerSheet by remember { mutableStateOf(false) }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            onEvidenceSelected(uri)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            tempCameraUri?.let { uri ->
                onEvidenceSelected(uri)
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val file = createClaimTempImageFile(context)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            tempCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            Toast.makeText(context, R.string.report_camera_permission_required, Toast.LENGTH_SHORT).show()
        }
    }

    fun launchCamera() {
        val permissionCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
        if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
            val file = createClaimTempImageFile(context)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            tempCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TemuTopBar(
                title = stringResource(R.string.claim_submit_topbar),
                onBackClick = onNavigateBack
            )
        },
        containerColor = TemuBgLight
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = TemuBlue)
                }
            }
            uiState.errorMessage != null && uiState.reportDetail == null -> {
                ErrorStateView(
                    message = uiState.errorMessage,
                    onRetry = onRetry,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
            else -> {
                val reportDetail = uiState.reportDetail
                val report = reportDetail?.report
                val questions = reportDetail?.questions.orEmpty()
                val scrollState = rememberScrollState()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .imePadding()
                        .verticalScroll(scrollState)
                        .padding(horizontal = TemuDimens.ScreenHorizontalPadding),
                    verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing16)
                ) {
                    Spacer(modifier = Modifier.height(TemuDimens.Spacing4))

                    // 1. Ringkasan Barang (badge mengambang di pojok kiri atas thumbnail)
                    if (report != null) {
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
                                val primaryPhotoUrl = reportDetail.photoUrls.firstOrNull()
                                val isFound = report.type == "found"
                                Box(
                                    modifier = Modifier
                                        .size(TemuDimens.ClaimThumbSize)
                                        .clip(TemuInputShape)
                                        .background(TemuInputBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (primaryPhotoUrl != null) {
                                        AsyncImage(
                                            model = primaryPhotoUrl,
                                            contentDescription = stringResource(R.string.cd_report_photo),
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Outlined.QuestionAnswer,
                                            contentDescription = null,
                                            tint = TemuTextMuted,
                                            modifier = Modifier.size(TemuDimens.Spacing32)
                                        )
                                    }

                                    // Badge status mengambang di pojok kiri atas foto
                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(TemuDimens.Spacing4)
                                            .clip(TemuChipShape)
                                            .background(if (isFound) TemuBadgeFoundText else TemuBadgeLostText)
                                            .padding(
                                                horizontal = TemuDimens.Spacing6,
                                                vertical = TemuDimens.Spacing2
                                            ),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing2)
                                    ) {
                                        if (isFound) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = null,
                                                tint = TemuWhite,
                                                modifier = Modifier.size(TemuDimens.Spacing10)
                                            )
                                        }
                                        Text(
                                            text = stringResource(
                                                if (isFound) R.string.status_overlay_ditemukan else R.string.status_overlay_hilang
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = TemuWhite,
                                            maxLines = 1
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = report.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = TemuTextPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(TemuDimens.Spacing6))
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
                                    Spacer(modifier = Modifier.height(TemuDimens.Spacing4))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Outlined.AccessTime,
                                            contentDescription = null,
                                            tint = TemuTextMuted,
                                            modifier = Modifier.size(TemuDimens.IconSizeXSmall)
                                        )
                                        Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                                        Text(
                                            text = TimeUtils.formatDateTime(report.eventAt),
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

                    // 2. Banner Aturan Klaim
                    InfoBanner(
                        title = stringResource(R.string.claim_rules_title),
                        description = stringResource(R.string.claim_rules_desc),
                        icon = Icons.Outlined.Gavel,
                        iconTint = TemuBlue,
                        iconContainerColor = TemuReputationBg,
                        containerColor = TemuInputBg,
                        titleColor = TemuBlue
                    )

                    // 3. Pertanyaan Validasi Penemu (kartu biru lembut terpisah) + Jawabanmu * (kotak putih di bawahnya)
                    if (questions.isNotEmpty()) {
                        questions.forEach { question ->
                            // Kartu biru lembut khusus pertanyaan
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(TemuCardShape)
                                    .background(TemuReputationBg)
                                    .padding(TemuDimens.Spacing16)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stringResource(R.string.claim_validation_question_title),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = TemuTextSecondary
                                        )
                                        Icon(
                                            imageVector = Icons.Outlined.Lock,
                                            contentDescription = null,
                                            tint = TemuBlue,
                                            modifier = Modifier.size(TemuDimens.IconSizeSmall)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(TemuDimens.Spacing8))
                                    Text(
                                        text = "\"${question.question}\"",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = TemuTextPrimary
                                    )
                                    Spacer(modifier = Modifier.height(TemuDimens.Spacing10))
                                    Row(
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing6)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Lightbulb,
                                            contentDescription = null,
                                            tint = TemuTextSecondary,
                                            modifier = Modifier
                                                .padding(top = TemuDimens.Spacing2)
                                                .size(TemuDimens.IconSizeXSmall)
                                        )
                                        Text(
                                            text = stringResource(R.string.claim_validation_question_hint),
                                            style = MaterialTheme.typography.bodySmall,
                                            fontStyle = FontStyle.Italic,
                                            color = TemuTextSecondary
                                        )
                                    }
                                }
                            }

                            // Blok input "Jawabanmu *" langsung di latar halaman
                            val currentAnswer = uiState.answers[question.id].orEmpty()
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = buildClaimRequiredLabel(
                                            stringResource(R.string.claim_your_answer_label)
                                        ),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = TemuTextPrimary
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.claim_char_counter,
                                            currentAnswer.length,
                                            MAX_CLAIM_ANSWER_LENGTH
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TemuTextMuted
                                    )
                                }

                                OutlinedTextField(
                                    value = currentAnswer,
                                    onValueChange = { onAnswerChanged(question.id, it) },
                                    placeholder = {
                                        Text(
                                            text = stringResource(R.string.claim_your_answer_placeholder),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TemuTextMuted
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(TemuDimens.ClaimAnswerFieldHeight),
                                    shape = TemuInputShape,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = TemuWhite,
                                        unfocusedContainerColor = TemuWhite,
                                        focusedBorderColor = TemuBlue,
                                        unfocusedBorderColor = Color.Transparent
                                    ),
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = TemuTextPrimary),
                                    maxLines = 4
                                )
                            }
                        }
                    }

                    // 4. Unggah Foto Bukti Kepemilikan
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = buildClaimRequiredLabel(
                                    stringResource(R.string.claim_evidence_title)
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = TemuTextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                            Box(
                                modifier = Modifier
                                    .clip(TemuChipShape)
                                    .background(TemuRequiredBadgeBg)
                                    .padding(
                                        horizontal = TemuDimens.Spacing10,
                                        vertical = TemuDimens.Spacing2
                                    )
                            ) {
                                Text(
                                    text = stringResource(R.string.claim_evidence_mandatory_tag),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TemuBadgeLostText,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Text(
                            text = stringResource(R.string.claim_evidence_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuTextSecondary
                        )

                        if (uiState.evidenceUri == null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(TemuDimens.ClaimUploadBoxHeight)
                                    .clip(TemuCardShape)
                                    .background(TemuWhite)
                                    .border(
                                        BorderStroke(TemuDimens.BorderThin, TemuBorder),
                                        shape = TemuCardShape
                                    )
                                    .clickable { showSourcePickerSheet = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(TemuDimens.ClaimAvatarSize)
                                            .clip(CircleShape)
                                            .background(TemuReputationBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.AddAPhoto,
                                            contentDescription = null,
                                            tint = TemuBlue,
                                            modifier = Modifier.size(TemuDimens.IconSizeMediumLarge)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(TemuDimens.Spacing10))
                                    Text(
                                        text = stringResource(R.string.claim_evidence_upload_tap),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = TemuTextPrimary
                                    )
                                    Spacer(modifier = Modifier.height(TemuDimens.Spacing4))
                                    Text(
                                        text = stringResource(R.string.claim_evidence_upload_spec),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TemuTextMuted
                                    )
                                }
                            }
                        } else {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = TemuCardShape,
                                colors = CardDefaults.cardColors(containerColor = TemuWhite),
                                border = BorderStroke(TemuDimens.BorderThin, TemuBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(TemuDimens.Spacing12),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = uiState.evidenceUri,
                                        contentDescription = stringResource(R.string.claim_evidence_title),
                                        modifier = Modifier
                                            .size(TemuDimens.ClaimEvidenceThumbSize)
                                            .clip(TemuSmallButtonShape),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(modifier = Modifier.width(TemuDimens.Spacing12))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = null,
                                                tint = TemuSuccess,
                                                modifier = Modifier.size(TemuDimens.IconSizeSmall)
                                            )
                                            Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                                            Text(
                                                text = stringResource(R.string.claim_evidence_uploaded_badge),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = TemuSuccess
                                            )
                                        }
                                        val sizeKb = (uiState.evidenceBytes?.size ?: 0) / 1024
                                        Text(
                                            text = stringResource(R.string.claim_evidence_size_kb, sizeKb),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TemuTextMuted
                                        )
                                    }
                                    IconButton(onClick = { onEvidenceSelected(null) }) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = stringResource(R.string.claim_cd_remove_evidence),
                                            tint = TemuBadgeLostText
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 5. Checkbox Persetujuan
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = TemuCardShape,
                        colors = CardDefaults.cardColors(containerColor = TemuWhite),
                        border = BorderStroke(TemuDimens.BorderThin, TemuBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onAgreementToggled(!uiState.isAgreed) }
                                .padding(TemuDimens.Spacing14),
                            verticalAlignment = Alignment.Top
                        ) {
                            TemuCheckboxBox(
                                checked = uiState.isAgreed,
                                onCheckedChange = onAgreementToggled,
                                modifier = Modifier.padding(top = TemuDimens.Spacing2)
                            )
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing12))
                            Text(
                                text = stringResource(R.string.claim_agreement_text),
                                style = MaterialTheme.typography.bodySmall,
                                color = TemuTextPrimary
                            )
                        }
                    }

                    // Pesan galat jika ada
                    if (uiState.errorMessage != null) {
                        Text(
                            text = uiState.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuBadgeLostText,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // 6. Tombol Kirim Klaim
                    TemuButton(
                        text = if (uiState.isSubmitting) {
                            stringResource(R.string.claim_submit_submitting)
                        } else {
                            stringResource(R.string.claim_submit_btn)
                        },
                        onClick = onSubmitClaim,
                        enabled = uiState.canSubmit,
                        isLoading = uiState.isSubmitting,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Send,
                                contentDescription = null,
                                modifier = Modifier.size(TemuDimens.IconSizeMedium)
                            )
                        }
                    )

                    // Footer Hint
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(bottom = TemuDimens.Spacing24),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = TemuTextMuted,
                            modifier = Modifier.size(TemuDimens.IconSizeXSmall)
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                        Text(
                            text = stringResource(R.string.claim_submit_footer_note),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Normal,
                            color = TemuTextMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }

    if (showSourcePickerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSourcePickerSheet = false },
            sheetState = rememberModalBottomSheetState(),
            containerColor = TemuWhite
        ) {
            ClaimPhotoSourcePickerContent(
                onCameraSelected = {
                    showSourcePickerSheet = false
                    launchCamera()
                },
                onGallerySelected = {
                    showSourcePickerSheet = false
                    galleryPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            )
        }
    }
}

@Composable
private fun ClaimPhotoSourcePickerContent(
    onCameraSelected: () -> Unit,
    onGallerySelected: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = TemuDimens.Spacing24, vertical = TemuDimens.Spacing16)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing16)
    ) {
        Text(
            text = stringResource(id = R.string.report_photo_dialog_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TemuTextPrimary
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(TemuButtonShape)
                .clickable(onClick = onCameraSelected)
                .padding(TemuDimens.Spacing12),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
        ) {
            Box(
                modifier = Modifier
                    .size(TemuDimens.Spacing40)
                    .clip(CircleShape)
                    .background(TemuBlueLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.CameraAlt,
                    contentDescription = null,
                    tint = TemuBlue
                )
            }
            Text(
                text = stringResource(id = R.string.report_photo_source_camera),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = TemuTextPrimary
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(TemuButtonShape)
                .clickable(onClick = onGallerySelected)
                .padding(TemuDimens.Spacing12),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
        ) {
            Box(
                modifier = Modifier
                    .size(TemuDimens.Spacing40)
                    .clip(CircleShape)
                    .background(TemuBlueLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.PhotoLibrary,
                    contentDescription = null,
                    tint = TemuBlue
                )
            }
            Text(
                text = stringResource(id = R.string.report_photo_source_gallery),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = TemuTextPrimary
            )
        }

        Spacer(modifier = Modifier.height(TemuDimens.Spacing8))
    }
}

private fun buildClaimRequiredLabel(rawLabel: String): AnnotatedString {
    return buildAnnotatedString {
        if (rawLabel.endsWith("*")) {
            append(rawLabel.dropLast(1))
            withStyle(SpanStyle(color = TemuBadgeLostText)) {
                append("*")
            }
        } else {
            append(rawLabel)
        }
    }
}

private fun createClaimTempImageFile(context: Context): File {
    val storageDir = File(context.cacheDir, "photos").apply {
        if (!exists()) mkdirs()
    }
    return File.createTempFile("claim_evidence_", ".jpg", storageDir)
}

@Preview(name = "SubmitClaimScreen - Preview", showBackground = true)
@Composable
private fun SubmitClaimScreenPreview() {
    TemuinTheme {
        SubmitClaimContent(
            uiState = SubmitClaimUiState(
                reportDetail = ReportDetail(
                    report = Report(
                        id = "preview-id",
                        reporterId = "rep-1",
                        type = "found",
                        categoryId = 4,
                        title = "Kunci Motor Honda Vario",
                        locationName = "Pos Satpam Gedung A, Kampus UI",
                        eventAt = "2026-11-13T10:00:00Z",
                        status = "active",
                        createdAt = "2026-11-13T10:00:00Z",
                        updatedAt = "2026-11-13T10:00:00Z"
                    ),
                    questions = listOf(
                        ReportQuestion(
                            id = "q-1",
                            reportId = "preview-id",
                            question = "Apa warna dan ciri khusus gantungan kunci motor ini, serta ada berapa anak kunci?",
                            sortOrder = 0
                        )
                    )
                ),
                answers = mapOf("q-1" to ""),
                isAgreed = false
            ),
            onNavigateBack = {},
            onAnswerChanged = { _, _ -> },
            onEvidenceSelected = {},
            onAgreementToggled = {},
            onSubmitClaim = {},
            onRetry = {}
        )
    }
}
