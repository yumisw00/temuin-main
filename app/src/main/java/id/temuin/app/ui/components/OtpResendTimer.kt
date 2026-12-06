package id.temuin.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import id.temuin.app.R
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuinTheme
import java.util.Locale

@Composable
fun OtpResendTimer(
    remainingSeconds: Int,
    onResendClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showDisabledResendBelow: Boolean = false,
    labelText: String = stringResource(id = R.string.otp_resend_label),
    resendText: String = stringResource(id = R.string.otp_resend),
    clockIconTint: Color = TemuBlue
) {
    val isExpired = remainingSeconds <= 0
    val timerDesc = stringResource(id = R.string.cd_resend_timer)

    if (showDisabledResendBelow) {
        Column(
            modifier = modifier.semantics { contentDescription = timerDesc },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!isExpired) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccessTime,
                        contentDescription = null,
                        modifier = Modifier.size(TemuDimens.IconSizeSmall),
                        tint = clockIconTint
                    )
                    Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                    Text(
                        text = labelText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TemuTextSecondary
                    )
                    val minutes = remainingSeconds / 60
                    val seconds = remainingSeconds % 60
                    val formattedTime = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = TemuBlue
                    )
                }
                Spacer(modifier = Modifier.height(TemuDimens.Spacing6))
            }

            Text(
                text = resendText,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isExpired) FontWeight.Bold else FontWeight.Medium,
                color = if (isExpired && enabled) TemuBlue else TemuTextMuted,
                modifier = if (isExpired && enabled) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onResendClick
                    )
                } else {
                    Modifier
                }
            )
        }
        return
    }

    Row(
        modifier = modifier.semantics { contentDescription = timerDesc },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (!isExpired) {
            Icon(
                imageVector = Icons.Outlined.AccessTime,
                contentDescription = null,
                modifier = Modifier.size(TemuDimens.IconSizeSmall),
                tint = clockIconTint
            )
            Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
            Text(
                text = labelText,
                style = MaterialTheme.typography.bodyMedium,
                color = TemuTextSecondary
            )
            val minutes = remainingSeconds / 60
            val seconds = remainingSeconds % 60
            val formattedTime = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
            Text(
                text = formattedTime,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = TemuBlue
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = enabled,
                    onClick = onResendClick
                )
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(TemuDimens.IconSizeSmall),
                    tint = TemuBlue
                )
                Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                Text(
                    text = resendText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = TemuBlue
                )
            }
        }
    }
}

@Preview(name = "OtpResendTimer - Menghitung Mundur", showBackground = true)
@Composable
private fun OtpResendTimerActivePreview() {
    TemuinTheme {
        OtpResendTimer(remainingSeconds = 44, onResendClick = {})
    }
}

@Preview(name = "OtpResendTimer - Waktu Habis", showBackground = true)
@Composable
private fun OtpResendTimerExpiredPreview() {
    TemuinTheme {
        OtpResendTimer(remainingSeconds = 0, onResendClick = {})
    }
}
