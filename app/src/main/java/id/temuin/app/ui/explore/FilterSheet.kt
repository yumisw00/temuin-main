package id.temuin.app.ui.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.ManageSearch
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material.icons.outlined.Watch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import id.temuin.app.R
import id.temuin.app.data.model.Category
import id.temuin.app.ui.components.FilterSegmentOption
import id.temuin.app.ui.components.FilterSegmentedControl
import id.temuin.app.ui.components.TemuChip
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBannerShape
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBottomSheetShape
import id.temuin.app.ui.theme.TemuButtonShape
import id.temuin.app.ui.theme.TemuChipShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuInputShape
import id.temuin.app.ui.theme.TemuSuccess
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme
import id.temuin.app.util.TimeUtils

data class FilterCriteria(
    val type: String? = null, // "all", "lost", "found"
    val categoryId: Int? = null,
    val sortDescending: Boolean = true,
    val dateFromMillis: Long? = null,
    val dateToMillis: Long? = null
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterSheet(
    initialCriteria: FilterCriteria,
    categories: List<Category>,
    onApply: (FilterCriteria) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    matchedCount: Int = 0
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedType by remember(initialCriteria) {
        mutableStateOf(initialCriteria.type ?: "all")
    }
    var selectedCategoryId by remember(initialCriteria) {
        mutableStateOf(initialCriteria.categoryId)
    }
    var sortDescending by remember(initialCriteria) {
        mutableStateOf(initialCriteria.sortDescending)
    }
    var dateFromMillis by remember(initialCriteria) {
        mutableStateOf(initialCriteria.dateFromMillis)
    }
    var dateToMillis by remember(initialCriteria) {
        mutableStateOf(initialCriteria.dateToMillis)
    }
    var pickingDateTarget by remember { mutableStateOf<String?>(null) }

    val selectedCategoryName = categories.find { it.id == selectedCategoryId }?.name

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = TemuBottomSheetShape,
        containerColor = TemuWhite,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = TemuDimens.ScreenHorizontalPadding)
                .navigationBarsPadding()
                .padding(bottom = TemuDimens.Spacing24)
        ) {
            // Header Sheet
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(TemuDimens.IconButtonSize)
                            .background(color = TemuInputBg, shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = null,
                            tint = TemuBlue,
                            modifier = Modifier.size(TemuDimens.IconSizeMedium)
                        )
                    }

                    Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

                    Column {
                        Text(
                            text = stringResource(id = R.string.filter_sheet_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TemuTextPrimary
                        )
                        Text(
                            text = stringResource(id = R.string.filter_sheet_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuTextSecondary
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(TemuDimens.Spacing36)
                        .background(color = TemuInputBg, shape = CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(id = R.string.btn_close),
                        tint = TemuTextSecondary,
                        modifier = Modifier.size(TemuDimens.ChipIconSize)
                    )
                }
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing24))

            // 1. Status Laporan (tanpa border pada opsi tidak terpilih, teks status berwarna)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(id = R.string.filter_status_label),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TemuTextPrimary
                )
                Text(
                    text = stringResource(id = R.string.filter_status_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = TemuTextSecondary
                )
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing12))

            val segmentOptions = listOf(
                FilterSegmentOption(
                    id = "all",
                    label = stringResource(id = R.string.filter_status_all),
                    unselectedTextColor = TemuTextSecondary
                ),
                FilterSegmentOption(
                    id = "lost",
                    label = stringResource(id = R.string.filter_status_lost),
                    dotColor = TemuBadgeLostText,
                    unselectedTextColor = TemuBadgeLostText
                ),
                FilterSegmentOption(
                    id = "found",
                    label = stringResource(id = R.string.filter_status_found),
                    dotColor = TemuSuccess,
                    unselectedTextColor = TemuSuccess
                )
            )

            FilterSegmentedControl(
                options = segmentOptions,
                selectedOptionId = selectedType,
                onOptionSelected = { selectedType = it }
            )

            Spacer(modifier = Modifier.height(TemuDimens.Spacing24))

            // 2. Kategori Barang (chip pil + ikon kategori kiri + centang kanan + tanpa border saat nonaktif)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(id = R.string.filter_category_label),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TemuTextPrimary
                )
                if (selectedCategoryId != null) {
                    Text(
                        text = stringResource(id = R.string.filter_category_selected_count, 1),
                        style = MaterialTheme.typography.bodySmall,
                        color = TemuBlue,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing12))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8),
                verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8),
                modifier = Modifier.fillMaxWidth()
            ) {
                categories.forEach { category ->
                    val isSelected = selectedCategoryId == category.id
                    TemuChip(
                        label = category.name,
                        selected = isSelected,
                        onClick = {
                            selectedCategoryId = if (isSelected) null else category.id
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = getFilterCategoryIcon(category.slug),
                                contentDescription = null,
                                modifier = Modifier.size(TemuDimens.ChipIconSize)
                            )
                        },
                        showCheckmarkOnSelected = true,
                        shape = TemuChipShape,
                        unselectedBorderColor = null
                    )
                }
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing24))

            // 3. Rentang Tanggal Penemuan (Dari & Sampai)
            Text(
                text = stringResource(id = R.string.filter_date_range_label),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = TemuTextPrimary
            )

            Spacer(modifier = Modifier.height(TemuDimens.Spacing12))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
            ) {
                DateRangeInputBox(
                    label = stringResource(id = R.string.filter_date_from),
                    valueText = dateFromMillis?.let { TimeUtils.formatDate(it) }
                        ?: stringResource(id = R.string.filter_date_placeholder),
                    isPlaceholder = dateFromMillis == null,
                    icon = Icons.Outlined.CalendarToday,
                    onClick = { pickingDateTarget = "from" },
                    modifier = Modifier.weight(1f)
                )

                DateRangeInputBox(
                    label = stringResource(id = R.string.filter_date_to),
                    valueText = dateToMillis?.let { TimeUtils.formatDate(it) }
                        ?: stringResource(id = R.string.filter_date_today),
                    isPlaceholder = false,
                    icon = Icons.Outlined.EventAvailable,
                    onClick = { pickingDateTarget = "to" },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

            // 4. Kartu Ringkasan Jumlah Barang Cocok
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = TemuInputBg, shape = TemuBannerShape)
                    .padding(TemuDimens.Spacing14),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(TemuDimens.RadarIconBoxSize)
                        .clip(TemuInputShape)
                        .background(TemuBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ManageSearch,
                        contentDescription = null,
                        tint = TemuWhite,
                        modifier = Modifier.size(TemuDimens.IconSizeLarge)
                    )
                }

                Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(id = R.string.filter_match_info, matchedCount),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TemuTextPrimary
                    )
                    Spacer(modifier = Modifier.height(TemuDimens.Spacing2))
                    Text(
                        text = if (selectedCategoryName != null) {
                            stringResource(id = R.string.filter_match_subtitle_category, selectedCategoryName)
                        } else {
                            stringResource(id = R.string.filter_match_subtitle_all)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TemuTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing24))

            // Tombol Bawah: Reset & Terapkan
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        selectedType = "all"
                        selectedCategoryId = null
                        sortDescending = true
                        dateFromMillis = null
                        dateToMillis = null
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(TemuDimens.ChipIconSize),
                        tint = TemuTextSecondary
                    )
                    Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                    Text(
                        text = stringResource(id = R.string.filter_reset_btn),
                        style = MaterialTheme.typography.labelLarge,
                        color = TemuTextSecondary
                    )
                }

                Button(
                    onClick = {
                        onApply(
                            FilterCriteria(
                                type = if (selectedType == "all") null else selectedType,
                                categoryId = selectedCategoryId,
                                sortDescending = sortDescending,
                                dateFromMillis = dateFromMillis,
                                dateToMillis = dateToMillis
                            )
                        )
                    },
                    modifier = Modifier
                        .weight(1.4f)
                        .height(TemuDimens.ButtonHeight),
                    shape = TemuButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = TemuBlue)
                ) {
                    Text(
                        text = stringResource(id = R.string.filter_apply_btn),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = TemuWhite
                    )
                    Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(TemuDimens.ChipIconSize),
                        tint = TemuWhite
                    )
                }
            }
        }
    }

    if (pickingDateTarget != null) {
        val initialMillis = if (pickingDateTarget == "from") dateFromMillis else dateToMillis
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { pickingDateTarget = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        val picked = datePickerState.selectedDateMillis
                        if (pickingDateTarget == "from") {
                            dateFromMillis = picked
                        } else {
                            dateToMillis = picked
                        }
                        pickingDateTarget = null
                    }
                ) {
                    Text(text = stringResource(id = R.string.btn_apply))
                }
            },
            dismissButton = {
                TextButton(onClick = { pickingDateTarget = null }) {
                    Text(text = stringResource(id = R.string.btn_close))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun DateRangeInputBox(
    label: String,
    valueText: String,
    isPlaceholder: Boolean,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TemuTextSecondary
        )
        Spacer(modifier = Modifier.height(TemuDimens.Spacing6))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(TemuDimens.SearchBarHeight)
                .clip(TemuInputShape)
                .background(TemuInputBg)
                .clickable(onClick = onClick)
                .padding(horizontal = TemuDimens.Spacing12),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TemuBlue,
                modifier = Modifier.size(TemuDimens.ChipIconSize)
            )
            Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
            Text(
                text = valueText,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = if (isPlaceholder) TemuTextMuted else TemuTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

internal fun getFilterCategoryIcon(slug: String): ImageVector {
    return when (slug) {
        "elektronik" -> Icons.Outlined.Devices
        "dokumen" -> Icons.Outlined.Description
        "dompet" -> Icons.Outlined.AccountBalanceWallet
        "kunci" -> Icons.Outlined.VpnKey
        "aksesoris" -> Icons.Outlined.Watch
        "hewan" -> Icons.Outlined.Pets
        else -> Icons.Outlined.MoreHoriz
    }
}

@Preview(showBackground = true)
@Composable
private fun FilterSheetPreview() {
    TemuinTheme {
        FilterSheet(
            initialCriteria = FilterCriteria(type = "found", categoryId = 4),
            categories = listOf(
                Category(id = 1, slug = "elektronik", name = "Elektronik"),
                Category(id = 2, slug = "dokumen", name = "Dokumen & ID"),
                Category(id = 3, slug = "dompet", name = "Dompet & Tas"),
                Category(id = 4, slug = "kunci", name = "Kunci & Kendaraan"),
                Category(id = 5, slug = "aksesoris", name = "Aksesoris"),
                Category(id = 6, slug = "hewan", name = "Hewan"),
                Category(id = 7, slug = "lainnya", name = "Lainnya")
            ),
            onApply = {},
            onDismiss = {},
            matchedCount = 12
        )
    }
}
