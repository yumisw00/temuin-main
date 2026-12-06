package id.temuin.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import id.temuin.app.R
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuButtonShape
import id.temuin.app.ui.theme.TemuCardShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

@Composable
fun EmptyStateView(
    title: String,
    description: String,
    primaryButtonText: String? = null,
    onPrimaryClick: (() -> Unit)? = null,
    secondaryButtonText: String? = null,
    onSecondaryClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    primaryIcon: ImageVector? = null,
    secondaryIcon: ImageVector? = null
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = TemuCardShape,
        colors = CardDefaults.cardColors(containerColor = TemuWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = TemuDimens.ElevationLow)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = TemuDimens.Spacing32, horizontal = TemuDimens.Spacing24),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(TemuDimens.EmptyIconOuterSize)
                    .background(color = TemuInputBg, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.SearchOff,
                    contentDescription = null,
                    modifier = Modifier.size(TemuDimens.EmptyIconSize),
                    tint = TemuBlue
                )
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TemuTextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(TemuDimens.Spacing8))

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = TemuTextSecondary,
                textAlign = TextAlign.Center
            )

            if (primaryButtonText != null && onPrimaryClick != null) {
                Spacer(modifier = Modifier.height(TemuDimens.Spacing24))
                Button(
                    onClick = onPrimaryClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(TemuDimens.ButtonHeight),
                    shape = TemuButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = TemuBlue),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = TemuDimens.ElevationNone)
                ) {
                    if (primaryIcon != null) {
                        Icon(
                            imageVector = primaryIcon,
                            contentDescription = null,
                            modifier = Modifier.size(TemuDimens.IconSizeMedium),
                            tint = TemuWhite
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                    }
                    Text(
                        text = primaryButtonText,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = TemuWhite
                    )
                }
            }

            if (secondaryButtonText != null && onSecondaryClick != null) {
                Spacer(modifier = Modifier.height(TemuDimens.Spacing12))
                Button(
                    onClick = onSecondaryClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(TemuDimens.ButtonHeight),
                    shape = TemuButtonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TemuInputBg,
                        contentColor = TemuBlue
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = TemuDimens.ElevationNone)
                ) {
                    if (secondaryIcon != null) {
                        Icon(
                            imageVector = secondaryIcon,
                            contentDescription = null,
                            modifier = Modifier.size(TemuDimens.IconSizeMedium),
                            tint = TemuBlue
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                    }
                    Text(
                        text = secondaryButtonText,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = TemuBlue
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EmptyStateViewPreview() {
    TemuinTheme {
        EmptyStateView(
            title = stringResource(id = R.string.search_empty_title),
            description = stringResource(id = R.string.search_empty_subtitle),
            primaryButtonText = stringResource(id = R.string.btn_create_lost_report),
            onPrimaryClick = {},
            secondaryButtonText = stringResource(id = R.string.btn_reset_filter),
            onSecondaryClick = {}
        )
    }
}
