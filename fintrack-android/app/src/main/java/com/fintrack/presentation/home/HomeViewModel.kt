package com.fintrack.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fintrack.data.repository.AccountRepository
import com.fintrack.data.repository.TransactionRepository
import com.fintrack.domain.model.Transaction
import com.fintrack.domain.model.TransactionType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = false,
    val totalBalance: Double = 0.0,
    val monthlyIncome: Double = 0.0,
    val monthlyExpense: Double = 0.0,
    val recentTransactions: List<Transaction> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val accountRepository: AccountRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadDashboardData()
    }

    fun loadDashboardData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            try {
                // Load total balance from accounts
                accountRepository.getTotalBalance()
                    .onSuccess { balance ->
                        _uiState.update { it.copy(totalBalance = balance) }
                    }
                
                // Load monthly summary
                val currentMonth = LocalDate.now().monthValue
                val currentYear = LocalDate.now().year
                transactionRepository.getMonthlySummary(currentYear, currentMonth)
                    .onSuccess { (income, expense) ->
                        _uiState.update { 
                            it.copy(
                                monthlyIncome = income,
                                monthlyExpense = expense
                            ) 
                        }
                    }
                
                // Load recent transactions (for display only)
                transactionRepository.getTransactions(limit = 5)
                    .onSuccess { transactions ->
                        _uiState.update { 
                            it.copy(
                                isLoading = false,
                                recentTransactions = transactions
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
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to load dashboard"
                    ) 
                }
            }
        }
    }

    fun refresh() {
        loadDashboardData()
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
