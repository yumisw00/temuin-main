package id.temuin.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.temuin.app.R
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBlueLight
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuBottomSheetShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

@Composable
fun TemuBottomSheet(
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    headerIcon: ImageVector? = null,
    onCloseClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = TemuBottomSheetShape,
        color = TemuWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = TemuDimens.ScreenHorizontalPadding)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Pegangan Atas (Drag Handle)
            Box(
                modifier = Modifier
                    .padding(top = TemuDimens.Spacing12)
                    .size(
                        width = TemuDimens.DragHandleWidth,
                        height = TemuDimens.DragHandleHeight
                    )
                    .background(
                        color = TemuBorder,
                        shape = RoundedCornerShape(TemuDimens.Spacing2)
                    )
            )

            // Header Opsional (seperti di Filter Pencarian)
            if (title != null) {
                Spacer(modifier = Modifier.height(TemuDimens.Spacing16))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (headerIcon != null) {
                            Box(
                                modifier = Modifier
                                    .size(TemuDimens.Spacing40)
                                    .clip(CircleShape)
                                    .background(color = TemuBlueLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = headerIcon,
                                    contentDescription = null,
                                    modifier = Modifier.size(TemuDimens.IconSizeMedium),
                                    tint = TemuBlue
                                )
                            }
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing12))
                        }

                        Column {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = TemuTextPrimary
                            )
                            if (subtitle != null) {
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TemuTextSecondary
                                )
                            }
                        }
                    }

                    if (onCloseClick != null) {
                        Box(
                            modifier = Modifier
                                .size(TemuDimens.Spacing36)
                                .clip(CircleShape)
                                .background(color = TemuInputBg)
                                .clickable(onClick = onCloseClick),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(id = R.string.btn_close),
                                modifier = Modifier.size(TemuDimens.IconSizeSmall),
                                tint = TemuTextSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

            // Slot Konten Lembar
            content()

            Spacer(modifier = Modifier.height(TemuDimens.Spacing24))
        }
    }
}

@Preview(name = "TemuBottomSheet - Filter Sheet Preview", showBackground = true)
@Composable
private fun TemuBottomSheetPreview() {
    TemuinTheme {
        TemuBottomSheet(
            title = stringResource(id = R.string.gallery_sheet_title),
            subtitle = stringResource(id = R.string.gallery_sheet_desc),
            headerIcon = Icons.Outlined.Tune,
            onCloseClick = {}
        ) {
            Text(
                text = "Isi slot konten bottom sheet",
                style = MaterialTheme.typography.bodyMedium,
                color = TemuTextSecondary
            )
        }
    }
}
