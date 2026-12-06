package id.temuin.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.temuin.app.R
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

@Composable
fun TemuTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    backgroundColor: Color = TemuWhite,
    centerTitle: Boolean = false,
    actions: @Composable (RowScope.() -> Unit)? = null
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = backgroundColor
    ) {
        if (centerTitle) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(TemuDimens.TopBarHeight)
                    .padding(horizontal = TemuDimens.Spacing16)
            ) {
                if (onBackClick != null) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .size(TemuDimens.Spacing40)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(id = R.string.cd_back),
                            tint = TemuTextPrimary,
                            modifier = Modifier.size(TemuDimens.IconSizeLarge)
                        )
                    }
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TemuTextPrimary,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = TemuDimens.Spacing48)
                )

                if (actions != null) {
                    Row(
                        modifier = Modifier.align(Alignment.CenterEnd),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        actions()
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(TemuDimens.TopBarHeight)
                    .padding(horizontal = TemuDimens.Spacing16),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (onBackClick != null) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier.size(TemuDimens.Spacing40)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(id = R.string.cd_back),
                                tint = TemuTextPrimary,
                                modifier = Modifier.size(TemuDimens.IconSizeLarge)
                            )
                        }
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                    }

                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TemuTextPrimary
                    )
                }

                if (actions != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        actions()
                    }
                }
            }
        }
    }
}

@Composable
fun TemuNotificationAction(
    hasUnread: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val notifDesc = stringResource(id = R.string.cd_notifications)
    val unreadDesc = if (hasUnread) stringResource(id = R.string.cd_unread_badge) else ""

    Box(
        modifier = modifier
            .size(TemuDimens.Spacing40)
            .clip(CircleShape)
            .background(color = TemuInputBg)
            .border(width = TemuDimens.BorderThin, color = TemuBorder, shape = CircleShape)
            .clickable(onClick = onClick)
            .semantics { contentDescription = "$notifDesc $unreadDesc" },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Notifications,
            contentDescription = null,
            modifier = Modifier.size(TemuDimens.IconSizeMedium),
            tint = TemuTextPrimary
        )

        if (hasUnread) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = TemuDimens.Spacing8, end = TemuDimens.Spacing8)
                    .size(TemuDimens.BottomNavDotSize)
                    .background(color = TemuBadgeLostText, shape = CircleShape)
                    .border(width = 1.5.dp, color = TemuWhite, shape = CircleShape)
            )
        }
    }
}

@Preview(name = "TemuTopBar - Dengan Tombol Kembali & Notifikasi", showBackground = true)
@Composable
private fun TemuTopBarWithActionsPreview() {
    TemuinTheme {
        TemuTopBar(
            title = "Verifikasi OTP",
            onBackClick = {},
            actions = {
                TemuNotificationAction(hasUnread = true, onClick = {})
            }
        )
    }
}

@Preview(name = "TemuTopBar - Judul Saja", showBackground = true)
@Composable
private fun TemuTopBarTitleOnlyPreview() {
    TemuinTheme {
        TemuTopBar(
            title = "Galeri Komponen"
        )
    }
}
