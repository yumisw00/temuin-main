package id.temuin.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuChipShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuInputShape
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuinTheme

@Composable
fun TemuTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    badge: String? = null,
    placeholder: String = "",
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    errorMessage: String? = null,
    isError: Boolean = errorMessage != null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    containerColor: Color = TemuInputBg,
    containerElevation: Dp = TemuDimens.ElevationNone,
    badgeContainerColor: Color? = null,
    badgeTextColor: Color = TemuTextMuted
) {
    var isFocused by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        if (label != null || badge != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = TemuDimens.Spacing8),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (label != null) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = TemuTextPrimary
                    )
                }
                if (badge != null) {
                    if (badgeContainerColor != null) {
                        Box(
                            modifier = Modifier
                                .background(color = badgeContainerColor, shape = TemuChipShape)
                                .padding(
                                    horizontal = TemuDimens.Spacing10,
                                    vertical = TemuDimens.Spacing2
                                )
                        ) {
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeTextColor
                            )
                        }
                    } else {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.bodySmall,
                            color = badgeTextColor
                        )
                    }
                }
            }
        }

        val borderStroke = when {
            isError -> BorderStroke(TemuDimens.BorderFocused, TemuBadgeLostText)
            isFocused -> BorderStroke(TemuDimens.BorderFocused, TemuBlue)
            else -> null
        }

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { isFocused = it.isFocused },
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = if (enabled) TemuTextPrimary else TemuTextMuted
            ),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = singleLine,
            visualTransformation = visualTransformation,
            enabled = enabled,
            cursorBrush = SolidColor(TemuBlue),
            decorationBox = { innerTextField ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(TemuDimens.InputHeight),
                    shape = TemuInputShape,
                    color = containerColor,
                    border = borderStroke,
                    shadowElevation = containerElevation
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = TemuDimens.Spacing16)
                    ) {
                        if (leadingIcon != null) {
                            leadingIcon()
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing12))
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            if (value.isEmpty() && placeholder.isNotEmpty()) {
                                Text(
                                    text = placeholder,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TemuTextMuted
                                )
                            }
                            innerTextField()
                        }
                        if (trailingIcon != null) {
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                            trailingIcon()
                        }
                    }
                }
            }
        )

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = TemuBadgeLostText,
                modifier = Modifier.padding(
                    top = TemuDimens.Spacing4,
                    start = TemuDimens.Spacing4
                )
            )
        }
    }
}

@Preview(name = "TemuTextField - Empty", showBackground = true)
@Composable
private fun TemuTextFieldEmptyPreview() {
    TemuinTheme {
        TemuTextField(
            value = "",
            onValueChange = {},
            label = "Email atau Nomor WhatsApp",
            badge = "Wajib",
            placeholder = "Masukkan Email",
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.AlternateEmail,
                    contentDescription = null,
                    modifier = Modifier.size(TemuDimens.IconSizeMedium),
                    tint = TemuBlue
                )
            }
        )
    }
}

@Preview(name = "TemuTextField - Filled", showBackground = true)
@Composable
private fun TemuTextFieldFilledPreview() {
    TemuinTheme {
        TemuTextField(
            value = "aris.m@mahasiswa.ui.ac.id",
            onValueChange = {},
            label = "Email atau Nomor WhatsApp",
            placeholder = "Masukkan Email",
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.AlternateEmail,
                    contentDescription = null,
                    modifier = Modifier.size(TemuDimens.IconSizeMedium),
                    tint = TemuBlue
                )
            }
        )
    }
}

@Preview(name = "TemuTextField - Error", showBackground = true)
@Composable
private fun TemuTextFieldErrorPreview() {
    TemuinTheme {
        TemuTextField(
            value = "aris@",
            onValueChange = {},
            label = "Email atau Nomor WhatsApp",
            placeholder = "Masukkan Email",
            errorMessage = "Format email tidak valid",
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.AlternateEmail,
                    contentDescription = null,
                    modifier = Modifier.size(TemuDimens.IconSizeMedium),
                    tint = TemuBlue
                )
            }
        )
    }
}
