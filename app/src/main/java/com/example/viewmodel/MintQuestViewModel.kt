package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.curriculum.Lesson
import com.example.data.market.SimulatedMarketEngine
import com.example.data.model.AssetCategory
import com.example.data.model.FriendEntry
import com.example.data.model.Holding
import com.example.data.model.HoldingSnapshot
import com.example.data.model.LeaderboardEntry
import com.example.data.model.LeagueTier
import com.example.data.model.MarketAsset
import com.example.data.model.PortfolioSummary
import com.example.data.model.TradeRecord
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.repository.MintQuestRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    LEARN("Learn"),
    SIMULATE("Simulate"),
    PORTFOLIO("Portfolio"),
    LEAGUES("Leagues")
}

enum class LeaderboardSort {
    WEEKLY_XP,
    RETURN_PERCENT
}

data class ActiveSessionState(
    val lesson: Lesson,
    val isDailyQuiz: Boolean,
    val currentStep: Int = 0, // conceptCards first, then questions
    val selectedOption: Int? = null,
    val answerChecked: Boolean = false,
    val isCorrect: Boolean = false,
    val correctCount: Int = 0,
    val heartsRemaining: Int = 5,
    val isComplete: Boolean = false,
    val updatedStreak: Long? = null,
    val isSaving: Boolean = false
)

class MintQuestViewModel(
    private val userId: String,
    private val repository: MintQuestRepository
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(AppTab.LEARN)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private val _marketTick = MutableStateFlow(0)
    private val _baseAssets = MutableStateFlow(SimulatedMarketEngine.buildAssetsForDay(1L))
    private var lastSyncedMarketDay = -1L

    val marketAssets: StateFlow<List<MarketAsset>> =
        combine(_baseAssets, _marketTick) { base, tick ->
            if (tick == 0) base else SimulatedMarketEngine.applyMicroTick(base, tick)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), _baseAssets.value)

    private val _selectedCategory = MutableStateFlow(AssetCategory.STOCK)
    val selectedCategory: StateFlow<AssetCategory> = _selectedCategory.asStateFlow()

    private val _selectedAssetSymbol = MutableStateFlow<String?>(null)
    val selectedAssetSymbol: StateFlow<String?> = _selectedAssetSymbol.asStateFlow()

    private val _activeSession = MutableStateFlow<ActiveSessionState?>(null)
    val activeSession: StateFlow<ActiveSessionState?> = _activeSession.asStateFlow()

    private val _selectedLeague = MutableStateFlow(LeagueTier.BRONZE)
    val selectedLeague: StateFlow<LeagueTier> = _selectedLeague.asStateFlow()

    private val _leaderboardSort = MutableStateFlow(LeaderboardSort.WEEKLY_XP)
    val leaderboardSort: StateFlow<LeaderboardSort> = _leaderboardSort.asStateFlow()

    private val _leagueEntriesState = MutableStateFlow<UiState<List<LeaderboardEntry>>>(UiState.Loading)
    val leagueEntriesState: StateFlow<UiState<List<LeaderboardEntry>>> = _leagueEntriesState.asStateFlow()

    private val _friendEntriesState = MutableStateFlow<UiState<List<LeaderboardEntry>>>(UiState.Loading)
    val friendEntriesState: StateFlow<UiState<List<LeaderboardEntry>>> = _friendEntriesState.asStateFlow()

    private val _friendLookupResult = MutableStateFlow<LeaderboardEntry?>(null)
    val friendLookupResult: StateFlow<LeaderboardEntry?> = _friendLookupResult.asStateFlow()

    private val _friendLookupMessage = MutableStateFlow<String?>(null)
    val friendLookupMessage: StateFlow<String?> = _friendLookupMessage.asStateFlow()

    private val _isTrading = MutableStateFlow(false)
    val isTrading: StateFlow<Boolean> = _isTrading.asStateFlow()

    private val _isLookingUpFriend = MutableStateFlow(false)
    val isLookingUpFriend: StateFlow<Boolean> = _isLookingUpFriend.asStateFlow()

    // Two-tier error unwrapping for Firestore Flows
    val profileState: StateFlow<UiState<UserProfile>> = repository.observeUserProfile(userId)
        .map<UserProfile?, UiState<UserProfile>> { profile ->
            if (profile != null) {
                if (profile.marketDay != lastSyncedMarketDay) {
                    lastSyncedMarketDay = profile.marketDay
                    _baseAssets.value = SimulatedMarketEngine.buildAssetsForDay(profile.marketDay)
                }
                UiState.Success(profile)
            } else {
                UiState.Loading
            }
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error((firestoreError ?: error).message ?: "Unable to load profile."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val holdingsState: StateFlow<UiState<List<Holding>>> = repository.observeHoldings(userId)
        .map<List<Holding>, UiState<List<Holding>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error((firestoreError ?: error).message ?: "Unable to load holdings."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val tradesState: StateFlow<UiState<List<TradeRecord>>> = repository.observeTrades(userId)
        .map<List<TradeRecord>, UiState<List<TradeRecord>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error((firestoreError ?: error).message ?: "Unable to load trade history."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val friendsState: StateFlow<List<FriendEntry>> = repository.observeFriends(userId)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val portfolioSummary: StateFlow<PortfolioSummary> =
        combine(profileState, holdingsState, marketAssets) { profUi, holdUi, assets ->
            val profile = (profUi as? UiState.Success)?.data
            val holdings = (holdUi as? UiState.Success)?.data.orEmpty()
            computePortfolioSummary(profile, holdings, assets)
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            computePortfolioSummary(null, emptyList(), _baseAssets.value)
        )

    init {
        viewModelScope.launch {
            val result = repository.ensureUserProfile()
            result.onFailure {
                _events.tryEmit("Profile sync issue: ${it.localizedMessage ?: "Check connection"}")
            }
            result.onSuccess { prof ->
                _selectedLeague.value = LeagueTier.fromWire(prof.league)
                refreshLeagueLeaderboard()
            }
        }
        // Subtle simulated live price tick every 4 seconds
        viewModelScope.launch {
            var tick = 0
            while (isActive) {
                delay(4000L)
                tick++
                _marketTick.value = tick
            }
        }
        // Keep friend leaderboard synced when friends list changes
        viewModelScope.launch {
            friendsState.collect { friends ->
                refreshFriendsLeaderboard(friends)
            }
        }
    }

    val todayIsoDate: String get() = repository.todayIsoDate()

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
        if (tab == AppTab.LEAGUES) {
            refreshLeagueLeaderboard()
            refreshFriendsLeaderboard(friendsState.value)
        }
    }

    fun selectCategory(category: AssetCategory) {
        _selectedCategory.value = category
    }

    fun openAssetDetail(symbol: String) {
        _selectedAssetSymbol.value = symbol
    }

    fun closeAssetDetail() {
        _selectedAssetSymbol.value = null
    }

    // --- Interactive Lesson & Daily Quiz Flow ---

    fun startLesson(lesson: Lesson, isDailyQuiz: Boolean = false) {
        _activeSession.value = ActiveSessionState(lesson = lesson, isDailyQuiz = isDailyQuiz)
    }

    fun startDailyQuiz() {
        val daily = CurriculumCatalog.buildDailyQuiz(todayIsoDate)
        startLesson(daily, isDailyQuiz = true)
    }

    fun exitSession() {
        _activeSession.value = null
    }

    fun advanceConceptCard() {
        val s = _activeSession.value ?: return
        _activeSession.value = s.copy(currentStep = s.currentStep + 1)
    }

    fun selectQuizOption(index: Int) {
        val s = _activeSession.value ?: return
        if (s.answerChecked) return
        _activeSession.value = s.copy(selectedOption = index)
    }

    fun checkQuizAnswer() {
        val s = _activeSession.value ?: return
        val selected = s.selectedOption ?: return
        val qIndex = s.currentStep - s.lesson.conceptCards.size
        val question = s.lesson.questions.getOrNull(qIndex) ?: return
        val correct = selected == question.correctIndex
        _activeSession.value = s.copy(
            answerChecked = true,
            isCorrect = correct,
            correctCount = if (correct) s.correctCount + 1 else s.correctCount,
            heartsRemaining = if (!correct) (s.heartsRemaining - 1).coerceAtLeast(1) else s.heartsRemaining
        )
    }

    fun nextQuestionOrFinish() {
        val s = _activeSession.value ?: return
        val totalSteps = s.lesson.conceptCards.size + s.lesson.questions.size
        if (s.currentStep + 1 < totalSteps) {
            _activeSession.value = s.copy(
                currentStep = s.currentStep + 1,
                selectedOption = null,
                answerChecked = false,
                isCorrect = false
            )
        } else {
            finishSession(s)
        }
    }

    private fun finishSession(s: ActiveSessionState) {
        val profile = (profileState.value as? UiState.Success)?.data
        val returnPct = portfolioSummary.value.totalPnlPercent
        if (profile == null) {
            _activeSession.value = s.copy(isComplete = true)
            return
        }
        _activeSession.value = s.copy(isSaving = true)
        viewModelScope.launch {
            val bonusXp = if (s.correctCount == s.lesson.questions.size) 10L else 0L
            val xp = s.lesson.xpReward + bonusXp
            val res = repository.recordSessionCompletion(
                profile = profile,
                lessonId = s.lesson.id,
                xpEarned = xp,
                isDailyQuiz = s.isDailyQuiz,
                portfolioReturnPercent = returnPct
            )
            res.onSuccess { newStreak ->
                _activeSession.value = s.copy(
                    isComplete = true,
                    isSaving = false,
                    updatedStreak = newStreak
                )
                refreshLeagueLeaderboard()
            }.onFailure { err ->
                _activeSession.value = s.copy(isComplete = true, isSaving = false)
                _events.tryEmit("Progress saved locally; sync failed: ${err.localizedMessage ?: "retry later"}")
            }
        }
    }

    // --- Trading & Market Simulation ---

    fun buyAsset(asset: MarketAsset, amountUsd: Double) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val holdings = (holdingsState.value as? UiState.Success)?.data.orEmpty()
        val existing = holdings.firstOrNull { it.symbol == asset.symbol }
        val projectedReturn = portfolioSummary.value.totalPnlPercent
        _isTrading.value = true
        viewModelScope.launch {
            val res = repository.executeBuy(
                profile = profile,
                symbol = asset.symbol,
                category = asset.category,
                existingHolding = existing,
                unitPriceUsd = asset.currentPriceUsd,
                spendUsd = amountUsd,
                projectedReturnPercent = projectedReturn
            )
            _isTrading.value = false
            res.onSuccess {
                _events.tryEmit("Bought ${SimulatedMarketEngine.formatCurrency(amountUsd)} of ${asset.symbol} (sim)")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Trade failed.")
            }
        }
    }

    fun sellAsset(asset: MarketAsset, amountUsd: Double, sellAll: Boolean) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val holdings = (holdingsState.value as? UiState.Success)?.data.orEmpty()
        val existing = holdings.firstOrNull { it.symbol == asset.symbol } ?: run {
            _events.tryEmit("You don't own any ${asset.symbol} yet.")
            return
        }
        val projectedReturn = portfolioSummary.value.totalPnlPercent
        _isTrading.value = true
        viewModelScope.launch {
            val res = repository.executeSell(
                profile = profile,
                symbol = asset.symbol,
                category = asset.category,
                existingHolding = existing,
                unitPriceUsd = asset.currentPriceUsd,
                sellUsd = amountUsd,
                sellAll = sellAll,
                projectedReturnPercent = projectedReturn
            )
            _isTrading.value = false
            res.onSuccess { pnl ->
                _events.tryEmit("Sold ${asset.symbol} • Realized P/L ${SimulatedMarketEngine.formatSignedCurrency(pnl)}")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Sell failed.")
            }
        }
    }

    fun simulateNextMarketDay() {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val holdings = (holdingsState.value as? UiState.Success)?.data.orEmpty()
        val nextDay = profile.marketDay + 1L
        val nextAssets = SimulatedMarketEngine.buildAssetsForDay(nextDay)
        _baseAssets.value = nextAssets
        lastSyncedMarketDay = nextDay
        _marketTick.value = 0
        val newSummary = computePortfolioSummary(profile.copy(marketDay = nextDay), holdings, nextAssets)
        viewModelScope.launch {
            repository.advanceMarketDay(profile, nextDay, newSummary.totalPnlPercent)
                .onSuccess {
                    _events.tryEmit("Market Day $nextDay • Today ${SimulatedMarketEngine.formatSignedPercent(newSummary.dailyPnlPercent)}")
                }
                .onFailure {
                    _events.tryEmit("Could not save market day: ${it.localizedMessage ?: "error"}")
                }
        }
    }

    fun resetPortfolio() {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.resetPortfolio(profile)
                .onSuccess {
                    _baseAssets.value = SimulatedMarketEngine.buildAssetsForDay(1L)
                    lastSyncedMarketDay = 1L
                    _events.tryEmit("Simulated portfolio reset to $10,000.00")
                }
                .onFailure {
                    _events.tryEmit(it.localizedMessage ?: "Reset failed.")
                }
        }
    }

    // --- Profile ---

    fun updateProfile(newName: String, avatarId: String) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.updateDisplayProfile(
                profile = profile,
                newName = newName,
                newAvatarId = avatarId,
                portfolioReturnPercent = portfolioSummary.value.totalPnlPercent
            ).onSuccess {
                _events.tryEmit("Profile updated!")
                refreshLeagueLeaderboard()
            }.onFailure {
                _events.tryEmit(it.localizedMessage ?: "Could not update profile.")
            }
        }
    }

    // --- Leaderboards & Friends ---

    fun selectLeague(tier: LeagueTier) {
        _selectedLeague.value = tier
        refreshLeagueLeaderboard()
    }

    fun selectLeaderboardSort(sort: LeaderboardSort) {
        _leaderboardSort.value = sort
    }

    fun refreshLeagueLeaderboard() {
        _leagueEntriesState.value = UiState.Loading
        val tier = _selectedLeague.value
        viewModelScope.launch {
            repository.fetchLeagueLeaderboard(tier)
                .onSuccess { list ->
                    _leagueEntriesState.value = UiState.Success(list)
                }
                .onFailure { err ->
                    _leagueEntriesState.value = UiState.Error(err.localizedMessage ?: "Failed to load league.")
                }
        }
    }

    fun refreshFriendsLeaderboard(friends: List<FriendEntry> = friendsState.value) {
        _friendEntriesState.value = UiState.Loading
        viewModelScope.launch {
            repository.fetchFriendLeaderboardEntries(friends.map { it.friendUid })
                .onSuccess { list -> _friendEntriesState.value = UiState.Success(list) }
                .onFailure { err -> _friendEntriesState.value = UiState.Error(err.localizedMessage ?: "Failed to load friends.") }
        }
    }

    fun lookupFriend(code: String) {
        _friendLookupMessage.value = null
        _friendLookupResult.value = null
        _isLookingUpFriend.value = true
        viewModelScope.launch {
            repository.lookupFriendByCode(code)
                .onSuccess { entry ->
                    _isLookingUpFriend.value = false
                    if (entry == null) {
                        _friendLookupMessage.value = "No learner found with code '${code.trim().uppercase()}'."
                    } else if (entry.userId == userId) {
                        _friendLookupMessage.value = "That's your own friend code! Share it with friends."
                    } else {
                        _friendLookupResult.value = entry
                    }
                }
                .onFailure { err ->
                    _isLookingUpFriend.value = false
                    _friendLookupMessage.value = err.localizedMessage ?: "Lookup failed."
                }
        }
    }

    fun addFoundFriend(entry: LeaderboardEntry) {
        viewModelScope.launch {
            repository.addFriend(entry)
                .onSuccess {
                    _friendLookupResult.value = null
                    _friendLookupMessage.value = null
                    _events.tryEmit("Added ${entry.displayName} to your friends!")
                }
                .onFailure { err ->
                    _events.tryEmit(err.localizedMessage ?: "Could not add friend.")
                }
        }
    }

    fun removeFriend(friendUid: String, name: String) {
        viewModelScope.launch {
            repository.removeFriend(friendUid)
                .onSuccess { _events.tryEmit("Removed $name from friends.") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "Could not remove friend.") }
        }
    }

    fun clearFriendLookup() {
        _friendLookupResult.value = null
        _friendLookupMessage.value = null
    }

    private fun computePortfolioSummary(
        profile: UserProfile?,
        holdings: List<Holding>,
        assets: List<MarketAsset>
    ): PortfolioSummary {
        val assetMap = assets.associateBy { it.symbol }
        val cash = profile?.virtualCashUsd ?: 10_000.0
        val start = profile?.startingCashUsd ?: 10_000.0

        var stockVal = 0.0
        var etfVal = 0.0
        var cryptoVal = 0.0
        var dailyDelta = 0.0

        val snapshots = holdings.mapNotNull { h ->
            val asset = assetMap[h.symbol] ?: return@mapNotNull null
            val marketValue = h.quantity * asset.currentPriceUsd
            val costBasis = h.quantity * h.avgCostUsd
            val pnl = marketValue - costBasis
            val pnlPct = if (costBasis > 0.0) (pnl / costBasis) * 100.0 else 0.0
            dailyDelta += h.quantity * (asset.currentPriceUsd - asset.previousPriceUsd)
            when (AssetCategory.fromWire(h.category)) {
                AssetCategory.STOCK -> stockVal += marketValue
                AssetCategory.ETF -> etfVal += marketValue
                AssetCategory.CRYPTO -> cryptoVal += marketValue
            }
            HoldingSnapshot(
                holding = h,
                asset = asset,
                marketValueUsd = marketValue,
                costBasisUsd = costBasis,
                unrealizedPnlUsd = pnl,
                unrealizedPnlPercent = pnlPct
            )
        }.sortedByDescending { it.marketValueUsd }

        val invested = stockVal + etfVal + cryptoVal
        val total = cash + invested
        val totalPnl = total - start
        val totalPnlPct = if (start > 0.0) (totalPnl / start) * 100.0 else 0.0
        val prevTotal = total - dailyDelta
        val dailyPct = if (prevTotal > 0.0) (dailyDelta / prevTotal) * 100.0 else 0.0

        return PortfolioSummary(
            cashUsd = cash,
            investedValueUsd = invested,
            totalValueUsd = total,
            startingCashUsd = start,
            totalPnlUsd = totalPnl,
            totalPnlPercent = totalPnlPct,
            dailyPnlUsd = dailyDelta,
            dailyPnlPercent = dailyPct,
            stockValueUsd = stockVal,
            etfValueUsd = etfVal,
            cryptoValueUsd = cryptoVal,
            holdings = snapshots
        )
    }
}
