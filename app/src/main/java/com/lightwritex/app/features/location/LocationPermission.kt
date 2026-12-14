package com.lightwritex.app.features.location

import android.Manifest
import android.content.Context
import com.lightwritex.app.core.permissions.PermissionManager

object LocationPermission {
    fun hasFineLocation(context: Context): Boolean {
        return PermissionManager.isGranted(context, Manifest.permission.ACCESS_FINE_LOCATION)
    }

    fun hasCoarseLocation(context: Context): Boolean {
        return PermissionManager.isGranted(context, Manifest.permission.ACCESS_COARSE_LOCATION)
    }

    fun hasAnyLocationPermission(context: Context): Boolean {
        return hasFineLocation(context) || hasCoarseLocation(context)
    }
}
