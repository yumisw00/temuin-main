package id.temuin.app.ui.permission

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.outlined.Explore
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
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
import id.temuin.app.ui.theme.TemuBorder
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
fun LocationPermissionScreen(
    modifier: Modifier = Modifier,
    viewModel: LocationPermissionViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateNext: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val isGranted = coarseGranted || fineGranted

        val activity = context as? Activity
        val isPermanentlyDenied = if (!isGranted && activity != null) {
            !activity.shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION) &&
                    !activity.shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_COARSE_LOCATION)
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
                title = stringResource(id = R.string.location_permission_topbar_title),
                onBackClick = onNavigateBack
            )
        }
    ) { paddingValues ->
        LocationPermissionContent(
            uiState = uiState,
            onRequestPermission = {
                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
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
fun LocationPermissionContent(
    uiState: LocationPermissionUiState,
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
        // Ilustrasi Peta & Radius Sederhana dengan Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .background(TemuBlueLight),
            contentAlignment = Alignment.Center
        ) {
            LocationMapCanvas(modifier = Modifier.fillMaxSize())

            // Badge Radius Aktif 2.5 km di kiri atas
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = TemuDimens.Spacing16, start = TemuDimens.Spacing16)
                    .clip(RoundedCornerShape(TemuDimens.Spacing16))
                    .background(TemuWhite)
                    .border(
                        width = TemuDimens.BorderThin,
                        color = TemuBorder,
                        shape = RoundedCornerShape(TemuDimens.Spacing16)
                    )
                    .padding(horizontal = TemuDimens.Spacing12, vertical = TemuDimens.Spacing6)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(TemuDimens.Spacing8)
                            .clip(CircleShape)
                            .background(TemuSuccess)
                    )
                    Spacer(modifier = Modifier.width(TemuDimens.Spacing6))
                    Text(
                        text = stringResource(id = R.string.location_permission_radius_badge),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        fontWeight = FontWeight.SemiBold,
                        color = TemuTextPrimary
                    )
                }
            }

            // Ikon Pusat Radar
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(TemuBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Explore,
                    contentDescription = null,
                    tint = TemuWhite,
                    modifier = Modifier.size(TemuDimens.IconSizeLarge)
                )
            }
        }

        // Kartu Putih Lembar Bawah
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = TemuBottomSheetShape,
            color = TemuWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = TemuDimens.ScreenHorizontalPadding)
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(TemuDimens.Spacing12))

                // Drag Handle
                Box(
                    modifier = Modifier
                        .size(
                            width = TemuDimens.DragHandleWidth,
                            height = TemuDimens.DragHandleHeight
                        )
                        .clip(RoundedCornerShape(TemuDimens.Spacing2))
                        .background(TemuBorder)
                )

                Spacer(modifier = Modifier.height(TemuDimens.Spacing24))

                // Ikon Lingkaran Biru
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(TemuInputBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Navigation,
                        contentDescription = null,
                        tint = TemuBlue,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

                // Judul
                Text(
                    text = stringResource(id = R.string.location_permission_title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = TemuTextPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(TemuDimens.Spacing8))

                // Deskripsi
                Text(
                    text = stringResource(id = R.string.location_permission_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TemuTextSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

                // Manfaat Izin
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
                            text = stringResource(id = R.string.location_permission_benefit_1),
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
                            text = stringResource(id = R.string.location_permission_benefit_2),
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
                        text = stringResource(id = R.string.location_permission_btn_allow),
                        onClick = onRequestPermission,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Explore,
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

                Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

                // Catatan Keamanan Privasi
                Row(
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
                        text = stringResource(id = R.string.location_permission_footer_safe),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = TemuTextMuted
                    )
                }

                Spacer(modifier = Modifier.height(TemuDimens.ScreenBottomPadding))
            }
        }
    }
}

@Composable
private fun LocationMapCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val center = Offset(width * 0.5f, height * 0.5f)

        // Lingkaran gelombang radar
        drawCircle(
            color = Color(0xFF1E60D5).copy(alpha = 0.08f),
            radius = 90.dp.toPx(),
            center = center
        )
        drawCircle(
            color = Color(0xFF1E60D5).copy(alpha = 0.12f),
            radius = 65.dp.toPx(),
            center = center
        )
        drawCircle(
            color = Color(0xFF1E60D5).copy(alpha = 0.18f),
            radius = 40.dp.toPx(),
            center = center,
            style = Stroke(width = 1.5.dp.toPx())
        )
    }
}

@Preview(name = "LocationPermissionScreen - Default", showBackground = true, heightDp = 840)
@Composable
private fun LocationPermissionScreenPreview() {
    TemuinTheme {
        LocationPermissionContent(
            uiState = LocationPermissionUiState(),
            onRequestPermission = {},
            onOpenSettings = {},
            onSkip = {}
        )
    }
}

@Preview(name = "LocationPermissionScreen - Permanently Denied", showBackground = true, heightDp = 840)
@Composable
private fun LocationPermissionScreenDeniedPreview() {
    TemuinTheme {
        LocationPermissionContent(
            uiState = LocationPermissionUiState(isPermanentlyDenied = true),
            onRequestPermission = {},
            onOpenSettings = {},
            onSkip = {}
        )
    }
}
