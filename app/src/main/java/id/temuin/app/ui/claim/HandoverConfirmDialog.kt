package id.temuin.app.ui.claim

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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.AsyncImage
import id.temuin.app.R
import id.temuin.app.data.model.Report
import id.temuin.app.data.repository.ClaimDetail
import id.temuin.app.ui.components.TemuButton
import id.temuin.app.ui.components.TemuButtonVariant
import id.temuin.app.ui.theme.TemuBadgeFoundText
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuBottomSheetShape
import id.temuin.app.ui.theme.TemuCardShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuInputShape
import id.temuin.app.ui.theme.TemuRatingStar
import id.temuin.app.ui.theme.TemuRatingStarEmpty
import id.temuin.app.ui.theme.TemuSuccessLight
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HandoverConfirmDialog(
    claimDetail: ClaimDetail,
    onConfirm: (rating: Int, comment: String?) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var rating by remember { mutableIntStateOf(0) }
    var comment by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TemuWhite,
        shape = TemuBottomSheetShape,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = TemuDimens.Spacing12)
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
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = TemuDimens.ScreenHorizontalPadding)
                .navigationBarsPadding()
                .padding(bottom = TemuDimens.Spacing24),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Icon header
            Box(
                modifier = Modifier.size(TemuDimens.HandoverHeroSize),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(TemuSuccessLight, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Handshake,
                        contentDescription = null,
                        tint = TemuBadgeFoundText,
                        modifier = Modifier.size(TemuDimens.HandoverHeroIconSize)
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(TemuDimens.HandoverHeroBadgeSize)
                        .background(TemuBadgeFoundText, CircleShape)
                        .padding(TemuDimens.Spacing4),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = TemuWhite,
                        modifier = Modifier.size(TemuDimens.IconSizeXSmall)
                    )
                }
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

            Text(
                text = stringResource(R.string.handover_dialog_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = TemuTextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(TemuDimens.Spacing10))

            Text(
                text = stringResource(R.string.handover_dialog_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = TemuTextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

            // Item Card (TemuInputBg, nama penemu dicetak tebal)
            val finderName = claimDetail.reporter?.fullName
                ?: stringResource(R.string.handover_finder_fallback)
            val receivedFromPrefix = stringResource(R.string.handover_received_from_prefix)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = TemuCardShape,
                colors = CardDefaults.cardColors(containerColor = TemuInputBg),
                elevation = CardDefaults.cardElevation(defaultElevation = TemuDimens.ElevationNone)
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
                            .background(TemuWhite)
                    ) {
                        if (claimDetail.primaryPhotoUrl != null) {
                            AsyncImage(
                                model = claimDetail.primaryPhotoUrl,
                                contentDescription = stringResource(R.string.cd_report_photo),
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(TemuDimens.Spacing12))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing2)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(TemuDimens.BadgeDotSize)
                                    .background(TemuBadgeFoundText, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                            Text(
                                text = stringResource(R.string.handover_badge_verified),
                                style = MaterialTheme.typography.labelSmall,
                                color = TemuBadgeFoundText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = claimDetail.report.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TemuTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = buildAnnotatedString {
                                append(receivedFromPrefix)
                                withStyle(
                                    SpanStyle(
                                        fontWeight = FontWeight.Bold,
                                        color = TemuTextPrimary
                                    )
                                ) {
                                    append(finderName)
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

            // Rating Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = TemuCardShape,
                colors = CardDefaults.cardColors(containerColor = TemuInputBg),
                elevation = CardDefaults.cardElevation(defaultElevation = TemuDimens.ElevationNone)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(TemuDimens.Spacing16),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.handover_rating_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TemuTextPrimary
                        )
                        Text(
                            text = stringResource(R.string.handover_rating_hint_tap),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Normal,
                            color = TemuTextMuted
                        )
                    }

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

                    // Stars
                    Row(horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)) {
                        (1..5).forEach { i ->
                            val isSelected = rating >= i
                            Icon(
                                imageVector = if (isSelected) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = stringResource(R.string.handover_cd_star, i),
                                tint = if (isSelected) TemuRatingStar else TemuRatingStarEmpty,
                                modifier = Modifier
                                    .size(TemuDimens.HandoverStarSize)
                                    .clickable { rating = i }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing12))

                    Text(
                        text = stringResource(R.string.handover_rating_instruction),
                        style = MaterialTheme.typography.bodySmall,
                        color = TemuTextMuted,
                        textAlign = TextAlign.Center
                    )

                    if (rating > 0) {
                        Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

                        OutlinedTextField(
                            value = comment,
                            onValueChange = { comment = it },
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.handover_rating_comment_placeholder),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TemuTextMuted
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(TemuDimens.HandoverCommentHeight),
                            shape = TemuInputShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor = TemuWhite,
                                focusedContainerColor = TemuWhite,
                                unfocusedBorderColor = Color.Transparent,
                                focusedBorderColor = TemuBlue
                            ),
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = TemuTextPrimary),
                            maxLines = 3
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing24))

            // Buttons
            TemuButton(
                text = stringResource(R.string.handover_btn_confirm),
                onClick = { onConfirm(rating, comment.ifBlank { null }) },
                enabled = true,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Verified,
                        contentDescription = null,
                        modifier = Modifier.size(TemuDimens.IconSizeMedium)
                    )
                }
            )

            Spacer(modifier = Modifier.height(TemuDimens.Spacing12))

            TemuButton(
                text = stringResource(R.string.handover_btn_cancel),
                onClick = onDismiss,
                variant = TemuButtonVariant.SECONDARY,
                containerColor = TemuInputBg,
                contentColor = TemuTextPrimary,
                showDefaultBorder = false
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HandoverConfirmDialogPreview() {
    TemuinTheme {
        HandoverConfirmDialog(
            claimDetail = ClaimDetail(
                claim = id.temuin.app.data.model.Claim("c-1", "r-1", "u-1", status = "completed", createdAt = "", updatedAt = ""),
                report = Report(id = "r-1", reporterId = "u-2", type = "found", categoryId = 4, title = "Kunci Motor Honda Vario", locationName = "Pos Satpam", eventAt = "", createdAt = "", updatedAt = ""),
                category = null,
                primaryPhotoUrl = null,
                claimant = null,
                reporter = id.temuin.app.data.model.Profile(id = "u-2", fullName = "Aris M"),
                questions = emptyList(),
                answers = emptyList(),
                evidence = emptyList(),
                evidenceUrls = emptyList(),
                handover = null
            ),
            onConfirm = { _, _ -> },
            onDismiss = {}
        )
    }
}
