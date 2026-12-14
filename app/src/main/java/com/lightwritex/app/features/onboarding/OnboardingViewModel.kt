package com.lightwritex.app.features.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lightwritex.app.data.local.preferences.AppPreferences
import kotlinx.coroutines.launch

class OnboardingViewModel(
    private val appPreferences: AppPreferences
) : ViewModel() {
    fun completeOnboarding(onDone: () -> Unit) {
        viewModelScope.launch {
            appPreferences.setOnboardingCompleted(true)
            onDone()
        }
    }
}
