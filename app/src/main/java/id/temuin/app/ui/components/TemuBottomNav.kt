package id.temuin.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.temuin.app.R
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuDivider
import id.temuin.app.ui.theme.TemuFabShape
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

enum class TemuNavTab {
    BERANDA,
    JELAJAH,
    LAPOR,
    CHAT,
    PROFIL
}

@Composable
fun TemuBottomNav(
    selectedTab: TemuNavTab,
    onTabSelected: (TemuNavTab) -> Unit,
    modifier: Modifier = Modifier,
    hasChatBadge: Boolean = false
) {
    // Box luar tidak memotong isinya, sehingga tombol Lapor boleh menonjol ke atas.
    Box(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = TemuDimens.BottomNavFabProtrusion)
                .background(TemuWhite)
        ) {
            HorizontalDivider(
                thickness = TemuDimens.DividerThickness,
                color = TemuDivider
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(TemuDimens.BottomNavHeight),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavItem(
                    label = stringResource(id = R.string.nav_beranda),
                    activeIcon = Icons.Filled.Home,
                    inactiveIcon = Icons.Outlined.Home,
                    isSelected = selectedTab == TemuNavTab.BERANDA,
                    onClick = { onTabSelected(TemuNavTab.BERANDA) },
                    modifier = Modifier.weight(1f)
                )

                NavItem(
                    label = stringResource(id = R.string.nav_jelajah),
                    activeIcon = Icons.Filled.Explore,
                    inactiveIcon = Icons.Outlined.Explore,
                    isSelected = selectedTab == TemuNavTab.JELAJAH,
                    onClick = { onTabSelected(TemuNavTab.JELAJAH) },
                    modifier = Modifier.weight(1f)
                )

                NavLaporCenterItem(
                    label = stringResource(id = R.string.nav_lapor),
                    isSelected = selectedTab == TemuNavTab.LAPOR,
                    onClick = { onTabSelected(TemuNavTab.LAPOR) },
                    modifier = Modifier.weight(1f)
                )

                NavItem(
                    label = stringResource(id = R.string.nav_chat),
                    activeIcon = Icons.Filled.ChatBubble,
                    inactiveIcon = Icons.Outlined.ChatBubbleOutline,
                    isSelected = selectedTab == TemuNavTab.CHAT,
                    onClick = { onTabSelected(TemuNavTab.CHAT) },
                    hasBadge = hasChatBadge,
                    modifier = Modifier.weight(1f)
                )

                NavItem(
                    label = stringResource(id = R.string.nav_profil),
                    activeIcon = Icons.Filled.Person,
                    inactiveIcon = Icons.Outlined.PersonOutline,
                    isSelected = selectedTab == TemuNavTab.PROFIL,
                    onClick = { onTabSelected(TemuNavTab.PROFIL) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun NavItem(
    label: String,
    activeIcon: ImageVector,
    inactiveIcon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    hasBadge: Boolean = false
) {
    val contentColor = if (isSelected) TemuBlue else TemuTextMuted

    Column(
        modifier = modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
            .padding(vertical = TemuDimens.Spacing4),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Icon(
                imageVector = if (isSelected) activeIcon else inactiveIcon,
                contentDescription = label,
                modifier = Modifier.size(TemuDimens.IconSizeLarge),
                tint = contentColor
            )

            if (hasBadge) {
                Box(
                    modifier = Modifier
                        .offset(x = 2.dp, y = (-2).dp)
                        .size(TemuDimens.BottomNavDotSize)
                        .background(color = TemuBadgeLostText, shape = CircleShape)
                        .border(width = 1.dp, color = TemuWhite, shape = CircleShape)
                )
            }
        }

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = contentColor,
            modifier = Modifier.padding(top = TemuDimens.Spacing2)
        )
    }
}

@Composable
private fun NavLaporCenterItem(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .wrapContentHeight(unbounded = true)
            .offset(y = (-10).dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(TemuDimens.BottomNavFabSize)
                .clip(TemuFabShape)
                .background(color = TemuBlue)
                .border(width = 3.dp, color = TemuWhite, shape = TemuFabShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = label,
                modifier = Modifier.size(TemuDimens.BottomNavFabIconSize),
                tint = TemuWhite
            )
        }

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            fontWeight = FontWeight.Bold,
            color = TemuBlue,
            modifier = Modifier.padding(top = TemuDimens.Spacing2)
        )
    }
}

@Preview(name = "TemuBottomNav - Beranda Terpilih", showBackground = true)
@Composable
private fun TemuBottomNavBerandaPreview() {
    TemuinTheme {
        TemuBottomNav(
            selectedTab = TemuNavTab.BERANDA,
            onTabSelected = {},
            hasChatBadge = true
        )
    }
}

@Preview(name = "TemuBottomNav - Jelajah Terpilih", showBackground = true)
@Composable
private fun TemuBottomNavJelajahPreview() {
    TemuinTheme {
        TemuBottomNav(
            selectedTab = TemuNavTab.JELAJAH,
            onTabSelected = {}
        )
    }
}
