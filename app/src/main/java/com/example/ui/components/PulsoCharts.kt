package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.DailyStat
import com.example.domain.PulsoEngine
import com.example.ui.theme.PulsoThemeTokens
import com.example.ui.theme.TabularStyle
import kotlin.math.max

@Composable
fun PulsoProgressBar(
    percent: Double,
    color: Color,
    height: Dp = 6.dp,
    modifier: Modifier = Modifier,
) {
    val colors = PulsoThemeTokens.colors
    val targetFraction = (percent / 100.0).toFloat().coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(stiffness = 380f),
        label = "progress_bar",
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(99.dp))
            .background(colors.trackBg),
    ) {
        if (animatedFraction > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedFraction)
                    .clip(RoundedCornerShape(99.dp))
                    .background(color),
            )
        }
    }
}

@Composable
fun DonutRing(
    percent: Double,
    label: String,
    color: Color,
    size: Dp = 148.dp,
    strokeWidth: Dp = 11.dp,
    modifier: Modifier = Modifier,
) {
    val colors = PulsoThemeTokens.colors
    val clamped = percent.coerceIn(0.0, 100.0)
    val animatedSweep by animateFloatAsState(
        targetValue = (clamped * 3.6).toFloat(),
        animationSpec = spring(stiffness = 300f),
        label = "donut_sweep",
    )
    val formatted = PulsoEngine.formatPercent(clamped)

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "$label: $formatted" },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = colors.trackBg,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx),
            )
            if (animatedSweep > 0.5f) {
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = animatedSweep,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = formatted,
                style = MaterialTheme.typography.headlineSmall.merge(TabularStyle),
                fontWeight = FontWeight.Bold,
                fontSize = if (size >= 140.dp) 24.sp else 20.sp,
                color = colors.text,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
            )
        }
    }
}

@Composable
fun MiniChecksStrip(
    percent: Double,
    modifier: Modifier = Modifier,
) {
    val colors = PulsoThemeTokens.colors
    val filledCount = ((percent / 100.0) * 16.0)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        for (i in 0 until 16) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(99.dp))
                    .background(if (filledCount > i) colors.accentPeach else colors.trackBg),
            )
        }
    }
}

@Composable
fun CategorySegmentBar(
    segments: List<Pair<Color, Int>>,
    modifier: Modifier = Modifier,
) {
    val colors = PulsoThemeTokens.colors
    val active = segments.filter { it.second > 0 }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        if (active.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(99.dp))
                    .background(colors.trackBg),
            )
        } else {
            active.forEach { (color, minutes) ->
                Box(
                    modifier = Modifier
                        .weight(minutes.toFloat())
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(99.dp))
                        .background(color),
                )
            }
        }
    }
}

@Composable
fun ConsistencyCurveCanvas(
    daily: List<DailyStat>,
    modifier: Modifier = Modifier,
) {
    val colors = PulsoThemeTokens.colors
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp),
    ) {
        val w = size.width
        val h = size.height
        if (daily.isEmpty() || w <= 0f || h <= 0f) return@Canvas

        // Horizontal subtle grid lines
        val gridRows = 3
        for (r in 1..gridRows) {
            val y = h * (r.toFloat() / (gridRows + 1))
            drawLine(
                color = colors.borderSubtle,
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1.dp.toPx(),
            )
        }

        val count = daily.size
        val points = daily.mapIndexed { idx, stat ->
            val x = ((idx + 0.5f) / count) * w
            val y = h - 8.dp.toPx() - ((stat.percent.toFloat().coerceIn(0f, 100f) / 100f) * (h - 16.dp.toPx()))
            Offset(x, y)
        }

        val linePath = Path().apply {
            points.forEachIndexed { idx, pt ->
                if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
            }
        }
        val fillPath = Path().apply {
            addPath(linePath)
            lineTo(points.last().x, h)
            lineTo(points.first().x, h)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    colors.accent.copy(alpha = 0.28f),
                    colors.accent.copy(alpha = 0.02f),
                ),
            ),
        )
        drawPath(
            path = linePath,
            color = colors.accent,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}

@Composable
fun WeeklyLearningBars(
    weeklyMinutes: List<Int>,
    modifier: Modifier = Modifier,
) {
    val colors = PulsoThemeTokens.colors
    val maxVal = max(165, weeklyMinutes.maxOrNull() ?: 0)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(148.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom,
    ) {
        weeklyMinutes.forEachIndexed { index, mins ->
            val fraction = (mins.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
            val barColor = colors.weekColor(index)
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = PulsoEngine.formatNumber(mins),
                    style = MaterialTheme.typography.labelMedium.merge(TabularStyle),
                    color = colors.text2,
                )
                Text(
                    text = "min",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.subtle,
                    letterSpacing = 0.sp,
                )
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .width(34.dp)
                        .height(82.dp)
                        .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp))
                        .background(colors.trackBg),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(fraction.coerceAtLeast(if (mins > 0) 0.05f else 0.02f))
                            .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                            .background(if (mins > 0) barColor else barColor.copy(alpha = 0.22f)),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "S${index + 1}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.muted,
                )
            }
        }
    }
}
