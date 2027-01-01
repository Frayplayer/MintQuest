package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PersonRemove
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import com.example.data.market.SimulatedMarketEngine
import com.example.data.model.FriendEntry
import com.example.data.model.LeaderboardEntry
import com.example.data.model.LeagueTier
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.components.AvatarBadge
import com.example.ui.components.DeltaBadge
import com.example.ui.components.TactileButton
import com.example.ui.components.TactileCard
import com.example.ui.theme.MintPalette
import com.example.viewmodel.LeaderboardSort

@Composable
fun LeaguesScreen(
    profile: UserProfile,
    selectedLeague: LeagueTier,
    sortMode: LeaderboardSort,
    leagueState: UiState<List<LeaderboardEntry>>,
    friends: List<FriendEntry>,
    friendEntriesState: UiState<List<LeaderboardEntry>>,
    friendLookupResult: LeaderboardEntry?,
    friendLookupMessage: String?,
    isLookingUpFriend: Boolean,
    onSelectLeague: (LeagueTier) -> Unit,
    onSelectSort: (LeaderboardSort) -> Unit,
    onRefreshLeague: () -> Unit,
    onLookupFriend: (String) -> Unit,
    onAddFriend: (LeaderboardEntry) -> Unit,
    onRemoveFriend: (String, String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = MintPalette
    var showFriendsTab by remember { mutableStateOf(false) }
    var codeInput by remember { mutableStateOf("") }
    val context = LocalContext.current

    val sortedLeagueEntries = remember(leagueState, sortMode) {
        val raw = (leagueState as? UiState.Success)?.data.orEmpty()
        when (sortMode) {
            LeaderboardSort.WEEKLY_XP -> raw.sortedByDescending { it.weeklyXp }
            LeaderboardSort.RETURN_PERCENT -> raw.sortedByDescending { it.portfolioReturnPercent }
        }
    }

    val sortedFriendEntries = remember(friendEntriesState, sortMode) {
        val raw = (friendEntriesState as? UiState.Success)?.data.orEmpty()
        when (sortMode) {
            LeaderboardSort.WEEKLY_XP -> raw.sortedByDescending { it.weeklyXp }
            LeaderboardSort.RETURN_PERCENT -> raw.sortedByDescending { it.portfolioReturnPercent }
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
        ) {
            item(key = "leagues_header") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(
                            text = "Leagues & Friends",
                            style = MaterialTheme.typography.headlineMedium,
                            color = palette.inkPrimary
                        )
                        Text(
                            text = "Climb weekly ranks & challenge friends",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.inkSecondary
                        )
                    }
                    IconButton(onClick = onRefreshLeague) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh leaderboard",
                            tint = palette.inkSecondary
                        )
                    }
                }
            }

            item(key = "tab_switch") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TabPill(
                        label = "Weekly League",
                        icon = Icons.Rounded.EmojiEvents,
                        selected = !showFriendsTab,
                        onClick = { showFriendsTab = false },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("leagues_tab_weekly")
                    )
                    TabPill(
                        label = "Friends (${friends.size})",
                        icon = Icons.Rounded.Group,
                        selected = showFriendsTab,
                        onClick = { showFriendsTab = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("leagues_tab_friends")
                    )
                }
            }

            item(key = "sort_toggle") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Rank by:", style = MaterialTheme.typography.labelMedium, color = palette.inkSecondary)
                    FilterChip(
                        selected = sortMode == LeaderboardSort.WEEKLY_XP,
                        onClick = { onSelectSort(LeaderboardSort.WEEKLY_XP) },
                        label = { Text("Weekly XP") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.skyContainer,
                            selectedLabelColor = palette.onSkyContainer
                        ),
                        modifier = Modifier.height(48.dp)
                    )
                    FilterChip(
                        selected = sortMode == LeaderboardSort.RETURN_PERCENT,
                        onClick = { onSelectSort(LeaderboardSort.RETURN_PERCENT) },
                        label = { Text("Sim Return %") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.mintContainer,
                            selectedLabelColor = palette.onMintContainer
                        ),
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            if (!showFriendsTab) {
                item(key = "league_tiers") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(LeagueTier.entries) { tier ->
                            val isSel = selectedLeague == tier
                            val chipCol = when (tier) {
                                LeagueTier.BRONZE -> palette.amberDeep
                                LeagueTier.SILVER -> palette.inkSecondary
                                LeagueTier.GOLD -> palette.amber
                                LeagueTier.DIAMOND -> palette.violet
                            }
                            FilterChip(
                                selected = isSel,
                                onClick = { onSelectLeague(tier) },
                                label = {
                                    Text(
                                        text = tier.displayLabel,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = chipCol,
                                    selectedLabelColor = Color.White,
                                    containerColor = palette.card,
                                    labelColor = palette.inkPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSel,
                                    borderColor = palette.cardBorder
                                ),
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }
                }

                when (leagueState) {
                    is UiState.Loading -> {
                        item(key = "league_loading") {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp)
                            ) {
                                CircularProgressIndicator(color = palette.mint)
                            }
                        }
                    }
                    is UiState.Error -> {
                        item(key = "league_error") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = palette.coralContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = leagueState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.onCoralContainer,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                    is UiState.Success -> {
                        if (sortedLeagueEntries.isEmpty()) {
                            item(key = "league_empty") {
                                EmptyRankCard(
                                    title = "No learners in ${selectedLeague.displayLabel} yet",
                                    subtitle = "Complete lessons or invite friends with your code to start climbing!"
                                )
                            }
                        } else {
                            itemsIndexed(sortedLeagueEntries, key = { _, e -> e.userId.ifBlank { e.id } }) { idx, entry ->
                                LeaderboardRankRow(
                                    rank = idx + 1,
                                    entry = entry,
                                    isCurrentUser = entry.userId == profile.userId,
                                    sortMode = sortMode
                                )
                            }
                        }
                    }
                }
            } else {
                item(key = "friend_code_card") {
                    TactileCard(
                        containerColor = palette.mintContainer,
                        borderColor = palette.mint.copy(alpha = 0.4f),
                        lipColor = palette.mint.copy(alpha = 0.5f),
                        cornerRadius = 20.dp,
                        lipHeight = 3.dp,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text(
                                    text = "YOUR FRIEND CODE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.onMintContainer
                                )
                                Text(
                                    text = profile.friendCode.ifBlank { "—" },
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = TextUnit(2f, TextUnitType.Sp)
                                    ),
                                    color = palette.onMintContainer
                                )
                            }
                            IconButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("MintQuest Friend Code", profile.friendCode))
                                    onShowMessage("Friend code copied!")
                                },
                                modifier = Modifier.testTag("copy_friend_code_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = "Copy friend code",
                                    tint = palette.onMintContainer
                                )
                            }
                        }
                    }
                }

                item(key = "add_friend_card") {
                    TactileCard(
                        cornerRadius = 20.dp,
                        lipHeight = 3.dp,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Text(
                            text = "Add a Friend by Code",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = palette.inkPrimary
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = codeInput,
                                onValueChange = { if (it.length <= 12) codeInput = it.uppercase() },
                                placeholder = { Text("e.g. MQ7K2A") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("friend_code_input")
                            )
                            TactileButton(
                                text = if (isLookingUpFriend) "..." else "Find",
                                onClick = { onLookupFriend(codeInput) },
                                enabled = !isLookingUpFriend && codeInput.trim().length >= 4,
                                height = 48.dp,
                                modifier = Modifier.testTag("find_friend_button")
                            )
                        }
                        if (friendLookupMessage != null) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = friendLookupMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.coral
                            )
                        }
                        if (friendLookupResult != null) {
                            val alreadyAdded = friends.any { it.friendUid == friendLookupResult.userId }
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = palette.skyContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    AvatarBadge(friendLookupResult.avatarId, size = 38.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = friendLookupResult.displayName,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = palette.inkPrimary
                                        )
                                        Text(
                                            text = "${friendLookupResult.weeklyXp} XP • ${friendLookupResult.streakCount}d streak",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.onSkyContainer
                                        )
                                    }
                                    TactileButton(
                                        text = if (alreadyAdded) "Added" else "Add",
                                        leadingIcon = Icons.Rounded.PersonAdd,
                                        enabled = !alreadyAdded,
                                        onClick = { onAddFriend(friendLookupResult) },
                                        height = 45.dp,
                                        modifier = Modifier.testTag("confirm_add_friend_button")
                                    )
                                }
                            }
                        }
                    }
                }

                if (sortedFriendEntries.size <= 1 && friends.isEmpty()) {
                    item(key = "empty_friends") {
                        EmptyRankCard(
                            title = "No friends added yet",
                            subtitle = "Share your code above or enter a friend's code to compete head-to-head!"
                        )
                    }
                } else {
                    itemsIndexed(sortedFriendEntries, key = { _, e -> "f_${e.userId}" }) { idx, entry ->
                        val isMe = entry.userId == profile.userId
                        LeaderboardRankRow(
                            rank = idx + 1,
                            entry = entry,
                            isCurrentUser = isMe,
                            sortMode = sortMode,
                            onRemove = if (!isMe) ({ onRemoveFriend(entry.userId, entry.displayName) }) else null
                        )
                    }
                }
            }

            item(key = "league_bottom") {
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun TabPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = MintPalette
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) palette.mint else palette.card,
        border = BorderStroke(1.dp, if (selected) palette.mintDeep else palette.cardBorder),
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else palette.inkSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else palette.inkPrimary
            )
        }
    }
}

@Composable
private fun LeaderboardRankRow(
    rank: Int,
    entry: LeaderboardEntry,
    isCurrentUser: Boolean,
    sortMode: LeaderboardSort,
    onRemove: (() -> Unit)? = null
) {
    val palette = MintPalette
    val medalColor = when (rank) {
        1 -> palette.amber
        2 -> Color(0xFF94A3B8)
        3 -> Color(0xFFD97706)
        else -> Color.Transparent
    }
    TactileCard(
        containerColor = if (isCurrentUser) palette.mintContainer else palette.card,
        borderColor = if (isCurrentUser) palette.mint else palette.cardBorder,
        lipColor = if (isCurrentUser) palette.mint.copy(alpha = 0.5f) else palette.cardBorder,
        cornerRadius = 18.dp,
        lipHeight = 3.dp,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (rank <= 3) medalColor else palette.mutedSurface)
            ) {
                Text(
                    text = rank.toString(),
                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                    color = if (rank <= 3) Color.White else palette.inkSecondary
                )
            }
            Spacer(Modifier.width(10.dp))
            AvatarBadge(avatarId = entry.avatarId, size = 40.dp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isCurrentUser) "${entry.displayName} (You)" else entry.displayName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (isCurrentUser) palette.onMintContainer else palette.inkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = if (entry.streakCount > 0) palette.amber else palette.inkSecondary.copy(alpha = 0.4f),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${entry.streakCount}d",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.inkSecondary
                    )
                    Text(
                        text = "• ${entry.friendCode}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.inkSecondary
                    )
                }
            }
            if (sortMode == LeaderboardSort.WEEKLY_XP) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = palette.sky, modifier = Modifier.size(16.dp))
                    Text(
                        text = "${entry.weeklyXp}",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = if (isCurrentUser) palette.onMintContainer else palette.inkPrimary
                    )
                }
            } else {
                DeltaBadge(
                    text = SimulatedMarketEngine.formatSignedPercent(entry.portfolioReturnPercent),
                    isPositive = entry.portfolioReturnPercent >= 0.0
                )
            }
            if (onRemove != null) {
                IconButton(onClick = onRemove) {
                    Icon(
                        imageVector = Icons.Rounded.PersonRemove,
                        contentDescription = "Remove friend",
                        tint = palette.inkSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyRankCard(title: String, subtitle: String) {
    val palette = MintPalette
    TactileCard(
        cornerRadius = 20.dp,
        lipHeight = 3.dp,
        contentPadding = PaddingValues(20.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = palette.amber,
                modifier = Modifier.size(40.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.inkPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}
