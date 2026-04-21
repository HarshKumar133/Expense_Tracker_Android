package com.fintrack.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * User profile model
 */
@Serializable
data class Profile(
    val id: String,
    val email: String? = null,
    @SerialName("full_name")
    val fullName: String? = null,
    val phone: String? = null,
    @SerialName("avatar_url")
    val avatarUrl: String? = null,
    @SerialName("subscription_tier")
    val subscriptionTier: String = "free",
    @SerialName("default_currency")
    val defaultCurrency: String = "INR",
    @SerialName("notification_enabled")
    val notificationEnabled: Boolean = true,
    @SerialName("onboarding_completed")
    val onboardingCompleted: Boolean = false
)

/**
 * Financial account model (bank, credit card, wallet, etc.)
 */
@Serializable
data class Account(
    val id: String = "",
    @SerialName("user_id")
    val userId: String = "",
    val name: String,
    val type: AccountType,
    val balance: Double = 0.0,
    val currency: String = "INR",
    val icon: String? = null,
    val color: String? = null,
    val institution: String? = null,
    @SerialName("account_number_last4")
    val accountNumberLast4: String? = null,
    @SerialName("is_active")
    val isActive: Boolean = true,
    @SerialName("include_in_total")
    val includeInTotal: Boolean = true,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("updated_at")
    val updatedAt: String? = null
)

@Serializable
enum class AccountType {
    @SerialName("bank") BANK,
    @SerialName("credit_card") CREDIT_CARD,
    @SerialName("wallet") WALLET,
    @SerialName("cash") CASH,
    @SerialName("investment") INVESTMENT,
    @SerialName("loan") LOAN
}

/**
 * Transaction category model
 */
@Serializable
data class Category(
    val id: String = "",
    @SerialName("user_id")
    val userId: String? = null,
    val name: String,
    val type: TransactionType,
    @SerialName("parent_id")
    val parentId: String? = null,
    val icon: String? = null,
    val color: String? = null,
    @SerialName("is_system")
    val isSystem: Boolean = false,
    val keywords: List<String> = emptyList(),
    @SerialName("created_at")
    val createdAt: String? = null
)

/**
 * Transaction model
 */
@Serializable
data class Transaction(
    val id: String = "",
    @SerialName("user_id")
    val userId: String = "",
    @SerialName("account_id")
    val accountId: String? = null,
    @SerialName("to_account_id")
    val toAccountId: String? = null,
    @SerialName("category_id")
    val categoryId: String? = null,
    val amount: Double,
    val type: TransactionType,
    val description: String? = null,
    val merchant: String? = null,
    val date: String, // ISO 8601 format
    @SerialName("receipt_url")
    val receiptUrl: String? = null,
    val tags: List<String> = emptyList(),
    val notes: String? = null,
    @SerialName("is_recurring")
    val isRecurring: Boolean = false,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("updated_at")
    val updatedAt: String? = null,
    // Joined fields (for display)
    val category: Category? = null,
    val account: Account? = null
)

@Serializable
enum class TransactionType {
    @SerialName("expense") EXPENSE,
    @SerialName("income") INCOME,
    @SerialName("transfer") TRANSFER
}

/**
 * Budget model
 */
@Serializable
data class Budget(
    val id: String,
    @SerialName("user_id")
    val userId: String,
    @SerialName("category_id")
    val categoryId: String? = null,
    val name: String? = null,
    val amount: Double,
    val period: BudgetPeriod = BudgetPeriod.MONTHLY,
    @SerialName("start_date")
    val startDate: String,
    @SerialName("end_date")
    val endDate: String? = null,
    @SerialName("rollover_enabled")
    val rolloverEnabled: Boolean = false,
    @SerialName("alert_threshold")
    val alertThreshold: Int = 80,
    @SerialName("is_active")
    val isActive: Boolean = true,
    // Calculated field
    val spent: Double = 0.0,
    // Joined field
    val category: Category? = null
) {
    val remaining: Double get() = amount - spent
    val percentUsed: Float get() = if (amount > 0) ((spent / amount) * 100).toFloat() else 0f
    val isOverBudget: Boolean get() = spent > amount
}

@Serializable
enum class BudgetPeriod {
    @SerialName("weekly") WEEKLY,
    @SerialName("monthly") MONTHLY,
    @SerialName("quarterly") QUARTERLY,
    @SerialName("yearly") YEARLY
}

/**
 * Investment holding model
 */
@Serializable
data class Investment(
    val id: String,
    @SerialName("user_id")
    val userId: String,
    val name: String,
    val type: InvestmentType,
    val symbol: String? = null,
    val exchange: String? = null,
    val quantity: Double = 0.0,
    @SerialName("average_cost")
    val averageCost: Double = 0.0,
    @SerialName("current_price")
    val currentPrice: Double? = null,
    val currency: String = "INR",
    @SerialName("principal_amount")
    val principalAmount: Double? = null,
    @SerialName("interest_rate")
    val interestRate: Double? = null,
    @SerialName("maturity_date")
    val maturityDate: String? = null,
    val notes: String? = null
) {
    val totalCost: Double get() = quantity * averageCost
    val currentValue: Double get() = quantity * (currentPrice ?: averageCost)
    val unrealizedGain: Double get() = currentValue - totalCost
    val unrealizedGainPercent: Double get() = if (totalCost > 0) (unrealizedGain / totalCost) * 100 else 0.0
}

@Serializable
enum class InvestmentType {
    @SerialName("stock") STOCK,
    @SerialName("mutual_fund") MUTUAL_FUND,
    @SerialName("etf") ETF,
    @SerialName("fd") FD,
    @SerialName("rd") RD,
    @SerialName("bond") BOND,
    @SerialName("gold") GOLD,
    @SerialName("crypto") CRYPTO,
    @SerialName("ppf") PPF,
    @SerialName("nps") NPS,
    @SerialName("real_estate") REAL_ESTATE,
    @SerialName("other") OTHER
}

/**
 * Savings goal model
 */
@Serializable
data class Goal(
    val id: String,
    @SerialName("user_id")
    val userId: String,
    val name: String,
    @SerialName("target_amount")
    val targetAmount: Double,
    @SerialName("current_amount")
    val currentAmount: Double = 0.0,
    @SerialName("target_date")
    val targetDate: String? = null,
    val icon: String = "savings",
    val color: String = "#FF9800",
    @SerialName("is_completed")
    val isCompleted: Boolean = false
) {
    val progress: Float get() = if (targetAmount > 0) ((currentAmount / targetAmount) * 100).toFloat().coerceAtMost(100f) else 0f
    val remaining: Double get() = (targetAmount - currentAmount).coerceAtLeast(0.0)
}

/**
 * Monthly summary for dashboard
 */
data class MonthlySummary(
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val netSavings: Double = 0.0,
    val transactionCount: Int = 0
)

/**
 * Category breakdown for charts
 */
data class CategoryBreakdown(
    val categoryId: String,
    val categoryName: String,
    val categoryIcon: String,
    val categoryColor: String,
    val totalAmount: Double,
    val transactionCount: Int,
    val percentage: Float
)
