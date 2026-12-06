package id.temuin.app.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.temuin.app.R
import id.temuin.app.ui.components.TemuButton
import id.temuin.app.ui.components.TemuTopBar
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBlueLight
import id.temuin.app.ui.theme.TemuBorder
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuOrange
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

@Composable
fun NoConnectionScreen(
    modifier: Modifier = Modifier,
    viewModel: NoConnectionViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearErrorMessage()
        }
    }

    LaunchedEffect(uiState.shouldNavigateBack) {
        if (uiState.shouldNavigateBack) {
            viewModel.resetNavigation()
            onNavigateBack()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TemuTopBar(
                title = stringResource(id = R.string.no_connection_topbar_title),
                onBackClick = onNavigateBack
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        NoConnectionContent(
            uiState = uiState,
            onRetry = viewModel::retryConnection,
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@Composable
fun NoConnectionContent(
    uiState: NoConnectionUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TemuBlueLight)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = TemuDimens.ScreenHorizontalPadding)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(TemuDimens.Spacing36))

        // Ikon Utama Wi-Fi Putus dengan Badge Peringatan
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(TemuInputBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.WifiOff,
                    contentDescription = null,
                    tint = TemuBlue,
                    modifier = Modifier.size(44.dp)
                )
            }

            // Badge Tanda Seru Oranye di Pojok Kanan-Bawah
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(TemuOrange)
                    .border(width = 2.dp, color = TemuBlueLight, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PriorityHigh,
                    contentDescription = null,
                    tint = TemuWhite,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(TemuDimens.Spacing24))

        // Judul
        Text(
            text = stringResource(id = R.string.no_connection_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = TemuTextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(TemuDimens.Spacing8))

        // Deskripsi
        Text(
            text = stringResource(id = R.string.no_connection_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TemuTextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )

        Spacer(modifier = Modifier.height(TemuDimens.Spacing28))

        // Tombol Coba Lagi
        TemuButton(
            text = stringResource(id = R.string.no_connection_btn_retry),
            onClick = onRetry,
            isLoading = uiState.isChecking,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = null,
                    tint = TemuWhite,
                    modifier = Modifier.size(TemuDimens.IconSizeMedium)
                )
            }
        )

        Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

        // Kartu Mode Offline Aktif
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(TemuDimens.Spacing14))
                .background(TemuInputBg)
                .padding(TemuDimens.Spacing16),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(TemuDimens.Spacing10))
                    .background(TemuBlueLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.CloudOff,
                    contentDescription = null,
                    tint = TemuBlue,
                    modifier = Modifier.size(TemuDimens.IconSizeLarge)
                )
            }

            Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

            Column {
                Text(
                    text = stringResource(id = R.string.no_connection_offline_mode_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TemuTextPrimary
                )
                Spacer(modifier = Modifier.height(TemuDimens.Spacing2))
                Text(
                    text = stringResource(id = R.string.no_connection_offline_mode_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = TemuTextSecondary,
                    lineHeight = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(TemuDimens.Spacing28))

        // Header Langkah Cepat
        Text(
            text = stringResource(id = R.string.no_connection_quick_steps_header),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            fontWeight = FontWeight.Bold,
            color = TemuTextMuted,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(TemuDimens.Spacing12))

        // Langkah 1: Mode Pesawat
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(TemuDimens.Spacing12))
                .background(TemuWhite)
                .border(
                    width = TemuDimens.BorderThin,
                    color = TemuBorder,
                    shape = RoundedCornerShape(TemuDimens.Spacing12)
                )
                .padding(TemuDimens.Spacing14),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.AirplanemodeActive,
                contentDescription = null,
                tint = TemuBlue,
                modifier = Modifier.size(TemuDimens.IconSizeMedium)
            )
            Spacer(modifier = Modifier.width(TemuDimens.Spacing12))
            Text(
                text = stringResource(id = R.string.no_connection_step_airplane),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = TemuTextPrimary
            )
        }

        Spacer(modifier = Modifier.height(TemuDimens.Spacing10))

        // Langkah 2: Izin Akses Data
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(TemuDimens.Spacing12))
                .background(TemuWhite)
                .border(
                    width = TemuDimens.BorderThin,
                    color = TemuBorder,
                    shape = RoundedCornerShape(TemuDimens.Spacing12)
                )
                .padding(TemuDimens.Spacing14),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.CellTower,
                contentDescription = null,
                tint = TemuBlue,
                modifier = Modifier.size(TemuDimens.IconSizeMedium)
            )
            Spacer(modifier = Modifier.width(TemuDimens.Spacing12))
            Text(
                text = stringResource(id = R.string.no_connection_step_data_access),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = TemuTextPrimary
            )
        }

        Spacer(modifier = Modifier.height(TemuDimens.ScreenBottomPadding))
    }
}

@Preview(name = "NoConnectionScreen - Default", showBackground = true, heightDp = 840)
@Composable
private fun NoConnectionScreenPreview() {
    TemuinTheme {
        NoConnectionContent(
            uiState = NoConnectionUiState(),
            onRetry = {}
        )
    }
}

@Preview(name = "NoConnectionScreen - Checking", showBackground = true, heightDp = 840)
@Composable
private fun NoConnectionScreenCheckingPreview() {
    TemuinTheme {
        NoConnectionContent(
            uiState = NoConnectionUiState(isChecking = true),
            onRetry = {}
        )
    }
}
