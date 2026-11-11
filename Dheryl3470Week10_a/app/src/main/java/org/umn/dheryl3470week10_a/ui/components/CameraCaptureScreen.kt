package org.umn.dheryl3470week10_a.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.io.File

@Composable
fun CameraCaptureScreen(
    onImageCaptured: (File) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    // Camera permission
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    // Camera state
    var imageCapture by remember {  mutableStateOf<ImageCapture?>(null) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var isCapturing by remember { mutableStateOf(false) }
    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { granted ->
            hasCameraPermission = granted
        }
    // PreviewView
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode =
                PreviewView.ImplementationMode.COMPATIBLE
        }
    }
    // Request permission when needed
    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }
    // Initialize CameraX
    LaunchedEffect(hasCameraPermission) {
        if (hasCameraPermission) {
            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
            cameraProviderFuture.addListener({
                try {
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }
                    val capture = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build()
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA,
                        preview, capture
                    )
                    imageCapture = capture
                } catch (e: Exception) {
                    cameraError = "Unable to start camera: ${e.message}"
                }
            }, ContextCompat.getMainExecutor(context))
        }
    }
    // Fullscreen camera dialog
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box( modifier = Modifier.fillMaxSize().background(Color.Black)
        ) {
            if (hasCameraPermission) {
                // 1. Camera preview fills the screen
                AndroidView(
                    factory = { previewView },
                    modifier = Modifier.fillMaxSize()
                )
                // 2. Close button at the top
                Row( modifier = Modifier.align(Alignment.TopStart)
                    .fillMaxWidth().statusBarsPadding().padding(16.dp),
                    horizontalArrangement = Arrangement.Start
                ) {
                    FilledIconButton(
                        onClick = onDismiss,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = Color.Black.copy(
                                alpha = 0.6f
                            ),
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "✕",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }
                // Camera error
                cameraError?.let { error ->
                    Text(text = error,color = Color.White,
                        modifier = Modifier.align(Alignment.Center).padding(24.dp)
                    )
                }
                // 3. Capture button at the bottom
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .background(
                            Color.Black.copy(alpha = 0.45f)
                        )
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {

                    Button(
                        onClick = {
                            val capture = imageCapture

                            if (capture != null && !isCapturing) {

                                isCapturing = true

                                // Save photo to File
                                val photoFile = File(
                                    context.cacheDir,
                                    "product_${System.currentTimeMillis()}.jpg"
                                )

                                val outputOptions =
                                    ImageCapture.OutputFileOptions
                                        .Builder(photoFile)
                                        .build()

                                capture.takePicture(
                                    outputOptions,
                                    ContextCompat.getMainExecutor(context),
                                    object :
                                        ImageCapture.OnImageSavedCallback {

                                        override fun onImageSaved(
                                            outputFileResults:
                                            ImageCapture.OutputFileResults
                                        ) {
                                            isCapturing = false

                                            onImageCaptured(photoFile)
                                        }

                                        override fun onError(
                                            exception: ImageCaptureException
                                        ) {
                                            isCapturing = false

                                            cameraError =
                                                "Failed to capture photo: ${exception.message}"
                                        }
                                    }
                                )
                            }
                        },
                        enabled = imageCapture != null &&
                                !isCapturing,
                        modifier = Modifier
                            .size(76.dp),
                        shape = CircleShape,
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black
                        )
                    ) {

                        if (isCapturing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(30.dp),
                                color = Color.Black
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .background(
                                        Color.White,
                                        CircleShape
                                    )
                            )
                        }
                    }
                }

            } else {

                // Permission denied
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Camera permission is required",
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            permissionLauncher.launch(
                                Manifest.permission.CAMERA
                            )
                        }
                    ) {
                        Text("Grant Permission")
                    }

                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                }
            }
        }
    }
}

