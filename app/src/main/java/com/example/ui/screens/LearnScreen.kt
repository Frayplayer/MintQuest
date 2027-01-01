package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.curriculum.LearningUnit
import com.example.data.curriculum.Lesson
import com.example.data.curriculum.UnitAccent
import com.example.data.model.LeagueTier
import com.example.data.model.UserProfile
import com.example.data.preferences.ThemeMode
import com.example.ui.components.AvatarBadge
import com.example.ui.components.StatPill
import com.example.ui.components.TactileCard
import com.example.ui.components.mintQuestAvatars
import com.example.ui.theme.MintPalette

@Composable
fun LearnScreen(
    profile: UserProfile,
    todayIsoDate: String,
    themeMode: ThemeMode,
    isDark: Boolean,
    onChangeThemeMode: (ThemeMode) -> Unit,
    onStartLesson: (Lesson) -> Unit,
    onStartDailyQuiz: () -> Unit,
    onUpdateProfile: (String, String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = MintPalette
    val completedSet = remember(profile.completedLessonIds) { profile.completedLessonIds.toSet() }
    val dailyQuizDone = profile.lastDailyQuizDate == todayIsoDate
    val todayXp = if (profile.lastActiveDate == todayIsoDate) profile.dailyXp else 0L
    val goalProgress by animateFloatAsState(
        targetValue = (todayXp.toFloat() / profile.dailyGoalXp.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f),
        animationSpec = spring(),
        label = "goalProgress"
    )
    var showProfileDialog by remember { mutableStateOf(false) }

    val bannerPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_daily_quiz_banner)
    } else null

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
            // Top Gamification & Appearance Header
            item(key = "top_header") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { showProfileDialog = true }
                            .padding(end = 6.dp)
                            .testTag("profile_button")
                    ) {
                        AvatarBadge(avatarId = profile.avatarId, size = 42.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = profile.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.inkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${LeagueTier.fromWire(profile.league).displayLabel} League",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.onMintContainer
                            )
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatPill(
                            icon = Icons.Rounded.LocalFireDepartment,
                            value = profile.streakCount.toString(),
                            tint = if (profile.streakCount > 0) palette.amber else palette.inkSecondary.copy(alpha = 0.45f),
                            backgroundColor = palette.amberContainer,
                            contentDescription = "Day streak"
                        )
                        StatPill(
                            icon = Icons.Rounded.Bolt,
                            value = "${profile.totalXp}",
                            tint = palette.onSkyContainer,
                            backgroundColor = palette.skyContainer,
                            contentDescription = "Total XP"
                        )
                        IconButton(
                            onClick = {
                                onChangeThemeMode(if (isDark) ThemeMode.LIGHT else ThemeMode.DARK)
                            },
                            modifier = Modifier.testTag("learn_theme_toggle")
                        ) {
                            Icon(
                                imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = if (isDark) "Switch to light mode" else "Switch to dark mode",
                                tint = palette.inkSecondary
                            )
                        }
                    }
                }
            }

            // Daily XP Goal & Streak Shield Strip
            item(key = "goal_card") {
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
                        Text(
                            text = if (goalProgress >= 1f) "Daily Goal Complete!" else "Today's XP Goal",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = palette.inkPrimary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AcUnit,
                                contentDescription = "Streak shields",
                                tint = palette.sky,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${profile.streakFreezeCount} shield • $todayXp/${profile.dailyGoalXp} XP",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = palette.inkSecondary
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { goalProgress },
                        color = if (goalProgress >= 1f) palette.mint else palette.amber,
                        trackColor = palette.mutedSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )
                }
            }

            // Daily Quiz Hero Card
            item(key = "daily_quiz") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onStartDailyQuiz() }
                        .testTag("daily_quiz_card")
                ) {
                    AsyncImage(
                        model = R.drawable.img_daily_quiz_banner,
                        contentDescription = "Daily quiz challenge banner",
                        placeholder = bannerPainter,
                        error = bannerPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    0f to Color(0xFF92400E).copy(alpha = 0.88f),
                                    0.64f to Color(0xFFD97706).copy(alpha = 0.48f),
                                    1f to Color.Transparent
                                )
                            )
                    )
                    Column(
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(132.dp)
                            .padding(horizontal = 18.dp, vertical = 14.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.White.copy(alpha = 0.24f)
                        ) {
                            Text(
                                text = if (dailyQuizDone) "COMPLETED TODAY" else "STREAK BOOSTER • +40 XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (dailyQuizDone) "Practice Daily Quiz Again" else "Daily Investing Quiz",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "5 quick questions • Stocks, ETFs & Crypto",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                }
            }

            // Structured Learning Modules (distinct clean track style)
            itemsIndexed(CurriculumCatalog.units, key = { _, u -> u.id }) { unitIdx, unit ->
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + slideInVertically { it / 4 }
                ) {
                    UnitModuleSection(
                        unit = unit,
                        unitNumber = unitIdx + 1,
                        completedSet = completedSet,
                        onStartLesson = onStartLesson
                    )
                }
            }

            item(key = "bottom_spacer") {
                Spacer(Modifier.height(20.dp))
            }
        }
    }

    if (showProfileDialog) {
        ProfileEditDialog(
            profile = profile,
            themeMode = themeMode,
            onChangeThemeMode = onChangeThemeMode,
            onDismiss = { showProfileDialog = false },
            onSave = { name, avatar ->
                onUpdateProfile(name, avatar)
                showProfileDialog = false
            },
            onSignOut = {
                showProfileDialog = false
                onSignOut()
            }
        )
    }
}

@Composable
private fun UnitModuleSection(
    unit: LearningUnit,
    unitNumber: Int,
    completedSet: Set<String>,
    onStartLesson: (Lesson) -> Unit
) {
    val palette = MintPalette
    val (accentColor, accentDeep, accentBg, accentOnBg) = when (unit.accent) {
        UnitAccent.MINT -> QuadColor(palette.mint, palette.mintDeep, palette.mintContainer, palette.onMintContainer)
        UnitAccent.SKY -> QuadColor(palette.sky, palette.skyDeep, palette.skyContainer, palette.onSkyContainer)
        UnitAccent.AMBER -> QuadColor(palette.amber, palette.amberDeep, palette.amberContainer, palette.onAmberContainer)
        UnitAccent.VIOLET -> QuadColor(palette.violet, palette.violetDeep, palette.violetContainer, palette.onVioletContainer)
    }
    val completedInUnit = unit.lessons.count { completedSet.contains(it.id) }
    val unitProgress = completedInUnit.toFloat() / unit.lessons.size.coerceAtLeast(1).toFloat()

    TactileCard(
        cornerRadius = 22.dp,
        lipHeight = 3.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        // Module header row with clean accent pill & progress bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = accentBg
                ) {
                    Text(
                        text = "TRACK $unitNumber",
                        style = MaterialTheme.typography.labelSmall,
                        color = accentOnBg,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = unit.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.inkPrimary
                )
                Text(
                    text = unit.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary
                )
            }
            Text(
                text = "$completedInUnit/${unit.lessons.size}",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum"
                ),
                color = accentOnBg
            )
        }
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { unitProgress },
            color = accentColor,
            trackColor = palette.mutedSurface,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp))
        )
        Spacer(Modifier.height(12.dp))

        // Clean vertical lesson checklist rows inside each module card
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            unit.lessons.forEach { lesson ->
                val isCompleted = completedSet.contains(lesson.id)
                val isUnlocked = CurriculumCatalog.isLessonUnlocked(lesson, completedSet)
                LessonTrackItem(
                    lesson = lesson,
                    accentColor = accentColor,
                    accentDeep = accentDeep,
                    accentBg = accentBg,
                    accentOnBg = accentOnBg,
                    isCompleted = isCompleted,
                    isUnlocked = isUnlocked,
                    onClick = { if (isUnlocked) onStartLesson(lesson) }
                )
            }
        }
    }
}

@Composable
private fun LessonTrackItem(
    lesson: Lesson,
    accentColor: Color,
    accentDeep: Color,
    accentBg: Color,
    accentOnBg: Color,
    isCompleted: Boolean,
    isUnlocked: Boolean,
    onClick: () -> Unit
) {
    val palette = MintPalette
    val rowBg = when {
        isCompleted -> accentBg.copy(alpha = if (palette.isDark) 0.45f else 0.55f)
        isUnlocked -> palette.mutedSurface.copy(alpha = 0.65f)
        else -> palette.mutedSurface.copy(alpha = 0.35f)
    }
    val badgeBg = when {
        isCompleted -> accentColor
        isUnlocked -> accentBg
        else -> palette.cardBorder
    }
    val badgeIcon = when {
        isCompleted -> Icons.Rounded.Check
        isUnlocked -> Icons.Rounded.PlayArrow
        else -> Icons.Rounded.Lock
    }
    val badgeTint = when {
        isCompleted -> Color.White
        isUnlocked -> accentOnBg
        else -> palette.inkSecondary
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(rowBg)
            .clickable(enabled = isUnlocked, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .testTag("lesson_card_${lesson.id}")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(badgeBg)
                .border(1.5.dp, if (isCompleted) accentDeep else Color.Transparent, RoundedCornerShape(14.dp))
        ) {
            Icon(
                imageVector = badgeIcon,
                contentDescription = when {
                    isCompleted -> "Completed"
                    isUnlocked -> "Start lesson"
                    else -> "Locked"
                },
                tint = badgeTint,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = lesson.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = if (isUnlocked) palette.inkPrimary else palette.inkSecondary
            )
            Text(
                text = lesson.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(8.dp))
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = if (isCompleted) palette.mintContainer else palette.amberContainer
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = if (isCompleted) palette.onMintContainer else palette.onAmberContainer,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    text = if (isCompleted) "Done" else "+${lesson.xpReward}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (isCompleted) palette.onMintContainer else palette.onAmberContainer
                )
            }
        }
    }
}

@Composable
private fun ProfileEditDialog(
    profile: UserProfile,
    themeMode: ThemeMode,
    onChangeThemeMode: (ThemeMode) -> Unit,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
    onSignOut: () -> Unit
) {
    val palette = MintPalette
    var name by remember { mutableStateOf(profile.displayName) }
    var selectedAvatar by remember { mutableStateOf(profile.avatarId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Profile & Theme",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.inkPrimary
                )
                IconButton(
                    onClick = onSignOut,
                    modifier = Modifier.testTag("sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Logout,
                        contentDescription = "Sign out",
                        tint = palette.inkSecondary
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 60) name = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_name_input")
                )
                Text(
                    text = "Appearance",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.inkSecondary
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ThemeMode.entries.forEach { mode ->
                        val selected = themeMode == mode
                        FilterChip(
                            selected = selected,
                            onClick = { onChangeThemeMode(mode) },
                            label = { Text(mode.label, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.mintContainer,
                                selectedLabelColor = palette.onMintContainer
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("theme_mode_${mode.wireValue}")
                        )
                    }
                }
                Text(
                    text = "Pick a badge",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.inkSecondary
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    mintQuestAvatars.take(4).forEach { opt ->
                        val isSelected = selectedAvatar == opt.id
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) palette.mint else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedAvatar = opt.id }
                        ) {
                            AvatarBadge(avatarId = opt.id, size = 40.dp)
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.mintContainer
                ) {
                    Text(
                        text = "Friend Code: ${profile.friendCode}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.onMintContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, selectedAvatar) },
                enabled = name.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = palette.mint)
            ) {
                Text("Save", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = palette.inkSecondary)
            }
        }
    )
}

private data class QuadColor(val accent: Color, val deep: Color, val bg: Color, val onBg: Color)
