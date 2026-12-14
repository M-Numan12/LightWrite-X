package com.lightwritex.app.core.permissions

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

data class PermissionStatus(
    val cameraGranted: Boolean,
    val fineLocationGranted: Boolean,
    val coarseLocationGranted: Boolean,
    val sendSmsGranted: Boolean,
    val notificationsGranted: Boolean
) {
    val hasAnyLocation: Boolean get() = fineLocationGranted || coarseLocationGranted
}

object PermissionManager {
    fun requiredRuntimePermissions(): Array<String> {
        val permissions = mutableListOf(
            Manifest.permission.CAMERA,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.SEND_SMS
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        return permissions.toTypedArray()
    }

    fun isGranted(context: Context, permission: String): Boolean {
        return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    }

    fun getStatus(context: Context): PermissionStatus {
        val notificationsGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            isGranted(context, Manifest.permission.POST_NOTIFICATIONS)
        } else {
            true
        }
        return PermissionStatus(
            cameraGranted = isGranted(context, Manifest.permission.CAMERA),
            fineLocationGranted = isGranted(context, Manifest.permission.ACCESS_FINE_LOCATION),
            coarseLocationGranted = isGranted(context, Manifest.permission.ACCESS_COARSE_LOCATION),
            sendSmsGranted = isGranted(context, Manifest.permission.SEND_SMS),
            notificationsGranted = notificationsGranted
        )
    }
}
