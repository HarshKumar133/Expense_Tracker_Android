package com.fintrack.presentation.transactions

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fintrack.data.repository.AccountRepository
import com.fintrack.data.repository.CategoryRepository
import com.fintrack.data.repository.ReceiptRepository
import com.fintrack.data.repository.TransactionRepository
import com.fintrack.domain.model.Account
import com.fintrack.domain.model.Category
import com.fintrack.domain.model.Transaction
import com.fintrack.domain.model.TransactionType
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class AddTransactionUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val isUploadingReceipt: Boolean = false,
    val transactionType: TransactionType = TransactionType.EXPENSE,
    val amount: String = "",
    val description: String = "",
    val merchant: String = "",
    val selectedCategoryId: String? = null,
    val selectedAccountId: String? = null,
    val selectedDate: String = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
    val receiptUri: Uri? = null,
    val receiptUrl: String? = null,
    val categories: List<Category> = emptyList(),
    val accounts: List<Account> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    private val accountRepository: AccountRepository,
    private val receiptRepository: ReceiptRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddTransactionUiState())
    val uiState: StateFlow<AddTransactionUiState> = _uiState.asStateFlow()

    init {
        loadCategoriesAndAccounts()
    }

    private fun loadCategoriesAndAccounts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            // Load categories based on transaction type
            categoryRepository.getCategories(type = _uiState.value.transactionType)
                .onSuccess { categories ->
                    _uiState.update { it.copy(categories = categories) }
                }
            
            // Load accounts
            accountRepository.getAccounts()
                .onSuccess { accounts ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            accounts = accounts,
                            selectedAccountId = accounts.firstOrNull()?.id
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

    fun setTransactionType(type: TransactionType) {
        _uiState.update { it.copy(transactionType = type) }
        // Reload categories for new type
        viewModelScope.launch {
            categoryRepository.getCategories(type = type)
                .onSuccess { categories ->
                    _uiState.update { 
                        it.copy(
                            categories = categories,
                            selectedCategoryId = null // Reset selection
                        ) 
                    }
                }
        }
    }

    fun setAmount(amount: String) {
        // Only allow valid numeric input
        if (amount.isEmpty() || amount.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
            _uiState.update { it.copy(amount = amount) }
        }
    }

    fun setDescription(description: String) {
        _uiState.update { it.copy(description = description) }
    }

    fun setMerchant(merchant: String) {
        _uiState.update { it.copy(merchant = merchant) }
    }

    fun setCategory(categoryId: String) {
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun setAccount(accountId: String) {
        _uiState.update { it.copy(selectedAccountId = accountId) }
    }

    fun setDate(date: String) {
        _uiState.update { it.copy(selectedDate = date) }
    }

    fun setReceiptUri(uri: Uri?) {
        _uiState.update { it.copy(receiptUri = uri) }
    }

    fun uploadReceipt(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isUploadingReceipt = true, receiptUri = uri) }
            
            receiptRepository.uploadReceipt(context, uri)
                .onSuccess { url ->
                    _uiState.update { 
                        it.copy(
                            isUploadingReceipt = false,
                            receiptUrl = url
                        ) 
                    }
                }
                .onFailure { error ->
                    _uiState.update { 
                        it.copy(
                            isUploadingReceipt = false,
                            error = "Failed to upload receipt: ${error.message}"
                        ) 
                    }
                }
        }
    }

    fun removeReceipt() {
        val currentUrl = _uiState.value.receiptUrl
        _uiState.update { it.copy(receiptUri = null, receiptUrl = null) }
        
        // Delete from storage if already uploaded
        currentUrl?.let { url ->
            viewModelScope.launch {
                receiptRepository.deleteReceipt(url)
            }
        }
    }

    fun saveTransaction() {
        val state = _uiState.value
        
        // Validation
        val amount = state.amount.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            _uiState.update { it.copy(error = "Please enter a valid amount") }
            return
        }
        
        if (state.selectedCategoryId == null) {
            _uiState.update { it.copy(error = "Please select a category") }
            return
        }
        
        // Wait for receipt upload if in progress
        if (state.isUploadingReceipt) {
            _uiState.update { it.copy(error = "Please wait for receipt upload to complete") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }
            
            val transaction = Transaction(
                amount = amount,
                type = state.transactionType,
                description = state.description.ifBlank { null },
                merchant = state.merchant.ifBlank { null },
                categoryId = state.selectedCategoryId,
                accountId = state.selectedAccountId,
                date = "${state.selectedDate}T12:00:00Z",
                receiptUrl = state.receiptUrl
            )
            
            transactionRepository.createTransaction(transaction)
                .onSuccess {
                    _uiState.update { 
                        it.copy(
                            isSaving = false,
                            isSaved = true
                        ) 
                    }
                }
                .onFailure { error ->
                    _uiState.update { 
                        it.copy(
                            isSaving = false,
                            error = error.message ?: "Failed to save transaction"
                        ) 
                    }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun reset() {
        _uiState.update { 
            AddTransactionUiState(
                accounts = it.accounts,
                categories = it.categories,
                selectedAccountId = it.accounts.firstOrNull()?.id
            )
        }
    }
}
