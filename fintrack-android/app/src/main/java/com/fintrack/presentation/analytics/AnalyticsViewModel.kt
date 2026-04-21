package com.fintrack.presentation.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fintrack.data.repository.AnalyticsRepository
import com.fintrack.data.repository.DailySpending
import com.fintrack.data.repository.MonthlyTrend
import com.fintrack.domain.model.CategoryBreakdown
import com.fintrack.domain.model.MonthlySummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AnalyticsUiState(
    val isLoading: Boolean = false,
    val currentMonthSummary: MonthlySummary? = null,
    val previousMonthSummary: MonthlySummary? = null,
    val categoryBreakdown: List<CategoryBreakdown> = emptyList(),
    val monthlyTrends: List<MonthlyTrend> = emptyList(),
    val dailySpending: List<DailySpending> = emptyList(),
    val selectedChartType: ChartType = ChartType.CATEGORY,
    val error: String? = null
)

enum class ChartType {
    CATEGORY, TREND, DAILY
}

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val analyticsRepository: AnalyticsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnalyticsUiState())
    val uiState: StateFlow<AnalyticsUiState> = _uiState.asStateFlow()

    init {
        loadAnalytics()
    }

    fun loadAnalytics() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            // Load all analytics data in parallel
            launch { loadMonthComparison() }
            launch { loadCategoryBreakdown() }
            launch { loadMonthlyTrends() }
            launch { loadDailySpending() }
        }
    }

    private suspend fun loadMonthComparison() {
        analyticsRepository.getMonthComparison()
            .onSuccess { (current, previous) ->
                _uiState.update { 
                    it.copy(
                        currentMonthSummary = current,
                        previousMonthSummary = previous
                    ) 
                }
            }
    }

    private suspend fun loadCategoryBreakdown() {
        analyticsRepository.getCategoryBreakdown()
            .onSuccess { breakdown ->
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        categoryBreakdown = breakdown
                    ) 
                }
            }
            .onFailure { error ->
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        error = error.message
                    ) 
                }
            }
    }

    private suspend fun loadMonthlyTrends() {
        analyticsRepository.getMonthlyTrends(6)
            .onSuccess { trends ->
                _uiState.update { it.copy(monthlyTrends = trends) }
            }
    }

    private suspend fun loadDailySpending() {
        analyticsRepository.getDailySpending()
            .onSuccess { daily ->
                _uiState.update { it.copy(dailySpending = daily) }
            }
    }

    fun setChartType(type: ChartType) {
        _uiState.update { it.copy(selectedChartType = type) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
