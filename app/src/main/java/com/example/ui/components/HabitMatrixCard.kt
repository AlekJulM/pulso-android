package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.Habit
import com.example.domain.MonthRecord
import com.example.domain.MonthStats
import com.example.domain.PulsoEngine
import com.example.ui.theme.PulsoThemeTokens
import com.example.ui.theme.TabularStyle
import kotlin.math.ceil
import kotlin.math.min
import kotlin.math.roundToInt

private val LeftColWidth = 148.dp
private val DayCellWidth = 40.dp
private val ProgressColWidth = 96.dp
private val HabitRowHeight = 52.dp

@Composable
fun HabitMatrixCard(
    year: Int,
    month: Int,
    selectedDay: Int,
    scrollToDayTrigger: Int,
    stepGoal: Int,
    record: MonthRecord,
    stats: MonthStats,
    groupFilter: String,
    onSelectGroup: (String) -> Unit,
    onSelectDay: (Int) -> Unit,
    onToggleCheck: (Habit, Int) -> Unit,
    onAddHabit: () -> Unit,
    onEditHabit: (Habit) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PulsoThemeTokens.colors
    val horizontalScroll = rememberScrollState()
    val density = LocalDensity.current

    val filteredHabits = remember(stats.habits, groupFilter) {
        stats.habits.filter {
            groupFilter == "Todos" || it.habit.group == groupFilter
        }
    }
    val badgeText = if (groupFilter == "Todos") {
        "${stats.habits.size}"
    } else {
        "${filteredHabits.size}/${stats.habits.size}"
    }
    val totalDays = stats.daily.size
    val numWeeks = ceil(totalDays / 7.0).toInt()

    // Bring selected day into view when month changes or user taps "Hoy"
    LaunchedEffect(year, month, scrollToDayTrigger) {
        val targetPx = with(density) { ((selectedDay - 3).coerceAtLeast(0) * DayCellWidth.toPx()).roundToInt() }
        if (scrollToDayTrigger > 0) {
            horizontalScroll.animateScrollTo(targetPx)
        } else {
            horizontalScroll.scrollTo(targetPx)
        }
    }

    PulsoCard(
        modifier = modifier,
        contentPadding = PaddingValues(0.dp),
    ) {
        // Card Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Tu mapa de hábitos",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.text,
                        )
                        CounterBadge(text = badgeText)
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Desliza los días horizontalmente · toca un hábito para editarlo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    onClick = onAddHabit,
                    shape = RoundedCornerShape(9.dp),
                    color = colors.panel2,
                    border = BorderStroke(1.dp, colors.accentBorder),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("add_habit_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Nuevo",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.accent,
                        )
                    }
                }
            }

            // Category filter pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                (listOf("Todos") + PulsoEngine.HABIT_GROUPS).forEach { grp ->
                    val selected = grp == groupFilter
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) colors.panelActive else colors.panel2)
                            .border(
                                width = 1.dp,
                                color = if (selected) colors.accentBorder else colors.border,
                                shape = RoundedCornerShape(8.dp),
                            )
                            .clickable { onSelectGroup(grp) }
                            .defaultMinSize(minHeight = 36.dp)
                            .padding(horizontal = 11.dp, vertical = 7.dp)
                            .testTag("habit_filter_$grp"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = grp,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) colors.accent else colors.muted,
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = colors.border)

        // Split-Pane Interactive Matrix: Pinned Left Column + Horizontally Scrollable Days Grid
        if (filteredHabits.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 28.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (stats.habits.isEmpty()) {
                        "Aún no tienes hábitos. Toca «Nuevo» para crear el primero."
                    } else {
                        "No hay hábitos en esta categoría."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
        Row(modifier = Modifier.fillMaxWidth()) {
            // LEFT FIXED COLUMN (with full-height right border via drawBehind)
            Column(
                modifier = Modifier
                    .width(LeftColWidth)
                    .background(colors.panel)
                    .drawBehind {
                        val stroke = 1.dp.toPx()
                        drawLine(
                            color = colors.border,
                            start = Offset(size.width - stroke / 2f, 0f),
                            end = Offset(size.width - stroke / 2f, size.height),
                            strokeWidth = stroke,
                        )
                    },
            ) {
                // Daily Rhythm label
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(86.dp)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ShowChart,
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "Ritmo diario",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.text2,
                            )
                        }
                        Text(
                            text = "% cumplidos",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.subtle,
                            letterSpacing = 0.sp,
                        )
                    }
                }
                HorizontalDivider(color = colors.borderSubtle)

                // Weeks header label
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(26.dp)
                        .background(colors.matrixHeadBg)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = "HÁBITO",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.muted,
                    )
                }

                // Month/Year label
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(colors.matrixHeadBg)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = "${PulsoEngine.MONTHS[month].uppercase()} $year",
                        style = MaterialTheme.typography.labelMedium.merge(TabularStyle),
                        color = colors.text2,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                HorizontalDivider(color = colors.borderStrong)

                // Habit labels
                filteredHabits.forEach { stat ->
                    val h = stat.habit
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(HabitRowHeight)
                            .clickable { onEditHabit(h) }
                            .padding(horizontal = 10.dp)
                            .testTag("habit_edit_${h.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Text(text = h.emoji, fontSize = 15.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = h.name,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = colors.text2,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = PulsoEngine.habitFrequencyLabel(h.days),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.subtle,
                                letterSpacing = 0.sp,
                                maxLines = 1,
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Editar ${h.name}",
                            tint = colors.subtle.copy(alpha = 0.7f),
                            modifier = Modifier.size(13.dp),
                        )
                    }
                    HorizontalDivider(color = colors.borderSubtle)
                }

                // Completed count label
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                        .background(colors.matrixHeadBg)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(colors.accent),
                    )
                    Text(
                        text = "Completados",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.muted,
                        letterSpacing = 0.sp,
                    )
                }
                HorizontalDivider(color = colors.borderSubtle)

                // Pending count label
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                        .background(colors.matrixHeadBg)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(colors.grayDot),
                    )
                    Text(
                        text = "Por completar",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.muted,
                        letterSpacing = 0.sp,
                    )
                }
                HorizontalDivider(color = colors.borderSubtle)

                // Consistency curve label
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .background(colors.panel2)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Column {
                        Text(
                            text = "Consistencia",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.text2,
                        )
                        Text(
                            text = PulsoEngine.formatPercent(stats.percent),
                            style = MaterialTheme.typography.labelMedium.merge(TabularStyle),
                            color = colors.accent,
                        )
                    }
                }
            }

            // RIGHT SCROLLABLE GRID
            val gridTotalWidth = DayCellWidth * totalDays + ProgressColWidth
            Column(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(horizontalScroll),
            ) {
                Column(modifier = Modifier.width(gridTotalWidth)) {
                    // 1. Daily rhythm vertical bars row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(86.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        stats.daily.forEach { d ->
                            val weekIdx = (d.day - 1) / 7
                            val barColor = colors.weekColor(weekIdx)
                            val isSelected = d.day == selectedDay
                            Column(
                                modifier = Modifier
                                    .width(DayCellWidth)
                                    .fillMaxHeight()
                                    .background(if (isSelected) colors.matrixSelBg else Color.Transparent)
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                            ) {
                                Text(
                                    text = "${d.percent.roundToInt()}%",
                                    style = MaterialTheme.typography.labelSmall.merge(TabularStyle),
                                    fontSize = 9.5.sp,
                                    letterSpacing = 0.sp,
                                    color = if (d.percent > 0) colors.text2 else colors.subtle,
                                    maxLines = 1,
                                )
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(12.dp)
                                        .height(46.dp)
                                        .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                        .background(colors.borderSubtle),
                                    contentAlignment = Alignment.BottomCenter,
                                ) {
                                    val barFraction = (d.percent.toFloat() / 100f).coerceIn(0.05f, 1f)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .fillMaxHeight(barFraction)
                                            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                            .background(if (d.percent > 0) barColor else barColor.copy(alpha = 0.2f)),
                                    )
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .width(ProgressColWidth)
                                .fillMaxHeight()
                                .background(colors.panel),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "META\nmensual",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.muted,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                    HorizontalDivider(color = colors.borderSubtle)

                    // 2. Week headers row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp),
                    ) {
                        for (w in 0 until numWeeks) {
                            val span = min(7, totalDays - w * 7)
                            val weekColor = colors.weekColor(w)
                            val label = if (span <= 2) "S${w + 1}" else "SEMANA ${w + 1}"
                            Column(
                                modifier = Modifier
                                    .width(DayCellWidth * span)
                                    .fillMaxHeight()
                                    .background(weekColor.copy(alpha = 0.12f)),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(2.dp)
                                        .background(weekColor),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = weekColor,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .width(ProgressColWidth)
                                .fillMaxHeight()
                                .background(colors.matrixHeadBg),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "PROGRESO",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.muted,
                            )
                        }
                    }

                    // 3. Selectable Day Headings Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    ) {
                        stats.daily.forEach { d ->
                            val wd = PulsoEngine.weekday(year, month, d.day)
                            val isWeekend = wd == 0 || wd == 6
                            val isSelected = d.day == selectedDay
                            val bg = when {
                                isSelected -> colors.matrixDaySelBg
                                isWeekend -> colors.matrixHeadBg
                                else -> colors.panel
                            }
                            Column(
                                modifier = Modifier
                                    .width(DayCellWidth)
                                    .fillMaxHeight()
                                    .background(bg)
                                    .clickable { onSelectDay(d.day) }
                                    .semantics {
                                        contentDescription = "Seleccionar ${PulsoEngine.WEEKDAY_NAMES[wd]} ${d.day} de ${PulsoEngine.MONTHS[month]}"
                                    }
                                    .testTag("day_header_${d.day}"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    text = PulsoEngine.WEEKDAY_SHORT[wd],
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.sp,
                                    color = if (isSelected) colors.matrixDaySelText else colors.subtle,
                                )
                                Text(
                                    text = d.day.toString().padStart(2, '0'),
                                    style = MaterialTheme.typography.labelMedium.merge(TabularStyle),
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) colors.matrixDaySelText else colors.text2,
                                )
                                if (isSelected) {
                                    Spacer(Modifier.height(2.dp))
                                    Box(
                                        modifier = Modifier
                                            .width(20.dp)
                                            .height(2.dp)
                                            .background(colors.accent),
                                    )
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .width(ProgressColWidth)
                                .fillMaxHeight()
                                .background(colors.matrixHeadBg),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "HECHO / META",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.5.sp,
                                color = colors.text2,
                            )
                        }
                    }
                    HorizontalDivider(color = colors.borderStrong)

                    // 4. Habit Checkboxes Rows
                    filteredHabits.forEach { stat ->
                        val habit = stat.habit
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(HabitRowHeight),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            stats.daily.forEach { d ->
                                val weekIdx = (d.day - 1) / 7
                                val weekColor = colors.weekColor(weekIdx)
                                val isAltWeek = weekIdx % 2 == 1
                                val isSelected = d.day == selectedDay
                                val cellBg = when {
                                    isSelected -> colors.matrixSelBg
                                    isAltWeek -> colors.matrixAltBg
                                    else -> colors.panel
                                }
                                val scheduled = PulsoEngine.isScheduled(habit, year, month, d.day)
                                val checked = scheduled && PulsoEngine.isChecked(habit, record, d.day, stepGoal)

                                Box(
                                    modifier = Modifier
                                        .width(DayCellWidth)
                                        .fillMaxHeight()
                                        .background(cellBg)
                                        .then(
                                            if (scheduled) {
                                                Modifier
                                                    .toggleable(
                                                        value = checked,
                                                        role = Role.Checkbox,
                                                        onValueChange = { onToggleCheck(habit, d.day) },
                                                    )
                                                    .semantics {
                                                        contentDescription = "${habit.name}, día ${d.day}, ${if (checked) "completado" else "pendiente"}"
                                                    }
                                                    .testTag("check_${habit.id}_${d.day}")
                                            } else {
                                                Modifier
                                            },
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (scheduled) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (checked) weekColor else colors.inputBg)
                                                .border(
                                                    width = 1.5.dp,
                                                    color = if (checked) weekColor else colors.borderStrong,
                                                    shape = RoundedCornerShape(6.dp),
                                                ),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            if (checked) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = colors.accentInk,
                                                    modifier = Modifier.size(14.dp),
                                                )
                                            }
                                        }
                                    } else {
                                        Text(
                                            text = "·",
                                            color = colors.restMark,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }

                            // End-of-row habit progress
                            Row(
                                modifier = Modifier
                                    .width(ProgressColWidth)
                                    .fillMaxHeight()
                                    .background(colors.panel)
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                PulsoProgressBar(
                                    percent = stat.percent,
                                    color = colors.accent,
                                    height = 5.dp,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "${stat.done}/${stat.total}",
                                    style = MaterialTheme.typography.labelSmall.merge(TabularStyle),
                                    letterSpacing = 0.sp,
                                    color = colors.text2,
                                )
                            }
                        }
                        HorizontalDivider(color = colors.borderSubtle)
                    }

                    // 5. Daily Completed Count Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(30.dp)
                            .background(colors.matrixAltBg),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        stats.daily.forEach { d ->
                            Box(
                                modifier = Modifier
                                    .width(DayCellWidth)
                                    .fillMaxHeight(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = d.done.toString(),
                                    style = MaterialTheme.typography.labelSmall.merge(TabularStyle),
                                    letterSpacing = 0.sp,
                                    fontWeight = if (d.done > 0) FontWeight.Bold else FontWeight.Normal,
                                    color = if (d.done > 0) colors.accent else colors.subtle,
                                )
                            }
                        }
                        Spacer(Modifier.width(ProgressColWidth))
                    }
                    HorizontalDivider(color = colors.borderSubtle)

                    // 6. Daily Pending Count Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(30.dp)
                            .background(colors.matrixAltBg),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        stats.daily.forEach { d ->
                            Box(
                                modifier = Modifier
                                    .width(DayCellWidth)
                                    .fillMaxHeight(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = (d.total - d.done).toString(),
                                    style = MaterialTheme.typography.labelSmall.merge(TabularStyle),
                                    letterSpacing = 0.sp,
                                    color = colors.subtle,
                                )
                            }
                        }
                        Spacer(Modifier.width(ProgressColWidth))
                    }
                    HorizontalDivider(color = colors.borderSubtle)

                    // 7. Consistency Curve Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .background(colors.panel2),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ConsistencyCurveCanvas(
                            daily = stats.daily,
                            modifier = Modifier.width(DayCellWidth * totalDays),
                        )
                        Box(
                            modifier = Modifier
                                .width(ProgressColWidth)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = PulsoEngine.formatPercent(stats.percent),
                                style = MaterialTheme.typography.labelLarge.merge(TabularStyle),
                                color = colors.accent,
                            )
                        }
                    }
                }
            }
        }
        }

        // Matrix Footer Legend
        HorizontalDivider(color = colors.border)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = colors.subtle,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = "Los puntos (·) son días de descanso.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (i in 0 until numWeeks) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(colors.weekColor(i)),
                        )
                        Text(
                            text = "S${i + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 0.sp,
                            color = colors.muted,
                        )
                    }
                }
            }
        }
    }
}
