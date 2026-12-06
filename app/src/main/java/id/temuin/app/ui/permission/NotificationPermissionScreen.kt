package id.temuin.app.ui.permission

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.GppGood
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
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
import id.temuin.app.ui.theme.TemuBadgeLostText
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuBlueLight
import id.temuin.app.ui.theme.TemuBottomSheetShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputBg
import id.temuin.app.ui.theme.TemuSuccess
import id.temuin.app.ui.theme.TemuTextMuted
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuTextSecondary
import id.temuin.app.ui.theme.TemuWhite
import id.temuin.app.ui.theme.TemuinTheme

@Composable
fun NotificationPermissionScreen(
    modifier: Modifier = Modifier,
    viewModel: NotificationPermissionViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateNext: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        val activity = context as? Activity
        val isPermanentlyDenied = if (!isGranted && activity != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            !activity.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            false
        }

        viewModel.onPermissionResult(
            isGranted = isGranted,
            isPermanentlyDenied = isPermanentlyDenied
        )
    }

    LaunchedEffect(uiState.shouldNavigateNext) {
        if (uiState.shouldNavigateNext) {
            viewModel.resetNavigation()
            onNavigateNext()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TemuTopBar(
                title = stringResource(id = R.string.notification_permission_topbar_title),
                onBackClick = onNavigateBack
            )
        }
    ) { paddingValues ->
        NotificationPermissionContent(
            uiState = uiState,
            onRequestPermission = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    viewModel.onSkip()
                }
            },
            onOpenSettings = {
                val intent = Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null)
                )
                context.startActivity(intent)
            },
            onSkip = viewModel::onSkip,
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@Composable
fun NotificationPermissionContent(
    uiState: NotificationPermissionUiState,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(TemuBlueLight)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(TemuDimens.Spacing32))

        // Kartu Putih Utama
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = TemuDimens.Spacing16),
            shape = RoundedCornerShape(TemuDimens.Spacing24),
            color = TemuWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = TemuDimens.ScreenHorizontalPadding)
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(TemuDimens.Spacing36))

                // Lingkaran Konsentris Lembut dengan Ikon Lonceng
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(TemuBlueLight),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(TemuInputBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = null,
                            tint = TemuBlue,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(TemuDimens.Spacing24))

                // Judul
                Text(
                    text = stringResource(id = R.string.notification_permission_title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = TemuTextPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(TemuDimens.Spacing8))

                // Deskripsi
                Text(
                    text = stringResource(id = R.string.notification_permission_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TemuTextSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(TemuDimens.Spacing24))

                // Manfaat Notifikasi
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(TemuDimens.Spacing12))
                        .background(TemuInputBg)
                        .padding(TemuDimens.Spacing16)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = TemuSuccess,
                            modifier = Modifier.size(TemuDimens.IconSizeMedium)
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing12))
                        Text(
                            text = stringResource(id = R.string.notification_permission_benefit_1),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = TemuTextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing12))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = TemuSuccess,
                            modifier = Modifier.size(TemuDimens.IconSizeMedium)
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing12))
                        Text(
                            text = stringResource(id = R.string.notification_permission_benefit_2),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = TemuTextPrimary
                        )
                    }
                }

                // Kondisi Ditolak Permanen
                if (uiState.isPermanentlyDenied) {
                    Spacer(modifier = Modifier.height(TemuDimens.Spacing16))
                    Text(
                        text = stringResource(id = R.string.permission_permanently_denied_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = TemuBadgeLostText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(TemuDimens.Spacing12))
                    TemuButton(
                        text = stringResource(id = R.string.permission_btn_open_settings),
                        onClick = onOpenSettings
                    )
                } else {
                    Spacer(modifier = Modifier.height(TemuDimens.Spacing24))
                    TemuButton(
                        text = stringResource(id = R.string.notification_permission_btn_allow),
                        onClick = onRequestPermission,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = null,
                                tint = TemuWhite,
                                modifier = Modifier.size(TemuDimens.IconSizeMedium)
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

                // Tombol Nanti Saja
                Text(
                    text = stringResource(id = R.string.permission_btn_later),
                    style = MaterialTheme.typography.labelLarge,
                    color = TemuTextSecondary,
                    modifier = Modifier
                        .clickable(onClick = onSkip)
                        .padding(vertical = TemuDimens.Spacing8, horizontal = TemuDimens.Spacing16)
                )

                Spacer(modifier = Modifier.height(TemuDimens.Spacing24))
            }
        }

        Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

        // Catatan Footer Pengaturan
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = TemuDimens.ScreenHorizontalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.GppGood,
                contentDescription = null,
                tint = TemuTextMuted,
                modifier = Modifier.size(TemuDimens.IconSizeSmall)
            )
            Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
            Text(
                text = stringResource(id = R.string.notification_permission_footer_settings),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = TemuTextMuted,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(TemuDimens.ScreenBottomPadding))
    }
}

@Preview(name = "NotificationPermissionScreen - Default", showBackground = true, heightDp = 840)
@Composable
private fun NotificationPermissionScreenPreview() {
    TemuinTheme {
        NotificationPermissionContent(
            uiState = NotificationPermissionUiState(),
            onRequestPermission = {},
            onOpenSettings = {},
            onSkip = {}
        )
    }
}

@Preview(name = "NotificationPermissionScreen - Permanently Denied", showBackground = true, heightDp = 840)
@Composable
private fun NotificationPermissionScreenDeniedPreview() {
    TemuinTheme {
        NotificationPermissionContent(
            uiState = NotificationPermissionUiState(isPermanentlyDenied = true),
            onRequestPermission = {},
            onOpenSettings = {},
            onSkip = {}
        )
    }
}
