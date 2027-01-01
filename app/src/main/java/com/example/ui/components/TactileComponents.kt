package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.FlutterDash
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.MintPalette

/**
 * Clean elevated MintQuest card with subtle tactile bottom lip that adapts smoothly to light & dark mode.
 */
@Composable
fun TactileCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MintPalette.card,
    borderColor: Color = MintPalette.cardBorder,
    lipColor: Color = MintPalette.cardBorder,
    cornerRadius: Dp = 20.dp,
    lipHeight: Dp = 3.dp,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val animatedLip by animateDpAsState(
        targetValue = if (pressed && onClick != null) 1.dp else lipHeight,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "cardLip"
    )
    val topOffset by animateDpAsState(
        targetValue = if (pressed && onClick != null) lipHeight - 1.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "cardOffset"
    )

    Box(
        modifier = modifier
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            )
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = lipHeight)
                .clip(shape)
                .background(lipColor)
        )
        Surface(
            shape = shape,
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = topOffset, bottom = animatedLip)
        ) {
            Column(
                modifier = Modifier.padding(contentPadding),
                content = content
            )
        }
    }
}

/**
 * Tactile action button with gentle press-down spring motion.
 */
@Composable
fun TactileButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MintPalette.mint,
    lipColor: Color = MintPalette.mintDeep,
    contentColor: Color = Color.White,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    height: Dp = 54.dp
) {
    val palette = MintPalette
    val shape = RoundedCornerShape(16.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val lipHeight = 3.dp
    val effectiveContainer = if (enabled) containerColor else if (palette.isDark) Color(0xFF334155) else Color(0xFFCBD5E1)
    val effectiveLip = if (enabled) lipColor else if (palette.isDark) Color(0xFF1E293B) else Color(0xFF94A3B8)
    val effectiveContent = if (enabled) contentColor else if (palette.isDark) Color(0xFF94A3B8) else Color(0xFF475569)
    val pressShift by animateDpAsState(
        targetValue = if (pressed && enabled) lipHeight else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "btnShift"
    )

    Box(
        modifier = modifier
            .height(height + lipHeight)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = lipHeight)
                .clip(shape)
                .background(effectiveLip)
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .padding(top = pressShift)
                .clip(shape)
                .background(effectiveContainer)
                .padding(horizontal = 20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = effectiveContent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = effectiveContent,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun StatPill(
    icon: ImageVector,
    value: String,
    tint: Color,
    backgroundColor: Color,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.30f)),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum"
                ),
                color = MintPalette.inkPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun DeltaBadge(
    text: String,
    isPositive: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = MintPalette
    val bg = if (isPositive) palette.mintContainer else palette.coralContainer
    val fg = if (isPositive) palette.onMintContainer else palette.onCoralContainer
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bg,
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                fontFeatureSettings = "tnum"
            ),
            color = fg,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            maxLines = 1
        )
    }
}

@Composable
fun PriceLineChart(
    points: List<Double>,
    lineColor: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 2.5.dp,
    showFill: Boolean = true
) {
    Canvas(modifier = modifier) {
        if (points.size < 2 || size.width <= 0f || size.height <= 0f) return@Canvas
        val minVal = points.minOrNull() ?: 0.0
        val maxVal = points.maxOrNull() ?: 1.0
        val span = (maxVal - minVal).takeIf { it > 0.00001 } ?: 1.0
        val padY = size.height * 0.1f
        val drawH = size.height - padY * 2f

        val linePath = Path()
        val fillPath = Path()

        points.forEachIndexed { idx, value ->
            val x = (idx.toFloat() / (points.size - 1).toFloat()) * size.width
            val norm = ((value - minVal) / span).toFloat()
            val y = padY + drawH * (1f - norm)
            if (idx == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, size.height)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(size.width, size.height)
        fillPath.close()

        if (showFill) {
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.28f), lineColor.copy(alpha = 0.0f))
                )
            )
        }
        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(
                width = strokeWidth.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
        val lastNorm = (((points.last() - minVal) / span).toFloat())
        val lastY = padY + drawH * (1f - lastNorm)
        drawCircle(
            color = lineColor,
            radius = strokeWidth.toPx() * 1.45f,
            center = Offset(size.width - strokeWidth.toPx(), lastY)
        )
    }
}

@Composable
fun AllocationBar(
    cashUsd: Double,
    stockUsd: Double,
    etfUsd: Double,
    cryptoUsd: Double,
    modifier: Modifier = Modifier
) {
    val palette = MintPalette
    val total = (cashUsd + stockUsd + etfUsd + cryptoUsd).coerceAtLeast(1.0)
    val segments = listOf(
        Triple("Cash", cashUsd / total, Color(0xFF94A3B8)),
        Triple("Stocks", stockUsd / total, palette.sky),
        Triple("ETFs", etfUsd / total, palette.mint),
        Triple("Crypto", cryptoUsd / total, palette.violet)
    )
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(palette.mutedSurface)
        ) {
            segments.forEach { (_, ratio, color) ->
                if (ratio > 0.005) {
                    Box(
                        modifier = Modifier
                            .weight(ratio.toFloat())
                            .fillMaxSize()
                            .background(color)
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            segments.forEach { (label, ratio, color) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "$label ${(ratio * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = palette.inkSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

data class AvatarOption(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val bgLight: Color,
    val fgLight: Color
)

val mintQuestAvatars: List<AvatarOption> = listOf(
    AvatarOption("bird_sky", "Blue Jay", Icons.Rounded.FlutterDash, Color(0xFFE0F2FE), Color(0xFF0369A1)),
    AvatarOption("coin_gold", "Gold Coin", Icons.Rounded.MonetizationOn, Color(0xFFFEF3C7), Color(0xFFB45309)),
    AvatarOption("rocket_teal", "Finch Jet", Icons.Rounded.RocketLaunch, Color(0xFFCCFBF1), Color(0xFF0F766E)),
    AvatarOption("gem_violet", "Diamond", Icons.Rounded.Diamond, Color(0xFFEDE9FE), Color(0xFF5B21B6)),
    AvatarOption("shield_safe", "Shield", Icons.Rounded.Shield, Color(0xFFCCFBF1), Color(0xFF0369A1)),
    AvatarOption("chart_pro", "Trend", Icons.Rounded.AutoGraph, Color(0xFFFEF3C7), Color(0xFF0F766E))
)

@Composable
fun AvatarBadge(
    avatarId: String,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val palette = MintPalette
    val option = mintQuestAvatars.firstOrNull { it.id == avatarId } ?: mintQuestAvatars.first()
    val bg = if (palette.isDark) option.fgLight.copy(alpha = 0.25f) else option.bgLight
    val fg = if (palette.isDark) option.bgLight else option.fgLight
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bg)
            .border(1.5.dp, fg.copy(alpha = 0.35f), CircleShape)
    ) {
        Icon(
            imageVector = option.icon,
            contentDescription = option.label,
            tint = fg,
            modifier = Modifier.size(size * 0.56f)
        )
    }
}

@Composable
fun StreakFlameIcon(
    isActive: Boolean,
    size: Dp = 20.dp
) {
    val palette = MintPalette
    Icon(
        imageVector = Icons.Rounded.LocalFireDepartment,
        contentDescription = if (isActive) "Active streak" else "Start a streak",
        tint = if (isActive) palette.amber else palette.inkSecondary.copy(alpha = 0.4f),
        modifier = Modifier.size(size)
    )
}
