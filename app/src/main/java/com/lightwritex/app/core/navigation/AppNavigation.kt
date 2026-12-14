package com.lightwritex.app.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.lightwritex.app.AppContainer
import com.lightwritex.app.features.dashboard.DashboardScreen
import com.lightwritex.app.features.emergency.EmergencyPhase
import com.lightwritex.app.features.emergency.EmergencyScreen
import com.lightwritex.app.features.emergency.SOSStatusScreen
import com.lightwritex.app.features.history.HistoryScreen
import com.lightwritex.app.features.morse.MorseHistoryScreen
import com.lightwritex.app.features.morse.MorseScreen
import com.lightwritex.app.features.onboarding.OnboardingScreen
import com.lightwritex.app.features.performance.PerformanceScreen
import com.lightwritex.app.features.receiver.ReceiverScreen
import com.lightwritex.app.features.sender.SenderScreen
import com.lightwritex.app.features.settings.SettingsScreen
import com.lightwritex.app.features.splash.SplashScreen
import com.lightwritex.app.features.trusted_contacts.AddContactScreen
import com.lightwritex.app.features.trusted_contacts.ContactsScreen

@Composable
fun AppNavigation(
    container: AppContainer,
    openEmergencyImmediately: Boolean,
    onEmergencyDeepLinkConsumed: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val settings by container.appPreferences.settingsFlow.collectAsState(
        initial = com.lightwritex.app.data.local.preferences.UserSettings()
    )
    val emergencyState by container.emergencyViewModel.emergencyState.collectAsState()

    val showBottomBar = currentRoute in setOf(
        Routes.DASHBOARD,
        Routes.SENDER,
        Routes.RECEIVER,
        Routes.EMERGENCY,
        Routes.HISTORY
    )

    // Automatically navigate to Emergency screen when an impact countdown starts or notification is tapped
    LaunchedEffect(openEmergencyImmediately, emergencyState.phase) {
        if (openEmergencyImmediately) {
            navController.navigate(Routes.EMERGENCY) {
                launchSingleTop = true
            }
            onEmergencyDeepLinkConsumed()
        } else if (
            emergencyState.phase == EmergencyPhase.COUNTDOWN_ACTIVE &&
            currentRoute != Routes.EMERGENCY &&
            currentRoute != Routes.SPLASH &&
            currentRoute != Routes.ONBOARDING
        ) {
            navController.navigate(Routes.EMERGENCY) {
                launchSingleTop = true
            }
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                LightWriteBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(
                navController = navController,
                startDestination = Routes.SPLASH
            ) {
                composable(Routes.SPLASH) {
                    SplashScreen(
                        onFinished = {
                            val next = if (settings.onboardingCompleted) Routes.DASHBOARD else Routes.ONBOARDING
                            navController.navigate(next) {
                                popUpTo(Routes.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.ONBOARDING) {
                    OnboardingScreen(
                        viewModel = container.onboardingViewModel,
                        onCompleted = {
                            navController.navigate(Routes.DASHBOARD) {
                                popUpTo(Routes.ONBOARDING) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.DASHBOARD) {
                    DashboardScreen(
                        viewModel = container.dashboardViewModel,
                        onNavigate = { route -> navController.navigate(route) { launchSingleTop = true } }
                    )
                }

                composable(Routes.MORSE) {
                    MorseScreen(
                        viewModel = container.morseViewModel,
                        onBack = { navController.popBackStack() },
                        onOpenHistory = { navController.navigate(Routes.MORSE_HISTORY) },
                        onSendViaFlashlight = { text ->
                            container.senderViewModel.onTextChanged(text)
                            navController.navigate(Routes.SENDER) { launchSingleTop = true }
                        }
                    )
                }

                composable(Routes.MORSE_HISTORY) {
                    MorseHistoryScreen(
                        viewModel = container.morseViewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.SENDER) {
                    SenderScreen(viewModel = container.senderViewModel)
                }

                composable(Routes.RECEIVER) {
                    ReceiverScreen(viewModel = container.receiverViewModel)
                }

                composable(Routes.EMERGENCY) {
                    EmergencyScreen(
                        emergencyViewModel = container.emergencyViewModel,
                        fallViewModel = container.fallViewModel,
                        onOpenContacts = { navController.navigate(Routes.CONTACTS) },
                        onOpenSosStatus = { navController.navigate(Routes.SOS_STATUS) }
                    )
                }

                composable(Routes.SOS_STATUS) {
                    SOSStatusScreen(
                        viewModel = container.emergencyViewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.CONTACTS) {
                    ContactsScreen(
                        viewModel = container.contactsViewModel,
                        onBack = { navController.popBackStack() },
                        onAddContact = { navController.navigate(Routes.ADD_CONTACT) },
                        onEditContact = { id -> navController.navigate(Routes.editContact(id)) }
                    )
                }

                composable(Routes.ADD_CONTACT) {
                    AddContactScreen(
                        contactId = null,
                        viewModel = container.contactsViewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = Routes.EDIT_CONTACT,
                    arguments = listOf(navArgument("contactId") { type = NavType.LongType })
                ) { entry ->
                    val contactId = entry.arguments?.getLong("contactId")
                    AddContactScreen(
                        contactId = contactId,
                        viewModel = container.contactsViewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.HISTORY) {
                    HistoryScreen(viewModel = container.historyViewModel)
                }

                composable(Routes.PERFORMANCE) {
                    PerformanceScreen(
                        viewModel = container.performanceViewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.SETTINGS) {
                    SettingsScreen(
                        viewModel = container.settingsViewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
