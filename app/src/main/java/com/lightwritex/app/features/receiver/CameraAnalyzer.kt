package com.lightwritex.app.features.receiver

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy

/**
 * Analyzes the central Region of Interest (ROI) of incoming CameraX YUV frames
 * to compute mean luminance (0..255) efficiently for real-time optical Morse detection.
 */
class CameraAnalyzer(
    private val roiFraction: Float = 0.24f,
    private val onLuminanceSampled: (luminance: Float, timestampMs: Long) -> Unit
) : ImageAnalysis.Analyzer {

    override fun analyze(image: ImageProxy) {
        try {
            val yPlane = image.planes.firstOrNull() ?: return
            val buffer = yPlane.buffer
            val rowStride = yPlane.rowStride
            val pixelStride = yPlane.pixelStride
            val width = image.width
            val height = image.height

            val roiWidth = (width * roiFraction).toInt().coerceAtLeast(8)
            val roiHeight = (height * roiFraction).toInt().coerceAtLeast(8)
            val startX = (width - roiWidth) / 2
            val startY = (height - roiHeight) / 2
            val endX = (startX + roiWidth).coerceAtMost(width)
            val endY = (startY + roiHeight).coerceAtMost(height)

            val step = 4
            var sum = 0L
            var count = 0

            val limit = buffer.limit()
            var y = startY
            while (y < endY) {
                val rowOffset = y * rowStride
                var x = startX
                while (x < endX) {
                    val index = rowOffset + x * pixelStride
                    if (index in 0 until limit) {
                        sum += (buffer.get(index).toInt() and 0xFF)
                        count++
                    }
                    x += step
                }
                y += step
            }

            val avgLuminance = if (count > 0) sum.toFloat() / count.toFloat() else 0f
            onLuminanceSampled(avgLuminance, System.currentTimeMillis())
        } finally {
            image.close()
        }
    }
}
