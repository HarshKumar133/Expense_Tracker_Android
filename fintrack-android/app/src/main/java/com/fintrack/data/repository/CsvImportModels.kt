package com.fintrack.data.repository

import com.fintrack.domain.model.TransactionType

/**
 * Data class representing a parsed CSV row
 */
data class CsvTransaction(
    val date: String,
    val description: String,
    val amount: Double,
    val type: TransactionType,
    val merchant: String? = null,
    val category: String? = null
)

/**
 * Result of CSV parsing operation
 */
data class CsvImportResult(
    val successful: List<CsvTransaction>,
    val failed: List<Pair<Int, String>>, // Line number and error message
    val totalRows: Int
)
