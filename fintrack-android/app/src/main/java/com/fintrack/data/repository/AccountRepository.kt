package com.fintrack.data.repository

import com.fintrack.domain.model.Account
import com.fintrack.domain.model.AccountType
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.Serializable
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for Account CRUD operations with Supabase
 */
@Singleton
class AccountRepository @Inject constructor(
    private val postgrest: Postgrest,
    private val auth: Auth
) {
    private val tableName = "accounts"
    
    /**
     * Get all accounts for current user
     */
    suspend fun getAccounts(activeOnly: Boolean = true): Result<List<Account>> = runCatching {
        val userId = auth.currentUserOrNull()?.id 
            ?: throw IllegalStateException("User not logged in")
        
        postgrest.from(tableName)
            .select {
                filter {
                    eq("user_id", userId)
                    if (activeOnly) {
                        eq("is_active", true)
                    }
                }
                order("name", Order.ASCENDING)
            }
            .decodeList<AccountDto>()
            .map { it.toDomain() }
    }
    
    /**
     * Get a single account by ID
     */
    suspend fun getAccount(id: String): Result<Account> = runCatching {
        val userId = auth.currentUserOrNull()?.id 
            ?: throw IllegalStateException("User not logged in")
        
        postgrest.from(tableName)
            .select {
                filter {
                    eq("id", id)
                    eq("user_id", userId)
                }
            }
            .decodeSingle<AccountDto>()
            .toDomain()
    }
    
    /**
     * Create a new account
     */
    suspend fun createAccount(account: Account): Result<Account> = runCatching {
        val userId = auth.currentUserOrNull()?.id 
            ?: throw IllegalStateException("User not logged in")
        
        val dto = account.toDto(userId)
        
        postgrest.from(tableName)
            .insert(dto)
            .decodeSingle<AccountDto>()
            .toDomain()
    }
    
    /**
     * Update an existing account
     */
    suspend fun updateAccount(account: Account): Result<Account> = runCatching {
        val userId = auth.currentUserOrNull()?.id 
            ?: throw IllegalStateException("User not logged in")
        
        val dto = account.toDto(userId)
        
        postgrest.from(tableName)
            .update(dto) {
                filter {
                    eq("id", account.id)
                    eq("user_id", userId)
                }
            }
            .decodeSingle<AccountDto>()
            .toDomain()
    }
    
    /**
     * Soft delete an account (set is_active = false)
     */
    suspend fun deleteAccount(id: String): Result<Unit> = runCatching {
        val userId = auth.currentUserOrNull()?.id 
            ?: throw IllegalStateException("User not logged in")
        
        postgrest.from(tableName)
            .update(mapOf("is_active" to false)) {
                filter {
                    eq("id", id)
                    eq("user_id", userId)
                }
            }
    }
    
    /**
     * Get total balance across all active accounts
     */
    suspend fun getTotalBalance(): Result<Double> = runCatching {
        val accounts = getAccounts(activeOnly = true).getOrThrow()
        accounts.sumOf { it.balance }
    }
    
    /**
     * Update account balance (called after transaction operations)
     */
    suspend fun updateBalance(accountId: String, newBalance: Double): Result<Unit> = runCatching {
        val userId = auth.currentUserOrNull()?.id 
            ?: throw IllegalStateException("User not logged in")
        
        postgrest.from(tableName)
            .update(mapOf("balance" to newBalance)) {
                filter {
                    eq("id", accountId)
                    eq("user_id", userId)
                }
            }
    }
}

/**
 * DTO for Supabase account table
 */
@Serializable
data class AccountDto(
    val id: String? = null,
    val user_id: String,
    val name: String,
    val type: String,
    val balance: Double = 0.0,
    val currency: String = "INR",
    val icon: String? = null,
    val color: String? = null,
    val institution: String? = null,
    val account_number_last4: String? = null,
    val is_active: Boolean = true,
    val include_in_total: Boolean = true,
    val created_at: String? = null,
    val updated_at: String? = null
) {
    fun toDomain(): Account = Account(
        id = id ?: "",
        userId = user_id,
        name = name,
        type = AccountType.valueOf(type.uppercase()),
        balance = balance,
        currency = currency,
        icon = icon,
        color = color,
        institution = institution,
        accountNumberLast4 = account_number_last4,
        isActive = is_active,
        includeInTotal = include_in_total,
        createdAt = created_at,
        updatedAt = updated_at
    )
}

fun Account.toDto(userId: String): AccountDto = AccountDto(
    id = if (id.isBlank()) null else id,
    user_id = userId,
    name = name,
    type = type.name.lowercase(),
    balance = balance,
    currency = currency,
    icon = icon,
    color = color,
    institution = institution,
    account_number_last4 = accountNumberLast4,
    is_active = isActive,
    include_in_total = includeInTotal
)
