package id.temuin.app.ui.components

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuChipShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuDivider
import id.temuin.app.ui.theme.TemuinTheme

@Composable
fun ReportStepBar(
    stepLabel: String,
    progress: Float,
    modifier: Modifier = Modifier,
    trailingLabel: String? = null
) {
    val clampedProgress = progress.coerceIn(0f, 1f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(TemuBgLight)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(TemuDimens.DividerThickness)
                .background(TemuDivider)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = TemuDimens.Spacing16,
                    vertical = TemuDimens.Spacing12
                )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stepLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = TemuBlue,
                    fontWeight = FontWeight.SemiBold
                )
                if (!trailingLabel.isNullOrBlank()) {
                    Text(
                        text = trailingLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = TemuBlue,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing8))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(TemuDimens.StepProgressHeight)
                    .clip(TemuChipShape)
                    .background(TemuBorder)
            ) {
                if (clampedProgress > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(clampedProgress)
                            .fillMaxHeight()
                            .clip(TemuChipShape)
                            .background(TemuBlue)
                    )
                }
            }
        }
    }
}

@Preview(name = "ReportStepBar - Langkah 1", showBackground = true)
@Composable
private fun ReportStepBarStep1Preview() {
    TemuinTheme {
        ReportStepBar(
            stepLabel = "Langkah 1 dari 3: Jenis & Foto",
            progress = 0.33f
        )
    }
}

@Preview(name = "ReportStepBar - Langkah 3", showBackground = true)
@Composable
private fun ReportStepBarStep3Preview() {
    TemuinTheme {
        ReportStepBar(
            stepLabel = "Langkah 3 dari 3: Validasi Kepemilikan",
            trailingLabel = "100%",
            progress = 1f
        )
    }
}
