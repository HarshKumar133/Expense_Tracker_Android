package com.fintrack.data.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.fintrack.domain.model.Budget
import dagger.hilt.android.qualifiers.ApplicationContext
import java.text.NumberFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manager for sending budget-related notifications
 */
@Singleton
class BudgetNotificationManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    companion object {
        const val CHANNEL_ID = "budget_alerts"
        const val CHANNEL_NAME = "Budget Alerts"
        const val CHANNEL_DESCRIPTION = "Notifications when you approach or exceed your budget"
        
        private const val NOTIFICATION_ID_BASE = 1000
    }
    
    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
        maximumFractionDigits = 0
    }
    
    init {
        createNotificationChannel()
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESCRIPTION
            }
            
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    /**
     * Check if notification permission is granted
     */
    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }
    
    /**
     * Send notification for approaching budget threshold
     */
    fun sendThresholdWarning(budget: Budget) {
        if (!hasNotificationPermission()) return
        
        val categoryName = budget.category?.name ?: budget.name ?: "Budget"
        val percentUsed = budget.percentUsed.toInt()
        val remaining = currencyFormat.format(budget.remaining.coerceAtLeast(0.0))
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Budget Alert: $categoryName")
            .setContentText("$percentUsed% used - $remaining remaining")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("You've used $percentUsed% of your $categoryName budget. $remaining remaining for this period."))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        
        try {
            NotificationManagerCompat.from(context).notify(
                NOTIFICATION_ID_BASE + budget.id.hashCode(),
                notification
            )
        } catch (e: SecurityException) {
            // Permission not granted
        }
    }
    
    /**
     * Send notification when budget is exceeded
     */
    fun sendOverBudgetAlert(budget: Budget) {
        if (!hasNotificationPermission()) return
        
        val categoryName = budget.category?.name ?: budget.name ?: "Budget"
        val overAmount = currencyFormat.format(budget.spent - budget.amount)
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("⚠️ Over Budget: $categoryName")
            .setContentText("Over by $overAmount")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("You've exceeded your $categoryName budget by $overAmount. Consider reviewing your spending."))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        
        try {
            NotificationManagerCompat.from(context).notify(
                NOTIFICATION_ID_BASE + budget.id.hashCode() + 1000,
                notification
            )
        } catch (e: SecurityException) {
            // Permission not granted
        }
    }
    
    /**
     * Check budgets and send appropriate notifications
     */
    fun checkAndNotify(budgets: List<Budget>) {
        budgets.forEach { budget ->
            when {
                budget.isOverBudget -> sendOverBudgetAlert(budget)
                budget.percentUsed >= budget.alertThreshold -> sendThresholdWarning(budget)
            }
        }
    }
}

/**
 * Data class for budget alert state
 */
data class BudgetAlert(
    val budgetId: String,
    val type: AlertType,
    val message: String,
    val percentUsed: Float
)

enum class AlertType {
    WARNING, OVER_BUDGET
}
