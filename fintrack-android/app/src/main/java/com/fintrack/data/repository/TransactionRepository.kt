package com.fintrack.data.repository

import com.fintrack.domain.model.Transaction
import com.fintrack.domain.model.TransactionType
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for Transaction CRUD operations with Supabase
 */
@Singleton
class TransactionRepository @Inject constructor(
    private val postgrest: Postgrest,
    private val auth: Auth
) {
    private val tableName = "transactions"
    
    /**
     * Get all transactions for current user
     */
    suspend fun getTransactions(
        limit: Int = 50,
        offset: Int = 0,
        type: TransactionType? = null,
        categoryId: String? = null,
        startDate: LocalDate? = null,
        endDate: LocalDate? = null
    ): Result<List<Transaction>> = runCatching {
        val userId = auth.currentUserOrNull()?.id 
            ?: throw IllegalStateException("User not logged in")
        
        postgrest.from(tableName)
            .select {
                filter {
                    eq("user_id", userId)
                    type?.let { eq("type", it.name.lowercase()) }
                    categoryId?.let { eq("category_id", it) }
                    startDate?.let { gte("transaction_date", it.toString()) }
                    endDate?.let { lte("transaction_date", it.toString()) }
                }
                order("transaction_date", Order.DESCENDING)
                limit(limit.toLong())
                range(offset.toLong(), (offset + limit - 1).toLong())
            }
            .decodeList<TransactionDto>()
            .map { it.toDomain() }
    }
    
    /**
     * Get a single transaction by ID
     */
    suspend fun getTransaction(id: String): Result<Transaction> = runCatching {
        val userId = auth.currentUserOrNull()?.id 
            ?: throw IllegalStateException("User not logged in")
        
        postgrest.from(tableName)
            .select {
                filter {
                    eq("id", id)
                    eq("user_id", userId)
                }
            }
            .decodeSingle<TransactionDto>()
            .toDomain()
    }
    
    /**
     * Create a new transaction
     */
    suspend fun createTransaction(transaction: Transaction): Result<Transaction> = runCatching {
        val userId = auth.currentUserOrNull()?.id 
            ?: throw IllegalStateException("User not logged in")
        
        val dto = transaction.toDto(userId)
        
        postgrest.from(tableName)
            .insert(dto) {
                select()
            }
            .decodeSingle<TransactionDto>()
            .toDomain()
    }
    
    /**
     * Update an existing transaction
     */
    suspend fun updateTransaction(transaction: Transaction): Result<Transaction> = runCatching {
        val userId = auth.currentUserOrNull()?.id 
            ?: throw IllegalStateException("User not logged in")
        
        val dto = transaction.toDto(userId)
        
        postgrest.from(tableName)
            .update(dto) {
                filter {
                    eq("id", transaction.id)
                    eq("user_id", userId)
                }
                select()
            }
            .decodeSingle<TransactionDto>()
            .toDomain()
    }
    
    /**
     * Delete a transaction
     */
    suspend fun deleteTransaction(id: String): Result<Unit> = runCatching {
        val userId = auth.currentUserOrNull()?.id 
            ?: throw IllegalStateException("User not logged in")
        
        postgrest.from(tableName)
            .delete {
                filter {
                    eq("id", id)
                    eq("user_id", userId)
                }
            }
    }
    
    /**
     * Get transactions as Flow for real-time updates
     */
    fun observeTransactions(limit: Int = 50): Flow<List<Transaction>> = flow {
        while (true) {
            getTransactions(limit = limit).onSuccess { emit(it) }
            kotlinx.coroutines.delay(30000) // Poll every 30 seconds
        }
    }
    
    /**
     * Get monthly spending summary
     */
    /**
     * Get monthly summary (Income, Expense)
     */
    suspend fun getMonthlySummary(year: Int, month: Int): Result<Pair<Double, Double>> = runCatching {
        val userId = auth.currentUserOrNull()?.id 
            ?: throw IllegalStateException("User not logged in")
        
        val startDate = "$year-${month.toString().padStart(2, '0')}-01"
        val endDate = if (month == 12) {
            "${year + 1}-01-01"
        } else {
            "$year-${(month + 1).toString().padStart(2, '0')}-01"
        }
        
        val transactions = postgrest.from(tableName)
            .select {
                filter {
                    eq("user_id", userId)
                    gte("transaction_date", startDate)
                    lt("transaction_date", endDate)
                }
            }
            .decodeList<TransactionDto>()
            
        val income = transactions
            .filter { it.type.equals("income", ignoreCase = true) }
            .sumOf { it.amount }
            
        val expense = transactions
            .filter { it.type.equals("expense", ignoreCase = true) }
            .sumOf { it.amount }
            
        Pair(income, expense)
    }
    
    /**
     * Search transactions by description or merchant
     */
    suspend fun searchTransactions(query: String): Result<List<Transaction>> = runCatching {
        val userId = auth.currentUserOrNull()?.id 
            ?: throw IllegalStateException("User not logged in")
        
        postgrest.from(tableName)
            .select {
                filter {
                    eq("user_id", userId)
                    or {
                        ilike("description", "%$query%")
                        ilike("merchant", "%$query%")
                    }
                }
                order("transaction_date", Order.DESCENDING)
                limit(50)
            }
            .decodeList<TransactionDto>()
            .map { it.toDomain() }
    }
}

/**
 * DTO for Supabase transaction table
 */
@Serializable
data class TransactionDto(
    val id: String? = null,
    val user_id: String,
    val account_id: String? = null,
    val category_id: String? = null,
    val amount: Double,
    val type: String,
    val description: String? = null,
    val merchant: String? = null,
    val transaction_date: String,
    val receipt_url: String? = null,
    val tags: List<String>? = null,
    val notes: String? = null,
    val is_recurring: Boolean = false,
    val created_at: String? = null,
    val updated_at: String? = null
) {
    fun toDomain(): Transaction = Transaction(
        id = id ?: "",
        userId = user_id,
        accountId = account_id,
        categoryId = category_id,
        amount = amount,
        type = TransactionType.valueOf(type.uppercase()),
        description = description,
        merchant = merchant,
        date = transaction_date,
        receiptUrl = receipt_url,
        tags = tags ?: emptyList(),
        notes = notes,
        isRecurring = is_recurring,
        createdAt = created_at,
        updatedAt = updated_at
    )
}

fun Transaction.toDto(userId: String): TransactionDto = TransactionDto(
    id = if (id.isBlank()) null else id,
    user_id = userId,
    account_id = accountId,
    category_id = categoryId,
    amount = amount,
    type = type.name.lowercase(),
    description = description,
    merchant = merchant,
    transaction_date = date,
    receipt_url = receiptUrl,
    tags = tags.ifEmpty { null },
    notes = notes,
    is_recurring = isRecurring
)
