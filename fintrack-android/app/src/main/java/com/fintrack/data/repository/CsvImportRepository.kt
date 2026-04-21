package com.fintrack.data.repository

import android.content.Context
import android.net.Uri
import com.fintrack.domain.model.Transaction
import com.fintrack.domain.model.TransactionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for importing transactions from CSV files
 */
@Singleton
class CsvImportRepository @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository
) {
    // Common date formats to try parsing
    private val dateFormats = listOf(
        DateTimeFormatter.ofPattern("yyyy-MM-dd"),
        DateTimeFormatter.ofPattern("dd/MM/yyyy"),
        DateTimeFormatter.ofPattern("MM/dd/yyyy"),
        DateTimeFormatter.ofPattern("dd-MM-yyyy"),
        DateTimeFormatter.ofPattern("yyyy/MM/dd")
    )
    
    /**
     * Parse CSV file and return parsed transactions
     */
    suspend fun parseCsv(
        context: Context,
        uri: Uri,
        hasHeader: Boolean = true
    ): Result<CsvImportResult> = runCatching {
        withContext(Dispatchers.IO) {
            val successful = mutableListOf<CsvTransaction>()
            val failed = mutableListOf<Pair<Int, String>>()
            var totalRows = 0
            
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    var lineNumber = 0
                    var headerMap: Map<String, Int>? = null
                    
                    reader.forEachLine { line ->
                        lineNumber++
                        
                        if (lineNumber == 1 && hasHeader) {
                            // Parse header to determine column mapping
                            headerMap = parseHeader(line)
                            return@forEachLine
                        }
                        
                        totalRows++
                        
                        try {
                            val transaction = parseLine(line, headerMap)
                            successful.add(transaction)
                        } catch (e: Exception) {
                            failed.add(lineNumber to (e.message ?: "Parse error"))
                        }
                    }
                }
            } ?: throw IllegalStateException("Failed to open file")
            
            CsvImportResult(successful, failed, totalRows)
        }
    }
    
    /**
     * Import parsed transactions to database
     */
    suspend fun importTransactions(
        transactions: List<CsvTransaction>,
        accountId: String? = null,
        onProgress: (Int, Int) -> Unit = { _, _ -> }
    ): Result<Int> = runCatching {
        var imported = 0
        
        transactions.forEachIndexed { index, csvTransaction ->
            // Try to auto-match category
            val category = csvTransaction.category?.let { categoryName ->
                categoryRepository.searchCategories(categoryName)
                    .getOrNull()
                    ?.firstOrNull()
            }
            
            val transaction = Transaction(
                amount = csvTransaction.amount,
                type = csvTransaction.type,
                description = csvTransaction.description,
                merchant = csvTransaction.merchant,
                date = csvTransaction.date,
                categoryId = category?.id,
                accountId = accountId
            )
            
            transactionRepository.createTransaction(transaction)
                .onSuccess { imported++ }
            
            onProgress(index + 1, transactions.size)
        }
        
        imported
    }
    
    private fun parseHeader(line: String): Map<String, Int> {
        val columns = line.split(",").map { it.trim().lowercase() }
        return columns.mapIndexed { index, name -> name to index }.toMap()
    }
    
    private fun parseLine(line: String, headerMap: Map<String, Int>?): CsvTransaction {
        val values = parseCSVLine(line)
        
        // Try to extract fields based on header or position
        val date: String
        val description: String
        val amount: Double
        val type: TransactionType
        
        if (headerMap != null) {
            // Use header mapping
            date = parseDate(getValue(values, headerMap, listOf("date", "transaction date", "trans date")))
                ?: throw IllegalArgumentException("Invalid or missing date")
            
            description = getValue(values, headerMap, listOf("description", "desc", "memo", "narration", "particulars"))
                ?: throw IllegalArgumentException("Missing description")
            
            // Try to get amount and type
            val amountStr = getValue(values, headerMap, listOf("amount", "transaction amount", "value"))
            val debitStr = getValue(values, headerMap, listOf("debit", "withdrawal", "dr"))
            val creditStr = getValue(values, headerMap, listOf("credit", "deposit", "cr"))
            
            when {
                debitStr != null && creditStr != null -> {
                    // Separate debit/credit columns
                    val debit = parseAmount(debitStr)
                    val credit = parseAmount(creditStr)
                    if (debit != null && debit > 0) {
                        amount = debit
                        type = TransactionType.EXPENSE
                    } else if (credit != null && credit > 0) {
                        amount = credit
                        type = TransactionType.INCOME
                    } else {
                        throw IllegalArgumentException("Invalid amount")
                    }
                }
                amountStr != null -> {
                    // Single amount column (negative = expense)
                    val parsed = parseAmount(amountStr) ?: throw IllegalArgumentException("Invalid amount")
                    amount = kotlin.math.abs(parsed)
                    type = if (parsed < 0) TransactionType.EXPENSE else TransactionType.INCOME
                }
                else -> throw IllegalArgumentException("Missing amount column")
            }
        } else {
            // Fallback to positional parsing (Date, Description, Amount)
            if (values.size < 3) throw IllegalArgumentException("Insufficient columns")
            
            date = parseDate(values[0]) ?: throw IllegalArgumentException("Invalid date")
            description = values[1]
            val parsed = parseAmount(values[2]) ?: throw IllegalArgumentException("Invalid amount")
            amount = kotlin.math.abs(parsed)
            type = if (parsed < 0) TransactionType.EXPENSE else TransactionType.INCOME
        }
        
        return CsvTransaction(
            date = date,
            description = description,
            amount = amount,
            type = type,
            merchant = getValue(values, headerMap, listOf("merchant", "payee", "vendor"))
        )
    }
    
    private fun getValue(values: List<String>, headerMap: Map<String, Int>?, possibleNames: List<String>): String? {
        if (headerMap == null) return null
        
        for (name in possibleNames) {
            val index = headerMap[name]
            if (index != null && index < values.size) {
                val value = values[index].trim()
                if (value.isNotEmpty()) return value
            }
        }
        return null
    }
    
    private fun parseDate(dateStr: String?): String? {
        if (dateStr.isNullOrBlank()) return null
        
        for (format in dateFormats) {
            try {
                val date = LocalDate.parse(dateStr.trim(), format)
                return date.format(DateTimeFormatter.ISO_LOCAL_DATE) + "T12:00:00Z"
            } catch (e: Exception) {
                // Try next format
            }
        }
        return null
    }
    
    private fun parseAmount(amountStr: String?): Double? {
        if (amountStr.isNullOrBlank()) return null
        
        // Remove currency symbols, commas, and spaces
        val cleaned = amountStr
            .replace(Regex("[₹$€£,\\s]"), "")
            .replace("(", "-")
            .replace(")", "")
            .trim()
        
        return cleaned.toDoubleOrNull()
    }
    
    /**
     * Parse a CSV line handling quoted fields with commas
     */
    private fun parseCSVLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        
        for (char in line) {
            when {
                char == '"' -> inQuotes = !inQuotes
                char == ',' && !inQuotes -> {
                    result.add(current.toString().trim())
                    current.clear()
                }
                else -> current.append(char)
            }
        }
        result.add(current.toString().trim())
        
        return result
    }
}
