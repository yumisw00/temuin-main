package id.temuin.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuDivider
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

@Composable
fun ReportFooterBar(
    backText: String,
    primaryText: String,
    onBackClick: () -> Unit,
    onPrimaryClick: () -> Unit,
    modifier: Modifier = Modifier,
    backEnabled: Boolean = true,
    primaryEnabled: Boolean = true,
    isPrimaryLoading: Boolean = false,
    primaryTrailingIcon: @Composable (() -> Unit)? = null
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = TemuWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(TemuDimens.DividerThickness)
                    .background(TemuDivider)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = TemuDimens.Spacing16,
                        vertical = TemuDimens.Spacing12
                    ),
                horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
            ) {
                TemuButton(
                    text = backText,
                    onClick = onBackClick,
                    enabled = backEnabled,
                    variant = TemuButtonVariant.SECONDARY,
                    showDefaultBorder = false,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(TemuDimens.IconSizeMedium)
                        )
                    },
                    modifier = Modifier.weight(1f)
                )

                TemuButton(
                    text = primaryText,
                    onClick = onPrimaryClick,
                    enabled = primaryEnabled,
                    isLoading = isPrimaryLoading,
                    trailingIcon = primaryTrailingIcon,
                    modifier = Modifier.weight(1.8f)
                )
            }
        }
    }
}

@Preview(name = "ReportFooterBar - Default", showBackground = true)
@Composable
private fun ReportFooterBarPreview() {
    TemuinTheme {
        ReportFooterBar(
            backText = "Kembali",
            primaryText = "Lanjut",
            onBackClick = {},
            onPrimaryClick = {},
            primaryTrailingIcon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(TemuDimens.IconSizeMedium)
                )
            }
        )
    }
}
