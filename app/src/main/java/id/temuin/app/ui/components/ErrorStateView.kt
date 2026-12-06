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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.temuin.app.R
import id.temuin.app.ui.theme.TemuBadgeLostBg
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuButtonShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

@Composable
fun ErrorStateView(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(TemuDimens.Spacing24),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(color = TemuBadgeLostBg, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = TemuBadgeLostText
            )
        }

        Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

        Text(
            text = stringResource(id = R.string.error_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TemuTextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(TemuDimens.Spacing8))

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = TemuTextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

        Button(
            onClick = onRetry,
            shape = TemuButtonShape,
            colors = ButtonDefaults.buttonColors(containerColor = TemuBlue)
        ) {
            Text(
                text = stringResource(id = R.string.btn_retry),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = TemuWhite
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorStateViewPreview() {
    TemuinTheme {
        ErrorStateView(
            message = "Gagal memuat data. Periksa koneksi internet Anda.",
            onRetry = {}
        )
    }
}
