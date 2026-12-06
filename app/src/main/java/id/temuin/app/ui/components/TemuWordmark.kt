package id.temuin.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import id.temuin.app.R
import id.temuin.app.ui.theme.TemuBlueDark
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuWordmarkIn
import id.temuin.app.ui.theme.TemuWordmarkInDark
import id.temuin.app.ui.theme.TemuinTheme

@Composable
fun TemuWordmark(
    modifier: Modifier = Modifier,
    showPin: Boolean = true,
    darkText: Boolean = false,
    fontSize: TextUnit = 22.sp
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showPin) {
            Box(
                modifier = Modifier
                    .size(TemuDimens.LogoContainerSize)
                    .background(color = TemuWhite, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_logo_pin),
                    contentDescription = stringResource(id = R.string.cd_logo),
                    modifier = Modifier.size(TemuDimens.LogoPinSize),
                    tint = TemuBlueDark
                )
            }
            Spacer(modifier = Modifier.width(TemuDimens.Spacing10))
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(id = R.string.wordmark_prefix),
                fontWeight = FontWeight.Bold,
                fontSize = fontSize,
                color = if (darkText) TemuTextPrimary else TemuWhite
            )
            Text(
                text = stringResource(id = R.string.wordmark_suffix),
                fontWeight = FontWeight.Bold,
                fontSize = fontSize,
                color = if (darkText) TemuWordmarkInDark else TemuWordmarkIn
            )
        }
    }
}

@Preview(name = "TemuWordmark - Light On Dark", showBackground = true, backgroundColor = 0xFF1E60D5)
@Composable
private fun TemuWordmarkLightPreview() {
    TemuinTheme {
        TemuWordmark(showPin = true, darkText = false)
    }
}

@Preview(name = "TemuWordmark - Dark On Light", showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun TemuWordmarkDarkPreview() {
    TemuinTheme {
        TemuWordmark(showPin = true, darkText = true)
    }
}
