package com.fintrack.presentation.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fintrack.data.repository.CategoryRepository
import com.fintrack.domain.model.Category
import com.fintrack.domain.model.TransactionType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CategoriesUiState(
    val isLoading: Boolean = false,
    val expenseCategories: List<Category> = emptyList(),
    val incomeCategories: List<Category> = emptyList(),
    val selectedTab: TransactionType = TransactionType.EXPENSE,
    val error: String? = null
)

data class AddCategoryUiState(
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val name: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val selectedIcon: String = "category",
    val selectedColor: String = "#9E9E9E",
    val error: String? = null
)

@HiltViewModel
class CategoriesViewModel @Inject constructor(
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoriesUiState())
    val uiState: StateFlow<CategoriesUiState> = _uiState.asStateFlow()

    private val _addCategoryState = MutableStateFlow(AddCategoryUiState())
    val addCategoryState: StateFlow<AddCategoryUiState> = _addCategoryState.asStateFlow()

    init {
        loadCategories()
    }

    fun loadCategories() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            // Load expense categories
            categoryRepository.getExpenseCategories()
                .onSuccess { categories ->
                    _uiState.update { it.copy(expenseCategories = categories) }
                }
            
            // Load income categories
            categoryRepository.getIncomeCategories()
                .onSuccess { categories ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            incomeCategories = categories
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

    fun setSelectedTab(type: TransactionType) {
        _uiState.update { it.copy(selectedTab = type) }
    }

    // Add Category Form
    fun setName(name: String) {
        _addCategoryState.update { it.copy(name = name) }
    }

    fun setType(type: TransactionType) {
        _addCategoryState.update { it.copy(type = type) }
    }

    fun setIcon(icon: String) {
        _addCategoryState.update { it.copy(selectedIcon = icon) }
    }

    fun setColor(color: String) {
        _addCategoryState.update { it.copy(selectedColor = color) }
    }

    fun saveCategory() {
        val state = _addCategoryState.value
        
        if (state.name.isBlank()) {
            _addCategoryState.update { it.copy(error = "Category name is required") }
            return
        }

        viewModelScope.launch {
            _addCategoryState.update { it.copy(isSaving = true, error = null) }
            
            val category = Category(
                name = state.name,
                type = state.type,
                icon = state.selectedIcon,
                color = state.selectedColor
            )
            
            categoryRepository.createCategory(category)
                .onSuccess {
                    _addCategoryState.update { 
                        it.copy(isSaving = false, isSaved = true) 
                    }
                    loadCategories()
                }
                .onFailure { error ->
                    _addCategoryState.update { 
                        it.copy(
                            isSaving = false,
                            error = error.message ?: "Failed to save category"
                        ) 
                    }
                }
        }
    }

    fun deleteCategory(id: String) {
        viewModelScope.launch {
            categoryRepository.deleteCategory(id)
                .onSuccess {
                    loadCategories()
                }
                .onFailure { error ->
                    _uiState.update { it.copy(error = error.message) }
                }
        }
    }

    fun resetAddCategoryForm() {
        _addCategoryState.update { AddCategoryUiState() }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
        _addCategoryState.update { it.copy(error = null) }
    }
}
