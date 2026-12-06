package id.temuin.app.ui.claim

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import id.temuin.app.R
import id.temuin.app.ui.components.TemuButton
import id.temuin.app.ui.components.TemuTextField
import id.temuin.app.ui.theme.TemuBlue
import id.temuin.app.ui.theme.TemuChipShape
import id.temuin.app.ui.theme.TemuDialogShape
import id.temuin.app.ui.theme.TemuDimens
import id.temuin.app.ui.theme.TemuInputShape
import id.temuin.app.ui.theme.TemuScanAccentGreen
import id.temuin.app.ui.theme.TemuScanCardBg
import id.temuin.app.ui.theme.TemuScanCardShape
import id.temuin.app.ui.theme.TemuScanPillBg
import id.temuin.app.ui.theme.TemuScanScrim
import id.temuin.app.ui.theme.TemuScrimDark
import id.temuin.app.ui.theme.TemuTextPrimary
import id.temuin.app.ui.theme.TemuWhite
import java.util.concurrent.Executors

@Composable
fun ScanQrScreen(
    modifier: Modifier = Modifier,
    viewModel: ScanQrViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    onHandoverCompleted: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LaunchedEffect(uiState.qrToken) {
        if (uiState.qrToken == "SUCCESS") {
            onHandoverCompleted()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TemuTextPrimary)
    ) {
        // 1. Camera Preview (hanya berjalan jika izin kamera diberikan)
        if (hasCameraPermission && !uiState.isLoading && !uiState.isVerifying && !uiState.showHandoverDialog) {
            QrCameraScanner(
                onQrScanned = viewModel::onQrScanned,
                isTorchOn = uiState.isTorchOn
            )
        }

        // 2. Overlay UI
        ScanQrOverlay(
            uiState = uiState,
            hasCameraPermission = hasCameraPermission,
            onRequestCameraPermission = {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            },
            onClose = onNavigateBack,
            onToggleTorch = viewModel::toggleTorch,
            onManualInput = { viewModel.setShowManualInputDialog(true) },
            onRefresh = viewModel::loadClaim
        )

        // 3. Verifying Loading Overlay
        if (uiState.isVerifying) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(TemuScrimDark),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = TemuWhite)
                    Spacer(modifier = Modifier.height(TemuDimens.Spacing16))
                    Text(
                        text = stringResource(R.string.scan_qr_verifying),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TemuWhite,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // 4. Error Dialog
        uiState.errorMessage?.let { error ->
            AlertDialog(
                onDismissRequest = viewModel::clearError,
                title = { Text(text = stringResource(R.string.error_title)) },
                text = { Text(text = error) },
                confirmButton = {
                    TextButton(onClick = viewModel::clearError) {
                        Text(
                            text = stringResource(R.string.btn_ok),
                            color = TemuBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                shape = TemuDialogShape,
                containerColor = TemuWhite
            )
        }

        // 5. Manual Input Dialog
        if (uiState.showManualInputDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.setShowManualInputDialog(false) },
                title = { Text(text = stringResource(R.string.scan_qr_manual_dialog_title)) },
                text = {
                    Column {
                        Text(text = stringResource(R.string.scan_qr_manual_dialog_desc))
                        Spacer(modifier = Modifier.height(TemuDimens.Spacing12))
                        TemuTextField(
                            value = uiState.manualToken,
                            onValueChange = viewModel::onManualTokenChanged,
                            placeholder = stringResource(R.string.scan_qr_manual_dialog_placeholder)
                        )
                        Spacer(modifier = Modifier.height(TemuDimens.Spacing16))
                        TemuButton(
                            text = stringResource(R.string.scan_qr_manual_dialog_submit),
                            onClick = { viewModel.verifyToken(uiState.manualToken) },
                            enabled = uiState.manualToken.length >= 8
                        )
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { viewModel.setShowManualInputDialog(false) }) {
                        Text(text = stringResource(R.string.scan_qr_manual_dialog_cancel))
                    }
                },
                shape = TemuDialogShape,
                containerColor = TemuWhite
            )
        }

        // 6. Handover Confirm Dialog (Screen 30)
        if (uiState.showHandoverDialog && uiState.claimDetail != null) {
            HandoverConfirmDialog(
                claimDetail = uiState.claimDetail!!,
                onConfirm = viewModel::submitReview,
                onDismiss = { viewModel.setShowHandoverDialog(false) }
            )
        }
    }
}

@Composable
fun QrCameraScanner(
    onQrScanned: (String) -> Unit,
    isTorchOn: Boolean
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    val executor = remember { Executors.newSingleThreadExecutor() }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var cameraProviderRef by remember { mutableStateOf<ProcessCameraProvider?>(null) }

    LaunchedEffect(boundCamera, isTorchOn) {
        try {
            boundCamera?.cameraControl?.enableTorch(isTorchOn)
        } catch (_: Exception) {
            // Abaikan jika perangkat tidak mendukung lampu kilat
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                cameraProviderRef?.unbindAll()
            } catch (_: Exception) {
                // Abaikan saat melepas kamera
            }
            executor.shutdown()
        }
    }

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            cameraProviderFuture.addListener({
                try {
                    val cameraProvider = cameraProviderFuture.get()
                    cameraProviderRef = cameraProvider
                    val preview = Preview.Builder().build().apply {
                        setSurfaceProvider(previewView.surfaceProvider)
                    }

                    val imageAnalysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()

                    val scanner = BarcodeScanning.getClient()

                    imageAnalysis.setAnalyzer(executor) { imageProxy ->
                        val mediaImage = imageProxy.image
                        if (mediaImage != null) {
                            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                            scanner.process(image)
                                .addOnSuccessListener { barcodes ->
                                    for (barcode in barcodes) {
                                        val rawValue = barcode.rawValue
                                        if (rawValue != null) {
                                            onQrScanned(rawValue)
                                        }
                                    }
                                }
                                .addOnCompleteListener {
                                    imageProxy.close()
                                }
                        } else {
                            imageProxy.close()
                        }
                    }

                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                    cameraProvider.unbindAll()
                    val camera = cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        imageAnalysis
                    )
                    boundCamera = camera
                    camera.cameraControl.enableTorch(isTorchOn)
                } catch (_: Exception) {
                    // Tangani kegagalan inisialisasi kamera tanpa crash
                }
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        },
        modifier = Modifier.fillMaxSize(),
        update = {}
    )
}

@Composable
fun ScanQrOverlay(
    uiState: ScanQrUiState,
    onClose: () -> Unit,
    onToggleTorch: () -> Unit,
    onManualInput: () -> Unit,
    hasCameraPermission: Boolean = true,
    onRequestCameraPermission: () -> Unit = {},
    onRefresh: () -> Unit = {}
) {
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    var viewfinderRect by remember { mutableStateOf(Rect.Zero) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                rootOrigin = coords.positionInRoot()
            }
    ) {
        // Latar gelap dengan lubang viewfinder transparan memakai CompositingStrategy.Offscreen
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        ) {
            drawRect(color = TemuScanScrim)

            if (hasCameraPermission) {
                val holeRect = if (viewfinderRect != Rect.Zero) {
                    viewfinderRect
                } else {
                    val side = TemuDimens.QrViewfinderSize.toPx()
                    val left = (size.width - side) / 2f
                    val top = (size.height - side) / 2f
                    Rect(left, top, left + side, top + side)
                }
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = Offset(holeRect.left, holeRect.top),
                    size = Size(holeRect.width, holeRect.height),
                    cornerRadius = CornerRadius(TemuDimens.QrCornerRadius.toPx()),
                    blendMode = BlendMode.Clear
                )
            }
        }

        // Susunan overlay vertikal adaptif (aman di semua ukuran layar)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Baris atas: tombol tutup kiri & lampu kilat kanan
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = TemuDimens.Spacing16,
                        vertical = TemuDimens.Spacing8
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.scan_qr_cd_close),
                        tint = TemuWhite
                    )
                }

                IconButton(onClick = onToggleTorch) {
                    Icon(
                        imageVector = if (uiState.isTorchOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                        contentDescription = stringResource(R.string.scan_qr_cd_torch),
                        tint = TemuWhite
                    )
                }
            }

            // Pill "Pindai QR Code Pengklaim" dengan ikon perisai di bawah baris tombol atas
            Row(
                modifier = Modifier
                    .clip(TemuChipShape)
                    .background(TemuScanPillBg)
                    .padding(
                        horizontal = TemuDimens.Spacing16,
                        vertical = TemuDimens.Spacing8
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(TemuDimens.Spacing8)
            ) {
                Icon(
                    imageVector = Icons.Outlined.VerifiedUser,
                    contentDescription = null,
                    tint = TemuWhite,
                    modifier = Modifier.size(TemuDimens.IconSizeSmall)
                )
                Text(
                    text = stringResource(R.string.scan_qr_top_pill),
                    style = MaterialTheme.typography.labelMedium,
                    color = TemuWhite,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Area tengah fleksibel: viewfinder + status + instruksi (atau permintaan izin kamera)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = TemuDimens.Spacing24),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (!hasCameraPermission) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(TemuScanCardShape)
                            .background(TemuScanCardBg)
                            .padding(TemuDimens.Spacing20),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing14)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.QrCode2,
                            contentDescription = null,
                            tint = TemuWhite,
                            modifier = Modifier.size(TemuDimens.Spacing48)
                        )
                        Text(
                            text = stringResource(R.string.scan_qr_permission_required),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TemuWhite,
                            textAlign = TextAlign.Center
                        )
                        TemuButton(
                            text = stringResource(R.string.scan_qr_grant_permission),
                            onClick = onRequestCameraPermission
                        )
                    }
                } else {
                    // Kotak viewfinder dengan 4 sudut bracket biru, ikon QR samar, dan garis scan
                    Box(
                        modifier = Modifier
                            .size(TemuDimens.QrViewfinderSize)
                            .onGloballyPositioned { coords ->
                                val bounds = coords.boundsInRoot()
                                viewfinderRect = Rect(
                                    left = bounds.left - rootOrigin.x,
                                    top = bounds.top - rootOrigin.y,
                                    right = bounds.right - rootOrigin.x,
                                    bottom = bounds.bottom - rootOrigin.y
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        // 4 corner brackets biru
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokePx = TemuDimens.QrCornerStrokeWidth.toPx()
                            val halfStroke = strokePx / 2f
                            val r = TemuDimens.QrCornerRadius.toPx()
                            val arm = TemuDimens.QrCornerBracketLength.toPx()
                            val w = size.width
                            val h = size.height

                            val cornerStyle = Stroke(width = strokePx, cap = StrokeCap.Round)

                            // Kiri atas
                            drawPath(
                                path = Path().apply {
                                    moveTo(halfStroke, arm)
                                    lineTo(halfStroke, halfStroke + r)
                                    arcTo(
                                        rect = Rect(halfStroke, halfStroke, halfStroke + 2 * r, halfStroke + 2 * r),
                                        startAngleDegrees = 180f,
                                        sweepAngleDegrees = 90f,
                                        forceMoveTo = false
                                    )
                                    lineTo(arm, halfStroke)
                                },
                                color = TemuBlue,
                                style = cornerStyle
                            )

                            // Kanan atas
                            drawPath(
                                path = Path().apply {
                                    moveTo(w - arm, halfStroke)
                                    lineTo(w - halfStroke - r, halfStroke)
                                    arcTo(
                                        rect = Rect(w - halfStroke - 2 * r, halfStroke, w - halfStroke, halfStroke + 2 * r),
                                        startAngleDegrees = 270f,
                                        sweepAngleDegrees = 90f,
                                        forceMoveTo = false
                                    )
                                    lineTo(w - halfStroke, arm)
                                },
                                color = TemuBlue,
                                style = cornerStyle
                            )

                            // Kanan bawah
                            drawPath(
                                path = Path().apply {
                                    moveTo(w - halfStroke, h - arm)
                                    lineTo(w - halfStroke, h - halfStroke - r)
                                    arcTo(
                                        rect = Rect(w - halfStroke - 2 * r, h - halfStroke - 2 * r, w - halfStroke, h - halfStroke),
                                        startAngleDegrees = 0f,
                                        sweepAngleDegrees = 90f,
                                        forceMoveTo = false
                                    )
                                    lineTo(w - arm, h - halfStroke)
                                },
                                color = TemuBlue,
                                style = cornerStyle
                            )

                            // Kiri bawah
                            drawPath(
                                path = Path().apply {
                                    moveTo(arm, h - halfStroke)
                                    lineTo(halfStroke + r, h - halfStroke)
                                    arcTo(
                                        rect = Rect(halfStroke, h - halfStroke - 2 * r, halfStroke + 2 * r, h - halfStroke),
                                        startAngleDegrees = 90f,
                                        sweepAngleDegrees = 90f,
                                        forceMoveTo = false
                                    )
                                    lineTo(halfStroke, h - arm)
                                },
                                color = TemuBlue,
                                style = cornerStyle
                            )
                        }

                        // Ikon QR samar di tengah
                        Icon(
                            imageVector = Icons.Outlined.QrCode2,
                            contentDescription = null,
                            tint = TemuWhite.copy(alpha = 0.28f),
                            modifier = Modifier.size(TemuDimens.QrWatermarkIconSize)
                        )

                        // Garis pemindaian horizontal lembut
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(
                                    bottom = TemuDimens.Spacing48,
                                    start = TemuDimens.Spacing12,
                                    end = TemuDimens.Spacing12
                                )
                                .fillMaxWidth()
                                .height(TemuDimens.ScanLineHeight)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            TemuWhite.copy(alpha = 0.8f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                    }

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing20))

                    // Pill status mencari QR
                    Row(
                        modifier = Modifier
                            .clip(TemuChipShape)
                            .background(TemuScanPillBg)
                            .padding(
                                horizontal = TemuDimens.Spacing14,
                                vertical = TemuDimens.Spacing6
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(TemuDimens.DotSizeSmall)
                                .background(TemuScanAccentGreen, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                        Text(
                            text = stringResource(R.string.scan_qr_status_searching),
                            color = TemuWhite,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(modifier = Modifier.height(TemuDimens.Spacing10))

                    // Kotak instruksi gelap
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(TemuInputShape)
                            .background(TemuScanPillBg)
                            .padding(
                                horizontal = TemuDimens.Spacing16,
                                vertical = TemuDimens.Spacing10
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.scan_qr_instructions),
                            color = TemuWhite.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Kartu bawah
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = TemuDimens.Spacing20,
                        vertical = TemuDimens.Spacing16
                    )
                    .clip(TemuScanCardShape)
                    .background(TemuScanCardBg)
                    .padding(TemuDimens.Spacing16)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(TemuDimens.Spacing16)) {
                    val detail = uiState.claimDetail
                    if (detail != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(TemuDimens.ScanThumbSize)
                                    .clip(TemuInputShape)
                                    .background(TemuWhite.copy(alpha = 0.15f))
                            ) {
                                if (detail.primaryPhotoUrl != null) {
                                    AsyncImage(
                                        model = detail.primaryPhotoUrl,
                                        contentDescription = stringResource(R.string.cd_report_photo),
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing12))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = detail.report.title,
                                    color = TemuWhite,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(TemuDimens.Spacing2))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = TemuScanAccentGreen,
                                        modifier = Modifier.size(TemuDimens.IconSizeXSmall)
                                    )
                                    Spacer(modifier = Modifier.width(TemuDimens.Spacing4))
                                    Text(
                                        text = detail.claimant?.fullName
                                            ?: stringResource(R.string.scan_qr_claimant_fallback),
                                        color = TemuWhite.copy(alpha = 0.85f),
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.scan_qr_claim_verified),
                                    color = TemuScanAccentGreen,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Spacer(modifier = Modifier.width(TemuDimens.Spacing8))
                            IconButton(
                                onClick = onRefresh,
                                modifier = Modifier
                                    .size(TemuDimens.ScanRefreshButtonSize)
                                    .clip(CircleShape)
                                    .background(TemuBlue)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Sync,
                                    contentDescription = stringResource(R.string.scan_qr_cd_refresh),
                                    tint = TemuWhite,
                                    modifier = Modifier.size(TemuDimens.IconSizeMedium)
                                )
                            }
                        }
                    }

                    // Tombol Input Kode Manual
                    TemuButton(
                        text = stringResource(R.string.scan_qr_manual_input_btn),
                        onClick = onManualInput,
                        containerColor = TemuWhite,
                        contentColor = TemuTextPrimary,
                        showDefaultBorder = false,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Keyboard,
                                contentDescription = null,
                                tint = TemuBlue,
                                modifier = Modifier.size(TemuDimens.IconSizeMedium)
                            )
                        }
                    )
                }
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun ScanQrOverlayPreview() {
    id.temuin.app.ui.theme.TemuinTheme {
        ScanQrOverlay(
            uiState = ScanQrUiState(
                claimDetail = id.temuin.app.data.repository.ClaimDetail(
                    claim = id.temuin.app.data.model.Claim("c-1", "r-1", "u-1", status = "approved", createdAt = "", updatedAt = ""),
                    report = id.temuin.app.data.model.Report("r-1", "u-2", "found", 3, "Dompet Kulit Cokelat", locationName = "Kantin", eventAt = "", createdAt = "", updatedAt = ""),
                    category = null,
                    primaryPhotoUrl = null,
                    claimant = id.temuin.app.data.model.Profile("u-1", "Siti Rahmawati"),
                    reporter = null,
                    questions = emptyList(),
                    answers = emptyList(),
                    evidence = emptyList(),
                    evidenceUrls = emptyList(),
                    handover = null
                )
            ),
            onClose = {},
            onToggleTorch = {},
            onManualInput = {},
            onRefresh = {}
        )
    }
}
