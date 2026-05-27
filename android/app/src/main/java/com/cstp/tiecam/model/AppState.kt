package com.cstp.tiecam.model

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

data class Shot(
    val id: String = java.util.UUID.randomUUID().toString(),
    val label: String,
    val fileName: String,
)

data class CapturedPhoto(
    val id: String = java.util.UUID.randomUUID().toString(),
    val shot: Shot,
    val filePath: String,
    val latitude: Double?,
    val longitude: Double?,
    val altitude: Double?,
    val bearing: Float?,
    val timestamp: Long = System.currentTimeMillis(),
)

class AppViewModel : ViewModel() {
    val sequence       = mutableStateListOf<Shot>()
    val capturedPhotos = mutableStateListOf<CapturedPhoto>()
    var currentIndex   = mutableStateOf(0)

    val currentShot: Shot?
        get() = sequence.getOrNull(currentIndex.value)

    val progress: String
        get() = "${currentIndex.value}/${sequence.size}"

    init { loadDefaultSequence() }

    fun loadDefaultSequence() {
        sequence.clear()
        sequence.addAll(listOf(
            Shot(label = "Center of Section", fileName = "CTR"),
            Shot(label = "NE Corner",         fileName = "NEC"),
            Shot(label = "NW Corner",         fileName = "NWC"),
            Shot(label = "SE Corner",         fileName = "SEC"),
            Shot(label = "SW Corner",         fileName = "SWC"),
            Shot(label = "N 1/4 Corner",      fileName = "N14"),
            Shot(label = "S 1/4 Corner",      fileName = "S14"),
            Shot(label = "E 1/4 Corner",      fileName = "E14"),
            Shot(label = "W 1/4 Corner",      fileName = "W14"),
        ))
        currentIndex.value = 0
    }

    fun skipShot() {
        if (currentIndex.value < sequence.size - 1) currentIndex.value++
    }

    fun addPhoto(photo: CapturedPhoto) {
        capturedPhotos.add(photo)
        if (currentIndex.value < sequence.size - 1) currentIndex.value++
    }

    fun reset() {
        capturedPhotos.clear()
        loadDefaultSequence()
    }
}
