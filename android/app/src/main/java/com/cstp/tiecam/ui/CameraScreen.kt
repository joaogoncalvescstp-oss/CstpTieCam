package com.cstp.tiecam.ui

import android.content.Context
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.cstp.tiecam.manager.ExifManager
import com.cstp.tiecam.manager.LocationTracker
import com.cstp.tiecam.model.AppViewModel
import com.cstp.tiecam.model.CapturedPhoto
import java.io.File
import java.util.concurrent.Executors

@Composable
fun CameraScreen(
    vm: AppViewModel,
    tracker: LocationTracker,
    onDone: () -> Unit,
    onSkip: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context        = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val shot = vm.currentShot ?: run { onDismiss(); return }

    val imageCapture = remember { ImageCapture.Builder().build() }
    var showFlash   by remember { mutableStateOf(false) }
    var isCapturing by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {

        // Camera preview
        AndroidView(
            factory = { ctx ->
                val previewView   = PreviewView(ctx)
                val providerFuture = ProcessCameraProvider.getInstance(ctx)
                providerFuture.addListener({
                    val provider = providerFuture.get()
                    val preview  = Preview.Builder().build()
                        .also { it.setSurfaceProvider(previewView.surfaceProvider) }
                    try {
                        provider.unbindAll()
                        provider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview, imageCapture
                        )
                    } catch (e: Exception) { e.printStackTrace() }
                }, ContextCompat.getMainExecutor(ctx))
                previewView
            },
            modifier = Modifier.fillMaxSize()
        )

        if (showFlash) Box(Modifier.fillMaxSize().background(Color.White))

        // Top bar
        Row(
            Modifier.fillMaxWidth().padding(16.dp).align(Alignment.TopStart),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onDismiss) {
                Icon(Icons.Filled.Close, null, tint = Color.White, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.weight(1f))
            Surface(shape = RoundedCornerShape(12.dp), color = Color.Black.copy(alpha = 0.45f)) {
                Column(
                    Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.End,
                ) {
                    Text(shot.label, color = Color.White,
                        fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(tracker.headingDescription, color = Color(0xFF34C759), fontSize = 12.sp)
                }
            }
        }

        // Bottom controls
        Row(
            Modifier.align(Alignment.BottomCenter).padding(bottom = 52.dp),
            horizontalArrangement = Arrangement.spacedBy(40.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CamBtn(Icons.Filled.FastForward, "Skip", onSkip)

            Box(
                Modifier.size(84.dp).border(3.dp, Color.White, CircleShape).padding(6.dp),
                contentAlignment = Alignment.Center,
            ) {
                FloatingActionButton(
                    onClick = {
                        if (isCapturing) return@FloatingActionButton
                        isCapturing = true
                        captureToFile(context, imageCapture, shot.fileName) { path ->
                            if (path != null) {
                                ExifManager.injectExif(
                                    filePath  = path,
                                    latitude  = tracker.location.value?.latitude,
                                    longitude = tracker.location.value?.longitude,
                                    altitude  = tracker.location.value?.altitude,
                                    bearing   = tracker.bearing.value,
                                    label     = shot.label,
                                )
                                vm.addPhoto(CapturedPhoto(
                                    shot      = shot,
                                    filePath  = path,
                                    latitude  = tracker.location.value?.latitude,
                                    longitude = tracker.location.value?.longitude,
                                    altitude  = tracker.location.value?.altitude,
                                    bearing   = tracker.bearing.value,
                                ))
                            }
                            showFlash = true
                            android.os.Handler(android.os.Looper.getMainLooper())
                                .postDelayed({
                                    showFlash   = false
                                    isCapturing = false
                                    onDone()
                                }, 180)
                        }
                    },
                    shape = CircleShape,
                    containerColor = Color(0xFF2367D3),
                    modifier = Modifier.size(72.dp),
                ) {
                    Icon(Icons.Filled.PhotoCamera, null,
                        tint = Color.White, modifier = Modifier.size(32.dp))
                }
            }

            CamBtn(Icons.Filled.Home, "Home", onDismiss)
        }
    }
}

@Composable
private fun CamBtn(icon: ImageVector, label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f)),
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier.size(width = 68.dp, height = 58.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, label, tint = Color.White, modifier = Modifier.size(20.dp))
            Text(label, color = Color.White, fontSize = 11.sp)
        }
    }
}

private fun captureToFile(
    context: Context,
    imageCapture: ImageCapture,
    prefix: String,
    onResult: (String?) -> Unit,
) {
    val dir  = File(context.filesDir, "photos").apply { mkdirs() }
    val file = File(dir, "${prefix}_${System.currentTimeMillis()}.jpg")
    imageCapture.takePicture(
        ImageCapture.OutputFileOptions.Builder(file).build(),
        Executors.newSingleThreadExecutor(),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(out: ImageCapture.OutputFileResults) =
                onResult(file.absolutePath)
            override fun onError(e: ImageCaptureException) = onResult(null)
        }
    )
}
