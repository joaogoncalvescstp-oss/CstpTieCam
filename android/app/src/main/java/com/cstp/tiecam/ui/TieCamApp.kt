package com.cstp.tiecam.ui

import android.Manifest
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cstp.tiecam.manager.LocationTracker
import com.cstp.tiecam.model.AppViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState

sealed class Screen {
    object Main    : Screen()
    object Camera  : Screen()
    object Gallery : Screen()
}

@Composable
fun rememberLocationTracker(): LocationTracker {
    val ctx = LocalContext.current
    return remember { LocationTracker(ctx) }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun TieCamApp() {
    val perms = rememberMultiplePermissionsState(
        listOf(Manifest.permission.CAMERA, Manifest.permission.ACCESS_FINE_LOCATION)
    )
    LaunchedEffect(Unit) {
        if (!perms.allPermissionsGranted) perms.launchMultiplePermissionRequest()
    }
    if (perms.allPermissionsGranted) {
        TieCamContent()
    } else {
        Box(
            Modifier.fillMaxSize().background(Color(0xFF071D49)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "Camera and location access required.\nGrant permissions to continue.",
                color = Color.White,
                modifier = Modifier.padding(32.dp),
            )
        }
    }
}

@Composable
private fun TieCamContent() {
    val vm: AppViewModel = viewModel()
    val tracker = rememberLocationTracker()
    var screen by remember { mutableStateOf<Screen>(Screen.Main) }

    LaunchedEffect(Unit)  { tracker.start() }
    DisposableEffect(Unit) { onDispose { tracker.stop() } }

    when (screen) {
        Screen.Main    -> MainScreen(vm, tracker,
            onOpenCamera  = { screen = Screen.Camera },
            onOpenGallery = { screen = Screen.Gallery })
        Screen.Camera  -> CameraScreen(vm, tracker,
            onDone    = { screen = Screen.Main },
            onSkip    = { vm.skipShot(); screen = Screen.Main },
            onDismiss = { screen = Screen.Main })
        Screen.Gallery -> GalleryScreen(vm, onDismiss = { screen = Screen.Main })
    }
}
