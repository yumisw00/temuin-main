package id.temuin.app.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuDivider
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuinTheme

@Composable
fun TemuDividerWithText(
    text: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = TemuDimens.DividerThickness,
            color = TemuDivider
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = TemuTextMuted,
            modifier = Modifier.padding(horizontal = TemuDimens.Spacing16)
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = TemuDimens.DividerThickness,
            color = TemuDivider
        )
    }
}

@Preview(name = "TemuDividerWithText", showBackground = true)
@Composable
private fun TemuDividerWithTextPreview() {
    TemuinTheme {
        TemuDividerWithText(text = "atau masuk dengan")
    }
}
