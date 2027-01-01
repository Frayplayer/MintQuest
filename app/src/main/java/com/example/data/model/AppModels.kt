package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AssetCategory(val wireValue: String, val displayLabel: String) {
    STOCK("stock", "Stocks"),
    ETF("etf", "ETFs"),
    CRYPTO("crypto", "Crypto");

    companion object {
        fun fromWire(raw: String?): AssetCategory =
            entries.firstOrNull { it.wireValue == raw?.lowercase() } ?: STOCK
    }
}

enum class TradeSide(val wireValue: String, val displayLabel: String) {
    BUY("buy", "Buy"),
    SELL("sell", "Sell");

    companion object {
        fun fromWire(raw: String?): TradeSide =
            entries.firstOrNull { it.wireValue == raw?.lowercase() } ?: BUY
    }
}

enum class LeagueTier(val wireValue: String, val displayLabel: String, val minXp: Long) {
    BRONZE("bronze", "Bronze", 0L),
    SILVER("silver", "Silver", 250L),
    GOLD("gold", "Gold", 700L),
    DIAMOND("diamond", "Diamond", 1400L);

    companion object {
        fun fromWire(raw: String?): LeagueTier =
            entries.firstOrNull { it.wireValue == raw?.lowercase() } ?: BRONZE

        fun forTotalXp(xp: Long): LeagueTier = when {
            xp >= DIAMOND.minXp -> DIAMOND
            xp >= GOLD.minXp -> GOLD
            xp >= SILVER.minXp -> SILVER
            else -> BRONZE
        }
    }
}

enum class RiskLevel(val displayLabel: String) {
    LOW("Low Risk"),
    MODERATE("Moderate"),
    HIGH("High Volatility")
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Learner",
    val avatarId: String = "bird_sky",
    val email: String? = null,
    val friendCode: String = "",
    val league: String = LeagueTier.BRONZE.wireValue,
    val totalXp: Long = 0L,
    val weeklyXp: Long = 0L,
    val dailyXp: Long = 0L,
    val dailyGoalXp: Long = 50L,
    val streakCount: Long = 0L,
    val streakFreezeCount: Long = 1L,
    val lastActiveDate: String = "",
    val lastDailyQuizDate: String = "",
    val completedLessonIds: List<String> = emptyList(),
    val virtualCashUsd: Double = 10_000.0,
    val startingCashUsd: Double = 10_000.0,
    val marketDay: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Holding(
    @DocumentId val id: String = "",
    val userId: String = "",
    val symbol: String = "",
    val category: String = AssetCategory.STOCK.wireValue,
    val quantity: Double = 0.0,
    val avgCostUsd: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TradeRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val symbol: String = "",
    val side: String = TradeSide.BUY.wireValue,
    val category: String = AssetCategory.STOCK.wireValue,
    val quantity: Double = 0.0,
    val unitPriceUsd: Double = 0.0,
    val totalUsd: Double = 0.0,
    val realizedPnlUsd: Double = 0.0,
    val marketDay: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FriendEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val friendUid: String = "",
    val displayName: String = "",
    val friendCode: String = "",
    val avatarId: String = "bird_sky",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val avatarId: String = "bird_sky",
    val friendCode: String = "",
    val league: String = LeagueTier.BRONZE.wireValue,
    val visibility: String = "league",
    val totalXp: Long = 0L,
    val weeklyXp: Long = 0L,
    val streakCount: Long = 0L,
    val portfolioReturnPercent: Double = 0.0,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class MarketAsset(
    val symbol: String,
    val name: String,
    val category: AssetCategory,
    val basePriceUsd: Double,
    val volatility: Double,
    val drift: Double,
    val riskLevel: RiskLevel,
    val summary: String,
    val learningTip: String,
    val priceHistory: List<Double>
) {
    val currentPriceUsd: Double get() = priceHistory.lastOrNull() ?: basePriceUsd
    val previousPriceUsd: Double
        get() = if (priceHistory.size >= 2) priceHistory[priceHistory.size - 2] else basePriceUsd
    val changeUsd: Double get() = currentPriceUsd - previousPriceUsd
    val changePercent: Double
        get() = if (previousPriceUsd > 0.0) ((currentPriceUsd - previousPriceUsd) / previousPriceUsd) * 100.0 else 0.0
}

data class HoldingSnapshot(
    val holding: Holding,
    val asset: MarketAsset,
    val marketValueUsd: Double,
    val costBasisUsd: Double,
    val unrealizedPnlUsd: Double,
    val unrealizedPnlPercent: Double
)

data class PortfolioSummary(
    val cashUsd: Double,
    val investedValueUsd: Double,
    val totalValueUsd: Double,
    val startingCashUsd: Double,
    val totalPnlUsd: Double,
    val totalPnlPercent: Double,
    val dailyPnlUsd: Double,
    val dailyPnlPercent: Double,
    val stockValueUsd: Double,
    val etfValueUsd: Double,
    val cryptoValueUsd: Double,
    val holdings: List<HoldingSnapshot>
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
