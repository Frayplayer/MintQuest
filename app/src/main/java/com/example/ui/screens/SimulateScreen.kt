package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.market.SimulatedMarketEngine
import com.example.data.model.AssetCategory
import com.example.data.model.Holding
import com.example.data.model.MarketAsset
import com.example.data.model.RiskLevel
import com.example.data.model.UserProfile
import com.example.ui.components.DeltaBadge
import com.example.ui.components.PriceLineChart
import com.example.ui.components.TactileButton
import com.example.ui.components.TactileCard
import com.example.ui.theme.MintPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimulateScreen(
    profile: UserProfile,
    assets: List<MarketAsset>,
    holdings: List<Holding>,
    selectedCategory: AssetCategory,
    selectedAssetSymbol: String?,
    isTrading: Boolean,
    onSelectCategory: (AssetCategory) -> Unit,
    onOpenAsset: (String) -> Unit,
    onCloseAsset: () -> Unit,
    onBuy: (MarketAsset, Double) -> Unit,
    onSell: (MarketAsset, Double, Boolean) -> Unit,
    onAdvanceDay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = MintPalette
    val filteredAssets = remember(assets, selectedCategory) {
        assets.filter { it.category == selectedCategory }
    }
    val holdingMap = remember(holdings) { holdings.associateBy { it.symbol } }
    val activeAsset = remember(assets, selectedAssetSymbol) {
        selectedAssetSymbol?.let { sym -> assets.firstOrNull { it.symbol == sym } }
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas)
    ) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
        ) {
            item(key = "sim_header") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text(
                                text = "Simulate Market",
                                style = MaterialTheme.typography.headlineMedium,
                                color = palette.inkPrimary
                            )
                            Text(
                                text = stringResource(R.string.paper_trading_badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.onMintContainer
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = palette.skyContainer
                        ) {
                            Text(
                                text = "Day ${profile.marketDay}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = palette.onSkyContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    TactileCard(
                        cornerRadius = 20.dp,
                        lipHeight = 3.dp,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(palette.mintContainer)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AccountBalanceWallet,
                                        contentDescription = null,
                                        tint = palette.onMintContainer,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Virtual Cash",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.inkSecondary
                                    )
                                    Text(
                                        text = SimulatedMarketEngine.formatCurrency(profile.virtualCashUsd),
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = palette.inkPrimary
                                    )
                                }
                            }
                            TactileButton(
                                text = "Next Day",
                                leadingIcon = Icons.Rounded.FastForward,
                                onClick = onAdvanceDay,
                                containerColor = palette.sky,
                                lipColor = palette.skyDeep,
                                height = 45.dp,
                                modifier = Modifier.testTag("next_market_day_button")
                            )
                        }
                    }
                }
            }

            item(key = "category_tabs") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AssetCategory.entries.forEach { cat ->
                        val selected = selectedCategory == cat
                        val accent = when (cat) {
                            AssetCategory.STOCK -> palette.sky
                            AssetCategory.ETF -> palette.mint
                            AssetCategory.CRYPTO -> palette.violet
                        }
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCategory(cat) },
                            label = {
                                Text(
                                    text = cat.displayLabel,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accent,
                                selectedLabelColor = Color.White,
                                containerColor = palette.card,
                                labelColor = palette.inkPrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = palette.cardBorder
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("category_chip_${cat.wireValue}")
                        )
                    }
                }
            }

            items(filteredAssets, key = { it.symbol }) { asset ->
                AssetCardRow(
                    asset = asset,
                    ownedQty = holdingMap[asset.symbol]?.quantity ?: 0.0,
                    onClick = { onOpenAsset(asset.symbol) }
                )
            }

            item(key = "sim_footer") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.mutedSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "All tickers and prices are simulated for education. Experiment with diversification, sizing, and market swings without real-world risk.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkSecondary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (activeAsset != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onCloseAsset,
            sheetState = sheetState,
            containerColor = palette.canvas
        ) {
            AssetTradeSheet(
                asset = activeAsset,
                holding = holdingMap[activeAsset.symbol],
                cashAvailableUsd = profile.virtualCashUsd,
                isTrading = isTrading,
                onBuy = { amount -> onBuy(activeAsset, amount) },
                onSell = { amount, sellAll -> onSell(activeAsset, amount, sellAll) }
            )
        }
    }
}

@Composable
private fun AssetCardRow(
    asset: MarketAsset,
    ownedQty: Double,
    onClick: () -> Unit
) {
    val palette = MintPalette
    val isUp = asset.changePercent >= 0.0
    val lineCol = if (isUp) palette.mint else palette.coral
    val (catBg, catFg) = when (asset.category) {
        AssetCategory.STOCK -> palette.skyContainer to palette.onSkyContainer
        AssetCategory.ETF -> palette.mintContainer to palette.onMintContainer
        AssetCategory.CRYPTO -> palette.violetContainer to palette.onVioletContainer
    }

    TactileCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("asset_card_${asset.symbol}"),
        cornerRadius = 18.dp,
        lipHeight = 3.dp,
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(catBg)
            ) {
                Text(
                    text = asset.symbol.take(4),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = catFg
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = asset.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = palette.inkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RiskBadge(asset.riskLevel)
                    if (ownedQty > 0.0) {
                        Text(
                            text = "Owned",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.onMintContainer
                        )
                    }
                }
            }
            PriceLineChart(
                points = asset.priceHistory.takeLast(14),
                lineColor = lineCol,
                strokeWidth = 2.dp,
                showFill = false,
                modifier = Modifier
                    .width(64.dp)
                    .height(34.dp)
                    .padding(horizontal = 4.dp)
            )
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = SimulatedMarketEngine.formatCurrency(asset.currentPriceUsd),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = palette.inkPrimary
                )
                Spacer(Modifier.height(3.dp))
                DeltaBadge(
                    text = SimulatedMarketEngine.formatSignedPercent(asset.changePercent),
                    isPositive = isUp
                )
            }
        }
    }
}

@Composable
private fun RiskBadge(level: RiskLevel) {
    val palette = MintPalette
    val (bg, fg) = when (level) {
        RiskLevel.LOW -> palette.mintContainer to palette.onMintContainer
        RiskLevel.MODERATE -> palette.amberContainer to palette.onAmberContainer
        RiskLevel.HIGH -> palette.coralContainer to palette.onCoralContainer
    }
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bg
    ) {
        Text(
            text = level.displayLabel,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun AssetTradeSheet(
    asset: MarketAsset,
    holding: Holding?,
    cashAvailableUsd: Double,
    isTrading: Boolean,
    onBuy: (Double) -> Unit,
    onSell: (Double, Boolean) -> Unit
) {
    val palette = MintPalette
    var isBuyTab by remember { mutableStateOf(true) }
    var amountText by remember { mutableStateOf("500") }
    val amountValue = amountText.toDoubleOrNull() ?: 0.0
    val isUp = asset.changePercent >= 0.0
    val lineColor = if (isUp) palette.mint else palette.coral
    val ownedValueUsd = (holding?.quantity ?: 0.0) * asset.currentPriceUsd

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${asset.symbol} • ${asset.category.displayLabel.dropLast(1)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.inkSecondary
                )
                Text(
                    text = asset.name,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = palette.inkPrimary
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = SimulatedMarketEngine.formatCurrency(asset.currentPriceUsd),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = palette.inkPrimary
                )
                DeltaBadge(
                    text = SimulatedMarketEngine.formatSignedPercent(asset.changePercent),
                    isPositive = isUp
                )
            }
        }

        TactileCard(
            cornerRadius = 20.dp,
            lipHeight = 3.dp,
            contentPadding = PaddingValues(12.dp)
        ) {
            PriceLineChart(
                points = asset.priceHistory,
                lineColor = lineColor,
                strokeWidth = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            )
            Spacer(Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("30-day simulated history", style = MaterialTheme.typography.labelSmall, color = palette.inkSecondary)
                RiskBadge(asset.riskLevel)
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = palette.skyContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.padding(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    tint = palette.onSkyContainer,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = asset.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.onSkyContainer
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Tip: ${asset.learningTip}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.onSkyContainer
                    )
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isBuyTab) palette.mint else palette.card,
                border = BorderStroke(1.5.dp, if (isBuyTab) palette.mintDeep else palette.cardBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clickable { isBuyTab = true }
                    .testTag("trade_tab_buy")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Buy (Sim)",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isBuyTab) Color.White else palette.inkPrimary
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (!isBuyTab) palette.coral else palette.card,
                border = BorderStroke(1.5.dp, if (!isBuyTab) palette.coralDeep else palette.cardBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clickable { isBuyTab = false }
                    .testTag("trade_tab_sell")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Sell (Sim)",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (!isBuyTab) Color.White else palette.inkPrimary
                    )
                }
            }
        }

        OutlinedTextField(
            value = amountText,
            onValueChange = { raw ->
                if (raw.matches(Regex("^\\d{0,7}(\\.\\d{0,2})?$"))) amountText = raw
            },
            label = { Text(if (isBuyTab) "Virtual USD to buy" else "Virtual USD to sell") },
            prefix = { Text("$") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            supportingText = {
                Text(
                    if (isBuyTab) {
                        "Available cash: ${SimulatedMarketEngine.formatCurrency(cashAvailableUsd)}"
                    } else {
                        "Position value: ${SimulatedMarketEngine.formatCurrency(ownedValueUsd)}"
                    }
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("trade_amount_input")
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            val presets = if (isBuyTab) listOf(100.0, 500.0, 1000.0) else listOf(100.0, 500.0)
            presets.forEach { preset ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.card,
                    border = BorderStroke(1.dp, palette.cardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable { amountText = preset.toInt().toString() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "$${preset.toInt()}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = palette.inkPrimary
                        )
                    }
                }
            }
            if (!isBuyTab && holding != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.coralContainer,
                    border = BorderStroke(1.dp, palette.coral.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable(enabled = !isTrading) { onSell(ownedValueUsd, true) }
                        .testTag("sell_all_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Sell All",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = palette.onCoralContainer
                        )
                    }
                }
            }
        }

        val estimatedUnits = if (asset.currentPriceUsd > 0) amountValue / asset.currentPriceUsd else 0.0
        Text(
            text = "Estimated units: ${String.format("%.4f", estimatedUnits)} ${asset.symbol} (virtual paper trade)",
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            color = palette.inkSecondary
        )

        val canExecute = !isTrading && amountValue > 0.0 &&
            if (isBuyTab) amountValue <= cashAvailableUsd + 0.01 else (holding != null && ownedValueUsd > 0.01)

        TactileButton(
            text = when {
                isTrading -> "Processing..."
                isBuyTab -> "Place Simulated Buy"
                else -> "Place Simulated Sell"
            },
            leadingIcon = Icons.Rounded.ShowChart,
            enabled = canExecute,
            containerColor = if (isBuyTab) palette.mint else palette.coral,
            lipColor = if (isBuyTab) palette.mintDeep else palette.coralDeep,
            onClick = {
                if (isBuyTab) onBuy(amountValue) else onSell(amountValue, false)
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("execute_trade_button")
        )
    }
}
