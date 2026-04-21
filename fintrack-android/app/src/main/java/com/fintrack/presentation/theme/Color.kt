package com.fintrack.presentation.theme

import androidx.compose.ui.graphics.Color

// Primary colors - Vibrant teal/green for financial apps
val Primary = Color(0xFF00C853)
val PrimaryVariant = Color(0xFF00E676)
val PrimaryDark = Color(0xFF00A744)

// Secondary colors - Deep purple for accents
val Secondary = Color(0xFF7C4DFF)
val SecondaryVariant = Color(0xFFB388FF)
val SecondaryDark = Color(0xFF651FFF)

// Background colors
val BackgroundLight = Color(0xFFF8F9FA)
val BackgroundDark = Color(0xFF121212)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceDark = Color(0xFF1E1E1E)

// Card colors for dark theme
val CardDark = Color(0xFF2D2D2D)
val CardLight = Color(0xFFFFFFFF)

// Text colors
val OnPrimaryLight = Color(0xFFFFFFFF)
val OnPrimaryDark = Color(0xFF000000)
val OnBackgroundLight = Color(0xFF1C1B1F)
val OnBackgroundDark = Color(0xFFE6E1E5)
val OnSurfaceLight = Color(0xFF1C1B1F)
val OnSurfaceDark = Color(0xFFE6E1E5)

// Semantic colors
val IncomeGreen = Color(0xFF00C853)
val ExpenseRed = Color(0xFFFF5252)
val TransferBlue = Color(0xFF448AFF)
val WarningOrange = Color(0xFFFF9800)
val NeutralGray = Color(0xFF9E9E9E)

// Chart colors palette
val ChartColors = listOf(
    Color(0xFF4CAF50),  // Green
    Color(0xFF2196F3),  // Blue
    Color(0xFFFF9800),  // Orange
    Color(0xFFE91E63),  // Pink
    Color(0xFF9C27B0),  // Purple
    Color(0xFF00BCD4),  // Cyan
    Color(0xFFFF5722),  // Deep Orange
    Color(0xFF673AB7),  // Deep Purple
    Color(0xFF3F51B5),  // Indigo
    Color(0xFF009688),  // Teal
)

// Category colors for consistency
object CategoryColors {
    val FoodDining = Color(0xFFFF5722)
    val Groceries = Color(0xFF8BC34A)
    val Transport = Color(0xFF2196F3)
    val Shopping = Color(0xFFE91E63)
    val Entertainment = Color(0xFF9C27B0)
    val Healthcare = Color(0xFFF44336)
    val Education = Color(0xFF3F51B5)
    val Bills = Color(0xFFFFC107)
    val Investments = Color(0xFF4CAF50)
    val Other = Color(0xFF9E9E9E)
}

// Gradient colors for premium UI
object Gradients {
    val PrimaryGradient = listOf(Color(0xFF00C853), Color(0xFF00E676))
    val IncomeGradient = listOf(Color(0xFF00C853), Color(0xFF69F0AE))
    val ExpenseGradient = listOf(Color(0xFFFF5252), Color(0xFFFF8A80))
    val PremiumGradient = listOf(Color(0xFF7C4DFF), Color(0xFFB388FF))
    val DarkGradient = listOf(Color(0xFF2D2D2D), Color(0xFF1E1E1E))
}
