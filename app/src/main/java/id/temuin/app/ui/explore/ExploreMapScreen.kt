package id.temuin.app.ui.explore

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.LocationOff
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.temuin.app.R
import id.temuin.app.ui.components.TemuBottomNav
import id.temuin.app.ui.components.TemuButton
import id.temuin.app.ui.components.TemuNavTab
import id.temuin.app.ui.components.TemuNotificationAction
import id.temuin.app.ui.components.TemuWordmark
import id.temuin.app.ui.theme.TemuBadgeFoundText
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuCardShape
import id.temuin.app.ui.theme.TemuChipShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuOrange
import id.temuin.app.ui.theme.TemuOrangeLight
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

/**
 * Layar 14: Jelajah (Peta) — placeholder sesuai SCREENS.md L70 (integrasi peta penuh di Tahap 8).
 */
@Composable
fun ExploreMapScreen(
    modifier: Modifier = Modifier,
    viewModel: ExploreMapViewModel = hiltViewModel(),
    onSwitchToList: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToTab: (TemuNavTab) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ExploreMapContent(
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onSelectType = viewModel::selectType,
        onSwitchToList = onSwitchToList,
        onNotificationsClick = onNavigateToNotifications,
        onTabSelected = onNavigateToTab,
        modifier = modifier
    )
}

@Composable
fun ExploreMapContent(
    uiState: ExploreMapUiState,
    onQueryChange: (String) -> Unit,
    onSelectType: (String) -> Unit,
    onSwitchToList: () -> Unit,
    onNotificationsClick: () -> Unit,
    onTabSelected: (TemuNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0),
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = TemuWhite
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .height(TemuDimens.TopBarHeight)
                        .padding(horizontal = TemuDimens.ScreenHorizontalPadding),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TemuWordmark(
                        showPin = true,
                        darkText = true
                    )
                    TemuNotificationAction(
                        hasUnread = true,
                        onClick = onNotificationsClick
                    )
                }
            }
        },
        bottomBar = {
            TemuBottomNav(
                selectedTab = TemuNavTab.JELAJAH,
                onTabSelected = onTabSelected
            )
        },
        containerColor = TemuBgLight
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = TemuDimens.ScreenHorizontalPadding),
            verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12)
        ) {
            Spacer(modifier = Modifier.height(TemuDimens.Spacing4))

            // Search bar + Toggle pil Daftar | Peta
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(TemuDimens.SearchBarHeight),
                    shape = TemuChipShape,
                    color = TemuWhite,
                    shadowElevation = TemuDimens.ElevationLow
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = TemuDimens.Spacing12),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = TemuTextSecondary,
                            modifier = Modifier.size(TemuDimens.ChipIconSize)
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                        BasicTextField(
                            value = uiState.query,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall.copy(color = TemuTextPrimary),
                            cursorBrush = SolidColor(TemuBlue),
                            modifier = Modifier.weight(1f),
                            decorationBox = { innerTextField ->
                                Box(contentAlignment = Alignment.CenterStart) {
                                    if (uiState.query.isEmpty()) {
                                        Text(
                                            text = stringResource(id = R.string.explore_map_search_placeholder),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TemuTextMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    innerTextField()
                                }
                            }
                        )
                    }
                }

                // Toggle Daftar | Peta
                Surface(
                    shape = TemuChipShape,
                    color = TemuWhite,
                    shadowElevation = TemuDimens.ElevationLow
                ) {
                    Row(
                        modifier = Modifier.padding(TemuDimens.Spacing4),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(TemuChipShape)
                                .clickable(onClick = onSwitchToList)
                                .padding(
                                    horizontal = TemuDimens.Spacing10,
                                    vertical = TemuDimens.Spacing6
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.FormatListBulleted,
                                contentDescription = null,
                                tint = TemuTextPrimary,
                                modifier = Modifier.size(TemuDimens.IconSizeSmall)
                            )
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                            Text(
                                text = stringResource(id = R.string.explore_view_list),
                                style = MaterialTheme.typography.labelSmall,
                                color = TemuTextPrimary
                            )
                        }

                        Row(
                            modifier = Modifier
                                .clip(TemuChipShape)
                                .background(TemuBlue)
                                .padding(
                                    horizontal = TemuDimens.Spacing10,
                                    vertical = TemuDimens.Spacing6
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Map,
                                contentDescription = null,
                                tint = TemuWhite,
                                modifier = Modifier.size(TemuDimens.IconSizeSmall)
                            )
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                            Text(
                                text = stringResource(id = R.string.explore_view_map),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = TemuWhite
                            )
                        }
                    }
                }
            }

            // Chip filter status
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)
            ) {
                MapFilterChip(
                    label = stringResource(id = R.string.filter_status_all),
                    selected = uiState.selectedType == "all",
                    onClick = { onSelectType("all") }
                )
                MapFilterChip(
                    label = stringResource(id = R.string.filter_status_lost),
                    selected = uiState.selectedType == "lost",
                    onClick = { onSelectType("lost") },
                    dotColor = TemuBadgeLostText
                )
                MapFilterChip(
                    label = stringResource(id = R.string.filter_status_found),
                    selected = uiState.selectedType == "found",
                    onClick = { onSelectType("found") },
                    dotColor = TemuBadgeFoundText
                )
            }

            // Area Placeholder Peta Interaktif (Tahap 8)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(TemuCardShape)
                    .background(TemuInputBg),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(TemuDimens.Spacing20),
                    shape = TemuCardShape,
                    colors = CardDefaults.cardColors(containerColor = TemuWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = TemuDimens.ElevationLow)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(TemuDimens.Spacing24),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(TemuDimens.AuthHeroInnerSize)
                                .clip(CircleShape)
                                .background(TemuOrangeLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOff,
                                contentDescription = null,
                                tint = TemuOrange,
                                modifier = Modifier.size(TemuDimens.AuthHeroIconSize)
                            )
                        }
                        Spacer(modifier = Modifier.height(TemuDimens.Spacing16))
                        Text(
                            text = stringResource(id = R.string.explore_map_placeholder_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TemuTextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(TemuDimens.Spacing8))
                        Text(
                            text = stringResource(id = R.string.explore_map_placeholder_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuTextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(TemuDimens.Spacing20))
                        TemuButton(
                            text = stringResource(id = R.string.explore_map_btn_back_list),
                            onClick = onSwitchToList
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(TemuDimens.Spacing8))
        }
    }
}

@Composable
private fun MapFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    dotColor: androidx.compose.ui.graphics.Color? = null
) {
    Surface(
        modifier = Modifier
            .height(TemuDimens.ChipHeight)
            .clip(TemuChipShape)
            .clickable(onClick = onClick),
        shape = TemuChipShape,
        color = if (selected) TemuBlue else TemuWhite,
        border = if (selected) null else BorderStroke(TemuDimens.BorderThin, TemuBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = TemuDimens.Spacing14),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .size(TemuDimens.SegmentedDotSize)
                        .background(
                            color = if (selected) TemuWhite else dotColor,
                            shape = CircleShape
                        )
                )
                Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (selected) TemuWhite else (dotColor ?: TemuTextPrimary)
            )
        }
    }
}

@Preview(name = "ExploreMapScreen", showBackground = true)
@Composable
private fun ExploreMapScreenPreview() {
    TemuinTheme {
        ExploreMapContent(
            uiState = ExploreMapUiState(),
            onQueryChange = {},
            onSelectType = {},
            onSwitchToList = {},
            onNotificationsClick = {},
            onTabSelected = {}
        )
    }
}
