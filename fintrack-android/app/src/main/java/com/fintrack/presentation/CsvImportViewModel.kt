package com.fintrack.presentation

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fintrack.data.repository.AccountRepository
import com.fintrack.data.repository.CsvImportRepository
import com.fintrack.data.repository.CsvImportResult
import com.fintrack.data.repository.CsvTransaction
import com.fintrack.domain.model.Account
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CsvImportUiState(
    val isLoading: Boolean = false,
    val isParsing: Boolean = false,
    val isImporting: Boolean = false,
    val hasHeader: Boolean = true,
    val selectedFileUri: Uri? = null,
    val selectedFileName: String? = null,
    val selectedAccountId: String? = null,
    val parseResult: CsvImportResult? = null,
    val importProgress: Float = 0f,
    val importedCount: Int = 0,
    val accounts: List<Account> = emptyList(),
    val error: String? = null,
    val isComplete: Boolean = false
)

@HiltViewModel
class CsvImportViewModel @Inject constructor(
    private val csvImportRepository: CsvImportRepository,
    private val accountRepository: AccountRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(CsvImportUiState())
    val uiState: StateFlow<CsvImportUiState> = _uiState.asStateFlow()

    init {
        loadAccounts()
    }

    private fun loadAccounts() {
        viewModelScope.launch {
            accountRepository.getAccounts()
                .onSuccess { accounts ->
                    _uiState.update { 
                        it.copy(
                            accounts = accounts,
                            selectedAccountId = accounts.firstOrNull()?.id
                        ) 
                    }
                }
        }
    }

    fun setFileUri(uri: Uri, fileName: String?) {
        _uiState.update { 
            it.copy(
                selectedFileUri = uri,
                selectedFileName = fileName,
                parseResult = null,
                error = null
            ) 
        }
    }

    fun setHasHeader(hasHeader: Boolean) {
        _uiState.update { it.copy(hasHeader = hasHeader) }
    }

    fun setSelectedAccount(accountId: String) {
        _uiState.update { it.copy(selectedAccountId = accountId) }
    }

    fun parseFile() {
        val uri = _uiState.value.selectedFileUri ?: return
        
        viewModelScope.launch {
            _uiState.update { it.copy(isParsing = true, error = null) }
            
            csvImportRepository.parseCsv(
                context = context,
                uri = uri,
                hasHeader = _uiState.value.hasHeader
            )
                .onSuccess { result ->
                    _uiState.update { 
                        it.copy(
                            isParsing = false,
                            parseResult = result
                        ) 
                    }
                }
                .onFailure { error ->
                    _uiState.update { 
                        it.copy(
                            isParsing = false,
                            error = error.message ?: "Failed to parse CSV file"
                        ) 
                    }
                }
        }
    }

    fun importTransactions() {
        val parseResult = _uiState.value.parseResult ?: return
        
        viewModelScope.launch {
            _uiState.update { it.copy(isImporting = true, importProgress = 0f, error = null) }
            
            csvImportRepository.importTransactions(
                transactions = parseResult.successful,
                accountId = _uiState.value.selectedAccountId
            ) { current, total ->
                _uiState.update { 
                    it.copy(importProgress = current.toFloat() / total.toFloat()) 
                }
            }
                .onSuccess { count ->
                    _uiState.update { 
                        it.copy(
                            isImporting = false,
                            importedCount = count,
                            isComplete = true
                        ) 
                    }
                }
                .onFailure { error ->
                    _uiState.update { 
                        it.copy(
                            isImporting = false,
                            error = error.message ?: "Import failed"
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
            CsvImportUiState(
                accounts = it.accounts,
                selectedAccountId = it.selectedAccountId
            ) 
        }
    }
}
