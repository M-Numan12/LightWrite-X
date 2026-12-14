package com.lightwritex.app.features.sender

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import com.lightwritex.app.features.morse.OpticalPulse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

/**
 * Controls device LED torch using Camera2 API with graceful fallback for emulators/flashless devices.
 */
class FlashlightController(context: Context) {
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    private val torchCameraId: String? = findTorchCameraId()

    private val _isTorchOn = MutableStateFlow(false)
    val isTorchOn: StateFlow<Boolean> = _isTorchOn.asStateFlow()

    val hasHardwareFlash: Boolean get() = torchCameraId != null

    private fun findTorchCameraId(): String? {
        val manager = cameraManager ?: return null
        return runCatching {
            val ids = manager.cameraIdList
            // Prefer rear camera with flash
            ids.firstOrNull { id ->
                val chars = manager.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val isBack = chars.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
                hasFlash && isBack
            } ?: ids.firstOrNull { id ->
                manager.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        }.getOrNull()
    }

    fun setTorch(enabled: Boolean) {
        _isTorchOn.value = enabled
        val id = torchCameraId ?: return
        runCatching {
            cameraManager?.setTorchMode(id, enabled)
        }
    }

    suspend fun transmitPulses(
        pulses: List<OpticalPulse>,
        onProgress: (index: Int, total: Int, pulse: OpticalPulse) -> Unit = { _, _, _ -> }
    ) = withContext(Dispatchers.Default) {
        if (pulses.isEmpty()) return@withContext
        try {
            pulses.forEachIndexed { index, pulse ->
                setTorch(pulse.isLightOn)
                onProgress(index, pulses.size, pulse)
                delay(pulse.durationMs)
            }
        } catch (e: CancellationException) {
            throw e
        } finally {
            setTorch(false)
        }
    }

    fun turnOff() {
        setTorch(false)
    }
}
