package id.temuin.app.ui.report

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.temuin.app.R
import id.temuin.app.ui.components.ReportFooterBar
import id.temuin.app.ui.components.ReportStepBar
import id.temuin.app.ui.components.TemuCheckboxBox
import id.temuin.app.ui.components.TemuTopBar
import id.temuin.app.ui.theme.TemuBadgeLostBg
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBlueLight
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuCardShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuInputShape
import id.temuin.app.ui.theme.TemuSuccess
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

@Composable
fun ReportValidationScreen(
    modifier: Modifier = Modifier,
    viewModel: ReportValidationViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    onPublishSuccess: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ReportValidationContent(
        modifier = modifier,
        uiState = uiState,
        onQuestionChange = viewModel::onQuestionChange,
        onAnswerKeyChange = viewModel::onAnswerKeyChange,
        onRequireEvidenceChange = viewModel::onRequireEvidenceChange,
        onBackClick = onNavigateBack,
        onPublishClick = { viewModel.publishReport(onSuccess = onPublishSuccess) }
    )
}

@Composable
fun ReportValidationContent(
    modifier: Modifier = Modifier,
    uiState: ReportValidationUiState,
    onQuestionChange: (String) -> Unit = {},
    onAnswerKeyChange: (String) -> Unit = {},
    onRequireEvidenceChange: (Boolean) -> Unit = {},
    onBackClick: () -> Unit = {},
    onPublishClick: () -> Unit = {}
) {
    val isFound = uiState.type == "found"

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                TemuTopBar(
                    title = stringResource(id = R.string.report_step_3_topbar),
                    onBackClick = onBackClick
                )
                ReportStepBar(
                    stepLabel = stringResource(id = R.string.report_step_3_title),
                    trailingLabel = stringResource(id = R.string.report_progress_percent_100),
                    progress = 1.0f
                )
            }
        },
        bottomBar = {
            ReportFooterBar(
                backText = stringResource(id = R.string.report_btn_back),
                primaryText = if (uiState.isPublishing) {
                    stringResource(id = R.string.report_publishing)
                } else {
                    stringResource(id = R.string.report_btn_publish)
                },
                onBackClick = onBackClick,
                onPrimaryClick = onPublishClick,
                backEnabled = !uiState.isPublishing,
                primaryEnabled = uiState.canPublish && !uiState.isPublishing,
                isPrimaryLoading = uiState.isPublishing,
                primaryTrailingIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = null,
                        modifier = Modifier.size(TemuDimens.IconSizeMedium)
                    )
                }
            )
        },
        containerColor = TemuBgLight
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = TemuDimens.Spacing16,
                    vertical = TemuDimens.Spacing12
                ),
            verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing16)
        ) {
            // 1. Kartu Mekanisme Validasi & Keputusan
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = TemuCardShape,
                colors = CardDefaults.cardColors(containerColor = TemuWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = TemuDimens.ElevationLow),
                border = BorderStroke(TemuDimens.BorderThin, TemuBorder.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(TemuDimens.Spacing16),
                    horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(TemuDimens.Spacing40)
                            .clip(TemuInputShape)
                            .background(TemuBlueLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = null,
                            tint = TemuBlue,
                            modifier = Modifier.size(TemuDimens.IconSizeMedium)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing4)
                    ) {
                        Text(
                            text = stringResource(id = R.string.report_mechanism_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TemuTextPrimary
                        )

                        Text(
                            text = stringResource(
                                id = if (isFound) R.string.report_mechanism_desc_found
                                else R.string.report_mechanism_desc_lost
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuTextSecondary
                        )
                    }
                }
            }

            // 2. Kartu Pertanyaan Rahasia
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = TemuCardShape,
                colors = CardDefaults.cardColors(containerColor = TemuWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = TemuDimens.ElevationLow),
                border = BorderStroke(TemuDimens.BorderThin, TemuBorder.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(TemuDimens.Spacing16),
                    verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)
                ) {
                    Text(
                        text = buildRequiredFieldLabel(stringResource(id = R.string.report_question_label)),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TemuTextPrimary
                    )

                    OutlinedTextField(
                        value = uiState.question,
                        onValueChange = onQuestionChange,
                        placeholder = {
                            Text(
                                text = stringResource(id = R.string.report_question_placeholder),
                                color = TemuTextMuted,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        isError = uiState.questionError != null,
                        shape = TemuInputShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = TemuInputBg,
                            unfocusedContainerColor = TemuInputBg,
                            focusedBorderColor = TemuBlue,
                            unfocusedBorderColor = TemuBorder,
                            errorBorderColor = TemuBadgeLostText
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(TemuDimens.ReportQuestionFieldHeight),
                        minLines = 3,
                        maxLines = 5
                    )

                    if (uiState.questionError != null) {
                        Text(
                            text = uiState.questionError,
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuBadgeLostText
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing6)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.HelpOutline,
                                contentDescription = null,
                                tint = TemuBlue,
                                modifier = Modifier
                                    .padding(top = TemuDimens.Spacing2)
                                    .size(TemuDimens.IconSizeSmall)
                            )
                            Text(
                                text = stringResource(id = R.string.report_question_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = TemuTextMuted
                            )
                        }
                    }
                }
            }

            // 3. Kartu Kunci Jawaban Validasi
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = TemuCardShape,
                colors = CardDefaults.cardColors(containerColor = TemuWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = TemuDimens.ElevationLow),
                border = BorderStroke(TemuDimens.BorderThin, TemuBorder.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(TemuDimens.Spacing16),
                    verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)
                ) {
                    Text(
                        text = buildRequiredFieldLabel(stringResource(id = R.string.report_answer_label)),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TemuTextPrimary
                    )

                    OutlinedTextField(
                        value = uiState.answerKey,
                        onValueChange = onAnswerKeyChange,
                        placeholder = {
                            Text(
                                text = stringResource(id = R.string.report_answer_placeholder),
                                color = TemuTextMuted,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.VpnKey,
                                contentDescription = null,
                                tint = TemuBlue,
                                modifier = Modifier.size(TemuDimens.IconSizeMedium)
                            )
                        },
                        isError = uiState.answerKeyError != null,
                        shape = TemuInputShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = TemuInputBg,
                            unfocusedContainerColor = TemuInputBg,
                            focusedBorderColor = TemuBlue,
                            unfocusedBorderColor = TemuBorder,
                            errorBorderColor = TemuBadgeLostText
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    if (uiState.answerKeyError != null) {
                        Text(
                            text = uiState.answerKeyError,
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuBadgeLostText
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing6)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = TemuSuccess,
                                modifier = Modifier
                                    .padding(top = TemuDimens.Spacing2)
                                    .size(TemuDimens.IconSizeSmall)
                            )
                            Text(
                                text = stringResource(id = R.string.report_answer_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = TemuTextMuted
                            )
                        }
                    }
                }
            }

            // 4. Opsi Tambahan
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = TemuCardShape,
                colors = CardDefaults.cardColors(containerColor = TemuWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = TemuDimens.ElevationLow),
                border = BorderStroke(TemuDimens.BorderThin, TemuBorder.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(TemuDimens.Spacing16),
                    verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
                ) {
                    Text(
                        text = stringResource(id = R.string.report_extra_options),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = TemuTextPrimary
                    )

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(TemuInputShape)
                            .clickable { onRequireEvidenceChange(!uiState.requireAdditionalEvidence) },
                        shape = TemuInputShape,
                        color = TemuInputBg,
                        border = BorderStroke(TemuDimens.BorderThin, TemuBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = TemuDimens.Spacing14, vertical = TemuDimens.Spacing14),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
                        ) {
                            TemuCheckboxBox(
                                checked = uiState.requireAdditionalEvidence,
                                onCheckedChange = onRequireEvidenceChange
                            )
                            Text(
                                text = stringResource(id = R.string.report_option_require_evidence),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = TemuTextPrimary
                            )
                        }
                    }
                }
            }

            // Galat jika ada
            if (uiState.publishError != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = TemuCardShape,
                    colors = CardDefaults.cardColors(containerColor = TemuBadgeLostBg),
                    border = BorderStroke(TemuDimens.BorderThin, TemuBadgeLostText)
                ) {
                    Text(
                        text = uiState.publishError,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TemuBadgeLostText,
                        modifier = Modifier.padding(TemuDimens.Spacing16)
                    )
                }
            }
        }
    }
}

@Preview(name = "ReportValidation - Preview", showBackground = true)
@Composable
private fun ReportValidationPreview() {
    TemuinTheme {
        ReportValidationContent(
            uiState = ReportValidationUiState(
                type = "found",
                question = "Sebutkan gantungan kunci atau goresan unik",
                answerKey = "Gantungan pelat nomor B 4123 TZX",
                canPublish = true
            )
        )
    }
}
