package com.fintrack.presentation.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fintrack.data.repository.CategoryRepository
import com.fintrack.data.repository.TransactionRepository
import com.fintrack.domain.model.Category
import com.fintrack.domain.model.Transaction
import com.fintrack.domain.model.TransactionType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class TransactionsUiState(
    val isLoading: Boolean = false,
    val transactions: List<Transaction> = emptyList(),
    val groupedTransactions: Map<String, List<Transaction>> = emptyMap(),
    val categories: List<Category> = emptyList(),
    val selectedFilter: TransactionFilter = TransactionFilter.ALL,
    val searchQuery: String = "",
    val error: String? = null,
    val monthlySpending: Double = 0.0,
    val monthlyIncome: Double = 0.0
)

enum class TransactionFilter {
    ALL, INCOME, EXPENSE, TRANSFER
}

@HiltViewModel
class TransactionsViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransactionsUiState())
    val uiState: StateFlow<TransactionsUiState> = _uiState.asStateFlow()

    init {
        loadTransactions()
        loadCategories()
    }

    fun loadTransactions() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            val typeFilter = when (_uiState.value.selectedFilter) {
                TransactionFilter.ALL -> null
                TransactionFilter.INCOME -> TransactionType.INCOME
                TransactionFilter.EXPENSE -> TransactionType.EXPENSE
                TransactionFilter.TRANSFER -> TransactionType.TRANSFER
            }
            
            transactionRepository.getTransactions(type = typeFilter)
                .onSuccess { transactions ->
                    val grouped = groupTransactionsByDate(transactions)
                    val (income, expense) = calculateMonthlySummary(transactions)
                    
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            transactions = transactions,
                            groupedTransactions = grouped,
                            monthlyIncome = income,
                            monthlySpending = expense
                        ) 
                    }
                }
                .onFailure { error ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false, 
                            error = error.message ?: "Failed to load transactions"
                        ) 
                    }
                }
        }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            categoryRepository.getCategories()
                .onSuccess { categories ->
                    _uiState.update { it.copy(categories = categories) }
                }
        }
    }

    fun setFilter(filter: TransactionFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
        loadTransactions()
    }

    fun searchTransactions(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        
        if (query.isBlank()) {
            loadTransactions()
            return
        }
        
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            transactionRepository.searchTransactions(query)
                .onSuccess { transactions ->
                    val grouped = groupTransactionsByDate(transactions)
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            transactions = transactions,
                            groupedTransactions = grouped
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
    }

    fun deleteTransaction(id: String) {
        viewModelScope.launch {
            transactionRepository.deleteTransaction(id)
                .onSuccess {
                    loadTransactions() // Refresh list
                }
                .onFailure { error ->
                    _uiState.update { it.copy(error = error.message) }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    private fun groupTransactionsByDate(transactions: List<Transaction>): Map<String, List<Transaction>> {
        val today = LocalDate.now()
        val yesterday = today.minusDays(1)
        val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val displayFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy")
        
        return transactions.groupBy { transaction ->
            try {
                val date = LocalDate.parse(transaction.date.take(10), dateFormatter)
                when (date) {
                    today -> "Today"
                    yesterday -> "Yesterday"
                    else -> date.format(displayFormatter)
                }
            } catch (e: Exception) {
                "Unknown"
            }
        }
    }

    private fun calculateMonthlySummary(transactions: List<Transaction>): Pair<Double, Double> {
        val currentMonth = LocalDate.now().monthValue
        val currentYear = LocalDate.now().year
        
        val thisMonthTransactions = transactions.filter { transaction ->
            try {
                val date = LocalDate.parse(transaction.date.take(10))
                date.monthValue == currentMonth && date.year == currentYear
            } catch (e: Exception) {
                false
            }
        }
        
        val income = thisMonthTransactions
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount }
        
        val expense = thisMonthTransactions
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount }
        
        return Pair(income, expense)
    }
}
