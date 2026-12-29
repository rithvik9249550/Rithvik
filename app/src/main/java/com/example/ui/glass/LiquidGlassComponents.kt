package com.example.ui.glass

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.LocalGlassLight
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.MetricLargeStyle
import com.example.ui.theme.SkyBlue

/**
 * Deep obsidian canvas layered with slowly breathing electric-blue & emerald ambient orbs
 * whose focal positions subtly shift with the gyroscope light vector.
 */
@Composable
fun ObsidianAmbientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = LocalGlassTokens.current
    val light = LocalGlassLight.current
    val infinite = rememberInfiniteTransition(label = "ambient_drift")
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.background)
            .drawBehind {
                val w = size.width
                val h = size.height
                val orbAlpha = if (tokens.isDark) 0.24f else 0.14f
                val blueCenter = Offset(
                    x = w * (0.18f + drift * 0.12f - light.x * 0.08f),
                    y = h * (0.12f + drift * 0.05f - light.y * 0.06f)
                )
                val emeraldCenter = Offset(
                    x = w * (0.86f - drift * 0.14f + light.x * 0.09f),
                    y = h * (0.34f + drift * 0.08f + light.y * 0.05f)
                )
                val deepCyanCenter = Offset(
                    x = w * (0.35f + drift * 0.1f + light.x * 0.06f),
                    y = h * (0.86f - drift * 0.06f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(ElectricBlue.copy(alpha = orbAlpha), Color.Transparent),
                        center = blueCenter,
                        radius = w * 0.85f
                    ),
                    center = blueCenter,
                    radius = w * 0.85f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(EmeraldGlow.copy(alpha = orbAlpha * 0.85f), Color.Transparent),
                        center = emeraldCenter,
                        radius = w * 0.78f
                    ),
                    center = emeraldCenter,
                    radius = w * 0.78f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(CyanGlow.copy(alpha = orbAlpha * 0.55f), Color.Transparent),
                        center = deepCyanCenter,
                        radius = w * 0.72f
                    ),
                    center = deepCyanCenter,
                    radius = w * 0.72f
                )
            },
        content = content
    )
}

/**
 * Multi-layer Obsidian Liquid Glass panel with:
 * - Translucent vertical sheen fill
 * - Gyroscope-driven diagonal specular highlight reflection
 * - Iridescent blue-to-emerald reflective hairline border
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    accentTint: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = LocalGlassTokens.current
    val light = LocalGlassLight.current
    val shape = RoundedCornerShape(cornerRadius)
    val clickableMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(color = tokens.accentCyan.copy(alpha = 0.25f)),
            onClick = onClick
        )
    } else Modifier

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        accentTint?.copy(alpha = if (tokens.isDark) 0.16f else 0.10f) ?: tokens.cardFillTop,
                        tokens.cardFillBottom
                    )
                )
            )
            .then(clickableMod)
            .drawWithContent {
                val radiusPx = cornerRadius.toPx()
                val lightCx = size.width * (0.5f + light.x * 0.55f)
                val lightCy = size.height * (0.28f + light.y * 0.45f)
                // Moving liquid specular reflection pool
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            tokens.specularWhite.copy(alpha = if (tokens.isDark) 0.15f else 0.45f),
                            tokens.accentCyan.copy(alpha = if (tokens.isDark) 0.05f else 0.06f),
                            Color.Transparent
                        ),
                        center = Offset(lightCx, lightCy),
                        radius = maxOf(size.width, size.height) * 0.78f
                    ),
                    cornerRadius = CornerRadius(radiusPx, radiusPx)
                )
                drawContent()
                // Top glossy rim highlight
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            tokens.specularWhite.copy(alpha = if (tokens.isDark) 0.26f else 0.7f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.36f
                    ),
                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                    style = Stroke(width = 1.dp.toPx())
                )
                // Iridescent gyroscope-shifted blue -> cyan -> emerald rim
                val rimStart = Offset(size.width * (0.1f - light.x * 0.35f), 0f)
                val rimEnd = Offset(size.width * (0.9f + light.x * 0.35f), size.height)
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            accentTint?.copy(alpha = 0.72f) ?: tokens.borderHighlightBlue,
                            tokens.borderSubtle,
                            tokens.borderHighlightGreen
                        ),
                        start = rimStart,
                        end = rimEnd
                    ),
                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                    style = Stroke(width = 1.15.dp.toPx())
                )
            }
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun GlassGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    testTag: String? = null
) {
    val light = LocalGlassLight.current
    val shape = RoundedCornerShape(18.dp)
    val tagMod = if (testTag != null) Modifier.testTag(testTag) else Modifier

    Box(
        modifier = modifier
            .then(tagMod)
            .height(52.dp)
            .clip(shape)
            .background(
                brush = if (enabled) {
                    Brush.linearGradient(
                        colors = listOf(ElectricBlue, SkyBlue, EmeraldGlow),
                        start = Offset(0f, 0f),
                        end = Offset(600f, 120f)
                    )
                } else {
                    Brush.linearGradient(listOf(Color(0xFF334155), Color(0xFF1E293B)))
                }
            )
            .clickable(enabled = enabled, onClick = onClick)
            .drawWithContent {
                drawContent()
                if (enabled) {
                    val sheenX = size.width * (0.5f + light.x * 0.45f)
                    drawRoundRect(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.34f), Color.Transparent),
                            center = Offset(sheenX, 0f),
                            radius = size.width * 0.55f
                        ),
                        cornerRadius = CornerRadius(18.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.38f),
                        cornerRadius = CornerRadius(18.dp.toPx()),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
            }
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                color = Color.White
            )
        }
    }
}

@Composable
fun GlassProgressRing(
    progress: Float,
    label: String,
    valueText: String,
    colors: List<Color>,
    modifier: Modifier = Modifier,
    ringSize: Dp = 78.dp,
    strokeWidth: Dp = 7.5.dp
) {
    val tokens = LocalGlassTokens.current
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = 0.85f),
        label = "ring_progress"
    )
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(ringSize),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = strokeWidth.toPx()
                val pad = stroke / 2f + 2f
                val arcSize = Size(size.width - pad * 2f, size.height - pad * 2f)
                val topLeft = Offset(pad, pad)
                drawArc(
                    color = if (tokens.isDark) Color.White.copy(alpha = 0.09f) else Color.Black.copy(alpha = 0.08f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                if (animatedProgress > 0.01f) {
                    // Subtle outer glow
                    drawArc(
                        color = colors.last().copy(alpha = 0.25f),
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke * 1.65f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(colors = colors + colors.first()),
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
            }
            Text(
                text = valueText,
                style = MetricLargeStyle.copy(fontSize = if (ringSize >= 86.dp) 18.sp else 14.sp),
                color = tokens.textPrimary
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = tokens.textSecondary
        )
    }
}

@Composable
fun GlassMacroBar(
    label: String,
    current: Float,
    target: Float,
    unit: String,
    gradientColors: List<Color>,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    val ratio = if (target > 0f) (current / target).coerceIn(0f, 1f) else 0f
    val animatedRatio by animateFloatAsState(
        targetValue = ratio,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "macro_bar"
    )
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = tokens.textPrimary)
            Text(
                text = "${current.toInt()} / ${target.toInt()} $unit",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = tokens.textSecondary
            )
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(CircleShape)
                .background(if (tokens.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.08f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedRatio)
                    .height(9.dp)
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(gradientColors))
            )
        }
    }
}

data class GlassNavItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val activeIcon: ImageVector
)

@Composable
fun FloatingGlassNavBar(
    items: List<GlassNavItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    val light = LocalGlassLight.current
    val shape = RoundedCornerShape(30.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(tokens.dockFill)
                .drawWithContent {
                    drawContent()
                    val rimStart = Offset(size.width * (0.05f - light.x * 0.35f), 0f)
                    val rimEnd = Offset(size.width * (0.95f + light.x * 0.35f), size.height)
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(tokens.borderHighlightBlue, tokens.borderSubtle, tokens.borderHighlightGreen),
                            start = rimStart,
                            end = rimEnd
                        ),
                        cornerRadius = CornerRadius(30.dp.toPx()),
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val selected = item.id == selectedId
                val bgTint by animateColorAsState(
                    targetValue = if (selected) tokens.accentBlue.copy(alpha = 0.24f) else Color.Transparent,
                    animationSpec = tween(220),
                    label = "nav_bg"
                )
                val iconTint by animateColorAsState(
                    targetValue = if (selected) tokens.accentCyan else tokens.textSecondary,
                    animationSpec = tween(220),
                    label = "nav_tint"
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("nav_tab_${item.id}")
                        .clip(RoundedCornerShape(24.dp))
                        .background(bgTint)
                        .clickable(onClick = { onSelect(item.id) }),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (selected) item.activeIcon else item.icon,
                        contentDescription = item.label,
                        tint = iconTint,
                        modifier = Modifier.size(21.dp)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = if (selected) tokens.textPrimary else tokens.textSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
