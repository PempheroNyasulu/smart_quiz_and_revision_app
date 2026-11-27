package com.quizrevision.smartquizandrevisionapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.quizrevision.smartquizandrevisionapp.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AboutUiState(
    val appVersion: String = "1.0",
    val isConfigured: Boolean = BuildConfig.AI_API_KEY.isNotBlank()
)

class AboutViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AboutUiState())
    val uiState: StateFlow<AboutUiState> = _uiState.asStateFlow()
}
