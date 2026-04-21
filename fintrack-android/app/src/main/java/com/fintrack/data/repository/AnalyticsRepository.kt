package com.fintrack.data.repository

import com.fintrack.domain.model.Category
import com.fintrack.domain.model.CategoryBreakdown
import com.fintrack.domain.model.MonthlySummary
import com.fintrack.domain.model.TransactionType
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Data class for monthly spending trend
 */
data class MonthlyTrend(
    val month: YearMonth,
    val income: Double,
    val expense: Double,
    val net: Double
)

/**
 * Data class for daily spending
 */
data class DailySpending(
    val date: LocalDate,
    val amount: Double
)

/**
 * Repository for analytics and reporting
 */
@Singleton
class AnalyticsRepository @Inject constructor(
    private val postgrest: Postgrest,
    private val auth: Auth,
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository
) {
    
    /**
     * Get spending breakdown by category for a given period
     */
    suspend fun getCategoryBreakdown(
        startDate: String? = null,
        endDate: String? = null
    ): Result<List<CategoryBreakdown>> = runCatching {
        val transactions = transactionRepository.getTransactions(
            type = TransactionType.EXPENSE,
            startDate = startDate?.let { kotlinx.datetime.LocalDate.parse(it) },
            endDate = endDate?.let { kotlinx.datetime.LocalDate.parse(it) }
        ).getOrThrow()
        
        // Group by category
        val grouped = transactions.groupBy { it.categoryId ?: "uncategorized" }
        
        val totalAmount = transactions.sumOf { it.amount }
        
        grouped.map { (categoryId, categoryTransactions) ->
            val amount = categoryTransactions.sumOf { it.amount }
            val category = categoryTransactions.firstOrNull()?.category
            
            CategoryBreakdown(
                categoryId = categoryId,
                categoryName = category?.name ?: "Other",
                categoryIcon = category?.icon ?: "category",
                categoryColor = category?.color ?: "#9E9E9E",
                totalAmount = amount,
                transactionCount = categoryTransactions.size,
                percentage = if (totalAmount > 0) ((amount / totalAmount) * 100).toFloat() else 0f
            )
        }.sortedByDescending { it.totalAmount }
    }
    
    /**
     * Get monthly summary for current month
     */
    suspend fun getCurrentMonthSummary(): Result<MonthlySummary> = runCatching {
        val today = LocalDate.now()
        val startOfMonth = today.withDayOfMonth(1).format(DateTimeFormatter.ISO_LOCAL_DATE)
        val endOfMonth = today.withDayOfMonth(today.lengthOfMonth()).format(DateTimeFormatter.ISO_LOCAL_DATE)
        
        val transactions = transactionRepository.getTransactions(
            startDate = kotlinx.datetime.LocalDate.parse(startOfMonth),
            endDate = kotlinx.datetime.LocalDate.parse(endOfMonth)
        ).getOrThrow()
        
        val income = transactions
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount }
        
        val expense = transactions
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount }
        
        MonthlySummary(
            totalIncome = income,
            totalExpense = expense,
            netSavings = income - expense,
            transactionCount = transactions.size
        )
    }
    
    /**
     * Get monthly trends for the last N months
     */
    suspend fun getMonthlyTrends(months: Int = 6): Result<List<MonthlyTrend>> = runCatching {
        val trends = mutableListOf<MonthlyTrend>()
        val today = LocalDate.now()
        
        for (i in (months - 1) downTo 0) {
            val month = YearMonth.from(today.minusMonths(i.toLong()))
            val startDate = month.atDay(1).format(DateTimeFormatter.ISO_LOCAL_DATE)
            val endDate = month.atEndOfMonth().format(DateTimeFormatter.ISO_LOCAL_DATE)
            
            val transactions = transactionRepository.getTransactions(
                startDate = kotlinx.datetime.LocalDate.parse(startDate),
                endDate = kotlinx.datetime.LocalDate.parse(endDate)
            ).getOrElse { emptyList() }
            
            val income = transactions
                .filter { it.type == TransactionType.INCOME }
                .sumOf { it.amount }
            
            val expense = transactions
                .filter { it.type == TransactionType.EXPENSE }
                .sumOf { it.amount }
            
            trends.add(MonthlyTrend(
                month = month,
                income = income,
                expense = expense,
                net = income - expense
            ))
        }
        
        trends
    }
    
    /**
     * Get daily spending for current month (for line chart)
     */
    suspend fun getDailySpending(): Result<List<DailySpending>> = runCatching {
        val today = LocalDate.now()
        val startOfMonth = today.withDayOfMonth(1)
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE
        
        val transactions = transactionRepository.getTransactions(
            type = TransactionType.EXPENSE,
            startDate = kotlinx.datetime.LocalDate.parse(startOfMonth.format(formatter)),
            endDate = kotlinx.datetime.LocalDate.parse(today.format(formatter))
        ).getOrThrow()
        
        // Group by date
        val grouped = transactions.groupBy { txn ->
            LocalDate.parse(txn.date.take(10), formatter)
        }
        
        // Fill in all days including zeros
        (0..ChronoUnit.DAYS.between(startOfMonth, today).toInt()).map { day ->
            val date = startOfMonth.plusDays(day.toLong())
            DailySpending(
                date = date,
                amount = grouped[date]?.sumOf { it.amount } ?: 0.0
            )
        }
    }
    
    /**
     * Get comparison between current and previous month
     */
    suspend fun getMonthComparison(): Result<Pair<MonthlySummary, MonthlySummary>> = runCatching {
        val today = LocalDate.now()
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE
        
        // Current month
        val currentStart = today.withDayOfMonth(1).format(formatter)
        val currentEnd = today.withDayOfMonth(today.lengthOfMonth()).format(formatter)
        
        // Previous month
        val prevMonth = today.minusMonths(1)
        val prevStart = prevMonth.withDayOfMonth(1).format(formatter)
        val prevEnd = prevMonth.withDayOfMonth(prevMonth.lengthOfMonth()).format(formatter)
        
        val currentTxns = transactionRepository.getTransactions(
            startDate = kotlinx.datetime.LocalDate.parse(currentStart),
            endDate = kotlinx.datetime.LocalDate.parse(currentEnd)
        ).getOrThrow()
        
        val prevTxns = transactionRepository.getTransactions(
            startDate = kotlinx.datetime.LocalDate.parse(prevStart),
            endDate = kotlinx.datetime.LocalDate.parse(prevEnd)
        ).getOrThrow()
        
        fun toSummary(transactions: List<com.fintrack.domain.model.Transaction>): MonthlySummary {
            val income = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
            val expense = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
            return MonthlySummary(income, expense, income - expense, transactions.size)
        }
        
        Pair(toSummary(currentTxns), toSummary(prevTxns))
    }
    
    private object ChronoUnit {
        val DAYS = java.time.temporal.ChronoUnit.DAYS
    }
}
