package id.temuin.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.unit.sp
import id.temuin.app.R
import id.temuin.app.ui.theme.StrokeThin
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuChipShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuInputShape
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

@Composable
fun TemuChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable (() -> Unit)? = null,
    showCheckmarkOnSelected: Boolean = true,
    shape: Shape = TemuInputShape,
    enabled: Boolean = true,
    selectedContainerColor: Color = TemuBlue,
    unselectedContainerColor: Color = TemuInputBg,
    selectedContentColor: Color = TemuWhite,
    unselectedContentColor: Color = TemuTextPrimary,
    unselectedBorderColor: Color? = TemuBorder
) {
    val backgroundColor = if (selected) selectedContainerColor else unselectedContainerColor
    val contentColor = if (selected) selectedContentColor else unselectedContentColor
    val borderColor = if (selected) selectedContainerColor else unselectedBorderColor
    val selectedDesc = if (selected) stringResource(id = R.string.cd_selected) else null

    val borderModifier = if (borderColor != null) {
        Modifier.border(width = StrokeThin, color = borderColor, shape = shape)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .height(TemuDimens.ChipHeight)
            .background(color = backgroundColor, shape = shape)
            .then(borderModifier)
            .clip(shape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
                role = Role.Checkbox,
                onClick = onClick
            )
            .padding(
                horizontal = TemuDimens.ChipPaddingHorizontal,
                vertical = TemuDimens.ChipPaddingVertical
            )
            .semantics {
                if (selectedDesc != null) {
                    contentDescription = "$label, $selectedDesc"
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides contentColor) {
                    leadingIcon()
                }
                Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
            }

            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = contentColor
            )

            if (selected && showCheckmarkOnSelected) {
                Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier.size(TemuDimens.IconSizeSmall),
                    tint = contentColor
                )
            }
        }
    }
}

@Preview(name = "TemuChip - Unselected Tanpa Ikon", showBackground = true)
@Composable
private fun TemuChipUnselectedNoIconPreview() {
    TemuinTheme {
        TemuChip(label = "Lainnya", selected = false, onClick = {})
    }
}

@Preview(name = "TemuChip - Unselected Dengan Ikon", showBackground = true)
@Composable
private fun TemuChipUnselectedWithIconPreview() {
    TemuinTheme {
        TemuChip(
            label = "Elektronik",
            selected = false,
            onClick = {},
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Devices,
                    contentDescription = null,
                    modifier = Modifier.size(TemuDimens.ChipIconSize),
                    tint = TemuTextPrimary
                )
            }
        )
    }
}

@Preview(name = "TemuChip - Selected Tanpa Ikon", showBackground = true)
@Composable
private fun TemuChipSelectedNoIconPreview() {
    TemuinTheme {
        TemuChip(label = "Semua Area", selected = true, onClick = {}, showCheckmarkOnSelected = false, shape = TemuChipShape)
    }
}

@Preview(name = "TemuChip - Selected Dengan Ikon & Centang", showBackground = true)
@Composable
private fun TemuChipSelectedWithIconPreview() {
    TemuinTheme {
        TemuChip(
            label = "Kunci & Kendaraan",
            selected = true,
            onClick = {},
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.VpnKey,
                    contentDescription = null,
                    modifier = Modifier.size(TemuDimens.ChipIconSize),
                    tint = TemuWhite
                )
            }
        )
    }
}

@Preview(name = "TemuChip - Perbandingan Terpilih & Tidak Terpilih", showBackground = true)
@Composable
private fun TemuChipComparisonPreview() {
    TemuinTheme {
        Row(
            modifier = Modifier.padding(TemuDimens.Spacing16),
            horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)
        ) {
            TemuChip(
                label = "Tidak Terpilih",
                selected = false,
                onClick = {}
            )
            TemuChip(
                label = "Terpilih",
                selected = true,
                onClick = {}
            )
        }
    }
}
