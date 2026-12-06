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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.QrCodeScanner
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
import androidx.compose.ui.graphics.Path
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
import id.temuin.app.ui.theme.TemuBadgeFoundBg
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
fun CameraPermissionScreen(
    modifier: Modifier = Modifier,
    viewModel: CameraPermissionViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateNext: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        val activity = context as? Activity
        val isPermanentlyDenied = if (!isGranted && activity != null) {
            !activity.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)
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
                title = stringResource(id = R.string.camera_permission_topbar_title),
                onBackClick = onNavigateBack
            )
        }
    ) { paddingValues ->
        CameraPermissionContent(
            uiState = uiState,
            onRequestPermission = {
                permissionLauncher.launch(Manifest.permission.CAMERA)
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
fun CameraPermissionContent(
    uiState: CameraPermissionUiState,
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
        // Ilustrasi Viewfinder Kamera
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(TemuDimens.Spacing16)
                .height(180.dp)
                .clip(RoundedCornerShape(TemuDimens.Spacing16))
                .background(Color(0xFFE9F0FD)),
            contentAlignment = Alignment.Center
        ) {
            CameraViewfinderCanvas(modifier = Modifier.fillMaxSize())

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Ikon Scan QR tengah dengan badge centang
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(TemuWhite)
                            .border(TemuDimens.BorderThin, TemuBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.QrCodeScanner,
                            contentDescription = null,
                            tint = TemuBlue,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    // Badge centang hijau kecil
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(TemuSuccess),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = TemuWhite,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(TemuDimens.Spacing8))

                Text(
                    text = stringResource(id = R.string.camera_illustration_focus_active),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    fontWeight = FontWeight.Bold,
                    color = TemuTextSecondary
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
                Spacer(modifier = Modifier.height(TemuDimens.Spacing24))

                // Ikon Lingkaran Kamera
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(TemuInputBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.PhotoCamera,
                        contentDescription = null,
                        tint = TemuBlue,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

                // Judul
                Text(
                    text = stringResource(id = R.string.camera_permission_title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = TemuTextPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(TemuDimens.Spacing8))

                // Deskripsi
                Text(
                    text = stringResource(id = R.string.camera_permission_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TemuTextSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

                // Kartu Manfaat 1: Foto Barang Langsung
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(TemuDimens.Spacing12))
                        .background(TemuInputBg)
                        .padding(TemuDimens.Spacing14),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(TemuDimens.Spacing8))
                            .background(TemuBadgeFoundBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Image,
                            contentDescription = null,
                            tint = TemuSuccess,
                            modifier = Modifier.size(TemuDimens.IconSizeMedium)
                        )
                    }

                    Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

                    Column {
                        Text(
                            text = stringResource(id = R.string.camera_permission_benefit_1_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TemuTextPrimary
                        )
                        Spacer(modifier = Modifier.height(TemuDimens.Spacing2))
                        Text(
                            text = stringResource(id = R.string.camera_permission_benefit_1_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuTextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(TemuDimens.Spacing12))

                // Kartu Manfaat 2: Pindai Kode QR
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(TemuDimens.Spacing12))
                        .background(TemuInputBg)
                        .padding(TemuDimens.Spacing14),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(TemuDimens.Spacing8))
                            .background(TemuBlueLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.QrCodeScanner,
                            contentDescription = null,
                            tint = TemuBlue,
                            modifier = Modifier.size(TemuDimens.IconSizeMedium)
                        )
                    }

                    Spacer(modifier = Modifier.width(TemuDimens.Spacing12))

                    Column {
                        Text(
                            text = stringResource(id = R.string.camera_permission_benefit_2_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TemuTextPrimary
                        )
                        Spacer(modifier = Modifier.height(TemuDimens.Spacing2))
                        Text(
                            text = stringResource(id = R.string.camera_permission_benefit_2_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = TemuTextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(TemuDimens.Spacing16))

                // Notice Pill Privasi Terjaga
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(TemuDimens.Spacing20))
                        .background(TemuInputBg)
                        .padding(horizontal = TemuDimens.Spacing16, vertical = TemuDimens.Spacing8),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = TemuSuccess,
                        modifier = Modifier.size(TemuDimens.IconSizeSmall)
                    )
                    Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                    Text(
                        text = stringResource(id = R.string.camera_permission_privacy_notice),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = TemuTextSecondary
                    )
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
                    Spacer(modifier = Modifier.height(TemuDimens.Spacing20))
                    TemuButton(
                        text = stringResource(id = R.string.camera_permission_btn_allow),
                        onClick = onRequestPermission,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Videocam,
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

                Spacer(modifier = Modifier.height(TemuDimens.ScreenBottomPadding))
            }
        }
    }
}

@Composable
private fun CameraViewfinderCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val bracketSize = 20.dp.toPx()
        val padding = 20.dp.toPx()
        val strokeWidth = 2.dp.toPx()
        val bracketColor = Color(0xFF1E60D5)

        // Sudut kiri-atas
        val topLeftPath = Path().apply {
            moveTo(padding, padding + bracketSize)
            lineTo(padding, padding)
            lineTo(padding + bracketSize, padding)
        }
        drawPath(topLeftPath, bracketColor, style = Stroke(strokeWidth))

        // Sudut kanan-atas
        val topRightPath = Path().apply {
            moveTo(width - padding - bracketSize, padding)
            lineTo(width - padding, padding)
            lineTo(width - padding, padding + bracketSize)
        }
        drawPath(topRightPath, bracketColor, style = Stroke(strokeWidth))

        // Sudut kiri-bawah
        val bottomLeftPath = Path().apply {
            moveTo(padding, height - padding - bracketSize)
            lineTo(padding, height - padding)
            lineTo(padding + bracketSize, height - padding)
        }
        drawPath(bottomLeftPath, bracketColor, style = Stroke(strokeWidth))

        // Sudut kanan-bawah
        val bottomRightPath = Path().apply {
            moveTo(width - padding - bracketSize, height - padding)
            lineTo(width - padding, height - padding)
            lineTo(width - padding, height - padding - bracketSize)
        }
        drawPath(bottomRightPath, bracketColor, style = Stroke(strokeWidth))

        // Garis kisi-kisi (grid 3x3)
        val gridColor = Color(0xFF1E60D5).copy(alpha = 0.12f)
        drawLine(
            gridColor,
            Offset(width * 0.33f, padding),
            Offset(width * 0.33f, height - padding),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            gridColor,
            Offset(width * 0.67f, padding),
            Offset(width * 0.67f, height - padding),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            gridColor,
            Offset(padding, height * 0.33f),
            Offset(width - padding, height * 0.33f),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            gridColor,
            Offset(padding, height * 0.67f),
            Offset(width - padding, height * 0.67f),
            strokeWidth = 1.dp.toPx()
        )
    }
}

@Preview(name = "CameraPermissionScreen - Default", showBackground = true, heightDp = 840)
@Composable
private fun CameraPermissionScreenPreview() {
    TemuinTheme {
        CameraPermissionContent(
            uiState = CameraPermissionUiState(),
            onRequestPermission = {},
            onOpenSettings = {},
            onSkip = {}
        )
    }
}

@Preview(name = "CameraPermissionScreen - Permanently Denied", showBackground = true, heightDp = 840)
@Composable
private fun CameraPermissionScreenDeniedPreview() {
    TemuinTheme {
        CameraPermissionContent(
            uiState = CameraPermissionUiState(isPermanentlyDenied = true),
            onRequestPermission = {},
            onOpenSettings = {},
            onSkip = {}
        )
    }
}
