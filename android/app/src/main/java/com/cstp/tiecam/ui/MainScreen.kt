package com.cstp.tiecam.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cstp.tiecam.manager.LocationTracker
import com.cstp.tiecam.model.AppViewModel

@Composable
fun MainScreen(
    vm: AppViewModel,
    tracker: LocationTracker,
    onOpenCamera: () -> Unit,
    onOpenGallery: () -> Unit,
) {
    val gradient = Brush.linearGradient(
        listOf(Color(0xFF2367D3).copy(alpha = 0.6f), Color(0xFF071D49))
    )

    Box(Modifier.fillMaxSize().background(gradient).systemBarsPadding()) {
        Column(Modifier.fillMaxSize()) {

            // Header
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.15f))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White.copy(alpha = 0.18f),
                    modifier = Modifier.size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("TC", color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
                    }
                }
                Text(
                    "PLSS One Shot", color = Color.White,
                    fontWeight = FontWeight.Bold, fontSize = 16.sp,
                    modifier = Modifier.weight(1f),
                )
                Text(vm.progress, color = Color.White.copy(alpha = 0.65f), fontSize = 13.sp)
            }

            // Center label
            Box(
                Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedContent(targetState = vm.currentIndex.value, label = "shot") { idx ->
                    val shot = vm.sequence.getOrNull(idx)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (shot != null) {
                            Text(shot.label, color = Color.White,
                                fontWeight = FontWeight.ExtraBold, fontSize = 28.sp)
                            Text(shot.fileName, color = Color.White.copy(alpha = 0.5f),
                                fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(tracker.headingDescription, color = Color(0xFF34C759),
                                fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                        } else {
                            Text("All shots complete!", color = Color.White,
                                fontWeight = FontWeight.Bold, fontSize = 24.sp)
                            Spacer(Modifier.height(12.dp))
                            Icon(Icons.Filled.CheckCircle, null,
                                tint = Color(0xFF34C759), modifier = Modifier.size(56.dp))
                        }
                    }
                }
            }

            // Bottom bar
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF071D49).copy(alpha = 0.55f))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .navigationBarsPadding(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.Bottom,
            ) {
                NavBtn(Icons.Filled.PhotoLibrary, "Gallery", onOpenGallery)
                NavBtn(Icons.Filled.FastForward,  "Skip")    { vm.skipShot() }

                Box(Modifier.offset(y = (-16).dp)) {
                    FloatingActionButton(
                        onClick = { if (vm.currentShot != null) onOpenCamera() },
                        shape = CircleShape,
                        containerColor = Color(0xFF2367D3),
                        modifier = Modifier.size(80.dp),
                    ) {
                        Icon(Icons.Filled.PhotoCamera, null,
                            tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                }

                NavBtn(Icons.Filled.RestartAlt, "Reset")  { vm.reset() }
                NavBtn(Icons.Filled.Share,      "Export") { onOpenGallery() }
            }
        }
    }
}

@Composable
fun NavBtn(icon: ImageVector, label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier.size(width = 72.dp, height = 62.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, label, tint = Color(0xFF2367D3), modifier = Modifier.size(22.dp))
            Text(label, color = Color(0xFF2367D3), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}
