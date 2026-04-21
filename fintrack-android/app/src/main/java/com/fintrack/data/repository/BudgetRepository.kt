package com.fintrack.data.repository

import com.fintrack.domain.model.Budget
import com.fintrack.domain.model.BudgetPeriod
import com.fintrack.domain.model.Category
import com.fintrack.domain.model.TransactionType
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for Budget CRUD operations with Supabase
 */
@Singleton
class BudgetRepository @Inject constructor(
    private val postgrest: Postgrest,
    private val auth: Auth,
    private val transactionRepository: TransactionRepository
) {
    private val tableName = "budgets"
    
    /**
     * Get all budgets for current user with spent amounts
     */
    suspend fun getBudgets(activeOnly: Boolean = true): Result<List<Budget>> = runCatching {
        val userId = auth.currentUserOrNull()?.id 
            ?: throw IllegalStateException("User not logged in")
        
        val budgets = postgrest.from(tableName)
            .select {
                filter {
                    eq("user_id", userId)
                    if (activeOnly) eq("is_active", true)
                }
                order("created_at", Order.DESCENDING)
            }
            .decodeList<BudgetDto>()
            .map { it.toDomain() }
        
        // Calculate spent amounts for each budget
        budgets.map { budget ->
            val spent = calculateSpentForBudget(budget)
            budget.copy(spent = spent)
        }
    }
    
    /**
     * Get a single budget by ID with spent amount
     */
    suspend fun getBudget(id: String): Result<Budget> = runCatching {
        val budget = postgrest.from(tableName)
            .select {
                filter { eq("id", id) }
            }
            .decodeSingle<BudgetDto>()
            .toDomain()
        
        val spent = calculateSpentForBudget(budget)
        budget.copy(spent = spent)
    }
    
    /**
     * Get budget for a specific category
     */
    suspend fun getBudgetForCategory(categoryId: String): Result<Budget?> = runCatching {
        val userId = auth.currentUserOrNull()?.id 
            ?: throw IllegalStateException("User not logged in")
        
        val budgets = postgrest.from(tableName)
            .select {
                filter {
                    eq("user_id", userId)
                    eq("category_id", categoryId)
                    eq("is_active", true)
                }
                limit(1)
            }
            .decodeList<BudgetDto>()
        
        budgets.firstOrNull()?.let { dto ->
            val budget = dto.toDomain()
            val spent = calculateSpentForBudget(budget)
            budget.copy(spent = spent)
        }
    }
    
    /**
     * Create or update a budget (Upsert)
     */
    suspend fun createBudget(budget: Budget): Result<Budget> = runCatching {
        val userId = auth.currentUserOrNull()?.id 
            ?: throw IllegalStateException("User not logged in")
        
        val dto = budget.toDto(userId)
        
        postgrest.from(tableName)
            .upsert(dto, onConflict = "user_id,category_id,start_date") {
                select()
            }
            .decodeSingle<BudgetDto>()
            .toDomain()
    }
    
    /**
     * Update an existing budget
     */
    suspend fun updateBudget(budget: Budget): Result<Budget> = runCatching {
        val userId = auth.currentUserOrNull()?.id 
            ?: throw IllegalStateException("User not logged in")
        
        val dto = budget.toDto(userId)
        
        postgrest.from(tableName)
            .update(dto) {
                filter {
                    eq("id", budget.id)
                    eq("user_id", userId)
                }
                select()
            }
            .decodeSingle<BudgetDto>()
            .toDomain()
    }
    
    /**
     * Delete a budget
     */
    suspend fun deleteBudget(id: String): Result<Unit> = runCatching {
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
     * Get budgets that are over threshold (for alerts)
     */
    suspend fun getBudgetsOverThreshold(): Result<List<Budget>> = runCatching {
        val budgets = getBudgets(activeOnly = true).getOrThrow()
        budgets.filter { it.percentUsed >= it.alertThreshold }
    }
    
    /**
     * Get total monthly budget amount
     */
    suspend fun getTotalMonthlyBudget(): Result<Double> = runCatching {
        val budgets = getBudgets(activeOnly = true).getOrThrow()
        budgets
            .filter { it.period == BudgetPeriod.MONTHLY }
            .sumOf { it.amount }
    }
    
    /**
     * Get total spent across all budgets for current period
     */
    suspend fun getTotalBudgetSpent(): Result<Double> = runCatching {
        val budgets = getBudgets(activeOnly = true).getOrThrow()
        budgets.sumOf { it.spent }
    }
    
    /**
     * Calculate spent amount for a budget based on its period and category
     */
    private suspend fun calculateSpentForBudget(budget: Budget): Double {
        val (startDate, endDate) = getBudgetPeriodDates(budget.period, budget.startDate)
        
        val transactions = transactionRepository.getTransactions(
            type = TransactionType.EXPENSE,
            categoryId = budget.categoryId,
            startDate = kotlinx.datetime.LocalDate.parse(startDate),
            endDate = kotlinx.datetime.LocalDate.parse(endDate)
        ).getOrNull() ?: emptyList()
        
        return transactions.sumOf { it.amount }
    }
    
    /**
     * Calculate date range for budget period
     */
    private fun getBudgetPeriodDates(period: BudgetPeriod, startDateStr: String): Pair<String, String> {
        val today = LocalDate.now()
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE
        
        val (startDate, endDate) = when (period) {
            BudgetPeriod.WEEKLY -> {
                val start = today.with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
                val end = start.plusDays(6)
                start to end
            }
            BudgetPeriod.MONTHLY -> {
                val start = today.withDayOfMonth(1)
                val end = today.with(TemporalAdjusters.lastDayOfMonth())
                start to end
            }
            BudgetPeriod.QUARTERLY -> {
                val quarterStart = today.month.firstMonthOfQuarter()
                val start = LocalDate.of(today.year, quarterStart, 1)
                val end = start.plusMonths(3).minusDays(1)
                start to end
            }
            BudgetPeriod.YEARLY -> {
                val start = today.withDayOfYear(1)
                val end = today.with(TemporalAdjusters.lastDayOfYear())
                start to end
            }
        }
        
        return startDate.format(formatter) to endDate.format(formatter)
    }
}

/**
 * DTO for Supabase budget table
 */
@OptIn(InternalSerializationApi::class)
@Serializable
data class BudgetDto(
    val id: String? = null,
    val user_id: String,
    val category_id: String? = null,
    val name: String? = null,
    val amount: Double,
    val period: String = "monthly",
    val start_date: String,
    val end_date: String? = null,
    val rollover_enabled: Boolean = false,
    val alert_threshold: Int = 80,
    val is_active: Boolean = true,
    val created_at: String? = null
) {
    fun toDomain(): Budget = Budget(
        id = id ?: "",
        userId = user_id,
        categoryId = category_id,
        name = name,
        amount = amount,
        period = BudgetPeriod.valueOf(period.uppercase()),
        startDate = start_date,
        endDate = end_date,
        rolloverEnabled = rollover_enabled,
        alertThreshold = alert_threshold,
        isActive = is_active
    )
}

fun Budget.toDto(userId: String): BudgetDto = BudgetDto(
    id = if (id.isBlank()) null else id,
    user_id = userId,
    category_id = categoryId,
    name = name,
    amount = amount,
    period = period.name.lowercase(),
    start_date = startDate,
    end_date = endDate,
    rollover_enabled = rolloverEnabled,
    alert_threshold = alertThreshold,
    is_active = isActive
)
