package com.fintrack.presentation.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fintrack.data.repository.BudgetRepository
import com.fintrack.data.repository.CategoryRepository
import com.fintrack.domain.model.Budget
import com.fintrack.domain.model.BudgetPeriod
import com.fintrack.domain.model.Category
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

data class BudgetUiState(
    val isLoading: Boolean = false,
    val budgets: List<Budget> = emptyList(),
    val totalBudgeted: Double = 0.0,
    val totalSpent: Double = 0.0,
    val overBudgetCount: Int = 0,
    val error: String? = null
)

data class AddBudgetUiState(
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val selectedCategoryId: String? = null,
    val name: String = "",
    val amount: String = "",
    val period: BudgetPeriod = BudgetPeriod.MONTHLY,
    val alertThreshold: Int = 80,
    val categories: List<Category> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BudgetUiState())
    val uiState: StateFlow<BudgetUiState> = _uiState.asStateFlow()

    private val _addBudgetState = MutableStateFlow(AddBudgetUiState())
    val addBudgetState: StateFlow<AddBudgetUiState> = _addBudgetState.asStateFlow()

    init {
        loadBudgets()
        loadCategories()
    }

    fun loadBudgets() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            budgetRepository.getBudgets(activeOnly = true)
                .onSuccess { budgets ->
                    val totalBudgeted = budgets.sumOf { it.amount }
                    val totalSpent = budgets.sumOf { it.spent }
                    val overBudgetCount = budgets.count { it.isOverBudget }
                    
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            budgets = budgets,
                            totalBudgeted = totalBudgeted,
                            totalSpent = totalSpent,
                            overBudgetCount = overBudgetCount
                        ) 
                    }
                }
                .onFailure { error ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "Failed to load budgets"
                        ) 
                    }
                }
        }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            categoryRepository.getExpenseCategories()
                .onSuccess { categories ->
                    _addBudgetState.update { it.copy(categories = categories) }
                }
        }
    }

    // Add Budget Form
    fun setCategory(categoryId: String) {
        _addBudgetState.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun setName(name: String) {
        _addBudgetState.update { it.copy(name = name) }
    }

    fun setAmount(amount: String) {
        if (amount.isEmpty() || amount.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
            _addBudgetState.update { it.copy(amount = amount) }
        }
    }

    fun setPeriod(period: BudgetPeriod) {
        _addBudgetState.update { it.copy(period = period) }
    }

    fun setAlertThreshold(threshold: Int) {
        _addBudgetState.update { it.copy(alertThreshold = threshold.coerceIn(50, 100)) }
    }

    fun saveBudget() {
        val state = _addBudgetState.value
        
        val amount = state.amount.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            _addBudgetState.update { it.copy(error = "Please enter a valid amount") }
            return
        }
        
        if (state.selectedCategoryId == null) {
            _addBudgetState.update { it.copy(error = "Please select a category") }
            return
        }

        viewModelScope.launch {
            _addBudgetState.update { it.copy(isSaving = true, error = null) }
            
            val budget = Budget(
                id = "",
                userId = "",
                categoryId = state.selectedCategoryId,
                name = state.name.ifBlank { null },
                amount = amount,
                period = state.period,
                startDate = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
                alertThreshold = state.alertThreshold
            )
            
            budgetRepository.createBudget(budget)
                .onSuccess {
                    _addBudgetState.update { 
                        it.copy(isSaving = false, isSaved = true) 
                    }
                    loadBudgets()
                }
                .onFailure { error ->
                    _addBudgetState.update { 
                        it.copy(
                            isSaving = false,
                            error = error.message ?: "Failed to create budget"
                        ) 
                    }
                }
        }
    }

    fun deleteBudget(id: String) {
        viewModelScope.launch {
            budgetRepository.deleteBudget(id)
                .onSuccess { loadBudgets() }
                .onFailure { error ->
                    _uiState.update { it.copy(error = error.message) }
                }
        }
    }

    fun resetAddBudgetForm() {
        _addBudgetState.update { 
            AddBudgetUiState(categories = it.categories) 
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
        _addBudgetState.update { it.copy(error = null) }
    }
}
