package id.temuin.app.ui.report

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import id.temuin.app.ui.theme.TemuBadgeLostText

internal fun buildRequiredFieldLabel(rawLabel: String): AnnotatedString {
    return buildAnnotatedString {
        if (rawLabel.endsWith("*")) {
            append(rawLabel.dropLast(1))
            withStyle(SpanStyle(color = TemuBadgeLostText)) {
                append("*")
            }
        } else {
            append(rawLabel)
        }
    }
}
