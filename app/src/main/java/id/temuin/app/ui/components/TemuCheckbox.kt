package id.temuin.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuCheckboxShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

@Composable
fun TemuCheckboxBox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val backgroundColor = if (checked) TemuBlue else Color.Transparent
    val borderColor = if (checked) TemuBlue else TemuTextMuted

    Box(
        modifier = modifier
            .size(TemuDimens.CheckboxSize)
            .clip(TemuCheckboxShape)
            .background(color = backgroundColor)
            .border(
                width = TemuDimens.BorderThin,
                color = borderColor,
                shape = TemuCheckboxShape
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
                role = Role.Checkbox,
                onClick = { onCheckedChange(!checked) }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                modifier = Modifier.size(TemuDimens.IconSizeSmall),
                tint = TemuWhite
            )
        }
    }
}

@Composable
fun TemuCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Row(
        modifier = modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            enabled = enabled,
            role = Role.Checkbox,
            onClick = { onCheckedChange(!checked) }
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TemuCheckboxBox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled
        )
        Spacer(modifier = Modifier.width(TemuDimens.Spacing10))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TemuTextPrimary
        )
    }
}

@Preview(name = "TemuCheckbox - Unchecked", showBackground = true)
@Composable
private fun TemuCheckboxUncheckedPreview() {
    TemuinTheme {
        TemuCheckbox(
            checked = false,
            onCheckedChange = {},
            label = "Ingat Saya"
        )
    }
}

@Preview(name = "TemuCheckbox - Checked", showBackground = true)
@Composable
private fun TemuCheckboxCheckedPreview() {
    TemuinTheme {
        TemuCheckbox(
            checked = true,
            onCheckedChange = {},
            label = "Ingat Saya"
        )
    }
}
