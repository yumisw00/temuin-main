package id.temuin.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import id.temuin.app.R
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuButtonDisabledBg
import id.temuin.app.ui.theme.TemuButtonDisabledText
import id.temuin.app.ui.theme.TemuButtonShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

enum class TemuButtonVariant {
    PRIMARY,
    SECONDARY
}

@Composable
fun TemuButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    variant: TemuButtonVariant = TemuButtonVariant.PRIMARY,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    containerColor: Color? = null,
    contentColor: Color? = null,
    border: BorderStroke? = null,
    showDefaultBorder: Boolean = true,
    height: Dp = TemuDimens.ButtonHeight
) {
    val resolvedContainerColor = containerColor ?: when (variant) {
        TemuButtonVariant.PRIMARY -> TemuBlue
        TemuButtonVariant.SECONDARY -> TemuInputBg
    }
    val resolvedContentColor = contentColor ?: when (variant) {
        TemuButtonVariant.PRIMARY -> TemuWhite
        TemuButtonVariant.SECONDARY -> TemuBlue
    }
    val resolvedBorder = border ?: if (showDefaultBorder) {
        when (variant) {
            TemuButtonVariant.PRIMARY -> null
            TemuButtonVariant.SECONDARY -> BorderStroke(TemuDimens.BorderThin, TemuBorder)
        }
    } else {
        null
    }

    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        enabled = enabled && !isLoading,
        shape = TemuButtonShape,
        border = resolvedBorder,
        colors = ButtonDefaults.buttonColors(
            containerColor = resolvedContainerColor,
            contentColor = resolvedContentColor,
            disabledContainerColor = TemuButtonDisabledBg,
            disabledContentColor = TemuButtonDisabledText
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = TemuDimens.ElevationNone,
            pressedElevation = TemuDimens.ElevationNone
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(TemuDimens.IconSizeMedium),
                color = resolvedContentColor,
                strokeWidth = 2.dp
            )
        } else {
            val activeTextColor = if (enabled) resolvedContentColor else TemuButtonDisabledText
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = activeTextColor
                )
                if (trailingIcon != null) {
                    Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                    trailingIcon()
                }
            }
        }
    }
}

@Preview(name = "TemuButton - Default", showBackground = true)
@Composable
private fun TemuButtonPreview() {
    TemuinTheme {
        TemuButton(
            text = "Masuk ke Akun",
            onClick = {},
            trailingIcon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = stringResource(id = R.string.cd_arrow_forward),
                    modifier = Modifier.size(TemuDimens.IconSizeMedium)
                )
            }
        )
    }
}

@Preview(name = "TemuButton - Loading", showBackground = true)
@Composable
private fun TemuButtonLoadingPreview() {
    TemuinTheme {
        TemuButton(
            text = "Masuk ke Akun",
            onClick = {},
            isLoading = true
        )
    }
}

@Preview(name = "TemuButton - Disabled", showBackground = true)
@Composable
private fun TemuButtonDisabledPreview() {
    TemuinTheme {
        TemuButton(
            text = "Masuk ke Akun",
            onClick = {},
            enabled = false
        )
    }
}
