package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.theme.HrxBrightCyanMint
import com.example.ui.theme.HrxButtonTeal
import com.example.ui.theme.HrxDarkTeal
import com.example.ui.theme.HrxPrimaryTeal
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.InvertedLuminanceSource
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.GlobalHistogramBinarizer
import com.google.zxing.common.HybridBinarizer
import java.util.EnumMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Live CameraX + ZXing QR Code Scanner Viewfinder + Zero-Permission Photo Picker QR Decoder.
 * Automatically opens the device camera when the user opens the QR Web Login screen,
 * scans the 64-character hex token from the HRX Web login QR code, and triggers
 * `GET /auth/qr/{token}/details`.
 */
@Composable
fun HrxQrCameraScannerCard(
    isScannerExpanded: Boolean,
    onToggleScannerExpanded: (Boolean) -> Unit,
    onQrCodeDetected: (String) -> Unit,
    onDecodeError: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var useFrontCamera by remember { mutableStateOf(false) }
    var torchEnabled by remember { mutableStateOf(false) }
    var activeCamera by remember { mutableStateOf<Camera?>(null) }
    var cameraStatusText by remember { mutableStateOf("Point your camera at the QR code on HRX Web") }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            cameraStatusText = "Camera permission is required for live scanning, or pick a QR screenshot below."
        }
    }

    // Zero-permission Android Photo Picker (`PickVisualMedia`) for scanning a QR screenshot/image
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val decoded = decodeQrFromImageUri(context, uri)
            if (!decoded.isNullOrBlank()) {
                onQrCodeDetected(decoded)
            } else {
                onDecodeError("No valid QR code found in the selected image. Make sure the QR code is clearly visible.")
            }
        }
    }

    // Request camera permission automatically when the scanner opens
    LaunchedEffect(isScannerExpanded) {
        if (isScannerExpanded && !hasCameraPermission) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = HrxDarkTeal),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qr_live_camera_scanner_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Row: Title + Open/Minimize Scanner Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = HrxBrightCyanMint.copy(alpha = 0.18f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = "Live QR Scanner",
                                tint = HrxBrightCyanMint,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Scan QR Code on HRX Web",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Open HRX Web login on your computer and scan the QR code",
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 11.sp
                        )
                    }
                }

                Surface(
                    color = Color.White.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, HrxBrightCyanMint.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onToggleScannerExpanded(!isScannerExpanded) }
                        .testTag("toggle_camera_scanner_button")
                ) {
                    Text(
                        text = if (isScannerExpanded) "Hide Camera" else "Open Scanner",
                        color = HrxBrightCyanMint,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            if (isScannerExpanded) {
                if (hasCameraPermission) {
                    // Live CameraX Viewfinder Box with Animated Laser & Corner Brackets
                    val previewView = remember {
                        PreviewView(context).apply {
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                        }
                    }
                    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
                    val hasDispatchedScan = remember { AtomicBoolean(false) }

                    DisposableEffect(lifecycleOwner, useFrontCamera) {
                        hasDispatchedScan.set(false)
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                        val mainExecutor = ContextCompat.getMainExecutor(context)

                        val listener = Runnable {
                            try {
                                val cameraProvider = cameraProviderFuture.get()
                                val preview = Preview.Builder().build().also {
                                    it.surfaceProvider = previewView.surfaceProvider
                                }

                                val imageAnalysis = ImageAnalysis.Builder()
                                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                    .build()
                                    .also { analysis ->
                                        analysis.setAnalyzer(analysisExecutor) { imageProxy ->
                                            val qrText = decodeQrFromImageProxy(imageProxy)
                                            if (!qrText.isNullOrBlank() && hasDispatchedScan.compareAndSet(false, true)) {
                                                mainExecutor.execute {
                                                    onQrCodeDetected(qrText)
                                                }
                                            }
                                        }
                                    }

                                cameraProvider.unbindAll()

                                val preferredSelector = if (useFrontCamera) {
                                    CameraSelector.DEFAULT_FRONT_CAMERA
                                } else {
                                    CameraSelector.DEFAULT_BACK_CAMERA
                                }
                                val fallbackSelector = if (useFrontCamera) {
                                    CameraSelector.DEFAULT_BACK_CAMERA
                                } else {
                                    CameraSelector.DEFAULT_FRONT_CAMERA
                                }

                                val selectorToUse = when {
                                    cameraProvider.hasCamera(preferredSelector) -> preferredSelector
                                    cameraProvider.hasCamera(fallbackSelector) -> fallbackSelector
                                    else -> CameraSelector.DEFAULT_BACK_CAMERA
                                }

                                activeCamera = cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    selectorToUse,
                                    preview,
                                    imageAnalysis
                                )
                                cameraStatusText = "Live Camera Active — Center the Web QR code inside the frame"
                            } catch (e: Exception) {
                                cameraStatusText = "Camera unavailable on this device (${e.localizedMessage ?: "error"}). Use 'Scan QR from Gallery' below."
                            }
                        }

                        cameraProviderFuture.addListener(listener, mainExecutor)

                        onDispose {
                            try {
                                cameraProviderFuture.get().unbindAll()
                            } catch (_: Exception) {
                            }
                        }
                    }

                    val infiniteTransition = rememberInfiniteTransition(label = "qr_laser_scan")
                    val scanLineProgress by infiniteTransition.animateFloat(
                        initialValue = 0.12f,
                        targetValue = 0.88f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 1900, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "scan_line_y"
                    )

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(265.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF031D19))
                            .testTag("camera_preview_box")
                    ) {
                        AndroidView(
                            factory = { previewView },
                            modifier = Modifier.fillMaxSize()
                        )

                        // Animated Viewfinder Reticle Overlay
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val boxSize = minOf(size.width, size.height) * 0.72f
                            val left = (size.width - boxSize) / 2f
                            val top = (size.height - boxSize) / 2f
                            val right = left + boxSize
                            val bottom = top + boxSize
                            val cornerLen = 28.dp.toPx()
                            val strokeW = 4.dp.toPx()

                            // Subtle frame border
                            drawRoundRect(
                                color = Color.White.copy(alpha = 0.22f),
                                topLeft = Offset(left, top),
                                size = Size(boxSize, boxSize),
                                cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                                style = Stroke(width = 1.5.dp.toPx())
                            )

                            // Top-Left Bracket
                            drawLine(HrxBrightCyanMint, Offset(left, top + cornerLen), Offset(left, top), strokeW, StrokeCap.Round)
                            drawLine(HrxBrightCyanMint, Offset(left, top), Offset(left + cornerLen, top), strokeW, StrokeCap.Round)

                            // Top-Right Bracket
                            drawLine(HrxBrightCyanMint, Offset(right - cornerLen, top), Offset(right, top), strokeW, StrokeCap.Round)
                            drawLine(HrxBrightCyanMint, Offset(right, top), Offset(right, top + cornerLen), strokeW, StrokeCap.Round)

                            // Bottom-Left Bracket
                            drawLine(HrxBrightCyanMint, Offset(left, bottom - cornerLen), Offset(left, bottom), strokeW, StrokeCap.Round)
                            drawLine(HrxBrightCyanMint, Offset(left, bottom), Offset(left + cornerLen, bottom), strokeW, StrokeCap.Round)

                            // Bottom-Right Bracket
                            drawLine(HrxBrightCyanMint, Offset(right - cornerLen, bottom), Offset(right, bottom), strokeW, StrokeCap.Round)
                            drawLine(HrxBrightCyanMint, Offset(right, bottom - cornerLen), Offset(right, bottom), strokeW, StrokeCap.Round)

                            // Sweeping Laser Scan Line
                            val laserY = top + boxSize * scanLineProgress
                            drawLine(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        HrxBrightCyanMint,
                                        Color.White,
                                        HrxBrightCyanMint,
                                        Color.Transparent
                                    ),
                                    startX = left,
                                    endX = right
                                ),
                                start = Offset(left + 8.dp.toPx(), laserY),
                                end = Offset(right - 8.dp.toPx(), laserY),
                                strokeWidth = 3.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }

                        // Camera Controls Overlay (Flip Camera + Torch)
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.45f))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = cameraStatusText,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                // Switch Front/Back Camera
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.18f),
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .clickable { useFrontCamera = !useFrontCamera }
                                        .testTag("qr_flip_camera_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Cameraswitch,
                                            contentDescription = "Switch Front/Back Camera",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                // Toggle Torch / Flashlight
                                Surface(
                                    shape = CircleShape,
                                    color = if (torchEnabled) HrxBrightCyanMint else Color.White.copy(alpha = 0.18f),
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            val next = !torchEnabled
                                            torchEnabled = next
                                            activeCamera?.cameraControl?.enableTorch(next)
                                        }
                                        .testTag("qr_torch_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (torchEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                                            contentDescription = "Toggle Flashlight",
                                            tint = if (torchEnabled) HrxDarkTeal else Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Camera permission not yet granted
                    Surface(
                        color = Color.White.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, HrxBrightCyanMint.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = null,
                                tint = HrxBrightCyanMint,
                                modifier = Modifier.size(38.dp)
                            )
                            Text(
                                text = "Allow Camera Access to Scan HRX Web QR Code",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = cameraStatusText,
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                                colors = ButtonDefaults.buttonColors(containerColor = HrxBrightCyanMint),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.testTag("grant_camera_permission_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = null,
                                    tint = HrxDarkTeal,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Open Camera Scanner",
                                    color = HrxDarkTeal,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Action Row: Scan QR from Gallery / Screenshot (Zero-Permission Photo Picker)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, HrxBrightCyanMint.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("scan_qr_from_gallery_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = null,
                        tint = HrxBrightCyanMint,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Scan QR from Image / Screenshot",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

/**
 * Decodes a QR Code from a CameraX [ImageProxy] YUV_420_888 frame using ZXing.
 */
private fun decodeQrFromImageProxy(imageProxy: ImageProxy): String? {
    try {
        val plane = imageProxy.planes.firstOrNull() ?: return null
        val buffer = plane.buffer
        val data = ByteArray(buffer.remaining())
        buffer.get(data)

        val width = imageProxy.width
        val height = imageProxy.height
        val rowStride = plane.rowStride

        // Handle rowStride padding if present on the device's camera sensor
        val yuvBytes = if (rowStride == width) {
            data
        } else {
            val tight = ByteArray(width * height)
            for (row in 0 until height) {
                val srcOffset = row * rowStride
                if (srcOffset + width <= data.size) {
                    System.arraycopy(data, srcOffset, tight, row * width, width)
                }
            }
            tight
        }

        val source = PlanarYUVLuminanceSource(
            yuvBytes,
            width,
            height,
            0,
            0,
            width,
            height,
            false
        )
        val reader = createQrReader()

        // Try standard HybridBinarizer first, then InvertedLuminanceSource for dark-theme web QR codes
        return try {
            reader.decodeWithState(BinaryBitmap(HybridBinarizer(source))).text
        } catch (_: Exception) {
            try {
                reader.decodeWithState(
                    BinaryBitmap(HybridBinarizer(InvertedLuminanceSource(source)))
                ).text
            } catch (_: Exception) {
                null
            }
        }
    } catch (_: Exception) {
        return null
    } finally {
        imageProxy.close()
    }
}

/**
 * Decodes a QR Code from a user-selected screenshot or gallery image URI using ZXing.
 */
private fun decodeQrFromImageUri(context: Context, uri: Uri): String? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val bitmap = inputStream.use { BitmapFactory.decodeStream(it) } ?: return null
        val width = bitmap.width
        val height = bitmap.height
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        val source = RGBLuminanceSource(width, height, pixels)
        val reader = createQrReader()

        try {
            reader.decodeWithState(BinaryBitmap(HybridBinarizer(source))).text
        } catch (_: Exception) {
            try {
                reader.decodeWithState(BinaryBitmap(GlobalHistogramBinarizer(source))).text
            } catch (_: Exception) {
                reader.decodeWithState(
                    BinaryBitmap(HybridBinarizer(InvertedLuminanceSource(source)))
                ).text
            }
        }
    } catch (_: Exception) {
        null
    }
}

private fun createQrReader(): MultiFormatReader {
    val hints = EnumMap<DecodeHintType, Any>(DecodeHintType::class.java).apply {
        put(DecodeHintType.POSSIBLE_FORMATS, listOf(BarcodeFormat.QR_CODE))
        put(DecodeHintType.TRY_HARDER, java.lang.Boolean.TRUE)
        put(DecodeHintType.CHARACTER_SET, "UTF-8")
    }
    return MultiFormatReader().apply {
        setHints(hints)
    }
}
