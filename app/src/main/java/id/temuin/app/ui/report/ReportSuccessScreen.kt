package id.temuin.app.ui.report

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import id.temuin.app.R
import id.temuin.app.ui.components.ErrorStateView
import id.temuin.app.ui.components.StatusBadge
import id.temuin.app.ui.components.StatusBadgeVariant
import id.temuin.app.ui.components.TemuButton
import id.temuin.app.ui.components.TemuTopBar
import id.temuin.app.ui.theme.TemuBadgeFoundText
import id.temuin.app.ui.theme.TemuBannerIconShape
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBlueLight
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuCardShape
import id.temuin.app.ui.theme.TemuChipShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuDivider
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuOrange
import id.temuin.app.ui.theme.TemuSmallButtonShape
import id.temuin.app.ui.theme.TemuSuccess
import id.temuin.app.ui.theme.TemuSuccessLight
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

@Composable
fun ReportSuccessScreen(
    modifier: Modifier = Modifier,
    viewModel: ReportSuccessViewModel = hiltViewModel(),
    onNavigateToDetail: (String) -> Unit = {},
    onNavigateToHome: () -> Unit = {},
    onProfileClick: (() -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler {
        onNavigateToHome()
    }

    ReportSuccessContent(
        modifier = modifier,
        uiState = uiState,
        onViewReportClick = { onNavigateToDetail(uiState.reportId) },
        onHomeClick = onNavigateToHome,
        onRetry = viewModel::retry,
        onProfileClick = onProfileClick
    )
}

@Composable
fun ReportSuccessContent(
    modifier: Modifier = Modifier,
    uiState: ReportSuccessUiState,
    onViewReportClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onRetry: () -> Unit = {},
    onProfileClick: (() -> Unit)? = null
) {
    val isContentReady = !uiState.isLoading && uiState.error == null

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                TemuTopBar(
                    title = stringResource(id = R.string.report_success_topbar),
                    onBackClick = onHomeClick,
                    actions = if (onProfileClick != null) {
                        {
                            IconButton(
                                onClick = onProfileClick,
                                modifier = Modifier
                                    .size(TemuDimens.Spacing40)
                                    .clip(CircleShape)
                                    .background(TemuBlue)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = stringResource(id = R.string.report_success_cd_profile),
                                    tint = TemuWhite,
                                    modifier = Modifier.size(TemuDimens.IconSizeMedium)
                                )
                            }
                        }
                    } else {
                        null
                    }
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(TemuDimens.DividerThickness)
                        .background(TemuDivider)
                )
            }
        },
        bottomBar = {
            if (isContentReady) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = TemuBgLight
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(
                                horizontal = TemuDimens.Spacing16,
                                vertical = TemuDimens.Spacing12
                            ),
                        verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing10)
                    ) {
                        TemuButton(
                            text = stringResource(id = R.string.report_success_btn_view_report),
                            onClick = onViewReportClick,
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(TemuDimens.IconSizeMedium)
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        TemuButton(
                            text = stringResource(id = R.string.report_success_btn_home),
                            onClick = onHomeClick,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Home,
                                    contentDescription = null,
                                    tint = TemuTextSecondary,
                                    modifier = Modifier.size(TemuDimens.IconSizeMedium)
                                )
                            },
                            containerColor = TemuWhite,
                            contentColor = TemuTextPrimary,
                            border = BorderStroke(TemuDimens.BorderThin, TemuBorder),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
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
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
                    ) {
                        CircularProgressIndicator(color = TemuBlue)
                        Text(
                            text = stringResource(id = R.string.report_success_loading),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TemuTextSecondary
                        )
                    }
                }
            }

            uiState.error != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    ErrorStateView(
                        message = uiState.error,
                        onRetry = onRetry
                    )
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(TemuDimens.Spacing16),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing16)
                ) {
                    // 1. Status Aktif & Terverifikasi (rata kiri, pil datar TemuInputBg tanpa border)
                    Surface(
                        modifier = Modifier.align(Alignment.Start),
                        shape = TemuChipShape,
                        color = TemuInputBg
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = TemuDimens.Spacing12,
                                vertical = TemuDimens.Spacing6
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing6)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(TemuDimens.Spacing8)
                                    .clip(CircleShape)
                                    .background(TemuBadgeFoundText)
                            )
                            Text(
                                text = stringResource(id = R.string.report_success_status),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = TemuBadgeFoundText
                            )
                        }
                    }

                    // 2. Ikon Centang Besar dengan gradasi hijau -> biru
                    Box(
                        modifier = Modifier
                            .size(TemuDimens.ReportSuccessCheckOuterSize)
                            .clip(CircleShape)
                            .background(TemuSuccessLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(TemuDimens.ReportSuccessCheckInnerSize)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(TemuSuccess, TemuBlue)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = TemuWhite,
                                modifier = Modifier.size(TemuDimens.ReportSuccessCheckIconSize)
                            )
                        }
                    }

                    // 3. Judul dan Subjudul Sukses (rata tengah)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing6)
                    ) {
                        Text(
                            text = stringResource(id = R.string.report_success_title),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = TemuTextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = stringResource(id = R.string.report_success_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TemuTextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = TemuDimens.Spacing16)
                        )
                    }

                    // 4. Kartu Ringkasan Laporan
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = TemuCardShape,
                        colors = CardDefaults.cardColors(containerColor = TemuWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = TemuDimens.ElevationLow),
                        border = BorderStroke(TemuDimens.BorderThin, TemuBorder.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // Garis aksen atas gradasi 3 warna: biru -> hijau -> oranye
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(TemuDimens.ReportSuccessAccentBarHeight)
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(TemuBlue, TemuSuccess, TemuOrange)
                                        )
                                    )
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(TemuDimens.Spacing16),
                                verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
                            ) {
                                // Baris ID (label abu-abu + kode hitam tebal) dan Tag pil "Baru Saja" berikon jam
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(
                                                SpanStyle(
                                                    color = TemuTextMuted,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            ) {
                                                append(stringResource(id = R.string.report_success_id_prefix))
                                            }
                                            withStyle(
                                                SpanStyle(
                                                    color = TemuTextPrimary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            ) {
                                                append("#${uiState.shortId}")
                                            }
                                        },
                                        style = MaterialTheme.typography.labelMedium
                                    )

                                    Surface(
                                        shape = TemuChipShape,
                                        color = TemuBlueLight
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(
                                                horizontal = TemuDimens.Spacing10,
                                                vertical = TemuDimens.Spacing4
                                            ),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing4)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.AccessTime,
                                                contentDescription = null,
                                                tint = TemuBlue,
                                                modifier = Modifier.size(TemuDimens.Spacing12)
                                            )
                                            Text(
                                                text = stringResource(id = R.string.report_success_badge_just_now),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TemuBlue,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }

                                // Info Barang (Foto + Teks)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (uiState.primaryPhotoUrl != null) {
                                        AsyncImage(
                                            model = uiState.primaryPhotoUrl,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(TemuDimens.ReportSuccessThumbSize)
                                                .clip(TemuSmallButtonShape)
                                                .border(
                                                    TemuDimens.BorderThin,
                                                    TemuBorder,
                                                    TemuSmallButtonShape
                                                )
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(TemuDimens.ReportSuccessThumbSize)
                                                .clip(TemuSmallButtonShape)
                                                .background(TemuInputBg),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Shield,
                                                contentDescription = null,
                                                tint = TemuTextMuted
                                            )
                                        }
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing4)
                                    ) {
                                        val isFound = uiState.type == "found"
                                        StatusBadge(
                                            variant = if (isFound) StatusBadgeVariant.DITEMUKAN
                                            else StatusBadgeVariant.HILANG,
                                            leadingIcon = if (isFound) Icons.Outlined.CheckCircle else null,
                                            showDot = !isFound
                                        )

                                        Text(
                                            text = uiState.title.ifBlank {
                                                stringResource(id = R.string.report_success_title_fallback)
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = TemuTextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing4)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.LocationOn,
                                                contentDescription = null,
                                                tint = TemuOrange,
                                                modifier = Modifier.size(TemuDimens.IconSizeSmall)
                                            )
                                            Text(
                                                text = uiState.locationName.ifBlank {
                                                    stringResource(id = R.string.report_success_location_fallback)
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TemuTextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                // Banner Validasi di dalam kartu
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = TemuBannerIconShape,
                                    color = TemuInputBg
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(
                                                horizontal = TemuDimens.Spacing12,
                                                vertical = TemuDimens.Spacing10
                                            ),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Shield,
                                                contentDescription = null,
                                                tint = TemuBlue,
                                                modifier = Modifier.size(TemuDimens.IconSizeSmall)
                                            )
                                            Text(
                                                text = stringResource(id = R.string.report_success_protected_questions),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TemuTextSecondary,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }

                                        Text(
                                            text = stringResource(
                                                id = R.string.report_success_questions_count,
                                                uiState.questionsCount
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TemuBlue,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 5. Kartu Langkah Selanjutnya (berlatar TemuInputBg dengan lingkaran nomor putih)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = TemuCardShape,
                        color = TemuInputBg
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(TemuDimens.Spacing16),
                            verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.RocketLaunch,
                                    contentDescription = null,
                                    tint = TemuBlue,
                                    modifier = Modifier.size(TemuDimens.IconSizeMedium)
                                )
                                Text(
                                    text = stringResource(id = R.string.report_success_next_steps_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TemuTextPrimary
                                )
                            }

                            NextStepRow(
                                number = 1,
                                text = stringResource(id = R.string.report_success_step_1)
                            )

                            NextStepRow(
                                number = 2,
                                text = stringResource(id = R.string.report_success_step_2)
                            )

                            NextStepRow(
                                number = 3,
                                text = stringResource(id = R.string.report_success_step_3)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing4))
                }
            }
        }
    }
}

@Composable
private fun NextStepRow(
    number: Int,
    text: String
) {
    val styledStepText = buildAnnotatedString {
        val colonIndex = text.indexOf(':')
        if (colonIndex >= 0) {
            withStyle(
                SpanStyle(
                    color = TemuTextPrimary,
                    fontWeight = FontWeight.Bold
                )
            ) {
                append(text.substring(0, colonIndex + 1))
            }
            append(text.substring(colonIndex + 1))
        } else {
            append(text)
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(TemuDimens.Spacing24)
                .clip(CircleShape)
                .background(TemuWhite),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = TemuBlue,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = styledStepText,
            style = MaterialTheme.typography.bodySmall,
            color = TemuTextSecondary,
            modifier = Modifier.weight(1f)
        )
    }
}

@Preview(name = "ReportSuccess - Preview", showBackground = true)
@Composable
private fun ReportSuccessPreview() {
    TemuinTheme {
        ReportSuccessContent(
            uiState = ReportSuccessUiState(
                reportId = "12345678",
                shortId = "TMU-88291",
                type = "found",
                title = "Kunci Motor Honda Vario Smartkey",
                locationName = "Lobby Gedung Utama Rektorat",
                questionsCount = 1
            )
        )
    }
}
