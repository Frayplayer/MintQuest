package com.example.data.market

import com.example.data.model.AssetCategory
import com.example.data.model.MarketAsset
import com.example.data.model.RiskLevel
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToLong
import kotlin.random.Random

/**
 * Deterministic built-in simulated market engine for risk-free educational paper trading.
 * Uses fictionalized educational tickers modeled after realistic volatility profiles.
 */
object SimulatedMarketEngine {

    private const val HISTORY_POINTS = 30

    private data class AssetSeed(
        val symbol: String,
        val name: String,
        val category: AssetCategory,
        val basePrice: Double,
        val volatility: Double,
        val drift: Double,
        val riskLevel: RiskLevel,
        val summary: String,
        val learningTip: String
    )

    private val seeds = listOf(
        // Stocks (5)
        AssetSeed(
            symbol = "AURA",
            name = "Aura Tech Corp",
            category = AssetCategory.STOCK,
            basePrice = 184.50,
            volatility = 0.024,
            drift = 0.0022,
            riskLevel = RiskLevel.MODERATE,
            summary = "Consumer hardware and software ecosystem known for steady cash flow and brand loyalty.",
            learningTip = "Compare its P/E ratio against earnings growth before chasing a rally."
        ),
        AssetSeed(
            symbol = "CLDV",
            name = "CloudVerve Systems",
            category = AssetCategory.STOCK,
            basePrice = 342.80,
            volatility = 0.032,
            drift = 0.0028,
            riskLevel = RiskLevel.MODERATE,
            summary = "High-growth enterprise cloud infrastructure provider with recurring subscription revenue.",
            learningTip = "Growth stocks swing wider around quarterly earnings surprises."
        ),
        AssetSeed(
            symbol = "GRNL",
            name = "GreenLeaf Energy",
            category = AssetCategory.STOCK,
            basePrice = 68.40,
            volatility = 0.036,
            drift = 0.0018,
            riskLevel = RiskLevel.HIGH,
            summary = "Solar grid and battery storage innovator sensitive to interest rates and policy shifts.",
            learningTip = "Higher debt levels can magnify swings when borrowing costs move."
        ),
        AssetSeed(
            symbol = "EVTX",
            name = "ElectroMotion Auto",
            category = AssetCategory.STOCK,
            basePrice = 216.20,
            volatility = 0.048,
            drift = 0.0015,
            riskLevel = RiskLevel.HIGH,
            summary = "Electric vehicle maker driven by delivery numbers, margins, and bold product cycles.",
            learningTip = "Keep single high-volatility stocks a smaller slice of your portfolio."
        ),
        AssetSeed(
            symbol = "HRTH",
            name = "Hearthstone Foods",
            category = AssetCategory.STOCK,
            basePrice = 94.10,
            volatility = 0.013,
            drift = 0.0011,
            riskLevel = RiskLevel.LOW,
            summary = "Everyday consumer staples brand with predictable demand and regular dividend history.",
            learningTip = "Defensive companies often cushion drops during bumpy market cycles."
        ),
        // ETFs (3)
        AssetSeed(
            symbol = "IDX5",
            name = "Broad 500 Index ETF",
            category = AssetCategory.ETF,
            basePrice = 512.00,
            volatility = 0.014,
            drift = 0.0016,
            riskLevel = RiskLevel.LOW,
            summary = "Tracks 500 large companies across tech, health, finance, and consumer sectors with a 0.03% fee.",
            learningTip = "Low-cost index ETFs give instant diversification in a single trade."
        ),
        AssetSeed(
            symbol = "TCHF",
            name = "Innovation Tech ETF",
            category = AssetCategory.ETF,
            basePrice = 268.30,
            volatility = 0.025,
            drift = 0.0024,
            riskLevel = RiskLevel.MODERATE,
            summary = "Basket of 80 leading software, chip, and AI infrastructure firms with moderate concentration.",
            learningTip = "Sector ETFs reduce single-company risk, yet still move with the sector."
        ),
        AssetSeed(
            symbol = "BNDS",
            name = "Core Bond Shield ETF",
            category = AssetCategory.ETF,
            basePrice = 76.80,
            volatility = 0.006,
            drift = 0.0007,
            riskLevel = RiskLevel.LOW,
            summary = "Investment-grade government and corporate bonds designed to dampen overall portfolio swings.",
            learningTip = "Blending bonds with stocks helps smooth your ride during downturns."
        ),
        // Crypto literacy simulations (4)
        AssetSeed(
            symbol = "BTCX",
            name = "BitLedger (Sim)",
            category = AssetCategory.CRYPTO,
            basePrice = 64_250.00,
            volatility = 0.058,
            drift = 0.0026,
            riskLevel = RiskLevel.HIGH,
            summary = "Simulated flagship digital asset modeling scarcity cycles, 24/7 liquidity, and sharp drawdowns.",
            learningTip = "Never invest more in volatile assets than you can patiently hold through a 50% dip."
        ),
        AssetSeed(
            symbol = "ETHX",
            name = "SmartChain (Sim)",
            category = AssetCategory.CRYPTO,
            basePrice = 3_180.00,
            volatility = 0.068,
            drift = 0.0022,
            riskLevel = RiskLevel.HIGH,
            summary = "Simulated smart-contract network token reflecting developer adoption and gas-fee cycles.",
            learningTip = "Understand how a protocol is actually used before buying its token."
        ),
        AssetSeed(
            symbol = "SOLX",
            name = "SwiftNet (Sim)",
            category = AssetCategory.CRYPTO,
            basePrice = 152.40,
            volatility = 0.092,
            drift = 0.0028,
            riskLevel = RiskLevel.HIGH,
            summary = "High-throughput network simulation with rapid momentum bursts and steep pullbacks.",
            learningTip = "Fast upside often comes with equally sharp reversals — size positions carefully."
        ),
        AssetSeed(
            symbol = "STBL",
            name = "PegDollar (Sim)",
            category = AssetCategory.CRYPTO,
            basePrice = 1.00,
            volatility = 0.0012,
            drift = 0.0,
            riskLevel = RiskLevel.LOW,
            summary = "Simulated stable-value reference token pegged near $1.00 for illustrating peg stability.",
            learningTip = "Stable tokens aim to hold value near $1, not grow like stocks or ETFs."
        )
    )

    fun buildAssetsForDay(marketDay: Long): List<MarketAsset> {
        val safeDay = max(1L, marketDay)
        val startIndex = safeDay - HISTORY_POINTS
        return seeds.map { seed ->
            val history = mutableListOf<Double>()
            var price = seed.basePrice * 0.92
            // Deterministic walk up to safeDay so prices stay coherent across restarts
            for (day in 1L..safeDay) {
                val step = nextDayPrice(seed, price, day)
                price = step
                if (day > startIndex) {
                    history.add(roundPrice(price, seed.basePrice))
                }
            }
            if (history.size < HISTORY_POINTS) {
                val padCount = HISTORY_POINTS - history.size
                val padded = MutableList(padCount) { idx ->
                    val factor = 0.97 + (idx.toDouble() / padCount.coerceAtLeast(1)) * 0.03
                    roundPrice(seed.basePrice * factor, seed.basePrice)
                }
                padded.addAll(history)
                history.clear()
                history.addAll(padded)
            }
            MarketAsset(
                symbol = seed.symbol,
                name = seed.name,
                category = seed.category,
                basePriceUsd = seed.basePrice,
                volatility = seed.volatility,
                drift = seed.drift,
                riskLevel = seed.riskLevel,
                summary = seed.summary,
                learningTip = seed.learningTip,
                priceHistory = history
            )
        }
    }

    /**
     * Gentle intra-day micro-tick for live market feel without distorting daily history.
     */
    fun applyMicroTick(assets: List<MarketAsset>, tickIndex: Int): List<MarketAsset> {
        return assets.map { asset ->
            val rng = Random(asset.symbol.hashCode().toLong() * 1009L + tickIndex * 37L)
            val microSwing = (rng.nextDouble() - 0.5) * asset.volatility * 0.14
            val base = asset.priceHistory.lastOrNull() ?: asset.basePriceUsd
            val next = roundPrice((base * (1.0 + microSwing)).coerceAtLeast(0.01), asset.basePriceUsd)
            val updated = asset.priceHistory.dropLast(1) + next
            asset.copy(priceHistory = updated)
        }
    }

    private fun nextDayPrice(seed: AssetSeed, prev: Double, day: Long): Double {
        if (seed.symbol == "STBL") {
            val rng = Random(seed.symbol.hashCode().toLong() + day * 97L)
            val jitter = (rng.nextDouble() - 0.5) * 0.0024
            return (1.0 + jitter).coerceIn(0.995, 1.005)
        }
        val rng = Random(seed.symbol.hashCode().toLong() * 31L + day * 7919L)
        // Market regime wave gives realistic mini bull/bear stretches
        val marketWave = kotlin.math.sin(day / 6.5) * seed.volatility * 0.18
        val shock = (rng.nextDouble() + rng.nextDouble() - 1.0) * seed.volatility
        val change = seed.drift + marketWave + shock
        val floor = seed.basePrice * 0.35
        val ceil = seed.basePrice * 3.8
        return (prev * (1.0 + change)).coerceIn(floor, ceil)
    }

    private fun roundPrice(value: Double, reference: Double): Double {
        return when {
            reference <= 2.0 -> (value * 10000.0).roundToLong() / 10000.0
            reference >= 1000.0 -> (value * 100.0).roundToLong() / 100.0
            else -> (value * 100.0).roundToLong() / 100.0
        }
    }

    fun formatCurrency(value: Double): String {
        val absVal = abs(value)
        val prefix = if (value < 0) "-$" else "$"
        return when {
            absVal < 2.0 && absVal > 0.0 -> "$prefix${String.format("%.4f", absVal)}"
            absVal >= 1000.0 -> "$prefix${String.format("%,.2f", absVal)}"
            else -> "$prefix${String.format("%.2f", absVal)}"
        }
    }

    fun formatSignedPercent(value: Double): String {
        val sign = if (value > 0) "+" else ""
        return "$sign${String.format("%.2f", value)}%"
    }

    fun formatSignedCurrency(value: Double): String {
        val sign = if (value > 0) "+" else if (value < 0) "-" else ""
        return "$sign$${String.format("%,.2f", abs(value))}"
    }
}
