package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.QuestionFormat
import com.example.ui.components.TactileButton
import com.example.ui.components.TactileCard
import com.example.ui.theme.MintPalette
import com.example.viewmodel.ActiveSessionState

@Composable
fun LessonSessionScreen(
    state: ActiveSessionState,
    onExit: () -> Unit,
    onAdvanceConcept: () -> Unit,
    onSelectOption: (Int) -> Unit,
    onCheckAnswer: () -> Unit,
    onNextOrFinish: () -> Unit
) {
    val palette = MintPalette
    BackHandler { onExit() }

    if (state.isComplete) {
        SessionCompleteView(state = state, onDone = onExit)
        return
    }

    val totalSteps = (state.lesson.conceptCards.size + state.lesson.questions.size).coerceAtLeast(1)
    val progress by animateFloatAsState(
        targetValue = (state.currentStep + 1).toFloat() / totalSteps.toFloat(),
        animationSpec = spring(),
        label = "lessonProgress"
    )
    val isConceptStep = state.currentStep < state.lesson.conceptCards.size

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas)
            .safeDrawingPadding()
            .navigationBarsPadding()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp)
                .padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            IconButton(
                onClick = onExit,
                modifier = Modifier.testTag("lesson_close_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close lesson",
                    tint = palette.inkSecondary
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                color = if (state.isDailyQuiz) palette.amber else palette.mint,
                trackColor = palette.mutedSurface,
                modifier = Modifier
                    .weight(1f)
                    .height(10.dp)
                    .clip(RoundedCornerShape(999.dp))
            )
            Spacer(Modifier.width(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = "Hearts remaining",
                    tint = palette.coral,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = state.heartsRemaining.toString(),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = palette.coral
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 620.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            if (isConceptStep) {
                val card = state.lesson.conceptCards[state.currentStep]
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = palette.skyContainer
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = palette.onSkyContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "KEY CONCEPT",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.onSkyContainer
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = card.title,
                    style = MaterialTheme.typography.displaySmall,
                    color = palette.inkPrimary
                )
                Spacer(Modifier.height(16.dp))
                TactileCard(
                    cornerRadius = 22.dp,
                    lipHeight = 3.dp,
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Text(
                        text = card.body,
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.inkPrimary
                    )
                    Spacer(Modifier.height(18.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = palette.mintContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = palette.onMintContainer,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = card.takeaway,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.onMintContainer
                            )
                        }
                    }
                }
            } else {
                val qIndex = state.currentStep - state.lesson.conceptCards.size
                val question = state.lesson.questions[qIndex]
                val badgeLabel = question.contextBadge ?: when (question.format) {
                    QuestionFormat.TRUE_FALSE -> "TRUE OR FALSE"
                    QuestionFormat.SCENARIO_ACTION -> "REAL SCENARIO"
                    QuestionFormat.MULTIPLE_CHOICE -> if (state.isDailyQuiz) "DAILY QUIZ" else "CHECK YOUR KNOWLEDGE"
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (state.isDailyQuiz) palette.amberContainer else palette.skyContainer
                ) {
                    Text(
                        text = badgeLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.isDailyQuiz) palette.onAmberContainer else palette.onSkyContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = question.prompt,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = palette.inkPrimary
                )
                Spacer(Modifier.height(20.dp))

                question.options.forEachIndexed { idx, option ->
                    val isSelected = state.selectedOption == idx
                    val isCorrectOption = idx == question.correctIndex
                    val (bg, border, lip, textCol) = when {
                        state.answerChecked && isCorrectOption ->
                            Quad(palette.mintContainer, palette.mint, palette.mintDeep, palette.onMintContainer)
                        state.answerChecked && isSelected && !isCorrectOption ->
                            Quad(palette.coralContainer, palette.coral, palette.coralDeep, palette.onCoralContainer)
                        isSelected ->
                            Quad(palette.skyContainer, palette.sky, palette.skyDeep, palette.onSkyContainer)
                        else ->
                            Quad(palette.card, palette.cardBorder, palette.cardBorder, palette.inkPrimary)
                    }
                    TactileCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .testTag("quiz_option_$idx"),
                        containerColor = bg,
                        borderColor = border,
                        lipColor = lip,
                        cornerRadius = 18.dp,
                        lipHeight = 3.dp,
                        onClick = if (!state.answerChecked) ({ onSelectOption(idx) }) else null,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 15.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = textCol,
                                modifier = Modifier.weight(1f)
                            )
                            if (state.answerChecked && isCorrectOption) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Correct answer",
                                    tint = palette.mint,
                                    modifier = Modifier.size(22.dp)
                                )
                            } else if (state.answerChecked && isSelected && !isCorrectOption) {
                                Icon(
                                    imageVector = Icons.Rounded.Cancel,
                                    contentDescription = "Incorrect answer",
                                    tint = palette.coral,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        val isAnswerPhase = !isConceptStep && state.answerChecked
        val qIndex = (state.currentStep - state.lesson.conceptCards.size).coerceAtLeast(0)
        val explanation = if (!isConceptStep) state.lesson.questions.getOrNull(qIndex)?.explanation.orEmpty() else ""

        AnimatedVisibility(
            visible = isAnswerPhase,
            enter = fadeIn() + slideInVertically { it / 2 }
        ) {
            Surface(
                color = if (state.isCorrect) palette.mintContainer else palette.coralContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 620.dp)
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (state.isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = if (state.isCorrect) palette.onMintContainer else palette.onCoralContainer,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (state.isCorrect) "Nice call!" else "Good learning moment",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (state.isCorrect) palette.onMintContainer else palette.onCoralContainer
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = explanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (state.isCorrect) palette.onMintContainer else palette.onCoralContainer
                    )
                    Spacer(Modifier.height(14.dp))
                    TactileButton(
                        text = if (state.isSaving) "Saving..." else "Continue",
                        onClick = onNextOrFinish,
                        enabled = !state.isSaving,
                        containerColor = if (state.isCorrect) palette.mint else palette.coral,
                        lipColor = if (state.isCorrect) palette.mintDeep else palette.coralDeep,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lesson_continue_button")
                    )
                }
            }
        }

        if (!isAnswerPhase) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                if (isConceptStep) {
                    TactileButton(
                        text = "Got it — Next",
                        onClick = onAdvanceConcept,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("concept_next_button")
                    )
                } else {
                    TactileButton(
                        text = "Check Answer",
                        onClick = onCheckAnswer,
                        enabled = state.selectedOption != null,
                        containerColor = if (state.isDailyQuiz) palette.amber else palette.mint,
                        lipColor = if (state.isDailyQuiz) palette.amberDeep else palette.mintDeep,
                        contentColor = if (state.isDailyQuiz) Color(0xFF0F172A) else Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("check_answer_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun SessionCompleteView(
    state: ActiveSessionState,
    onDone: () -> Unit
) {
    val palette = MintPalette
    val totalQ = state.lesson.questions.size.coerceAtLeast(1)
    val perfect = state.correctCount == totalQ
    val earnedXp = state.lesson.xpReward + if (perfect) 10L else 0L

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas)
            .safeDrawingPadding()
            .padding(24.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(104.dp)
                .clip(CircleShape)
                .background(palette.amberContainer)
        ) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = "Session complete trophy",
                tint = palette.amber,
                modifier = Modifier.size(60.dp)
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = if (perfect) "Flawless Quest!" else "Lesson Complete!",
            style = MaterialTheme.typography.displaySmall,
            color = palette.inkPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "${state.correctCount}/$totalQ questions right in ${state.lesson.title}",
            style = MaterialTheme.typography.bodyLarge,
            color = palette.inkSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
        ) {
            TactileCard(
                modifier = Modifier.weight(1f),
                containerColor = palette.skyContainer,
                borderColor = palette.sky.copy(alpha = 0.4f),
                lipColor = palette.sky.copy(alpha = 0.5f),
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = palette.onSkyContainer, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "+$earnedXp XP",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.onSkyContainer
                    )
                    Text(
                        text = if (perfect) "Includes +10 bonus" else "Earned today",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.onSkyContainer
                    )
                }
            }
            TactileCard(
                modifier = Modifier.weight(1f),
                containerColor = palette.amberContainer,
                borderColor = palette.amber.copy(alpha = 0.4f),
                lipColor = palette.amber.copy(alpha = 0.5f),
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = palette.amber, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${state.updatedStreak ?: 1} day",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.onAmberContainer
                    )
                    Text(
                        text = "Streak alive",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.onAmberContainer
                    )
                }
            }
        }

        Spacer(Modifier.height(32.dp))
        TactileButton(
            text = "Back to Learn Path",
            onClick = onDone,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .testTag("session_done_button")
        )
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
