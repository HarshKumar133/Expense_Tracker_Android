package com.fintrack.presentation.accounts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fintrack.data.repository.AccountRepository
import com.fintrack.domain.model.Account
import com.fintrack.domain.model.AccountType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AccountsUiState(
    val isLoading: Boolean = false,
    val accounts: List<Account> = emptyList(),
    val totalBalance: Double = 0.0,
    val error: String? = null
)

data class AddAccountUiState(
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val name: String = "",
    val type: AccountType = AccountType.BANK,
    val balance: String = "",
    val institution: String = "",
    val accountNumberLast4: String = "",
    val selectedColor: String = "#4CAF50",
    val error: String? = null
)

@HiltViewModel
class AccountsViewModel @Inject constructor(
    private val accountRepository: AccountRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AccountsUiState())
    val uiState: StateFlow<AccountsUiState> = _uiState.asStateFlow()

    private val _addAccountState = MutableStateFlow(AddAccountUiState())
    val addAccountState: StateFlow<AddAccountUiState> = _addAccountState.asStateFlow()

    init {
        loadAccounts()
    }

    fun loadAccounts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            accountRepository.getAccounts(activeOnly = true)
                .onSuccess { accounts ->
                    val total = accounts.sumOf { it.balance }
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            accounts = accounts,
                            totalBalance = total
                        ) 
                    }
                }
                .onFailure { error ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "Failed to load accounts"
                        ) 
                    }
                }
        }
    }

    // Add Account Form
    fun setName(name: String) {
        _addAccountState.update { it.copy(name = name) }
    }

    fun setType(type: AccountType) {
        _addAccountState.update { it.copy(type = type) }
    }

    fun setBalance(balance: String) {
        if (balance.isEmpty() || balance.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
            _addAccountState.update { it.copy(balance = balance) }
        }
    }

    fun setInstitution(institution: String) {
        _addAccountState.update { it.copy(institution = institution) }
    }

    fun setAccountNumber(last4: String) {
        if (last4.length <= 4 && last4.all { it.isDigit() }) {
            _addAccountState.update { it.copy(accountNumberLast4 = last4) }
        }
    }

    fun setColor(color: String) {
        _addAccountState.update { it.copy(selectedColor = color) }
    }

    fun saveAccount() {
        val state = _addAccountState.value
        
        if (state.name.isBlank()) {
            _addAccountState.update { it.copy(error = "Account name is required") }
            return
        }

        viewModelScope.launch {
            _addAccountState.update { it.copy(isSaving = true, error = null) }
            
            val account = Account(
                name = state.name,
                type = state.type,
                balance = state.balance.toDoubleOrNull() ?: 0.0,
                institution = state.institution.ifBlank { null },
                accountNumberLast4 = state.accountNumberLast4.ifBlank { null },
                color = state.selectedColor
            )
            
            accountRepository.createAccount(account)
                .onSuccess {
                    _addAccountState.update { 
                        it.copy(isSaving = false, isSaved = true) 
                    }
                    loadAccounts() // Refresh list
                }
                .onFailure { error ->
                    _addAccountState.update { 
                        it.copy(
                            isSaving = false,
                            error = error.message ?: "Failed to save account"
                        ) 
                    }
                }
        }
    }

    fun deleteAccount(id: String) {
        viewModelScope.launch {
            accountRepository.deleteAccount(id)
                .onSuccess {
                    loadAccounts()
                }
                .onFailure { error ->
                    _uiState.update { it.copy(error = error.message) }
                }
        }
    }

    fun resetAddAccountForm() {
        _addAccountState.update { AddAccountUiState() }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
        _addAccountState.update { it.copy(error = null) }
    }
}
