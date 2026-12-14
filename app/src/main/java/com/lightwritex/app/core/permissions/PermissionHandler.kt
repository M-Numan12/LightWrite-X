package com.lightwritex.app.core.permissions

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable

@Composable
fun rememberMultiplePermissionsLauncher(
    onResult: (Map<String, Boolean>) -> Unit
): () -> Unit {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = onResult
    )
    return {
        launcher.launch(PermissionManager.requiredRuntimePermissions())
    }
}

@Composable
fun rememberSinglePermissionLauncher(
    permission: String,
    onResult: (Boolean) -> Unit
): () -> Unit {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = onResult
    )
    return {
        launcher.launch(permission)
    }
}
