package id.temuin.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Message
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import id.temuin.app.R
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuInputShape
import id.temuin.app.ui.theme.TemuSuccess
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

@Composable
fun TemuPhoneField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = stringResource(id = R.string.register_label_phone),
    placeholder: String = stringResource(id = R.string.register_placeholder_phone),
    prefix: String = stringResource(id = R.string.register_phone_prefix),
    hint: String? = stringResource(id = R.string.register_phone_hint),
    errorMessage: String? = null,
    isError: Boolean = errorMessage != null,
    enabled: Boolean = true,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    containerColor: Color = TemuWhite,
    containerElevation: Dp = TemuDimens.ElevationLow
) {
    var isFocused by remember { mutableStateOf(false) }

    val borderStroke = when {
        isError -> BorderStroke(TemuDimens.BorderFocused, TemuBadgeLostText)
        isFocused -> BorderStroke(TemuDimens.BorderFocused, TemuBlue)
        else -> null
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = TemuTextPrimary,
            modifier = Modifier.padding(bottom = TemuDimens.Spacing8)
        )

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
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Bagian Prefix +62 menyatu di sisi kiri kotak input
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .background(color = TemuInputBg)
                        .padding(horizontal = TemuDimens.Spacing12),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Message,
                            contentDescription = null,
                            modifier = Modifier.size(TemuDimens.IconSizeMedium),
                            tint = TemuSuccess
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                        Text(
                            text = prefix,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TemuTextPrimary
                        )
                    }
                }

                // Kolom Input Nomor HP
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .onFocusChanged { isFocused = it.isFocused },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = TemuTextPrimary),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    keyboardActions = keyboardActions,
                    singleLine = true,
                    enabled = enabled,
                    cursorBrush = SolidColor(TemuBlue),
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight()
                                .padding(horizontal = TemuDimens.Spacing14),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (value.isEmpty() && placeholder.isNotEmpty()) {
                                Text(
                                    text = placeholder,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TemuTextMuted
                                )
                            }
                            innerTextField()
                        }
                    }
                )
            }
        }

        // Pesan Galat jika ada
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
        } else if (hint != null) {
            // Hint info OTP WhatsApp
            Row(
                modifier = Modifier.padding(
                    top = TemuDimens.Spacing6,
                    start = TemuDimens.Spacing4
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(TemuDimens.IconSizeSmall),
                    tint = TemuSuccess
                )
                Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                Text(
                    text = hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = TemuTextSecondary
                )
            }
        }
    }
}

@Preview(name = "TemuPhoneField - Default", showBackground = true)
@Composable
private fun TemuPhoneFieldPreview() {
    TemuinTheme {
        TemuPhoneField(
            value = "",
            onValueChange = {}
        )
    }
}

@Preview(name = "TemuPhoneField - Filled", showBackground = true)
@Composable
private fun TemuPhoneFieldFilledPreview() {
    TemuinTheme {
        TemuPhoneField(
            value = "812-3456-7890",
            onValueChange = {}
        )
    }
}
