package id.temuin.app.ui.report

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.temuin.app.R
import id.temuin.app.ui.components.TemuButton
import id.temuin.app.ui.components.TemuTopBar
import id.temuin.app.ui.theme.TemuBgLight
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBlueLight
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuButtonShape
import id.temuin.app.ui.theme.TemuCardShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuDivider
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuOrange
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

@Composable
fun PickLocationScreen(
    modifier: Modifier = Modifier,
    viewModel: PickLocationViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PickLocationContent(
        modifier = modifier,
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onSelectLocation = viewModel::onSelectSuggestion,
        onConfirmClick = { viewModel.confirmSelection(onConfirmed = onNavigateBack) },
        onBackClick = onNavigateBack
    )
}

@Composable
fun PickLocationContent(
    modifier: Modifier = Modifier,
    uiState: PickLocationUiState,
    onQueryChange: (String) -> Unit = {},
    onSelectLocation: (String) -> Unit = {},
    onConfirmClick: () -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TemuTopBar(
                title = stringResource(id = R.string.pick_location_topbar),
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = TemuWhite
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(TemuDimens.DividerThickness)
                            .background(TemuDivider)
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = TemuDimens.Spacing16,
                                vertical = TemuDimens.Spacing12
                            )
                    ) {
                        TemuButton(
                            text = stringResource(id = R.string.pick_location_btn_confirm),
                            onClick = onConfirmClick,
                            enabled = uiState.canConfirm,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        },
        containerColor = TemuBgLight
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(TemuDimens.Spacing16),
            verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing16)
        ) {
            // Kolom Pencarian
            OutlinedTextField(
                value = uiState.locationQuery,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(
                        text = stringResource(id = R.string.pick_location_search_placeholder),
                        color = TemuTextMuted,
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Place,
                        contentDescription = null,
                        tint = TemuBlue,
                        modifier = Modifier.size(TemuDimens.IconSizeMedium)
                    )
                },
                trailingIcon = {
                    if (uiState.locationQuery.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(id = R.string.report_cd_clear_input),
                                tint = TemuTextMuted,
                                modifier = Modifier.size(TemuDimens.IconSizeMedium)
                            )
                        }
                    }
                },
                shape = TemuButtonShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = TemuWhite,
                    unfocusedContainerColor = TemuWhite,
                    focusedBorderColor = TemuBlue,
                    unfocusedBorderColor = TemuBorder
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Text(
                text = stringResource(id = R.string.pick_location_recommended_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = TemuTextPrimary
            )

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)
            ) {
                items(uiState.suggestedLocations) { location ->
                    val isSelected = uiState.selectedLocation == location
                    LocationItemCard(
                        location = location,
                        isSelected = isSelected,
                        onClick = { onSelectLocation(location) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LocationItemCard(
    location: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TemuCardShape)
            .clickable(onClick = onClick),
        shape = TemuCardShape,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) TemuBlueLight else TemuWhite
        ),
        border = BorderStroke(
            width = if (isSelected) TemuDimens.BorderFocused else TemuDimens.BorderThin,
            color = if (isSelected) TemuBlue else TemuBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = TemuDimens.Spacing16, vertical = TemuDimens.Spacing14),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing12),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(TemuDimens.Spacing36)
                        .clip(CircleShape)
                        .background(if (isSelected) TemuBlue else TemuInputBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = if (isSelected) TemuWhite else TemuOrange,
                        modifier = Modifier.size(TemuDimens.IconSizeMedium)
                    )
                }

                Text(
                    text = location,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = TemuTextPrimary
                )
            }

            if (isSelected) {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = null,
                    tint = TemuBlue,
                    modifier = Modifier.size(TemuDimens.IconSizeMedium)
                )
            }
        }
    }
}

@Preview(name = "PickLocation - Preview", showBackground = true)
@Composable
private fun PickLocationPreview() {
    TemuinTheme {
        PickLocationContent(
            uiState = PickLocationUiState(
                selectedLocation = "Lobby Gedung Utama Rektorat",
                suggestedLocations = listOf(
                    "Lobby Gedung Utama Rektorat",
                    "Perpustakaan Pusat Lt. 1",
                    "Kantin Fakultas Teknik"
                ),
                canConfirm = true
            )
        )
    }
}
