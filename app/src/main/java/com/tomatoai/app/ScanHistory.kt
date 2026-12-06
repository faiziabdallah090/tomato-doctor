package com.tomatoai.app

data class ScanHistory(
    val id: Long = System.currentTimeMillis(),
    val date: String,
    val time: String,
    val healthyCount: Int,
    val sickCount: Int,
    val totalCount: Int,
    // classId -> number of detections of that class
    val diseases: Map<Int, Int> = emptyMap(),
    val source: String = SOURCE_CAMERA,
    val thumbnailPath: String? = null
) {
    companion object {
        const val SOURCE_CAMERA = "camera"
        const val SOURCE_IMAGE = "image"
    }
}

fun diseaseCounts(detections: List<TomatoDetection>): Map<Int, Int> =
    detections.groupingBy { it.classId }.eachCount()
