package com.cstp.tiecam.ui

import android.content.Intent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.cstp.tiecam.model.AppViewModel
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun GalleryScreen(vm: AppViewModel, onDismiss: () -> Unit) {
    val context    = LocalContext.current
    val photos     = vm.capturedPhotos
    val pagerState = rememberPagerState(pageCount = { photos.size.coerceAtLeast(1) })
    val scope      = rememberCoroutineScope()

    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.96f)).systemBarsPadding()
    ) {
        Column(Modifier.fillMaxSize()) {

            // Toolbar
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, null, tint = Color.White)
                }
                Spacer(Modifier.weight(1f))
                Text(
                    if (photos.isEmpty) "Gallery" else "${pagerState.currentPage + 1} / ${photos.size}",
                    color = Color.White.copy(alpha = 0.65f), fontSize = 13.sp,
                )
                Spacer(Modifier.weight(1f))
                if (photos.isNotEmpty()) {
                    IconButton(onClick = {
                        val photo = photos.getOrNull(pagerState.currentPage) ?: return@IconButton
                        val uri = FileProvider.getUriForFile(
                            context, "${context.packageName}.provider", File(photo.filePath)
                        )
                        context.startActivity(Intent.createChooser(
                            Intent(Intent.ACTION_SEND).apply {
                                type = "image/jpeg"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }, "Share photo"
                        ))
                    }) { Icon(Icons.Filled.Share, null, tint = Color.White) }
                } else {
                    Spacer(Modifier.size(48.dp))
                }
            }

            if (photos.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("No photos yet", color = Color.White.copy(alpha = 0.35f), fontSize = 17.sp)
                }
            } else {
                // Main pager
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                ) { page ->
                    AsyncImage(
                        model = File(photos[page].filePath),
                        contentDescription = photos[page].shot.label,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                // Caption
                val current = photos.getOrNull(pagerState.currentPage)
                if (current != null) {
                    Column(
                        Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(current.shot.label, color = Color.White,
                            fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        if (current.latitude != null && current.longitude != null) {
                            Text(
                                "%.6f, %.6f".format(current.latitude, current.longitude),
                                color = Color.White.copy(alpha = 0.45f),
                                fontFamily = FontFamily.Monospace, fontSize = 11.sp,
                            )
                        }
                    }
                }

                // Thumbnail strip
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    photos.forEachIndexed { idx, photo ->
                        val selected = pagerState.currentPage == idx
                        Box(
                            Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .border(
                                    if (selected) BorderStroke(2.dp, Color(0xFFF1B434))
                                    else          BorderStroke(0.dp, Color.Transparent),
                                    RoundedCornerShape(6.dp)
                                )
                                .clickable { scope.launch { pagerState.animateScrollToPage(idx) } }
                        ) {
                            AsyncImage(
                                model = File(photo.filePath),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
            }
        }
    }
}
