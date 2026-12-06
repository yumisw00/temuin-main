package id.temuin.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import id.temuin.app.R
import id.temuin.app.ui.theme.TemuBannerIconShape
import id.temuin.app.ui.theme.TemuBannerShape
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuinTheme

@Composable
fun InfoBanner(
    title: String?,
    description: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Filled.VerifiedUser,
    iconContentDescription: String? = null,
    iconTint: Color = TemuBlue,
    iconContainerColor: Color? = null,
    iconContainerShape: Shape = TemuBannerIconShape,
    containerColor: Color = TemuInputBg,
    annotatedDescription: AnnotatedString? = null,
    border: BorderStroke? = null,
    titleColor: Color = TemuTextPrimary
) {
    val hasTitle = !title.isNullOrBlank()
    val borderModifier = if (border != null) {
        Modifier.border(border = border, shape = TemuBannerShape)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(color = containerColor, shape = TemuBannerShape)
            .then(borderModifier)
            .padding(TemuDimens.BannerPadding)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = if (hasTitle) Alignment.Top else Alignment.CenterVertically
        ) {
            if (iconContainerColor != null) {
                Box(
                    modifier = Modifier
                        .size(TemuDimens.BannerIconBoxSize)
                        .background(color = iconContainerColor, shape = iconContainerShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = iconContentDescription,
                        modifier = Modifier.size(TemuDimens.IconSizeMedium),
                        tint = iconTint
                    )
                }
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = iconContentDescription,
                    modifier = Modifier
                        .padding(top = if (hasTitle) TemuDimens.Spacing2 else TemuDimens.ElevationNone)
                        .size(TemuDimens.IconSizeMedium),
                    tint = iconTint
                )
            }
            Spacer(modifier = Modifier.width(TemuDimens.Spacing12))
            Column(modifier = Modifier.weight(1f)) {
                if (hasTitle) {
                    Text(
                        text = title!!,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = titleColor
                    )
                    Spacer(modifier = Modifier.height(TemuDimens.Spacing4))
                }
                if (annotatedDescription != null) {
                    Text(
                        text = annotatedDescription,
                        style = MaterialTheme.typography.bodySmall,
                        color = TemuTextSecondary,
                        lineHeight = MaterialTheme.typography.bodySmall.lineHeight
                    )
                } else {
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TemuTextSecondary,
                        lineHeight = MaterialTheme.typography.bodySmall.lineHeight
                    )
                }
            }
        }
    }
}

@Preview(name = "InfoBanner", showBackground = true)
@Composable
private fun InfoBannerPreview() {
    TemuinTheme {
        InfoBanner(
            title = stringResource(id = R.string.login_banner_title),
            description = stringResource(id = R.string.login_banner_desc),
            iconContentDescription = stringResource(id = R.string.cd_verified_security)
        )
    }
}
