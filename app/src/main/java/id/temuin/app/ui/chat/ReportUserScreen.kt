package id.temuin.app.ui.chat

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.MoodBad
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import id.temuin.app.R
import id.temuin.app.data.model.Profile
import id.temuin.app.ui.components.TemuButton
import id.temuin.app.ui.components.TemuButtonVariant
import id.temuin.app.ui.components.TemuTopBar
import id.temuin.app.ui.theme.TemuBadgeFoundText
import id.temuin.app.ui.theme.TemuBadgeLostBg
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuButtonShape
import id.temuin.app.ui.theme.TemuCardShape
import id.temuin.app.ui.theme.TemuChipShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuInputShape
import id.temuin.app.ui.theme.TemuOrange
import id.temuin.app.ui.theme.TemuReputationBg
import id.temuin.app.ui.theme.TemuSuccessLight
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

private const val MAX_REPORT_DETAILS_LENGTH = 250

@Composable
fun ReportUserScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReportUserViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ReportUserContent(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onReasonSelected = viewModel::onReasonSelected,
        onDetailsChanged = viewModel::onDetailsChanged,
        onSubmit = viewModel::submitReportAndBlock,
        modifier = modifier
    )
}

@Composable
fun ReportUserContent(
    uiState: ReportUserUiState,
    onNavigateBack: () -> Unit,
    onReasonSelected: (String) -> Unit,
    onDetailsChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reasons = listOf(
        Triple(
            stringResource(R.string.report_user_reason_1),
            Icons.Outlined.AccountBalanceWallet,
            TemuBadgeLostText
        ),
        Triple(
            stringResource(R.string.report_user_reason_2),
            Icons.Outlined.MoodBad,
            TemuTextSecondary
        ),
        Triple(
            stringResource(R.string.report_user_reason_3),
            Icons.Default.PriorityHigh,
            TemuTextSecondary
        ),
        Triple(
            stringResource(R.string.report_user_reason_4),
            Icons.Default.MoreHoriz,
            TemuTextSecondary
        )
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = TemuBgLight,
        topBar = {
            TemuTopBar(
                title = stringResource(R.string.report_user_title),
                onBackClick = onNavigateBack
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = TemuWhite,
                shadowElevation = TemuDimens.ElevationBottomBar
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(
                            horizontal = TemuDimens.ScreenHorizontalPadding,
                            vertical = TemuDimens.Spacing12
                        ),
                    horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(TemuDimens.ButtonHeight)
                            .clip(TemuButtonShape)
                            .background(TemuInputBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Flag,
                            contentDescription = stringResource(R.string.report_user_cd_report_flag),
                            tint = TemuTextSecondary,
                            modifier = Modifier.size(TemuDimens.IconSizeMedium)
                        )
                    }

                    TemuButton(
                        text = stringResource(R.string.report_user_btn_back_to_chat),
                        onClick = onNavigateBack,
                        modifier = Modifier.weight(1f),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Chat,
                                contentDescription = null,
                                modifier = Modifier.size(TemuDimens.IconSizeMedium)
                            )
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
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

            // 1. Header Card Pengguna yang Dilaporkan (latar TemuInputBg + badge pil Dilaporkan)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = TemuCardShape,
                colors = CardDefaults.cardColors(containerColor = TemuInputBg),
                elevation = CardDefaults.cardElevation(defaultElevation = TemuDimens.ElevationLow)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(TemuDimens.Spacing16),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val avatarUrl = uiState.targetUserAvatarUrl
                    val name = uiState.targetUser?.fullName.orEmpty()
                        .ifBlank { stringResource(R.string.home_user_fallback) }

                    if (avatarUrl != null) {
                        SubcomposeAsyncImage(
                            model = avatarUrl,
                            contentDescription = name,
                            modifier = Modifier
                                .size(TemuDimens.ChatAvatarSize)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop,
                            error = { ReportAvatarFallback(name) },
                            loading = { ReportAvatarFallback(name) }
                        )
                    } else {
                        ReportAvatarFallback(name)
                    }

                    Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TemuTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val cleanSubtitle = uiState.contextSubtitle.removePrefix("•").trim()
                        if (cleanSubtitle.isNotBlank()) {
                            Spacer(modifier = Modifier.height(TemuDimens.Spacing2))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(TemuDimens.BadgeDotSize)
                                        .background(TemuOrange, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                                Text(
                                    text = cleanSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TemuTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(TemuDimens.Spacing8))

                    // Badge Pil "Dilaporkan"
                    Row(
                        modifier = Modifier
                            .clip(TemuChipShape)
                            .background(TemuBadgeLostBg)
                            .padding(
                                horizontal = TemuDimens.Spacing10,
                                vertical = TemuDimens.Spacing4
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Flag,
                            contentDescription = null,
                            tint = TemuBadgeLostText,
                            modifier = Modifier.size(TemuDimens.Spacing12)
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                        Text(
                            text = stringResource(R.string.report_user_badge),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = TemuBadgeLostText
                        )
                    }
                }
            }

            // 2. Card Pilih Alasan Pelaporan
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
                    Text(
                        text = stringResource(R.string.report_user_choose_reason_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TemuTextPrimary
                    )
                    Text(
                        text = stringResource(R.string.report_user_choose_reason_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = TemuTextSecondary
                    )

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing4))

                    // Opsi Alasan (datar tanpa border biru, teks tetap gelap)
                    reasons.forEach { (reasonText, icon, iconTint) ->
                        val isSelected = uiState.selectedReason == reasonText
                        ReasonOptionCard(
                            text = reasonText,
                            icon = icon,
                            iconTint = iconTint,
                            isSelected = isSelected,
                            onClick = { onReasonSelected(reasonText) }
                        )
                    }

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing4))

                    // Input Keterangan & Bukti (Opsional) — datar tanpa border saat tidak fokus
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.report_user_details_label),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TemuTextPrimary
                        )
                        Text(
                            text = if (uiState.details.isEmpty()) {
                                stringResource(R.string.report_user_char_limit)
                            } else {
                                stringResource(
                                    R.string.claim_char_counter,
                                    uiState.details.length,
                                    MAX_REPORT_DETAILS_LENGTH
                                )
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Normal,
                            color = TemuTextMuted
                        )
                    }

                    OutlinedTextField(
                        value = uiState.details,
                        onValueChange = onDetailsChanged,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.report_user_details_placeholder),
                                color = TemuTextMuted,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(TemuDimens.ReportDetailsFieldHeight),
                        shape = TemuInputShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = TemuInputBg,
                            unfocusedContainerColor = TemuInputBg,
                            focusedBorderColor = TemuBlue,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = TemuTextPrimary),
                        maxLines = 4
                    )

                    // Kartu Peringatan Blokir Otomatis (teks gelap, hanya kata "diblokir" merah tebal)
                    val warningFull = stringResource(R.string.report_user_warning_text)
                    val warningHighlight = stringResource(R.string.report_user_warning_highlight)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = TemuInputShape,
                        colors = CardDefaults.cardColors(containerColor = TemuBadgeLostBg),
                        border = BorderStroke(TemuDimens.BorderThin, TemuBadgeLostText.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(TemuDimens.Spacing12),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.Block,
                                contentDescription = null,
                                tint = TemuBadgeLostText,
                                modifier = Modifier
                                    .padding(top = TemuDimens.Spacing2)
                                    .size(TemuDimens.IconSizeMedium)
                            )
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing10))
                            Text(
                                text = buildHighlightedWarningText(warningFull, warningHighlight),
                                style = MaterialTheme.typography.bodySmall,
                                color = TemuTextSecondary
                            )
                        }
                    }

                    // Tampilkan pesan galat bila ada
                    if (uiState.errorMessage != null) {
                        Text(
                            text = uiState.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuBadgeLostText,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Tampilan Konfirmasi Sukses atau Tombol Aksi
                    if (uiState.isSuccess) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(TemuInputShape)
                                .background(TemuSuccessLight)
                                .padding(TemuDimens.Spacing14),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing10)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = TemuBadgeFoundText,
                                modifier = Modifier.size(TemuDimens.IconSizeMedium)
                            )
                            Text(
                                text = stringResource(R.string.report_user_success_title),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = TemuBadgeFoundText
                            )
                        }
                    } else {
                        TemuButton(
                            text = if (uiState.isSubmitting) {
                                stringResource(R.string.report_user_submitting)
                            } else if (uiState.isReportSaved && !uiState.isBlockSaved) {
                                stringResource(R.string.report_user_btn_retry_block)
                            } else {
                                stringResource(R.string.report_user_btn_submit)
                            },
                            onClick = onSubmit,
                            enabled = uiState.canSubmit,
                            isLoading = uiState.isSubmitting,
                            containerColor = TemuBadgeLostText,
                            contentColor = TemuWhite,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = null,
                                    modifier = Modifier.size(TemuDimens.IconSizeMedium)
                                )
                            }
                        )

                        TemuButton(
                            text = stringResource(R.string.report_user_btn_cancel),
                            onClick = onNavigateBack,
                            variant = TemuButtonVariant.SECONDARY,
                            containerColor = TemuInputBg,
                            contentColor = TemuTextPrimary,
                            showDefaultBorder = false
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing24))
        }
    }
}

@Composable
private fun ReasonOptionCard(
    text: String,
    icon: ImageVector,
    iconTint: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(TemuInputShape)
            .background(if (isSelected) TemuInputBg else TemuBgLight)
            .clickable(onClick = onClick)
            .padding(
                horizontal = TemuDimens.Spacing14,
                vertical = TemuDimens.Spacing14
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Radio indicator sesuai desain (biru solid + titik putih saat terpilih, lingkaran lembut saat nonaktif)
        Box(
            modifier = Modifier
                .size(TemuDimens.ReportReasonRadioSize)
                .background(
                    color = if (isSelected) TemuBlue else TemuReputationBg,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(TemuDimens.ReportReasonRadioInnerSize)
                        .background(TemuWhite, CircleShape)
                )
            }
        }

        Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            color = TemuTextPrimary,
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(TemuDimens.Spacing8))

        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(TemuDimens.IconSizeMedium)
        )
    }
}

@Composable
private fun ReportAvatarFallback(name: String) {
    val initial = name.firstOrNull()?.uppercaseChar()?.toString()
        ?: stringResource(R.string.chat_avatar_initial_fallback)
    Box(
        modifier = Modifier
            .size(TemuDimens.ChatAvatarSize)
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

private fun buildHighlightedWarningText(fullText: String, highlightWord: String): AnnotatedString {
    val startIndex = fullText.indexOf(highlightWord, ignoreCase = true)
    if (startIndex < 0) return AnnotatedString(fullText)
    val endIndex = startIndex + highlightWord.length
    return buildAnnotatedString {
        append(fullText.substring(0, startIndex))
        withStyle(
            SpanStyle(
                color = TemuBadgeLostText,
                fontWeight = FontWeight.Bold
            )
        ) {
            append(fullText.substring(startIndex, endIndex))
        }
        append(fullText.substring(endIndex))
    }
}

@Preview(name = "ReportUserScreen - Preview", showBackground = true)
@Composable
private fun ReportUserScreenPreview() {
    TemuinTheme {
        ReportUserContent(
            uiState = ReportUserUiState(
                targetUser = Profile(
                    id = "u1",
                    fullName = "Aris M"
                ),
                contextSubtitle = "Penemu Dompet Kulit Cokelat",
                selectedReason = "Penipuan / Meminta Tebusan Pulsa/Uang",
                details = "Penemu meminta transfer pulsa terlebih dahulu sebelum memberikan lokasi pertemuan."
            ),
            onNavigateBack = {},
            onReasonSelected = {},
            onDetailsChanged = {},
            onSubmit = {}
        )
    }
}
