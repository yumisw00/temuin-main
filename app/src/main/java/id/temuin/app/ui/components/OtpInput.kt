package id.temuin.app.ui.components
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import id.temuin.app.R
import id.temuin.app.ui.theme.TemuBadgeLostBg
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuOtpShape
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuinTheme

@Composable
fun OtpInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    length: Int = 6,
    isError: Boolean = false,
    enabled: Boolean = true,
    boxColor: Color = TemuInputBg,
    activeBoxColor: Color = TemuInputBg,
    boxElevation: Dp = TemuDimens.ElevationNone,
    onDone: () -> Unit = {}
) {
    val focusRequester = remember { FocusRequester() }
    var isFocused by remember { mutableStateOf(false) }

    // Animasi kedipan kursor untuk kotak aktif
    val infiniteTransition = rememberInfiniteTransition(label = "OtpCursorTransition")
    val cursorAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "OtpCursorAlpha"
    )

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        // BasicTextField tak terlihat yang menangani input keyboard & clipboard paste
        BasicTextField(
            value = value,
            onValueChange = { input ->
                val filtered = input.filter { it.isDigit() }.take(length)
                onValueChange(filtered)
            },
            modifier = Modifier
                .size(width = TemuDimens.OtpBoxWidth * length, height = TemuDimens.OtpBoxHeight)
                .focusRequester(focusRequester)
                .onFocusChanged { isFocused = it.isFocused }
                .alpha(0f),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.NumberPassword,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { onDone() }
            ),
            enabled = enabled,
            singleLine = true
        )

        // Tampilan 6 kotak OTP visual
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { focusRequester.requestFocus() }
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (index in 0 until length) {
                val isCurrentActiveBox = isFocused && (index == value.length || (index == length - 1 && value.length == length))
                val isFilled = index < value.length
                val digit = if (isFilled) value[index].toString() else ""

                OtpDigitBox(
                    digit = digit,
                    isActive = isCurrentActiveBox,
                    isFilled = isFilled,
                    isError = isError,
                    cursorAlpha = if (isCurrentActiveBox && !isFilled) cursorAlpha else 0f,
                    digitIndex = index + 1,
                    boxColor = boxColor,
                    activeBoxColor = activeBoxColor,
                    boxElevation = boxElevation
                )
            }
        }
    }
}

@Composable
private fun OtpDigitBox(
    digit: String,
    isActive: Boolean,
    isFilled: Boolean,
    isError: Boolean,
    cursorAlpha: Float,
    digitIndex: Int,
    boxColor: Color,
    activeBoxColor: Color,
    boxElevation: Dp
) {
    val borderStroke = when {
        isError -> BorderStroke(TemuDimens.BorderFocused, TemuBadgeLostText)
        isActive -> BorderStroke(TemuDimens.BorderFocused, TemuBlue)
        else -> null
    }

    val backgroundColor = when {
        isError -> TemuBadgeLostBg
        isActive -> activeBoxColor
        else -> boxColor
    }

    val contentDesc = stringResource(id = R.string.cd_otp_digit, digitIndex)

    Surface(
        modifier = Modifier
            .width(TemuDimens.OtpBoxWidth)
            .height(TemuDimens.OtpBoxHeight)
            .semantics { contentDescription = contentDesc },
        shape = TemuOtpShape,
        color = backgroundColor,
        border = borderStroke,
        shadowElevation = if (isActive || isError) TemuDimens.ElevationNone else boxElevation
    ) {
        Box(contentAlignment = Alignment.Center) {
            when {
                isFilled -> {
                    Text(
                        text = digit,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = TemuTextPrimary
                    )
                }
                isActive -> {
                    Box(
                        modifier = Modifier
                            .width(TemuDimens.OtpCursorWidth)
                            .height(TemuDimens.OtpCursorHeight)
                            .alpha(cursorAlpha)
                            .background(color = TemuBlue)
                    )
                }
                else -> {
                    Box(
                        modifier = Modifier
                            .size(TemuDimens.OtpDotSize)
                            .background(color = TemuTextMuted.copy(alpha = 0.5f), shape = CircleShape)
                    )
                }
            }
        }
    }
}

@Preview(name = "OtpInput - Kosong", showBackground = true)
@Composable
private fun OtpInputEmptyPreview() {
    TemuinTheme {
        Box(modifier = Modifier.size(width = 360.dp, height = 80.dp)) {
            OtpInput(value = "", onValueChange = {})
        }
    }
}

@Preview(name = "OtpInput - Terisi Sebagian", showBackground = true)
@Composable
private fun OtpInputPartialPreview() {
    TemuinTheme {
        Box(modifier = Modifier.size(width = 360.dp, height = 80.dp)) {
            OtpInput(value = "492", onValueChange = {})
        }
    }
}

@Preview(name = "OtpInput - Terisi Penuh", showBackground = true)
@Composable
private fun OtpInputCompletePreview() {
    TemuinTheme {
        Box(modifier = Modifier.size(width = 360.dp, height = 80.dp)) {
            OtpInput(value = "492015", onValueChange = {})
        }
    }
}

@Preview(name = "OtpInput - Salah / Error", showBackground = true)
@Composable
private fun OtpInputErrorPreview() {
    TemuinTheme {
        Box(modifier = Modifier.size(width = 360.dp, height = 80.dp)) {
            OtpInput(value = "492015", onValueChange = {}, isError = true)
        }
    }
}
