package id.temuin.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import id.temuin.app.R
import id.temuin.app.ui.theme.TemuButtonShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuinTheme

@Composable
fun TemuGoogleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String = stringResource(id = R.string.login_btn_google),
    enabled: Boolean = true,
    containerColor: Color = TemuInputBg,
    elevation: Dp = TemuDimens.ElevationNone,
    border: BorderStroke? = null
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(TemuDimens.ButtonHeight),
        enabled = enabled,
        shape = TemuButtonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = TemuTextPrimary,
            disabledContainerColor = containerColor.copy(alpha = 0.5f),
            disabledContentColor = TemuTextPrimary.copy(alpha = 0.5f)
        ),
        border = border,
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = elevation,
            pressedElevation = TemuDimens.ElevationNone
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_logo_google),
                contentDescription = stringResource(id = R.string.cd_logo_google),
                modifier = Modifier.size(TemuDimens.IconSizeMedium)
            )
            Spacer(modifier = Modifier.width(TemuDimens.Spacing10))
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = TemuTextPrimary
            )
        }
    }
}

@Preview(name = "TemuGoogleButton", showBackground = true)
@Composable
private fun TemuGoogleButtonPreview() {
    TemuinTheme {
        TemuGoogleButton(onClick = {})
    }
}
