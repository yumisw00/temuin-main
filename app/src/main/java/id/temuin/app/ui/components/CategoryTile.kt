package id.temuin.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuCategoryElektronikBg
import id.temuin.app.ui.theme.TemuCategoryElektronikIcon
import id.temuin.app.ui.theme.TemuCategoryHewanBg
import id.temuin.app.ui.theme.TemuCategoryHewanIcon
import id.temuin.app.ui.theme.TemuCategoryKunciBg
import id.temuin.app.ui.theme.TemuCategoryKunciIcon
import id.temuin.app.ui.theme.TemuCategoryShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputShape
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

@Composable
fun CategoryTile(
    label: String,
    icon: ImageVector,
    iconContainerBg: Color,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(TemuDimens.CategoryTileHeight)
            .clickable(onClick = onClick),
        shape = TemuCategoryShape,
        colors = CardDefaults.cardColors(
            containerColor = TemuWhite
        ),
        border = BorderStroke(
            width = TemuDimens.BorderThin,
            color = TemuBorder
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = TemuDimens.ElevationNone
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = TemuDimens.Spacing12, horizontal = TemuDimens.Spacing8),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(TemuDimens.CategoryTileIconBoxSize)
                    .background(color = iconContainerBg, shape = TemuInputShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(TemuDimens.CategoryTileIconSize),
                    tint = iconTint
                )
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing8))

            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                fontWeight = FontWeight.SemiBold,
                color = TemuTextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(name = "CategoryTile - 3 Kategori", showBackground = true)
@Composable
private fun CategoryTileRowPreview() {
    TemuinTheme {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(TemuDimens.Spacing16),
            horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
        ) {
            CategoryTile(
                label = "Elektronik",
                icon = Icons.Outlined.Devices,
                iconContainerBg = TemuCategoryElektronikBg,
                iconTint = TemuCategoryElektronikIcon,
                onClick = {},
                modifier = Modifier.weight(1f)
            )
            CategoryTile(
                label = "Kunci & Kendaraan",
                icon = Icons.Outlined.VpnKey,
                iconContainerBg = TemuCategoryKunciBg,
                iconTint = TemuCategoryKunciIcon,
                onClick = {},
                modifier = Modifier.weight(1f)
            )
            CategoryTile(
                label = "Hewan",
                icon = Icons.Outlined.Pets,
                iconContainerBg = TemuCategoryHewanBg,
                iconTint = TemuCategoryHewanIcon,
                onClick = {},
                modifier = Modifier.weight(1f)
            )
        }
    }
}
