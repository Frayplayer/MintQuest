package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.market.SimulatedMarketEngine
import com.example.data.model.AssetCategory
import com.example.data.model.HoldingSnapshot
import com.example.data.model.PortfolioSummary
import com.example.data.model.TradeRecord
import com.example.data.model.TradeSide
import com.example.ui.components.AllocationBar
import com.example.ui.components.DeltaBadge
import com.example.ui.components.PriceLineChart
import com.example.ui.components.TactileButton
import com.example.ui.components.TactileCard
import com.example.ui.theme.MintPalette

@Composable
fun PortfolioScreen(
    summary: PortfolioSummary,
    trades: List<TradeRecord>,
    marketDay: Long,
    onOpenSimulate: () -> Unit,
    onOpenAsset: (String) -> Unit,
    onAdvanceDay: () -> Unit,
    onResetPortfolio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = MintPalette
    var showResetDialog by remember { mutableStateOf(false) }
    val totalPositive = summary.totalPnlUsd >= 0.0
    val dailyPositive = summary.dailyPnlUsd >= 0.0

    val curvePoints = remember(summary.startingCashUsd, summary.totalValueUsd, summary.holdings.size) {
        if (summary.holdings.isEmpty()) {
            List(12) { summary.startingCashUsd }
        } else {
            val steps = 14
            List(steps) { idx ->
                val t = idx.toDouble() / (steps - 1).toDouble()
                val wave = kotlin.math.sin(idx * 0.9) * (summary.investedValueUsd * 0.015)
                summary.startingCashUsd + (summary.totalValueUsd - summary.startingCashUsd) * t +
                    if (idx == 0 || idx == steps - 1) 0.0 else wave
            }
        }
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas)
    ) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
        ) {
            item(key = "port_header") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(
                            text = "Portfolio Dashboard",
                            style = MaterialTheme.typography.headlineMedium,
                            color = palette.inkPrimary
                        )
                        Text(
                            text = "Simulated gains & losses • Day $marketDay",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.inkSecondary
                        )
                    }
                    IconButton(
                        onClick = { showResetDialog = true },
                        modifier = Modifier.testTag("reset_portfolio_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Reset simulated portfolio",
                            tint = palette.inkSecondary
                        )
                    }
                }
            }

            item(key = "hero_summary") {
                TactileCard(
                    cornerRadius = 22.dp,
                    lipHeight = 3.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "TOTAL VIRTUAL VALUE",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.inkSecondary
                        )
                        DeltaBadge(
                            text = "Today ${SimulatedMarketEngine.formatSignedPercent(summary.dailyPnlPercent)}",
                            isPositive = dailyPositive
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = SimulatedMarketEngine.formatCurrency(summary.totalValueUsd),
                        style = MaterialTheme.typography.displayLarge.copy(fontFeatureSettings = "tnum"),
                        color = palette.inkPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = SimulatedMarketEngine.formatSignedCurrency(summary.totalPnlUsd),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = if (totalPositive) palette.onMintContainer else palette.coral
                        )
                        DeltaBadge(
                            text = "${SimulatedMarketEngine.formatSignedPercent(summary.totalPnlPercent)} all-time",
                            isPositive = totalPositive
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    PriceLineChart(
                        points = curvePoints,
                        lineColor = if (totalPositive) palette.mint else palette.coral,
                        strokeWidth = 3.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        MiniStat("Available Cash", SimulatedMarketEngine.formatCurrency(summary.cashUsd))
                        MiniStat("Invested", SimulatedMarketEngine.formatCurrency(summary.investedValueUsd))
                        MiniStat("Daily P/L", SimulatedMarketEngine.formatSignedCurrency(summary.dailyPnlUsd))
                    }
                }
            }

            item(key = "allocation_card") {
                TactileCard(
                    cornerRadius = 20.dp,
                    lipHeight = 3.dp,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.PieChart,
                            contentDescription = null,
                            tint = palette.mint,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Asset Allocation",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.inkPrimary
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    AllocationBar(
                        cashUsd = summary.cashUsd,
                        stockUsd = summary.stockValueUsd,
                        etfUsd = summary.etfValueUsd,
                        cryptoUsd = summary.cryptoValueUsd
                    )
                }
            }

            item(key = "holdings_header") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Your Holdings (${summary.holdings.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.inkPrimary
                    )
                    if (summary.holdings.isNotEmpty()) {
                        TextButton(onClick = onAdvanceDay) {
                            Text("Next Day →", color = palette.mint, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (summary.holdings.isEmpty()) {
                item(key = "empty_holdings") {
                    TactileCard(
                        cornerRadius = 20.dp,
                        lipHeight = 3.dp,
                        contentPadding = PaddingValues(22.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(palette.mintContainer)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TrendingUp,
                                    contentDescription = null,
                                    tint = palette.onMintContainer,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "Ready for your first simulated trade?",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.inkPrimary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "You have $10,000 in virtual cash to test stocks, ETFs, and crypto concepts safely.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkSecondary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(16.dp))
                            TactileButton(
                                text = "Explore Market",
                                onClick = onOpenSimulate,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("empty_portfolio_explore_button")
                            )
                        }
                    }
                }
            } else {
                items(summary.holdings, key = { it.holding.symbol }) { snap ->
                    HoldingCard(snapshot = snap, onClick = { onOpenAsset(snap.holding.symbol) })
                }
            }

            if (trades.isNotEmpty()) {
                item(key = "trades_header") {
                    Text(
                        text = "Recent Trades",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.inkPrimary,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                items(trades.take(15), key = { it.id.ifBlank { "${it.symbol}_${it.marketDay}_${it.totalUsd}" } }) { trade ->
                    TradeHistoryRow(trade)
                }
            }

            item(key = "port_bottom") {
                Spacer(Modifier.height(20.dp))
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = palette.card,
            title = { Text("Reset Simulated Portfolio?", color = palette.inkPrimary) },
            text = {
                Text(
                    "This clears your virtual holdings and trade ledger and resets cash back to $10,000.00. Your XP, streaks, and completed lessons stay safe.",
                    color = palette.inkSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        onResetPortfolio()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.coral)
                ) {
                    Text("Reset Portfolio", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel", color = palette.inkSecondary)
                }
            }
        )
    }
}

@Composable
private fun MiniStat(label: String, value: String) {
    val palette = MintPalette
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = palette.inkSecondary)
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                fontFeatureSettings = "tnum"
            ),
            color = palette.inkPrimary
        )
    }
}

@Composable
private fun HoldingCard(
    snapshot: HoldingSnapshot,
    onClick: () -> Unit
) {
    val palette = MintPalette
    val isPos = snapshot.unrealizedPnlUsd >= 0.0
    val (bg, fg) = when (snapshot.asset.category) {
        AssetCategory.STOCK -> palette.skyContainer to palette.onSkyContainer
        AssetCategory.ETF -> palette.mintContainer to palette.onMintContainer
        AssetCategory.CRYPTO -> palette.violetContainer to palette.onVioletContainer
    }

    TactileCard(
        cornerRadius = 18.dp,
        lipHeight = 3.dp,
        onClick = onClick,
        contentPadding = PaddingValues(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(bg)
            ) {
                Text(
                    text = snapshot.holding.symbol,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = fg
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = snapshot.asset.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = palette.inkPrimary,
                    maxLines = 1
                )
                Text(
                    text = "${String.format("%.4f", snapshot.holding.quantity)} units • Avg ${SimulatedMarketEngine.formatCurrency(snapshot.holding.avgCostUsd)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = palette.inkSecondary
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = SimulatedMarketEngine.formatCurrency(snapshot.marketValueUsd),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = palette.inkPrimary
                )
                Spacer(Modifier.height(2.dp))
                DeltaBadge(
                    text = "${SimulatedMarketEngine.formatSignedCurrency(snapshot.unrealizedPnlUsd)} (${SimulatedMarketEngine.formatSignedPercent(snapshot.unrealizedPnlPercent)})",
                    isPositive = isPos
                )
            }
        }
    }
}

@Composable
private fun TradeHistoryRow(trade: TradeRecord) {
    val palette = MintPalette
    val isBuy = TradeSide.fromWire(trade.side) == TradeSide.BUY
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.card,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (isBuy) palette.mintContainer else palette.coralContainer)
            ) {
                Icon(
                    imageVector = if (isBuy) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                    contentDescription = if (isBuy) "Buy trade" else "Sell trade",
                    tint = if (isBuy) palette.onMintContainer else palette.onCoralContainer,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${if (isBuy) "Bought" else "Sold"} ${trade.symbol}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.inkPrimary
                )
                Text(
                    text = "Day ${trade.marketDay} • ${String.format("%.4f", trade.quantity)} @ ${SimulatedMarketEngine.formatCurrency(trade.unitPriceUsd)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = palette.inkSecondary
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = SimulatedMarketEngine.formatCurrency(trade.totalUsd),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = palette.inkPrimary
                )
                if (!isBuy) {
                    Text(
                        text = "P/L ${SimulatedMarketEngine.formatSignedCurrency(trade.realizedPnlUsd)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = if (trade.realizedPnlUsd >= 0) palette.onMintContainer else palette.coral
                    )
                }
            }
        }
    }
}
