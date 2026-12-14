package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.PulsoEngine
import com.example.domain.PulsoThemeMode
import com.example.ui.state.ToastMessage
import com.example.ui.theme.PulsoThemeTokens
import com.example.ui.theme.TabularStyle
import kotlinx.coroutines.delay

@Composable
fun PulsoBrandMark(
    size: Dp = 32.dp,
    modifier: Modifier = Modifier,
) {
    val colors = PulsoThemeTokens.colors
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .background(colors.accent)
            .semantics { contentDescription = "Logo de PULSO" },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size * 0.66f)) {
            val w = this.size.width
            val h = this.size.height
            val path = Path().apply {
                moveTo(w * 0.05f, h * 0.54f)
                lineTo(w * 0.28f, h * 0.54f)
                lineTo(w * 0.42f, h * 0.16f)
                lineTo(w * 0.60f, h * 0.84f)
                lineTo(w * 0.74f, h * 0.54f)
                lineTo(w * 0.95f, h * 0.54f)
            }
            drawPath(
                path = path,
                color = colors.accentInk,
                style = Stroke(
                    width = size.toPx() * 0.09f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        }
    }
}

@Composable
fun PulsoCard(
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    borderColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = PulsoThemeTokens.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = containerColor ?: colors.panel,
        border = BorderStroke(1.dp, borderColor ?: colors.border),
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content,
        )
    }
}

@Composable
fun EyebrowLabel(
    text: String,
    modifier: Modifier = Modifier,
    color: Color? = null,
) {
    val colors = PulsoThemeTokens.colors
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = color ?: colors.subtle,
        letterSpacing = 1.15.sp,
        modifier = modifier,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
fun QuickThemeSegmentedControl(
    activeTheme: PulsoThemeMode,
    onSelect: (PulsoThemeMode) -> Unit,
    compact: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val colors = PulsoThemeTokens.colors
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(colors.panel2)
            .border(1.dp, colors.border, RoundedCornerShape(10.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PulsoThemeMode.entries.forEach { mode ->
            val selected = mode == activeTheme
            val icon = when (mode) {
                PulsoThemeMode.DARK -> Icons.Rounded.DarkMode
                PulsoThemeMode.LIGHT -> Icons.Rounded.LightMode
                PulsoThemeMode.ROSE -> Icons.Rounded.Favorite
            }
            val bg = if (selected) colors.panel else Color.Transparent
            val fg = when {
                selected && mode == PulsoThemeMode.ROSE -> colors.accent
                selected -> colors.text
                else -> colors.muted
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(7.dp))
                    .background(bg)
                    .clickable(role = Role.RadioButton) { onSelect(mode) }
                    .defaultMinSize(minWidth = if (compact) 38.dp else 48.dp, minHeight = 36.dp)
                    .padding(horizontal = if (compact) 8.dp else 10.dp, vertical = 6.dp)
                    .testTag("theme_${mode.id}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = "Tema ${mode.label}",
                    tint = fg,
                    modifier = Modifier.size(15.dp),
                )
                if (!compact) {
                    Text(
                        text = mode.shortLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (selected) colors.text else colors.muted,
                    )
                }
            }
        }
    }
}

@Composable
fun MonthYearNavigator(
    year: Int,
    month: Int,
    todayIso: String,
    onYearChange: (Int) -> Unit,
    onMonthChange: (Int) -> Unit,
    onGoToday: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PulsoThemeTokens.colors
    val scrollState = rememberScrollState()
    val todayMonthKey = todayIso.substring(0, 7)
    val todayDay = todayIso.substring(8, 10).toInt()
    val todayMonthIdx = todayIso.substring(5, 7).toInt() - 1

    LaunchedEffect(month) {
        val target = (month * 120).coerceAtLeast(0)
        scrollState.animateScrollTo(target)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.panel)
                    .border(1.dp, colors.border, RoundedCornerShape(10.dp)),
            ) {
                IconButton(
                    onClick = { onYearChange((year - 1).coerceAtLeast(PulsoEngine.MIN_YEAR)) },
                    enabled = year > PulsoEngine.MIN_YEAR,
                    modifier = Modifier.testTag("year_prev_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Año anterior",
                        tint = if (year > PulsoEngine.MIN_YEAR) colors.text2 else colors.subtle,
                    )
                }
                Text(
                    text = year.toString(),
                    style = MaterialTheme.typography.titleSmall.merge(TabularStyle),
                    color = colors.text,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                IconButton(
                    onClick = { onYearChange((year + 1).coerceAtMost(PulsoEngine.MAX_YEAR)) },
                    enabled = year < PulsoEngine.MAX_YEAR,
                    modifier = Modifier.testTag("year_next_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Año siguiente",
                        tint = if (year < PulsoEngine.MAX_YEAR) colors.text2 else colors.subtle,
                    )
                }
            }

            Surface(
                onClick = onGoToday,
                shape = RoundedCornerShape(10.dp),
                color = colors.panel,
                border = BorderStroke(1.dp, colors.borderStrong),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("today_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarToday,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = "Hoy, $todayDay ${PulsoEngine.MONTHS[todayMonthIdx].take(3).lowercase()}",
                        style = MaterialTheme.typography.labelLarge.merge(TabularStyle),
                        color = colors.text2,
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            PulsoEngine.MONTHS.forEachIndexed { index, monthName ->
                val active = index == month
                val isCurrentMonth = PulsoEngine.monthKey(year, index) == todayMonthKey
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) colors.panelActive else colors.panel)
                        .border(
                            width = 1.dp,
                            color = if (active) colors.accentBorder else colors.border,
                            shape = RoundedCornerShape(10.dp),
                        )
                        .clickable { onMonthChange(index) }
                        .defaultMinSize(minWidth = 56.dp, minHeight = 44.dp)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("month_tab_$index"),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = monthName.take(3),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) colors.accent else colors.muted,
                        )
                        if (isCurrentMonth && !active) {
                            Spacer(Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(colors.accent),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PulsoEmptyState(
    title: String,
    description: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = PulsoThemeTokens.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 28.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.accentSoft),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Eco,
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(24.dp),
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.text,
            textAlign = TextAlign.Center,
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.muted,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(6.dp))
            Surface(
                onClick = onAction,
                shape = RoundedCornerShape(10.dp),
                color = colors.panel2,
                border = BorderStroke(1.dp, colors.accentBorder),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.accent,
                    )
                }
            }
        }
    }
}

@Composable
fun PulsoToastBanner(
    toast: ToastMessage?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PulsoThemeTokens.colors
    LaunchedEffect(toast?.id) {
        if (toast != null) {
            delay(3400)
            onDismiss()
        }
    }
    AnimatedVisibility(
        visible = toast != null,
        enter = slideInVertically { it / 2 } + fadeIn(),
        exit = slideOutVertically { it / 2 } + fadeOut(),
        modifier = modifier,
    ) {
        if (toast != null) {
            val bg = if (toast.isError) colors.toastErrBg else colors.toastBg
            val fg = if (toast.isError) colors.toastErrText else colors.toastText
            val brd = if (toast.isError) colors.toastErrBorder else colors.toastBorder
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = bg,
                border = BorderStroke(1.dp, brd),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .clickable { onDismiss() },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = if (toast.isError) Icons.Rounded.Info else Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = fg,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = toast.text,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = fg,
                    )
                }
            }
        }
    }
}

@Composable
fun SectionDotBadge(
    color: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val colors = PulsoThemeTokens.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(color),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted,
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.merge(TabularStyle),
            color = colors.text,
        )
    }
}

@Composable
fun CounterBadge(
    text: String,
    modifier: Modifier = Modifier,
) {
    val colors = PulsoThemeTokens.colors
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(colors.panel2)
            .border(1.dp, colors.borderStrong, RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.merge(TabularStyle),
            color = colors.text2,
        )
    }
}

@Composable
fun pulsoTextFieldColors(): TextFieldColors {
    val colors = PulsoThemeTokens.colors
    return OutlinedTextFieldDefaults.colors(
        focusedContainerColor = colors.inputBg,
        unfocusedContainerColor = colors.inputBg,
        focusedBorderColor = colors.accent,
        unfocusedBorderColor = colors.borderStrong,
        errorBorderColor = colors.danger,
        focusedTextColor = colors.text,
        unfocusedTextColor = colors.text,
        focusedLabelColor = colors.accent,
        unfocusedLabelColor = colors.muted,
        focusedPlaceholderColor = colors.subtle,
        unfocusedPlaceholderColor = colors.subtle,
        cursorColor = colors.accent,
    )
}

