package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.signOut
import com.example.data.model.UiState
import com.example.data.preferences.ThemeMode
import com.example.data.repository.MintQuestRepository
import com.example.ui.components.TactileButton
import com.example.ui.theme.MintPalette
import com.example.viewmodel.AppTab
import com.example.viewmodel.MintQuestViewModel
import kotlinx.coroutines.launch

private data class NavDestination(
    val tab: AppTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navDestinations = listOf(
    NavDestination(AppTab.LEARN, Icons.Rounded.School, Icons.Outlined.School),
    NavDestination(AppTab.SIMULATE, Icons.Rounded.ShowChart, Icons.Outlined.ShowChart),
    NavDestination(AppTab.PORTFOLIO, Icons.Rounded.PieChart, Icons.Outlined.PieChart),
    NavDestination(AppTab.LEAGUES, Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents)
)

@Composable
fun MainShell(
    currentUserId: String,
    themeMode: ThemeMode,
    isDark: Boolean,
    onChangeThemeMode: (ThemeMode) -> Unit,
    onSignedOut: () -> Unit
) {
    val palette = MintPalette
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vm: MintQuestViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                MintQuestViewModel(
                    userId = currentUserId,
                    repository = MintQuestRepository(context.applicationContext)
                )
            }
        }
    )

    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val profileUi by vm.profileState.collectAsStateWithLifecycle()
    val holdingsUi by vm.holdingsState.collectAsStateWithLifecycle()
    val tradesUi by vm.tradesState.collectAsStateWithLifecycle()
    val friends by vm.friendsState.collectAsStateWithLifecycle()
    val assets by vm.marketAssets.collectAsStateWithLifecycle()
    val selectedCategory by vm.selectedCategory.collectAsStateWithLifecycle()
    val selectedAssetSymbol by vm.selectedAssetSymbol.collectAsStateWithLifecycle()
    val activeSession by vm.activeSession.collectAsStateWithLifecycle()
    val portfolioSummary by vm.portfolioSummary.collectAsStateWithLifecycle()
    val selectedLeague by vm.selectedLeague.collectAsStateWithLifecycle()
    val leaderboardSort by vm.leaderboardSort.collectAsStateWithLifecycle()
    val leagueEntriesState by vm.leagueEntriesState.collectAsStateWithLifecycle()
    val friendEntriesState by vm.friendEntriesState.collectAsStateWithLifecycle()
    val friendLookupResult by vm.friendLookupResult.collectAsStateWithLifecycle()
    val friendLookupMessage by vm.friendLookupMessage.collectAsStateWithLifecycle()
    val isLookingUpFriend by vm.isLookingUpFriend.collectAsStateWithLifecycle()
    val isTrading by vm.isTrading.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(vm) {
        vm.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val handleSignOut: () -> Unit = {
        signOut(
            credentialManager = credentialManager,
            scope = scope,
            onSignOutComplete = onSignedOut
        )
    }

    val currentSession = activeSession
    if (currentSession != null) {
        LessonSessionScreen(
            state = currentSession,
            onExit = vm::exitSession,
            onAdvanceConcept = vm::advanceConceptCard,
            onSelectOption = vm::selectQuizOption,
            onCheckAnswer = vm::checkQuizAnswer,
            onNextOrFinish = vm::nextQuestionOrFinish
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp

        Scaffold(
            containerColor = palette.canvas,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = palette.card,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        navDestinations.forEach { dest ->
                            val selected = selectedTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { vm.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.tab.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                                        )
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = palette.onMintContainer,
                                    selectedTextColor = palette.onMintContainer,
                                    indicatorColor = palette.mintContainer,
                                    unselectedIconColor = palette.inkSecondary,
                                    unselectedTextColor = palette.inkSecondary
                                ),
                                modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = palette.card,
                        modifier = Modifier.padding(top = 12.dp)
                    ) {
                        navDestinations.forEach { dest ->
                            val selected = selectedTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { vm.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.tab.label
                                    )
                                },
                                label = { Text(dest.tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = palette.onMintContainer,
                                    selectedTextColor = palette.onMintContainer,
                                    indicatorColor = palette.mintContainer,
                                    unselectedIconColor = palette.inkSecondary,
                                    unselectedTextColor = palette.inkSecondary
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (val pState = profileUi) {
                        is UiState.Loading -> {
                            Column(
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(palette.canvas)
                            ) {
                                CircularProgressIndicator(color = palette.mint)
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = "Loading your MintQuest...",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.inkSecondary
                                )
                            }
                        }
                        is UiState.Error -> {
                            Column(
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp)
                            ) {
                                Text(
                                    text = "Could not load your profile",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = palette.inkPrimary
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = pState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.inkSecondary
                                )
                                Spacer(Modifier.height(16.dp))
                                TactileButton(
                                    text = "Sign Out & Retry",
                                    onClick = handleSignOut,
                                    modifier = Modifier.width(220.dp)
                                )
                            }
                        }
                        is UiState.Success -> {
                            val profile = pState.data
                            val holdings = (holdingsUi as? UiState.Success)?.data.orEmpty()
                            val trades = (tradesUi as? UiState.Success)?.data.orEmpty()

                            when (selectedTab) {
                                AppTab.LEARN -> LearnScreen(
                                    profile = profile,
                                    todayIsoDate = vm.todayIsoDate,
                                    themeMode = themeMode,
                                    isDark = isDark,
                                    onChangeThemeMode = onChangeThemeMode,
                                    onStartLesson = { vm.startLesson(it, isDailyQuiz = false) },
                                    onStartDailyQuiz = vm::startDailyQuiz,
                                    onUpdateProfile = vm::updateProfile,
                                    onSignOut = handleSignOut
                                )
                                AppTab.SIMULATE -> SimulateScreen(
                                    profile = profile,
                                    assets = assets,
                                    holdings = holdings,
                                    selectedCategory = selectedCategory,
                                    selectedAssetSymbol = selectedAssetSymbol,
                                    isTrading = isTrading,
                                    onSelectCategory = vm::selectCategory,
                                    onOpenAsset = vm::openAssetDetail,
                                    onCloseAsset = vm::closeAssetDetail,
                                    onBuy = vm::buyAsset,
                                    onSell = vm::sellAsset,
                                    onAdvanceDay = vm::simulateNextMarketDay
                                )
                                AppTab.PORTFOLIO -> PortfolioScreen(
                                    summary = portfolioSummary,
                                    trades = trades,
                                    marketDay = profile.marketDay,
                                    onOpenSimulate = { vm.selectTab(AppTab.SIMULATE) },
                                    onOpenAsset = { symbol ->
                                        val cat = assets.firstOrNull { it.symbol == symbol }?.category
                                        if (cat != null) vm.selectCategory(cat)
                                        vm.selectTab(AppTab.SIMULATE)
                                        vm.openAssetDetail(symbol)
                                    },
                                    onAdvanceDay = vm::simulateNextMarketDay,
                                    onResetPortfolio = vm::resetPortfolio
                                )
                                AppTab.LEAGUES -> LeaguesScreen(
                                    profile = profile,
                                    selectedLeague = selectedLeague,
                                    sortMode = leaderboardSort,
                                    leagueState = leagueEntriesState,
                                    friends = friends,
                                    friendEntriesState = friendEntriesState,
                                    friendLookupResult = friendLookupResult,
                                    friendLookupMessage = friendLookupMessage,
                                    isLookingUpFriend = isLookingUpFriend,
                                    onSelectLeague = vm::selectLeague,
                                    onSelectSort = vm::selectLeaderboardSort,
                                    onRefreshLeague = vm::refreshLeagueLeaderboard,
                                    onLookupFriend = vm::lookupFriend,
                                    onAddFriend = vm::addFoundFriend,
                                    onRemoveFriend = vm::removeFriend,
                                    onShowMessage = { msg ->
                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
