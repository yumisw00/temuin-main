package id.temuin.app.ui.report

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material.icons.outlined.Watch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.temuin.app.R
import id.temuin.app.data.model.Category
import id.temuin.app.ui.components.InfoBanner
import id.temuin.app.ui.components.ReportFooterBar
import id.temuin.app.ui.components.ReportStepBar
import id.temuin.app.ui.components.TemuChip
import id.temuin.app.ui.components.TemuTopBar
import id.temuin.app.ui.theme.TemuBadgeFoundText
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBlueLight
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuCardShape
import id.temuin.app.ui.theme.TemuDialogShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuInputShape
import id.temuin.app.ui.theme.TemuReputationBorder
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme
import id.temuin.app.util.TimeUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportDetailScreen(
    modifier: Modifier = Modifier,
    viewModel: ReportDetailViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateNext: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ReportDetailContent(
        modifier = modifier,
        uiState = uiState,
        onTitleChange = viewModel::onTitleChange,
        onCategorySelect = viewModel::onCategorySelect,
        onLocationChange = viewModel::onLocationChange,
        onDescriptionChange = viewModel::onDescriptionChange,
        onCustodyNoteChange = viewModel::onCustodyNoteChange,
        onOpenDatePicker = viewModel::openDatePicker,
        onOpenTimePicker = viewModel::openTimePicker,
        onBackClick = onNavigateBack,
        onNextClick = { viewModel.validateAndProceed(onValid = onNavigateNext) }
    )

    if (uiState.showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = uiState.eventDateMillis
        )
        DatePickerDialog(
            onDismissRequest = viewModel::dismissDatePicker,
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            viewModel.onDateSelected(it)
                        } ?: viewModel.dismissDatePicker()
                    }
                ) {
                    Text(
                        text = stringResource(id = R.string.report_picker_confirm),
                        color = TemuBlue,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissDatePicker) {
                    Text(
                        text = stringResource(id = R.string.report_picker_cancel),
                        color = TemuTextSecondary
                    )
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                title = {
                    Text(
                        text = stringResource(id = R.string.report_date_picker_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = TemuDimens.Spacing24, top = TemuDimens.Spacing16)
                    )
                }
            )
        }
    }

    if (uiState.showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = uiState.eventHour,
            initialMinute = uiState.eventMinute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = viewModel::dismissTimePicker,
            title = {
                Text(
                    text = stringResource(id = R.string.report_time_picker_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TemuTextPrimary
                )
            },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.onTimeSelected(
                            timePickerState.hour,
                            timePickerState.minute
                        )
                    }
                ) {
                    Text(
                        text = stringResource(id = R.string.report_picker_confirm),
                        color = TemuBlue,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissTimePicker) {
                    Text(
                        text = stringResource(id = R.string.report_picker_cancel),
                        color = TemuTextSecondary
                    )
                }
            },
            containerColor = TemuWhite,
            shape = TemuDialogShape
        )
    }
}

@Composable
fun ReportDetailContent(
    modifier: Modifier = Modifier,
    uiState: ReportDetailUiState,
    onTitleChange: (String) -> Unit = {},
    onCategorySelect: (Category) -> Unit = {},
    onLocationChange: (String) -> Unit = {},
    onDescriptionChange: (String) -> Unit = {},
    onCustodyNoteChange: (String) -> Unit = {},
    onOpenDatePicker: () -> Unit = {},
    onOpenTimePicker: () -> Unit = {},
    onBackClick: () -> Unit = {},
    onNextClick: () -> Unit = {}
) {
    val isFound = uiState.type == "found"

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                TemuTopBar(
                    title = stringResource(id = R.string.report_step_2_topbar),
                    onBackClick = onBackClick
                )
                ReportStepBar(
                    stepLabel = stringResource(id = R.string.report_step_2_title),
                    progress = 0.66f
                )
            }
        },
        bottomBar = {
            ReportFooterBar(
                backText = stringResource(id = R.string.report_btn_back),
                primaryText = stringResource(id = R.string.report_btn_next),
                onBackClick = onBackClick,
                onPrimaryClick = onNextClick,
                primaryEnabled = uiState.canProceed,
                primaryTrailingIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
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
            // 1. Kartu Judul Laporan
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
                        text = buildRequiredFieldLabel(stringResource(id = R.string.report_title_label)),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TemuTextPrimary
                    )

                    OutlinedTextField(
                        value = uiState.title,
                        onValueChange = onTitleChange,
                        placeholder = {
                            Text(
                                text = stringResource(id = R.string.report_title_placeholder),
                                color = TemuTextMuted,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        trailingIcon = {
                            if (uiState.title.isNotEmpty()) {
                                IconButton(onClick = { onTitleChange("") }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Cancel,
                                        contentDescription = stringResource(id = R.string.report_cd_clear_input),
                                        tint = TemuTextMuted,
                                        modifier = Modifier.size(TemuDimens.IconSizeMedium)
                                    )
                                }
                            }
                        },
                        isError = uiState.titleError != null,
                        shape = TemuInputShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = TemuInputBg,
                            unfocusedContainerColor = TemuInputBg,
                            focusedBorderColor = TemuBlue,
                            unfocusedBorderColor = TemuBorder,
                            errorBorderColor = TemuBadgeLostText
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = false,
                        maxLines = 2
                    )

                    if (uiState.titleError != null) {
                        Text(
                            text = uiState.titleError,
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuBadgeLostText
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing6)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = TemuTextMuted,
                                modifier = Modifier.size(TemuDimens.IconSizeSmall)
                            )
                            Text(
                                text = stringResource(id = R.string.report_title_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = TemuTextMuted
                            )
                        }
                    }
                }
            }

            // 2. Kartu Kategori Barang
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
                        text = buildRequiredFieldLabel(stringResource(id = R.string.report_category_label)),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TemuTextPrimary
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)
                    ) {
                        uiState.categories.forEach { category ->
                            val isSelected = uiState.categoryId == category.id
                            CategoryChip(
                                category = category,
                                isSelected = isSelected,
                                onClick = { onCategorySelect(category) }
                            )
                        }
                    }

                    if (uiState.categoryError != null) {
                        Text(
                            text = uiState.categoryError,
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuBadgeLostText
                        )
                    }
                }
            }

            // 3. Kartu Waktu Kejadian (Tanggal & Jam)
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
                        text = buildRequiredFieldLabel(
                            stringResource(
                                id = if (isFound) R.string.report_event_time_label_found
                                else R.string.report_event_time_label_lost
                            )
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TemuTextPrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
                    ) {
                        // Tombol Pemilih Tanggal
                        DateTimePickerBox(
                            label = stringResource(id = R.string.report_date_label),
                            value = TimeUtils.formatDate(uiState.eventDateMillis),
                            icon = Icons.Outlined.CalendarToday,
                            onClick = onOpenDatePicker,
                            modifier = Modifier.weight(1f)
                        )

                        // Tombol Pemilih Jam
                        DateTimePickerBox(
                            label = stringResource(id = R.string.report_time_label),
                            value = TimeUtils.formatTime(uiState.eventHour, uiState.eventMinute),
                            icon = Icons.Outlined.AccessTime,
                            onClick = onOpenTimePicker,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text(
                        text = stringResource(id = R.string.report_time_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = TemuTextMuted
                    )
                }
            }

            // 4. Kartu Lokasi Penemuan / Kehilangan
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
                        text = buildRequiredFieldLabel(
                            stringResource(
                                id = if (isFound) R.string.report_location_label_found
                                else R.string.report_location_label_lost
                            )
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TemuTextPrimary
                    )

                    OutlinedTextField(
                        value = uiState.locationName,
                        onValueChange = onLocationChange,
                        placeholder = {
                            Text(
                                text = stringResource(id = R.string.report_location_placeholder),
                                color = TemuTextMuted,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = TemuBlue,
                                modifier = Modifier.size(TemuDimens.IconSizeMedium)
                            )
                        },
                        trailingIcon = {
                            if (uiState.locationName.isNotEmpty()) {
                                IconButton(onClick = { onLocationChange("") }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Cancel,
                                        contentDescription = stringResource(id = R.string.report_cd_clear_input),
                                        tint = TemuTextMuted,
                                        modifier = Modifier.size(TemuDimens.IconSizeMedium)
                                    )
                                }
                            }
                        },
                        isError = uiState.locationError != null,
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

                    if (uiState.locationError != null) {
                        Text(
                            text = uiState.locationError,
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuBadgeLostText
                        )
                    } else {
                        Text(
                            text = stringResource(id = R.string.report_location_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuTextMuted
                        )
                    }
                }
            }

            // 5. Kartu Deskripsi & Ciri-Ciri Utama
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
                        text = buildRequiredFieldLabel(stringResource(id = R.string.report_desc_label)),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TemuTextPrimary
                    )

                    OutlinedTextField(
                        value = uiState.description,
                        onValueChange = onDescriptionChange,
                        placeholder = {
                            Text(
                                text = stringResource(id = R.string.report_desc_placeholder),
                                color = TemuTextMuted,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        isError = uiState.descriptionError != null,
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
                            .height(TemuDimens.ReportDescFieldHeight),
                        minLines = 4,
                        maxLines = 8
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing6)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = null,
                                tint = TemuBadgeFoundText,
                                modifier = Modifier.size(TemuDimens.IconSizeSmall)
                            )
                            Text(
                                text = stringResource(id = R.string.report_desc_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = TemuTextSecondary
                            )
                        }

                        Spacer(modifier = Modifier.width(TemuDimens.Spacing8))

                        Text(
                            text = stringResource(
                                id = R.string.report_char_counter,
                                uiState.description.length,
                                ReportDetailViewModel.MAX_DESCRIPTION_LENGTH
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuTextMuted
                        )
                    }

                    if (uiState.descriptionError != null) {
                        Text(
                            text = uiState.descriptionError,
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuBadgeLostText
                        )
                    }
                }
            }

            // 6. Catatan Penitipan (Hanya jika jenis = Ditemukan)
            if (isFound) {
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
                            text = stringResource(id = R.string.report_custody_label),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TemuTextPrimary
                        )

                        OutlinedTextField(
                            value = uiState.custodyNote,
                            onValueChange = onCustodyNoteChange,
                            placeholder = {
                                Text(
                                    text = stringResource(id = R.string.report_custody_placeholder),
                                    color = TemuTextMuted,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            },
                            trailingIcon = {
                                if (uiState.custodyNote.isNotEmpty()) {
                                    IconButton(onClick = { onCustodyNoteChange("") }) {
                                        Icon(
                                            imageVector = Icons.Outlined.Cancel,
                                            contentDescription = stringResource(id = R.string.report_cd_clear_input),
                                            tint = TemuTextMuted,
                                            modifier = Modifier.size(TemuDimens.IconSizeMedium)
                                        )
                                    }
                                }
                            },
                            shape = TemuInputShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = TemuInputBg,
                                unfocusedContainerColor = TemuInputBg,
                                focusedBorderColor = TemuBlue,
                                unfocusedBorderColor = TemuBorder
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Text(
                            text = stringResource(id = R.string.report_custody_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuTextMuted
                        )
                    }
                }
            }

            // 7. Info banner keamanan (memakai InfoBanner bersama dengan sorotan biru tebal pada "temu.in")
            val securityInfoText = stringResource(id = R.string.report_security_info)
            val securityHighlight = stringResource(id = R.string.report_security_highlight)
            val annotatedSecurityInfo = buildAnnotatedString {
                val highlightIndex = securityInfoText.indexOf(securityHighlight)
                if (highlightIndex >= 0) {
                    append(securityInfoText.substring(0, highlightIndex))
                    withStyle(
                        SpanStyle(
                            color = TemuBlue,
                            fontWeight = FontWeight.Bold
                        )
                    ) {
                        append(securityHighlight)
                    }
                    append(securityInfoText.substring(highlightIndex + securityHighlight.length))
                } else {
                    append(securityInfoText)
                }
            }

            InfoBanner(
                title = null,
                description = securityInfoText,
                annotatedDescription = annotatedSecurityInfo,
                icon = Icons.Outlined.Shield,
                iconTint = TemuBlue,
                containerColor = TemuBlueLight,
                border = BorderStroke(TemuDimens.BorderThin, TemuReputationBorder)
            )
        }
    }
}

@Composable
private fun DateTimePickerBox(
    label: String,
    value: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing4)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TemuTextMuted
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(TemuInputShape)
                .clickable(onClick = onClick),
            shape = TemuInputShape,
            color = TemuWhite,
            border = BorderStroke(TemuDimens.BorderThin, TemuBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = TemuDimens.Spacing12, vertical = TemuDimens.Spacing14),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = TemuBlue,
                    modifier = Modifier.size(TemuDimens.IconSizeMedium)
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TemuTextPrimary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun CategoryChip(
    category: Category,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val icon = when (category.slug) {
        "elektronik" -> Icons.Outlined.Devices
        "dokumen" -> Icons.Outlined.Description
        "dompet" -> Icons.Outlined.AccountBalanceWallet
        "kunci" -> Icons.Outlined.VpnKey
        "aksesoris" -> Icons.Outlined.Watch
        "hewan" -> Icons.Outlined.Pets
        else -> Icons.Outlined.Info
    }

    TemuChip(
        label = category.name,
        selected = isSelected,
        onClick = onClick,
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(TemuDimens.IconSizeSmall)
            )
        },
        showCheckmarkOnSelected = false,
        shape = TemuInputShape,
        unselectedContainerColor = TemuWhite,
        unselectedContentColor = TemuTextSecondary,
        unselectedBorderColor = TemuBorder
    )
}

@Preview(name = "ReportDetail - Preview", showBackground = true)
@Composable
private fun ReportDetailPreview() {
    TemuinTheme {
        ReportDetailContent(
            uiState = ReportDetailUiState(
                type = "found",
                title = "Kunci Motor Honda Vario dengan Dompet STNK",
                categoryId = 1,
                locationName = "Lobby Gedung Utama Rektorat",
                description = "Ditemukan di bangku tunggu dekat pintu masuk utama.",
                categories = listOf(
                    Category(id = 1, slug = "elektronik", name = "Elektronik", sortOrder = 1),
                    Category(id = 2, slug = "dokumen", name = "Dokumen & ID", sortOrder = 2),
                    Category(id = 3, slug = "dompet", name = "Dompet", sortOrder = 3)
                ),
                canProceed = true
            )
        )
    }
}

@Preview(name = "CategoryChip - Terpilih & Tidak Terpilih", showBackground = true)
@Composable
private fun CategoryChipPreview() {
    TemuinTheme {
        Row(
            modifier = Modifier.padding(TemuDimens.Spacing16),
            horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)
        ) {
            CategoryChip(
                category = Category(id = 1, slug = "elektronik", name = "Elektronik", sortOrder = 1),
                isSelected = true,
                onClick = {}
            )
            CategoryChip(
                category = Category(id = 2, slug = "dokumen", name = "Dokumen & ID", sortOrder = 2),
                isSelected = false,
                onClick = {}
            )
        }
    }
}
