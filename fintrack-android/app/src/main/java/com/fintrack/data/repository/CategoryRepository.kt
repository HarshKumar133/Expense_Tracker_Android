package com.fintrack.data.repository

import com.fintrack.domain.model.Category
import com.fintrack.domain.model.TransactionType
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.Serializable
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for Category CRUD operations with Supabase
 */
@Singleton
class CategoryRepository @Inject constructor(
    private val postgrest: Postgrest,
    private val auth: Auth
) {
    private val tableName = "categories"
    
    /**
     * Get all categories (system + user's custom categories)
     */
    suspend fun getCategories(type: TransactionType? = null): Result<List<Category>> = runCatching {
        val userId = auth.currentUserOrNull()?.id
        
        postgrest.from(tableName)
            .select {
                filter {
                    or {
                        eq("is_system", true)
                        if (userId != null) {
                            eq("user_id", userId)
                        }
                    }
                    type?.let { eq("type", it.name.lowercase()) }
                }
                order("name", Order.ASCENDING)
            }
            .decodeList<CategoryDto>()
            .map { it.toDomain() }
    }
    
    /**
     * Get expense categories
     */
    suspend fun getExpenseCategories(): Result<List<Category>> = 
        getCategories(TransactionType.EXPENSE)
    
    /**
     * Get income categories
     */
    suspend fun getIncomeCategories(): Result<List<Category>> = 
        getCategories(TransactionType.INCOME)
    
    /**
     * Get a single category by ID
     */
    suspend fun getCategory(id: String): Result<Category> = runCatching {
        postgrest.from(tableName)
            .select {
                filter { eq("id", id) }
            }
            .decodeSingle<CategoryDto>()
            .toDomain()
    }
    
    /**
     * Create a custom category
     */
    suspend fun createCategory(category: Category): Result<Category> = runCatching {
        val userId = auth.currentUserOrNull()?.id 
            ?: throw IllegalStateException("User not logged in")
        
        val dto = category.toDto(userId)
        
        postgrest.from(tableName)
            .insert(dto)
            .decodeSingle<CategoryDto>()
            .toDomain()
    }
    
    /**
     * Update a custom category (only user-created categories can be updated)
     */
    suspend fun updateCategory(category: Category): Result<Category> = runCatching {
        val userId = auth.currentUserOrNull()?.id 
            ?: throw IllegalStateException("User not logged in")
        
        if (category.isSystem) {
            throw IllegalArgumentException("Cannot update system categories")
        }
        
        val dto = category.toDto(userId)
        
        postgrest.from(tableName)
            .update(dto) {
                filter {
                    eq("id", category.id)
                    eq("user_id", userId)
                    eq("is_system", false)
                }
            }
            .decodeSingle<CategoryDto>()
            .toDomain()
    }
    
    /**
     * Delete a custom category
     */
    suspend fun deleteCategory(id: String): Result<Unit> = runCatching {
        val userId = auth.currentUserOrNull()?.id 
            ?: throw IllegalStateException("User not logged in")
        
        postgrest.from(tableName)
            .delete {
                filter {
                    eq("id", id)
                    eq("user_id", userId)
                    eq("is_system", false) // Can't delete system categories
                }
            }
    }
    
    /**
     * Search categories by name or keywords
     */
    suspend fun searchCategories(query: String): Result<List<Category>> = runCatching {
        val userId = auth.currentUserOrNull()?.id
        
        postgrest.from(tableName)
            .select {
                filter {
                    or {
                        eq("is_system", true)
                        if (userId != null) {
                            eq("user_id", userId)
                        }
                    }
                    ilike("name", "%$query%")
                }
                order("name", Order.ASCENDING)
            }
            .decodeList<CategoryDto>()
            .map { it.toDomain() }
    }
    
    /**
     * Find category by keyword matching (for auto-categorization)
     */
    suspend fun findCategoryByKeyword(keyword: String): Result<Category?> = runCatching {
        val categories = postgrest.from(tableName)
            .select {
                filter {
                    eq("is_system", true)
                    contains("keywords", listOf(keyword.lowercase()))
                }
                limit(1)
            }
            .decodeList<CategoryDto>()
        
        categories.firstOrNull()?.toDomain()
    }
}

/**
 * DTO for Supabase category table
 */
@Serializable
data class CategoryDto(
    val id: String? = null,
    val user_id: String? = null,
    val name: String,
    val type: String,
    val icon: String? = null,
    val color: String? = null,
    val parent_id: String? = null,
    val is_system: Boolean = false,
    val keywords: List<String>? = null,
    val created_at: String? = null
) {
    fun toDomain(): Category = Category(
        id = id ?: "",
        userId = user_id,
        name = name,
        type = TransactionType.valueOf(type.uppercase()),
        icon = icon,
        color = color,
        parentId = parent_id,
        isSystem = is_system,
        keywords = keywords ?: emptyList(),
        createdAt = created_at
    )
}

fun Category.toDto(userId: String): CategoryDto = CategoryDto(
    id = if (id.isBlank()) null else id,
    user_id = userId,
    name = name,
    type = type.name.lowercase(),
    icon = icon,
    color = color,
    parent_id = parentId,
    is_system = false, // User-created categories are never system
    keywords = keywords.ifEmpty { null }
)
