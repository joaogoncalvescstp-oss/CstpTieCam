package com.cstp.tiecam.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary    = Color(0xFF2367D3),
    secondary  = Color(0xFFF1B434),
    background = Color(0xFF071D49),
    surface    = Color(0xFF071D49),
)

@Composable
fun TieCamTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        content     = content,
    )
}
