package com.lightwritex.app.features.performance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lightwritex.app.data.models.CommunicationLog
import com.lightwritex.app.domain.repository.MessageRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class PerformanceUiState(
    val isRunningBenchmark: Boolean = false,
    val benchmarks: List<BenchmarkScenarioResult> = emptyList()
)

class PerformanceViewModel(
    private val messageRepository: MessageRepository,
    private val accuracyAnalyzer: AccuracyAnalyzer = AccuracyAnalyzer()
) : ViewModel() {

    val logs: StateFlow<List<CommunicationLog>> = messageRepository.observeCommunicationLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val summary: StateFlow<PerformanceSummary> = logs
        .map { accuracyAnalyzer.summarizeLogs(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PerformanceSummary())

    private val _uiState = MutableStateFlow(PerformanceUiState())
    val uiState: StateFlow<PerformanceUiState> = _uiState.asStateFlow()

    fun runFypBenchmarks() {
        if (_uiState.value.isRunningBenchmark) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRunningBenchmark = true) }
            val results = withContext(Dispatchers.Default) {
                accuracyAnalyzer.runComparativeBenchmarks()
            }
            // Persist benchmark summary into communication_logs for evaluation history
            results.forEach { r ->
                messageRepository.saveCommunicationLog(
                    CommunicationLog(
                        signalType = "ADAPTIVE_BENCHMARK",
                        accuracy = r.adaptiveAccuracy,
                        duration = r.decodingTimeMs
                    )
                )
                messageRepository.saveCommunicationLog(
                    CommunicationLog(
                        signalType = "FIXED_BENCHMARK",
                        accuracy = r.fixedAccuracy,
                        duration = r.decodingTimeMs
                    )
                )
            }
            _uiState.update {
                it.copy(
                    isRunningBenchmark = false,
                    benchmarks = results
                )
            }
        }
    }

    fun clearLogs() {
        viewModelScope.launch {
            messageRepository.clearAllLogs()
            _uiState.update { it.copy(benchmarks = emptyList()) }
        }
    }
}
