package id.temuin.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import id.temuin.app.R
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuChipShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuSuccess
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

data class FilterSegmentOption(
    val id: String,
    val label: String,
    val dotColor: Color? = null,
    val unselectedTextColor: Color? = null
)

@Composable
fun FilterSegmentedControl(
    options: List<FilterSegmentOption>,
    selectedOptionId: String,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    trackShape: Shape = TemuChipShape,
    itemShape: Shape = TemuChipShape
) {
    val selectedDesc = stringResource(id = R.string.cd_selected)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(TemuDimens.SegmentedControlHeight)
            .background(color = TemuInputBg, shape = trackShape)
            .padding(TemuDimens.SegmentedControlPadding)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEach { option ->
                val isSelected = option.id == selectedOptionId
                val backgroundColor = if (isSelected) TemuBlue else Color.Transparent

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(
                            color = backgroundColor,
                            shape = itemShape
                        )
                        .clip(itemShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.RadioButton,
                            onClick = { onOptionSelected(option.id) }
                        )
                        .semantics {
                            if (isSelected) {
                                contentDescription = "${option.label}, $selectedDesc"
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (isSelected) {
                            if (option.dotColor != null) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(TemuDimens.IconSizeSmall),
                                    tint = TemuWhite
                                )
                                Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                            }
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = TemuWhite
                            )
                        } else {
                            if (option.dotColor != null) {
                                Box(
                                    modifier = Modifier
                                        .size(TemuDimens.SegmentedDotSize)
                                        .background(color = option.dotColor, shape = CircleShape)
                                )
                                Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                            }
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Medium,
                                color = option.unselectedTextColor
                                    ?: if (option.dotColor != null) TemuTextPrimary else TemuTextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "FilterSegmentedControl - Ditemukan Terpilih", showBackground = true)
@Composable
private fun FilterSegmentedControlFoundPreview() {
    TemuinTheme {
        Box(modifier = Modifier.padding(TemuDimens.Spacing16)) {
            FilterSegmentedControl(
                options = listOf(
                    FilterSegmentOption(id = "semua", label = "Semua"),
                    FilterSegmentOption(id = "hilang", label = "Hilang", dotColor = TemuBadgeLostText),
                    FilterSegmentOption(id = "ditemukan", label = "Ditemukan", dotColor = TemuSuccess)
                ),
                selectedOptionId = "ditemukan",
                onOptionSelected = {}
            )
        }
    }
}

@Preview(name = "FilterSegmentedControl - Hilang Terpilih", showBackground = true)
@Composable
private fun FilterSegmentedControlLostPreview() {
    TemuinTheme {
        Box(modifier = Modifier.padding(TemuDimens.Spacing16)) {
            FilterSegmentedControl(
                options = listOf(
                    FilterSegmentOption(id = "semua", label = "Semua"),
                    FilterSegmentOption(id = "hilang", label = "Hilang", dotColor = TemuBadgeLostText),
                    FilterSegmentOption(id = "ditemukan", label = "Ditemukan", dotColor = TemuSuccess)
                ),
                selectedOptionId = "hilang",
                onOptionSelected = {}
            )
        }
    }
}

@Preview(name = "FilterSegmentedControl - Semua Terpilih", showBackground = true)
@Composable
private fun FilterSegmentedControlAllPreview() {
    TemuinTheme {
        Box(modifier = Modifier.padding(TemuDimens.Spacing16)) {
            FilterSegmentedControl(
                options = listOf(
                    FilterSegmentOption(id = "semua", label = "Semua"),
                    FilterSegmentOption(id = "hilang", label = "Hilang", dotColor = TemuBadgeLostText),
                    FilterSegmentOption(id = "ditemukan", label = "Ditemukan", dotColor = TemuSuccess)
                ),
                selectedOptionId = "semua",
                onOptionSelected = {}
            )
        }
    }
}

@Preview(name = "FilterSegmentedControl - 2 Opsi", showBackground = true)
@Composable
private fun FilterSegmentedControlTwoOptionsPreview() {
    TemuinTheme {
        Box(modifier = Modifier.padding(TemuDimens.Spacing16)) {
            FilterSegmentedControl(
                options = listOf(
                    FilterSegmentOption(id = "hilang", label = "Barang Hilang", dotColor = TemuBadgeLostText),
                    FilterSegmentOption(id = "temuan", label = "Barang Temuan", dotColor = TemuSuccess)
                ),
                selectedOptionId = "hilang",
                onOptionSelected = {}
            )
        }
    }
}

@Preview(name = "FilterSegmentedControl - Terpilih & Tidak Terpilih (Semua / Aktif / Selesai)", showBackground = true)
@Composable
private fun FilterSegmentedControlBothStatesPreview() {
    TemuinTheme {
        Column(
            modifier = Modifier.padding(TemuDimens.Spacing16),
            verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
        ) {
            FilterSegmentedControl(
                options = listOf(
                    FilterSegmentOption(id = "semua", label = "Semua"),
                    FilterSegmentOption(id = "aktif", label = "Aktif"),
                    FilterSegmentOption(id = "selesai", label = "Selesai")
                ),
                selectedOptionId = "aktif",
                onOptionSelected = {}
            )
        }
    }
}
