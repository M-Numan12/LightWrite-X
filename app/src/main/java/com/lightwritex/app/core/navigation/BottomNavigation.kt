package com.lightwritex.app.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector

data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(Routes.DASHBOARD, "Home", Icons.Default.Dashboard),
    BottomNavItem(Routes.SENDER, "Send", Icons.Default.FlashlightOn),
    BottomNavItem(Routes.RECEIVER, "Receive", Icons.Default.CameraAlt),
    BottomNavItem(Routes.EMERGENCY, "SOS", Icons.Default.Warning),
    BottomNavItem(Routes.HISTORY, "History", Icons.Default.History)
)

@Composable
fun LightWriteBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        bottomNavItems.forEach { item ->
            val selected = currentRoute == item.route
            val isEmergency = item.route == Routes.EMERGENCY
            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (!selected) {
                        onNavigate(item.route)
                    }
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label
                    )
                },
                label = { Text(item.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = if (isEmergency) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    selectedTextColor = if (isEmergency) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    indicatorColor = if (isEmergency) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    }
                )
            )
        }
    }
}
