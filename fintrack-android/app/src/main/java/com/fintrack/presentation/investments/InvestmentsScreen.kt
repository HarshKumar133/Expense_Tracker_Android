package com.fintrack.presentation.investments

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fintrack.presentation.theme.*
import java.text.NumberFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvestmentsScreen(
    onInvestmentClick: (String) -> Unit
) {
    val currencyFormat = remember {
        NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
            maximumFractionDigits = 0
        }
    }
    
    // Sample investment data
    val totalValue = 850000.0
    val totalInvested = 750000.0
    val totalReturns = totalValue - totalInvested
    val returnsPercent = (totalReturns / totalInvested) * 100
    
    val investments = listOf(
        SampleInvestment("1", "HDFC Bank", "HDFCBANK", "Stock", 50, 1700.0, 1580.0, ChartColors[0]),
        SampleInvestment("2", "Axis Bluechip Fund", "AXISBLU", "Mutual Fund", 1500.0, 55.0, 48.0, ChartColors[1]),
        SampleInvestment("3", "SBI FD", null, "Fixed Deposit", 1.0, 200000.0, 200000.0, ChartColors[2]),
        SampleInvestment("4", "PPF", null, "PPF", 1.0, 150000.0, 120000.0, ChartColors[3]),
        SampleInvestment("5", "Reliance Industries", "RELIANCE", "Stock", 20, 2900.0, 2650.0, ChartColors[4]),
        SampleInvestment("6", "Bitcoin", "BTC", "Crypto", 0.05, 4200000.0, 3800000.0, ChartColors[5])
    )
    
    val assetAllocation = listOf(
        AssetType("Stocks", 35f, ChartColors[0]),
        AssetType("Mutual Funds", 30f, ChartColors[1]),
        AssetType("Fixed Deposits", 20f, ChartColors[2]),
        AssetType("PPF", 10f, ChartColors[3]),
        AssetType("Crypto", 5f, ChartColors[5])
    )
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Investments", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { /* Add investment */ }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Investment")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Portfolio Value Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = "Portfolio Value",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = currencyFormat.format(totalValue),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (totalReturns >= 0) Icons.Default.TrendingUp 
                                             else Icons.Default.TrendingDown,
                                contentDescription = null,
                                tint = if (totalReturns >= 0) IncomeGreen else ExpenseRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${if (totalReturns >= 0) "+" else ""}${currencyFormat.format(totalReturns)} (${String.format("%.2f", returnsPercent)}%)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (totalReturns >= 0) IncomeGreen else ExpenseRed,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Invested",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = currencyFormat.format(totalInvested),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Today's Change",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = "+₹2,450",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = IncomeGreen
                                )
                            }
                        }
                    }
                }
            }
            
            // Asset Allocation
            item {
                Text(
                    text = "Asset Allocation",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(assetAllocation) { asset ->
                        AssetChip(asset = asset)
                    }
                }
            }
            
            // Holdings
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Holdings",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    TextButton(onClick = { /* View all */ }) {
                        Text("See All")
                    }
                }
            }
            
            items(investments) { investment ->
                InvestmentItem(
                    investment = investment,
                    onClick = { onInvestmentClick(investment.id) }
                )
            }
            
            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@Composable
private fun AssetChip(asset: AssetType) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = asset.color.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(asset.color)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "${asset.name} ${asset.percentage.toInt()}%",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = asset.color
            )
        }
    }
}

@Composable
private fun InvestmentItem(
    investment: SampleInvestment,
    onClick: () -> Unit
) {
    val currentValue = investment.quantity * investment.currentPrice
    val investedValue = investment.quantity * investment.avgCost
    val returns = currentValue - investedValue
    val returnsPercent = if (investedValue > 0) (returns / investedValue) * 100 else 0.0
    
    val currencyFormat = remember {
        NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
            maximumFractionDigits = 0
        }
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(investment.color.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = investment.name.take(2).uppercase(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = investment.color
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = investment.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium
                )
                Row {
                    Text(
                        text = investment.type,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (investment.symbol != null) {
                        Text(
                            text = " • ${investment.symbol}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = currencyFormat.format(currentValue),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (returns >= 0) Icons.Default.TrendingUp 
                                     else Icons.Default.TrendingDown,
                        contentDescription = null,
                        tint = if (returns >= 0) IncomeGreen else ExpenseRed,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "${if (returns >= 0) "+" else ""}${String.format("%.1f", returnsPercent)}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (returns >= 0) IncomeGreen else ExpenseRed,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

private data class SampleInvestment(
    val id: String,
    val name: String,
    val symbol: String?,
    val type: String,
    val quantity: Double,
    val currentPrice: Double,
    val avgCost: Double,
    val color: Color
) {
    constructor(
        id: String,
        name: String,
        symbol: String?,
        type: String,
        quantity: Int,
        currentPrice: Double,
        avgCost: Double,
        color: Color
    ) : this(id, name, symbol, type, quantity.toDouble(), currentPrice, avgCost, color)
}

private data class AssetType(
    val name: String,
    val percentage: Float,
    val color: Color
)
