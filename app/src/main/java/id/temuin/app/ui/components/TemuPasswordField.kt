package id.temuin.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import id.temuin.app.R
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuinTheme

@Composable
fun TemuPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    passwordVisible: Boolean,
    onPasswordVisibilityToggle: () -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    badge: String? = null,
    placeholder: String = "",
    errorMessage: String? = null,
    enabled: Boolean = true,
    imeAction: ImeAction = ImeAction.Done,
    leadingIconVector: ImageVector = Icons.Outlined.Lock,
    leadingIconTint: Color = TemuBlue,
    containerColor: Color = TemuInputBg,
    containerElevation: Dp = TemuDimens.ElevationNone,
    onImeAction: () -> Unit = {}
) {
    TemuTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = label,
        badge = badge,
        placeholder = placeholder,
        errorMessage = errorMessage,
        enabled = enabled,
        singleLine = true,
        containerColor = containerColor,
        containerElevation = containerElevation,
        visualTransformation = if (passwordVisible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = imeAction
        ),
        keyboardActions = KeyboardActions(
            onDone = { onImeAction() }
        ),
        leadingIcon = {
            Icon(
                imageVector = leadingIconVector,
                contentDescription = null,
                modifier = Modifier.size(TemuDimens.IconSizeMedium),
                tint = leadingIconTint
            )
        },
        trailingIcon = {
            val icon = if (passwordVisible) {
                Icons.Outlined.VisibilityOff
            } else {
                Icons.Outlined.Visibility
            }
            val description = stringResource(
                id = if (passwordVisible) {
                    R.string.password_toggle_hide
                } else {
                    R.string.password_toggle_show
                }
            )

            Icon(
                imageVector = icon,
                contentDescription = description,
                modifier = Modifier
                    .size(TemuDimens.IconSizeMedium)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onPasswordVisibilityToggle
                    ),
                tint = TemuTextMuted
            )
        }
    )
}

@Preview(name = "TemuPasswordField - Hidden", showBackground = true)
@Composable
private fun TemuPasswordFieldHiddenPreview() {
    TemuinTheme {
        TemuPasswordField(
            value = "secret123",
            onValueChange = {},
            passwordVisible = false,
            onPasswordVisibilityToggle = {},
            label = "Kata Sandi",
            placeholder = "Masukkan kata sandi"
        )
    }
}

@Preview(name = "TemuPasswordField - Visible", showBackground = true)
@Composable
private fun TemuPasswordFieldVisiblePreview() {
    TemuinTheme {
        TemuPasswordField(
            value = "secret123",
            onValueChange = {},
            passwordVisible = true,
            onPasswordVisibilityToggle = {},
            label = "Kata Sandi",
            placeholder = "Masukkan kata sandi"
        )
    }
}

@Preview(name = "TemuPasswordField - Error", showBackground = true)
@Composable
private fun TemuPasswordFieldEmptyPreview() {
    TemuinTheme {
        TemuPasswordField(
            value = "",
            onValueChange = {},
            passwordVisible = false,
            onPasswordVisibilityToggle = {},
            label = "Kata Sandi",
            placeholder = "Masukkan kata sandi",
            errorMessage = "Kata sandi tidak boleh kosong"
        )
    }
}
