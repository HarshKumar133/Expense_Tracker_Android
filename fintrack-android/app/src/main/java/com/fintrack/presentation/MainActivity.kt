package com.fintrack.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.fintrack.presentation.home.HomeScreen
import com.fintrack.presentation.transactions.TransactionsScreen
import com.fintrack.presentation.budget.BudgetScreen
import com.fintrack.presentation.investments.InvestmentsScreen
import com.fintrack.presentation.transactions.AddTransactionScreen
import com.fintrack.presentation.auth.LoginScreen
import com.fintrack.presentation.auth.SignUpScreen
import com.fintrack.presentation.theme.FinTrackTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    @javax.inject.Inject
    lateinit var auth: io.github.jan.supabase.gotrue.Auth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FinTrackTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    FinTrackApp(auth)
                }
            }
        }
    }
}

// Navigation routes
sealed class Screen(val route: String) {
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object Home : Screen("home")
    object Transactions : Screen("transactions")
    object Budget : Screen("budget")
    object Investments : Screen("investments")
    object AddTransaction : Screen("add_transaction")
    object Accounts : Screen("accounts")
    object Categories : Screen("categories")
    object CsvImport : Screen("csv_import")
    object Analytics : Screen("analytics")
    object Settings : Screen("settings")
}

// Bottom nav items
data class BottomNavItem(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(
        route = Screen.Home.route,
        title = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    BottomNavItem(
        route = Screen.Transactions.route,
        title = "Transactions",
        selectedIcon = Icons.Filled.Analytics,
        unselectedIcon = Icons.Outlined.Analytics
    ),
    BottomNavItem(
        route = Screen.Budget.route,
        title = "Budget",
        selectedIcon = Icons.Filled.PieChart,
        unselectedIcon = Icons.Outlined.PieChart
    ),
    BottomNavItem(
        route = Screen.Investments.route,
        title = "Invest",
        selectedIcon = Icons.Filled.TrendingUp,
        unselectedIcon = Icons.Outlined.TrendingUp
    )
)

    @Composable
    fun FinTrackApp(auth: io.github.jan.supabase.gotrue.Auth) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route
        
        // Observe Supabase session status
        val sessionStatus by auth.sessionStatus.collectAsState(initial = io.github.jan.supabase.gotrue.SessionStatus.LoadingFromStorage)
        
        val isAuthenticated = sessionStatus is io.github.jan.supabase.gotrue.SessionStatus.Authenticated
        
        // Handle navigation based on auth state
        LaunchedEffect(sessionStatus) {
            when (sessionStatus) {
                is io.github.jan.supabase.gotrue.SessionStatus.Authenticated -> {
                    if (currentRoute == Screen.Login.route || currentRoute == Screen.SignUp.route) {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                }
                is io.github.jan.supabase.gotrue.SessionStatus.NotAuthenticated -> {
                    if (currentRoute != Screen.Login.route && currentRoute != Screen.SignUp.route) {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
                else -> { /* Loading or other states */ }
            }
        }
    
    // Determine if bottom nav should be shown
    val showBottomNav = currentRoute in listOf(
        Screen.Home.route,
        Screen.Transactions.route,
        Screen.Budget.route,
        Screen.Investments.route
    )
    
    Scaffold(
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomNav && isAuthenticated,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                FinTrackBottomNav(
                    navController = navController,
                    currentRoute = currentRoute
                )
            }
        },
        floatingActionButton = {
            if (showBottomNav && isAuthenticated && currentRoute != Screen.Investments.route) {
                FloatingActionButton(
                    onClick = { navController.navigate(Screen.AddTransaction.route) },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Transaction"
                    )
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = if (isAuthenticated) Screen.Home.route else Screen.Login.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            // Auth screens
            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginSuccess = {
                        // Navigation is handled by the LaunchedEffect observing sessionStatus
                    },
                    onNavigateToSignUp = {
                        navController.navigate(Screen.SignUp.route)
                    }
                )
            }
            
            composable(Screen.SignUp.route) {
                SignUpScreen(
                    onSignUpSuccess = {
                        // Navigation is handled by the LaunchedEffect observing sessionStatus
                    },
                    onNavigateToLogin = {
                        navController.popBackStack()
                    }
                )
            }
            
            // Main screens
            composable(Screen.Home.route) { entry ->
                // Shared ViewModel instance scoped to the navigation graph entry would be ideal, 
                // but for now we get the Hilt ViewModel for this entry.
                // We observe the "refresh_trigger" from the savedStateHandle (set by AddTransactionScreen).
                
                val homeViewModel = androidx.hilt.navigation.compose.hiltViewModel<com.fintrack.presentation.home.HomeViewModel>()
                
                // key "refresh_trigger" is set in AddTransactionScreen's onSaveSuccess
                val refreshTrigger = entry.savedStateHandle.get<Boolean>("refresh_trigger")
                if (refreshTrigger == true) {
                    entry.savedStateHandle.remove<Boolean>("refresh_trigger")
                    homeViewModel.refresh()
                }

                HomeScreen(
                    viewModel = homeViewModel,
                    onTransactionClick = { transactionId ->
                        // Navigate to transaction detail
                    },
                    onSeeAllTransactions = {
                        navController.navigate(Screen.Transactions.route)
                    }
                )
            }
            
            composable(Screen.Transactions.route) { entry ->
                // Also check for refresh trigger here in case we came from AddTransaction
                // We can't access the TransactionsViewModel easily if it's inside the screen, 
                // but the screen itself has a LaunchedEffect to load data on entry/resume.
                
                TransactionsScreen(
                    onTransactionClick = { transactionId ->
                        // Navigate to transaction detail
                    },
                    onNavigateBack = {
                        // Always trigger refresh on Home when returning from Transactions
                        // because data might have changed (delete, add, etc.)
                        navController.previousBackStackEntry?.savedStateHandle?.set("refresh_trigger", true)
                        navController.popBackStack()
                    }
                )
            }
            
            composable(Screen.Budget.route) {
                BudgetScreen(
                    onBudgetClick = { budgetId ->
                        // Navigate to budget detail
                    }
                )
            }
            
            composable(Screen.Investments.route) {
                InvestmentsScreen(
                    onInvestmentClick = { investmentId ->
                        // Navigate to investment detail
                    }
                )
            }
            
            composable(Screen.AddTransaction.route) {
                AddTransactionScreen(
                    onSaveSuccess = {
                        // Trigger refresh for previous screens
                        navController.previousBackStackEntry?.savedStateHandle?.set("refresh_trigger", true)
                        navController.popBackStack()
                    },
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
            
            composable(Screen.Accounts.route) {
                com.fintrack.presentation.accounts.AccountsScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
            
            composable(Screen.Categories.route) {
                com.fintrack.presentation.categories.CategoriesScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
            
            composable(Screen.CsvImport.route) {
                com.fintrack.presentation.import.CsvImportScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onImportComplete = {
                        navController.popBackStack()
                    }
                )
            }
            
            composable(Screen.Analytics.route) {
                com.fintrack.presentation.analytics.AnalyticsScreen()
            }
        }
    }
}

@Composable
fun FinTrackBottomNav(
    navController: NavHostController,
    currentRoute: String?
) {
    NavigationBar {
        bottomNavItems.forEach { item ->
            val isSelected = currentRoute == item.route
            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    if (currentRoute != item.route) {
                        navController.navigate(item.route) {
                            // Pop up to the start destination of the graph to
                            // avoid building up a large stack of destinations
                            popUpTo(Screen.Home.route) {
                                saveState = true
                            }
                            // Avoid multiple copies of the same destination
                            launchSingleTop = true
                            // Restore state when reselecting a previously selected item
                            restoreState = true
                        }
                    }
                },
                icon = {
                    Icon(
                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.title
                    )
                },
                label = { Text(item.title) }
            )
        }
    }
}
