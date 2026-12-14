package com.lightwritex.app.features.recognition

/**
 * 3-point median filter combined with light spike rejection to suppress single-frame camera noise.
 */
class NoiseFilter(private val windowSize: Int = 3) {
    private val buffer = ArrayDeque<Float>(windowSize)

    fun filter(rawSample: Float): Float {
        if (buffer.size >= windowSize) {
            buffer.removeFirst()
        }
        buffer.addLast(rawSample)
        if (buffer.size < 3) return rawSample

        val sorted = buffer.sorted()
        return sorted[sorted.size / 2]
    }

    fun reset() {
        buffer.clear()
    }
}
