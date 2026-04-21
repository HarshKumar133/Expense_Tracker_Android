package com.fintrack.data.repository

import android.content.Context
import android.net.Uri
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.storage.upload
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for storing receipt images in Supabase Storage
 */
@Singleton
class ReceiptRepository @Inject constructor(
    private val storage: Storage,
    private val auth: Auth
) {
    private val bucketName = "receipts"
    
    /**
     * Upload receipt image from URI
     * Returns the public URL of the uploaded image
     */
    suspend fun uploadReceipt(
        context: Context,
        uri: Uri,
        transactionId: String? = null
    ): Result<String> = runCatching {
        val userId = auth.currentUserOrNull()?.id 
            ?: throw IllegalStateException("User not logged in")
        
        // Read the file bytes
        val bytes = withContext(Dispatchers.IO) {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: throw IllegalStateException("Failed to read image")
        }
        
        // Generate unique filename
        val fileExtension = getFileExtension(context, uri) ?: "jpg"
        val fileName = buildString {
            append(userId)
            append("/")
            transactionId?.let { append("$it-") }
            append(UUID.randomUUID().toString().take(8))
            append(".")
            append(fileExtension)
        }
        
        // Upload to Supabase Storage
        val bucket = storage.from(bucketName)
        bucket.upload(fileName, bytes, true)
        
        // Return public URL
        bucket.publicUrl(fileName)
    }
    
    /**
     * Upload receipt from file path
     */
    suspend fun uploadReceiptFromFile(
        file: File,
        transactionId: String? = null
    ): Result<String> = runCatching {
        val userId = auth.currentUserOrNull()?.id 
            ?: throw IllegalStateException("User not logged in")
        
        val bytes = withContext(Dispatchers.IO) {
            file.readBytes()
        }
        
        val fileName = buildString {
            append(userId)
            append("/")
            transactionId?.let { append("$it-") }
            append(UUID.randomUUID().toString().take(8))
            append(".")
            append(file.extension.ifEmpty { "jpg" })
        }
        
        val bucket = storage.from(bucketName)
        bucket.upload(fileName, bytes, true)
        
        bucket.publicUrl(fileName)
    }
    
    /**
     * Delete a receipt image
     */
    suspend fun deleteReceipt(url: String): Result<Unit> = runCatching {
        val userId = auth.currentUserOrNull()?.id 
            ?: throw IllegalStateException("User not logged in")
        
        // Extract file path from URL
        val path = url.substringAfter("$bucketName/")
        
        // Security check - only delete own files
        if (!path.startsWith(userId)) {
            throw IllegalArgumentException("Cannot delete receipts from other users")
        }
        
        storage.from(bucketName).delete(path)
    }
    
    /**
     * Get list of receipt URLs for a user
     */
    suspend fun getUserReceipts(): Result<List<String>> = runCatching {
        val userId = auth.currentUserOrNull()?.id 
            ?: throw IllegalStateException("User not logged in")
        
        val bucket = storage.from(bucketName)
        val files = bucket.list("$userId/")
        
        files.map { file ->
            bucket.publicUrl("$userId/${file.name}")
        }
    }
    
    private fun getFileExtension(context: Context, uri: Uri): String? {
        return context.contentResolver.getType(uri)?.let { mimeType ->
            when {
                mimeType.contains("jpeg") || mimeType.contains("jpg") -> "jpg"
                mimeType.contains("png") -> "png"
                mimeType.contains("webp") -> "webp"
                mimeType.contains("heic") -> "heic"
                else -> "jpg"
            }
        }
    }
}
