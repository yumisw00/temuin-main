package id.temuin.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import id.temuin.app.R
import id.temuin.app.ui.theme.TemuBadgeCompletedBg
import id.temuin.app.ui.theme.TemuBadgeCompletedText
import id.temuin.app.ui.theme.TemuBadgeFoundBg
import id.temuin.app.ui.theme.TemuBadgeFoundText
import id.temuin.app.ui.theme.TemuBadgeLostBg
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBadgePendingBg
import id.temuin.app.ui.theme.TemuBadgePendingText
import id.temuin.app.ui.theme.TemuBadgeProcessingBg
import id.temuin.app.ui.theme.TemuBadgeProcessingText
import id.temuin.app.ui.theme.TemuChipShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuinTheme

enum class StatusBadgeVariant {
    HILANG,
    DITEMUKAN,
    DIPROSES,
    SELESAI,
    MENUNGGU_VERIFIKASI
}

@Composable
fun StatusBadge(
    variant: StatusBadgeVariant,
    modifier: Modifier = Modifier,
    customText: String? = null,
    shape: Shape = TemuChipShape,
    showDot: Boolean = false,
    leadingIcon: ImageVector? = null,
    containerColor: Color? = null,
    contentColor: Color? = null
) {
    val (backgroundColor, textColor, defaultTextRes) = when (variant) {
        StatusBadgeVariant.HILANG -> Triple(
            TemuBadgeLostBg,
            TemuBadgeLostText,
            R.string.status_hilang
        )
        StatusBadgeVariant.DITEMUKAN -> Triple(
            TemuBadgeFoundBg,
            TemuBadgeFoundText,
            R.string.status_ditemukan
        )
        StatusBadgeVariant.DIPROSES -> Triple(
            TemuBadgeProcessingBg,
            TemuBadgeProcessingText,
            R.string.status_diproses
        )
        StatusBadgeVariant.SELESAI -> Triple(
            TemuBadgeCompletedBg,
            TemuBadgeCompletedText,
            R.string.status_selesai
        )
        StatusBadgeVariant.MENUNGGU_VERIFIKASI -> Triple(
            TemuBadgePendingBg,
            TemuBadgePendingText,
            R.string.status_menunggu_verifikasi
        )
    }

    val resolvedBgColor = containerColor ?: backgroundColor
    val resolvedTextColor = contentColor ?: textColor
    val label = customText ?: stringResource(id = defaultTextRes)

    Row(
        modifier = modifier
            .background(color = resolvedBgColor, shape = shape)
            .padding(
                horizontal = TemuDimens.Spacing10,
                vertical = TemuDimens.BadgePaddingVertical
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = resolvedTextColor,
                modifier = Modifier.size(TemuDimens.Spacing12)
            )
            Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
        } else if (showDot) {
            Box(
                modifier = Modifier
                    .size(TemuDimens.BadgeDotSize)
                    .background(color = resolvedTextColor, shape = CircleShape)
            )
            Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = resolvedTextColor
        )
    }
}

@Preview(name = "StatusBadge - Semua Varian", showBackground = true)
@Composable
private fun StatusBadgeAllVariantsPreview() {
    TemuinTheme {
        Column(modifier = Modifier.padding(TemuDimens.Spacing16)) {
            Row {
                StatusBadge(variant = StatusBadgeVariant.HILANG)
                Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                StatusBadge(variant = StatusBadgeVariant.DITEMUKAN)
                Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                StatusBadge(variant = StatusBadgeVariant.DIPROSES)
            }
            Spacer(modifier = Modifier.height(TemuDimens.Spacing8))
            Row {
                StatusBadge(variant = StatusBadgeVariant.SELESAI)
                Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                StatusBadge(variant = StatusBadgeVariant.MENUNGGU_VERIFIKASI)
            }
        }
    }
}
