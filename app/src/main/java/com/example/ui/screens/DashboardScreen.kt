package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.Habit
import com.example.domain.MonthGoal
import com.example.domain.MonthStats
import com.example.domain.PulsoEngine
import com.example.domain.StudyCategory
import com.example.ui.components.CategorySegmentBar
import com.example.ui.components.CounterBadge
import com.example.ui.components.DonutRing
import com.example.ui.components.EyebrowLabel
import com.example.ui.components.HabitMatrixCard
import com.example.ui.components.MiniChecksStrip
import com.example.ui.components.MonthYearNavigator
import com.example.ui.components.PulsoCard
import com.example.ui.components.PulsoProgressBar
import com.example.ui.components.SectionDotBadge
import com.example.ui.components.pulsoTextFieldColors
import com.example.ui.state.PulsoUiState
import com.example.ui.theme.PulsoThemeTokens
import com.example.ui.theme.TabularStyle
import kotlin.math.ceil
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    state: PulsoUiState,
    onYearChange: (Int) -> Unit,
    onMonthChange: (Int) -> Unit,
    onGoToday: () -> Unit,
    onSelectDay: (Int) -> Unit,
    onSelectWeek: (Int) -> Unit,
    onToggleSemester: () -> Unit,
    onSelectGroup: (String) -> Unit,
    onToggleHabitCheck: (Habit, Int) -> Unit,
    onAddHabit: () -> Unit,
    onEditHabit: (Habit) -> Unit,
    onEditSteps: () -> Unit,
    onAddSession: () -> Unit,
    onAddGoal: () -> Unit,
    onEditGoal: (MonthGoal) -> Unit,
    onToggleGoal: (String) -> Unit,
    onDeleteGoal: (MonthGoal) -> Unit,
    onNotesChange: (String) -> Unit,
    onOpenSchedule: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PulsoThemeTokens.colors
    val stats = state.monthStats
    val record = state.currentRecord
    val stepGoal = state.data.profile.stepGoal
    val stepCount = record.steps[state.selectedDay] ?: 0
    val weeklyGoalText = PulsoEngine.formatShortDuration(PulsoEngine.weeklyStudyGoalMinutes(state.data.studyPlan))
    val isCurrentMonth = PulsoEngine.monthKey(state.year, state.month) == state.todayIso.substring(0, 7)
    val todayDayNum = state.todayIso.substring(8, 10).toInt()
    val todayStats = if (isCurrentMonth) stats.daily.getOrNull(todayDayNum - 1) else null

    val stepsHabit = state.data.habits.firstOrNull { it.isStepsLinked }
    val stepsGivesXp = stepsHabit != null && PulsoEngine.isScheduled(stepsHabit, state.year, state.month, state.selectedDay)
    val stepsCaption = when {
        stepCount >= stepGoal && stepsGivesXp -> "¡Meta diaria conseguida! +10 XP"
        stepCount >= stepGoal -> "¡Meta diaria conseguida!"
        else -> "Meta diaria de movimiento"
    }

    val complianceNote = when {
        todayStats != null -> "Hoy: ${todayStats.done}/${todayStats.total} completados"
        stats.done > 0 -> "Cada check es un paso adelante"
        else -> "Tu primer check empieza algo grande"
    }

    val categorySegments = remember(record.sessions, colors) {
        StudyCategory.entries.map { cat ->
            val mins = record.sessions.filter { it.category == cat.id }.sumOf { it.minutes }
            colors.categoryColor(cat.id) to mins
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Heading + Quick Actions
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        EyebrowLabel("Tu disciplina, en otro nivel")
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = buildAnnotatedString {
                                append("${PulsoEngine.MONTHS[state.month]}, a tu ritmo")
                                withStyle(SpanStyle(color = colors.accent)) { append(".") }
                            },
                            style = MaterialTheme.typography.headlineLarge,
                            color = colors.text,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    // Streak pill
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(colors.streakBg)
                            .border(1.dp, colors.streakBorder, RoundedCornerShape(99.dp))
                            .padding(horizontal = 11.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = "Racha actual",
                            tint = colors.accentPeach,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "${state.currentStreak} ${if (state.currentStreak == 1) "día" else "días"}",
                            style = MaterialTheme.typography.labelLarge.merge(TabularStyle),
                            color = colors.streakText,
                        )
                    }
                }

                // Compact Level & XP strip + Quick Session CTA
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val lvl = state.levelInfo
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(11.dp))
                            .background(colors.panel)
                            .border(1.dp, colors.border, RoundedCornerShape(11.dp))
                            .padding(horizontal = 11.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(colors.accentSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(17.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Nivel ${lvl.level.toString().padStart(2, '0')} · ${lvl.title}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.text,
                                )
                                Text(
                                    text = "${PulsoEngine.formatNumber(lvl.currentLevelXp)}/500 XP",
                                    style = MaterialTheme.typography.labelSmall.merge(TabularStyle),
                                    letterSpacing = 0.sp,
                                    color = colors.muted,
                                )
                            }
                            PulsoProgressBar(percent = lvl.progressPercent, color = colors.accent, height = 4.dp)
                        }
                    }

                    Surface(
                        onClick = onAddSession,
                        shape = RoundedCornerShape(11.dp),
                        color = colors.accent,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("dashboard_add_session"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = colors.accentInk,
                                modifier = Modifier.size(17.dp),
                            )
                            Text(
                                text = "Sesión",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.accentInk,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }

        // Month & Year Navigator
        item {
            MonthYearNavigator(
                year = state.year,
                month = state.month,
                todayIso = state.todayIso,
                onYearChange = onYearChange,
                onMonthChange = onMonthChange,
                onGoToday = onGoToday,
            )
        }

        // 4 KPI Cards (2x2 on phones, 4-col on tablets)
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val wide = maxWidth >= 720.dp
                if (wide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ComplianceKpiCard(stats, complianceNote, Modifier.weight(1f))
                        CompletedKpiCard(stats, state.data.habits.size, state.daysInActiveMonth, Modifier.weight(1f))
                        LearningKpiCard(stats, record.sessions.size, weeklyGoalText, categorySegments, Modifier.weight(1f))
                        StepsKpiCard(state.selectedDay, state.month, stepCount, stepGoal, stepsCaption, onEditSteps, Modifier.weight(1f))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ComplianceKpiCard(stats, complianceNote, Modifier.weight(1f))
                            CompletedKpiCard(stats, state.data.habits.size, state.daysInActiveMonth, Modifier.weight(1f))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            LearningKpiCard(stats, record.sessions.size, weeklyGoalText, categorySegments, Modifier.weight(1f))
                            StepsKpiCard(state.selectedDay, state.month, stepCount, stepGoal, stepsCaption, onEditSteps, Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Interactive Monthly Habit Matrix
        item {
            HabitMatrixCard(
                year = state.year,
                month = state.month,
                selectedDay = state.selectedDay,
                scrollToDayTrigger = state.scrollToDayTrigger,
                stepGoal = stepGoal,
                record = record,
                stats = stats,
                groupFilter = state.habitGroupFilter,
                onSelectGroup = onSelectGroup,
                onSelectDay = onSelectDay,
                onToggleCheck = onToggleHabitCheck,
                onAddHabit = onAddHabit,
                onEditHabit = onEditHabit,
            )
        }

        // Monthly Summary Donut + Top 10 Podium
        item {
            MonthlySummaryDonutCard(stats = stats)
        }

        item {
            PodiumCard(stats = stats)
        }

        // Weekly Breakdown
        item {
            WeeklySummaryCard(
                daysInMonth = state.daysInActiveMonth,
                selectedWeek = state.selectedWeek,
                weeklyStats = state.weeklyStats,
                onSelectWeek = onSelectWeek,
            )
        }

        // Month-over-Month Semester Comparison
        item {
            MonthComparisonCard(
                state = state,
                onToggleSemester = onToggleSemester,
                onSelectMonth = onMonthChange,
            )
        }

        // Monthly Goals
        item {
            GoalsSectionCard(
                monthName = PulsoEngine.MONTHS[state.month],
                goals = record.goals,
                onToggleGoal = onToggleGoal,
                onAddGoal = onAddGoal,
                onEditGoal = onEditGoal,
                onDeleteGoal = onDeleteGoal,
            )
        }

        // Auto-saving Notes
        item {
            NotesSectionCard(
                notes = record.notes,
                onNotesChange = onNotesChange,
            )
        }

        // Today Strip CTA -> Schedule
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, colors.stripBorder),
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(colors.stripStart, colors.stripMid, colors.stripEnd),
                        ),
                    ),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(colors.accentSoft)
                                .border(1.dp, colors.accentBorder, RoundedCornerShape(11.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            EyebrowLabel("Tu plan tiene espacio para todo")
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Trabajo, movimiento y $weeklyGoalText semanales para crecer.",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.text,
                            )
                            Text(
                                text = "Lunes a viernes con intención. Fines de semana a tu ritmo.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.muted,
                            )
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                    ) {
                        listOf("🗣️ Idiomas", "🎯 Enfoque profundo", "👟 ${PulsoEngine.formatNumber(stepGoal)} pasos").forEach { tag ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(colors.panel)
                                    .border(1.dp, colors.border, RoundedCornerShape(7.dp))
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                            ) {
                                Text(tag, style = MaterialTheme.typography.labelMedium, color = colors.text2)
                            }
                        }
                    }
                    Surface(
                        onClick = onOpenSchedule,
                        shape = RoundedCornerShape(10.dp),
                        color = colors.panel,
                        border = BorderStroke(1.dp, colors.borderStrong),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("open_schedule_cta"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Ver mi horario",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.text2,
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun KpiIconBox(icon: ImageVector, tint: Color, bg: Color) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun ComplianceKpiCard(stats: MonthStats, note: String, modifier: Modifier = Modifier) {
    val colors = PulsoThemeTokens.colors
    PulsoCard(modifier = modifier, contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Cumplimiento",
                style = MaterialTheme.typography.labelLarge,
                color = colors.text2,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            KpiIconBox(Icons.Rounded.BarChart, colors.accent, colors.accentSoft)
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = PulsoEngine.formatPercent(stats.percent),
            style = MaterialTheme.typography.headlineMedium.merge(TabularStyle),
            fontWeight = FontWeight.Bold,
            color = colors.text,
        )
        Spacer(Modifier.height(10.dp))
        PulsoProgressBar(percent = stats.percent, color = colors.accent)
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(colors.accent))
            Text(
                text = note,
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CompletedKpiCard(stats: MonthStats, habitCount: Int, daysInMonth: Int, modifier: Modifier = Modifier) {
    val colors = PulsoThemeTokens.colors
    PulsoCard(modifier = modifier, contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Completados",
                style = MaterialTheme.typography.labelLarge,
                color = colors.text2,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            KpiIconBox(Icons.Rounded.Check, colors.accentPeach, colors.kpiPeachBg)
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = PulsoEngine.formatNumber(stats.done),
                style = MaterialTheme.typography.headlineMedium.merge(TabularStyle),
                fontWeight = FontWeight.Bold,
                color = colors.text,
            )
            Text(
                text = "/ ${PulsoEngine.formatNumber(stats.total)}",
                style = MaterialTheme.typography.bodySmall.merge(TabularStyle),
                color = colors.subtle,
                modifier = Modifier.padding(bottom = 3.dp),
            )
        }
        Spacer(Modifier.height(10.dp))
        MiniChecksStrip(percent = stats.percent)
        Spacer(Modifier.height(10.dp))
        Text(
            text = "$habitCount ${if (habitCount == 1) "hábito" else "hábitos"} · $daysInMonth días",
            style = MaterialTheme.typography.bodySmall,
            color = colors.muted,
            maxLines = 2,
        )
    }
}

@Composable
private fun LearningKpiCard(
    stats: MonthStats,
    sessionCount: Int,
    weeklyGoalText: String,
    segments: List<Pair<Color, Int>>,
    modifier: Modifier = Modifier,
) {
    val colors = PulsoThemeTokens.colors
    val h = stats.minutes / 60
    val m = stats.minutes % 60
    PulsoCard(modifier = modifier, contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Aprendizaje",
                style = MaterialTheme.typography.labelLarge,
                color = colors.text2,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            KpiIconBox(Icons.Rounded.Schedule, colors.accentPurple, colors.kpiPurpleBg)
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = "${h}h ${m.toString().padStart(2, '0')}m",
            style = MaterialTheme.typography.headlineMedium.merge(TabularStyle),
            fontWeight = FontWeight.Bold,
            color = colors.text,
        )
        Spacer(Modifier.height(10.dp))
        CategorySegmentBar(segments = segments)
        Spacer(Modifier.height(10.dp))
        Text(
            text = "$sessionCount ${if (sessionCount == 1) "sesión" else "sesiones"} · Meta $weeklyGoalText",
            style = MaterialTheme.typography.bodySmall,
            color = colors.muted,
            maxLines = 2,
        )
    }
}

@Composable
private fun StepsKpiCard(
    selectedDay: Int,
    month: Int,
    stepCount: Int,
    stepGoal: Int,
    caption: String,
    onEditSteps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PulsoThemeTokens.colors
    PulsoCard(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onEditSteps() }
            .testTag("steps_kpi_card"),
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Pasos · $selectedDay ${PulsoEngine.MONTHS[month].take(3).lowercase()}",
                style = MaterialTheme.typography.labelLarge,
                color = colors.text2,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            KpiIconBox(Icons.Rounded.DirectionsWalk, colors.accentCyan, colors.kpiCyanBg)
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = PulsoEngine.formatNumber(stepCount),
                    style = MaterialTheme.typography.headlineMedium.merge(TabularStyle),
                    fontWeight = FontWeight.Bold,
                    color = colors.text,
                )
                Text(
                    text = "/ ${PulsoEngine.formatNumber(stepGoal)}",
                    style = MaterialTheme.typography.labelSmall.merge(TabularStyle),
                    letterSpacing = 0.sp,
                    color = colors.subtle,
                    modifier = Modifier.padding(bottom = 3.dp),
                )
            }
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = "Registrar pasos",
                tint = colors.accentCyan,
                modifier = Modifier.size(15.dp),
            )
        }
        Spacer(Modifier.height(10.dp))
        PulsoProgressBar(percent = PulsoEngine.pct(stepCount, stepGoal), color = colors.accentCyan)
        Spacer(Modifier.height(10.dp))
        Text(
            text = caption,
            style = MaterialTheme.typography.bodySmall,
            color = if (stepCount >= stepGoal) colors.accentCyan else colors.muted,
            maxLines = 2,
        )
    }
}

@Composable
private fun MonthlySummaryDonutCard(stats: MonthStats) {
    val colors = PulsoThemeTokens.colors
    PulsoCard(contentPadding = PaddingValues(0.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Así va tu mes", style = MaterialTheme.typography.titleMedium, color = colors.text)
                Icon(Icons.Rounded.TrackChanges, contentDescription = null, tint = colors.subtle, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(14.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                DonutRing(percent = stats.percent, label = "Cumplimiento", color = colors.accent, size = 152.dp)
            }
            Spacer(Modifier.height(16.dp))
            SectionDotBadge(colors.accent, "Completado", PulsoEngine.formatNumber(stats.done))
            Spacer(Modifier.height(8.dp))
            SectionDotBadge(colors.grayDot, "Por completar", PulsoEngine.formatNumber(stats.incomplete))
        }
        HorizontalDivider(color = colors.border)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.panel2)
                .padding(vertical = 11.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = colors.accent, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(6.dp))
            Text("Cada pequeño esfuerzo suma.", style = MaterialTheme.typography.bodySmall, color = colors.muted)
        }
    }
}

@Composable
private fun PodiumCard(stats: MonthStats) {
    val colors = PulsoThemeTokens.colors
    val sorted = remember(stats.habits) {
        stats.habits
            .sortedWith(compareByDescending<com.example.domain.HabitStat> { it.percent }.thenByDescending { it.done })
            .take(10)
    }

    PulsoCard {
        Text("El podio de la constancia 🔥", style = MaterialTheme.typography.titleMedium, color = colors.text)
        Text("Tus 10 hábitos más consistentes", style = MaterialTheme.typography.bodySmall, color = colors.muted)
        Spacer(Modifier.height(12.dp))
        if (sorted.isEmpty()) {
            Text("Agrega tu primer hábito para empezar.", style = MaterialTheme.typography.bodySmall, color = colors.subtle)
        } else {
            sorted.forEachIndexed { idx, item ->
                val rankColor = when (idx) {
                    0 -> colors.rankGold
                    1 -> colors.rankSilver
                    2 -> colors.rankBronze
                    else -> colors.subtle
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    Text(
                        text = (idx + 1).toString().padStart(2, '0'),
                        style = MaterialTheme.typography.labelMedium.merge(TabularStyle),
                        color = rankColor,
                        modifier = Modifier.width(22.dp),
                    )
                    Text(text = item.habit.emoji, fontSize = 15.sp)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = item.habit.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.text2,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        PulsoProgressBar(
                            percent = item.percent,
                            color = if (idx == 0) colors.accent else colors.barMuted,
                            height = 4.dp,
                        )
                    }
                    Text(
                        text = "${item.percent.roundToInt()}%",
                        style = MaterialTheme.typography.labelLarge.merge(TabularStyle),
                        color = colors.text2,
                    )
                }
                if (idx < sorted.lastIndex) HorizontalDivider(color = colors.borderSubtle)
            }
        }
    }
}

@Composable
private fun WeeklySummaryCard(
    daysInMonth: Int,
    selectedWeek: Int,
    weeklyStats: MonthStats,
    onSelectWeek: (Int) -> Unit,
) {
    val colors = PulsoThemeTokens.colors
    val numWeeks = ceil(daysInMonth / 7.0).toInt()

    PulsoCard {
        EyebrowLabel("El progreso se suma")
        Spacer(Modifier.height(3.dp))
        Text("Tu semana, en perspectiva", style = MaterialTheme.typography.titleMedium, color = colors.text)
        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for (w in 0..numWeeks) {
                val active = w == selectedWeek
                val label = if (w == 0) {
                    "Todas"
                } else {
                    val startD = (w - 1) * 7 + 1
                    val endD = min(w * 7, daysInMonth)
                    "S$w ($startD–$endD)"
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) colors.kpiPurpleBg else colors.panel2)
                        .border(
                            1.dp,
                            if (active) colors.accentPurple else colors.border,
                            RoundedCornerShape(8.dp),
                        )
                        .clickable { onSelectWeek(w) }
                        .defaultMinSize(minHeight = 36.dp)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.merge(TabularStyle),
                        color = if (active) colors.accentPurple else colors.muted,
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            DonutRing(
                percent = weeklyStats.percent,
                label = "Completado",
                color = colors.accentPurple,
                size = 118.dp,
                strokeWidth = 9.dp,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionDotBadge(colors.accentPurple, "Completados", PulsoEngine.formatNumber(weeklyStats.done))
                SectionDotBadge(colors.grayDot, "Por completar", PulsoEngine.formatNumber(weeklyStats.incomplete))
                HorizontalDivider(color = colors.border)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Planificado", style = MaterialTheme.typography.bodySmall, color = colors.muted)
                    Text(
                        PulsoEngine.formatNumber(weeklyStats.total),
                        style = MaterialTheme.typography.titleSmall.merge(TabularStyle),
                        color = colors.text,
                    )
                }
            }
        }

        if (weeklyStats.habits.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = colors.border)
            Spacer(Modifier.height(6.dp))
            weeklyStats.habits.forEach { h ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "${h.habit.emoji} ${h.habit.name}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.text2,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    PulsoProgressBar(
                        percent = h.percent,
                        color = colors.accentPurple,
                        height = 4.dp,
                        modifier = Modifier.width(68.dp),
                    )
                    Text(
                        text = "${h.done}/${h.total}",
                        style = MaterialTheme.typography.labelSmall.merge(TabularStyle),
                        letterSpacing = 0.sp,
                        color = colors.muted,
                        modifier = Modifier.width(38.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthComparisonCard(
    state: PulsoUiState,
    onToggleSemester: () -> Unit,
    onSelectMonth: (Int) -> Unit,
) {
    val colors = PulsoThemeTokens.colors
    val semLabel = if (state.semester == 0) "Ene–Jun" else "Jul–Dic"
    val months = remember(state.semester) { (0 until 6).map { state.semester * 6 + it } }
    val monthsDataSignature = months.map { m ->
        val rec = state.data.months[PulsoEngine.monthKey(state.year, m)]
        rec?.checks to rec?.steps
    }
    val monthPercents = remember(
        state.data.habits,
        state.data.profile.stepGoal,
        state.year,
        state.semester,
        monthsDataSignature,
    ) {
        months.map { m -> PulsoEngine.monthStats(state.data, state.year, m).percent }
    }

    PulsoCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                EyebrowLabel("La vista a largo plazo")
                Spacer(Modifier.height(3.dp))
                Text("Mes a mes", style = MaterialTheme.typography.titleMedium, color = colors.text)
            }
            Surface(
                onClick = onToggleSemester,
                shape = RoundedCornerShape(8.dp),
                color = colors.panel2,
                border = BorderStroke(1.dp, colors.borderStrong),
                modifier = Modifier
                    .defaultMinSize(minHeight = 40.dp)
                    .testTag("toggle_semester_button"),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "$semLabel · ${state.year}",
                        style = MaterialTheme.typography.labelMedium.merge(TabularStyle),
                        color = colors.text2,
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text("Tu constancia se convierte en una historia.", style = MaterialTheme.typography.bodySmall, color = colors.muted)
        Spacer(Modifier.height(12.dp))

        months.forEachIndexed { idx, m ->
            val pct = monthPercents[idx]
            val isActive = m == state.month
            val barColor = colors.weekColor(idx % 5)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSelectMonth(m) }
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = PulsoEngine.MONTHS[m],
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                    color = if (isActive) colors.accent else colors.muted,
                    modifier = Modifier.width(82.dp),
                    maxLines = 1,
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(20.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (isActive) colors.accentSoft else colors.trackBg),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    val frac = (pct.toFloat() / 100f).coerceIn(0f, 1f)
                    if (frac > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(frac.coerceAtLeast(0.02f))
                                .height(20.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(barColor),
                        )
                    }
                    if (isActive) {
                        Box(
                            modifier = Modifier
                                .padding(start = 6.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(colors.captionBg)
                                .padding(horizontal = 6.dp, vertical = 1.dp),
                        ) {
                            Text(
                                text = "MES ACTIVO",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                color = colors.captionText,
                            )
                        }
                    }
                }
                Text(
                    text = PulsoEngine.formatPercent(pct),
                    style = MaterialTheme.typography.labelMedium.merge(TabularStyle),
                    color = if (isActive) colors.accent else colors.text2,
                    modifier = Modifier.width(48.dp),
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = colors.border)
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Icon(Icons.Rounded.Eco, contentDescription = null, tint = colors.accent, modifier = Modifier.size(15.dp))
            Text(
                text = "No necesitas un mes perfecto. Solo seguir volviendo.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
            )
        }
    }
}

@Composable
fun GoalsSectionCard(
    monthName: String,
    goals: List<MonthGoal>,
    onToggleGoal: (String) -> Unit,
    onAddGoal: () -> Unit,
    onEditGoal: (MonthGoal) -> Unit,
    onDeleteGoal: (MonthGoal) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PulsoThemeTokens.colors
    val doneCount = goals.count { it.done }

    PulsoCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                EyebrowLabel("Con intención")
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "Objetivos de ${monthName.lowercase()}",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.text,
                )
            }
            CounterBadge("$doneCount/${goals.size}")
        }
        Spacer(Modifier.height(12.dp))
        PulsoProgressBar(percent = PulsoEngine.pct(doneCount, goals.size), color = colors.accentPeach, height = 5.dp)
        Spacer(Modifier.height(10.dp))

        if (goals.isEmpty()) {
            Text(
                text = "Haz espacio para tu siguiente meta.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.subtle,
                modifier = Modifier.padding(vertical = 10.dp),
            )
        } else {
            goals.forEachIndexed { idx, g ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = g.done,
                        onCheckedChange = { onToggleGoal(g.id) },
                        colors = CheckboxDefaults.colors(
                            checkedColor = colors.accentPeach,
                            uncheckedColor = colors.borderStrong,
                            checkmarkColor = colors.accentInk,
                        ),
                        modifier = Modifier.testTag("goal_check_${g.id}"),
                    )
                    Text(
                        text = g.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (g.done) colors.subtle else colors.text2,
                        textDecoration = if (g.done) TextDecoration.LineThrough else TextDecoration.None,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onToggleGoal(g.id) }
                            .padding(vertical = 8.dp),
                    )
                    IconButton(onClick = { onEditGoal(g) }) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Editar objetivo ${g.text}",
                            tint = colors.subtle,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    IconButton(onClick = { onDeleteGoal(g) }) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Eliminar objetivo ${g.text}",
                            tint = colors.subtle,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                if (idx < goals.lastIndex) HorizontalDivider(color = colors.borderSubtle)
            }
        }

        Spacer(Modifier.height(4.dp))
        TextButton(
            onClick = onAddGoal,
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("add_goal_button"),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Añadir un objetivo", color = colors.accent, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun NotesSectionCard(
    notes: String,
    onNotesChange: (String) -> Unit,
    minLines: Int = 5,
    modifier: Modifier = Modifier,
) {
    val colors = PulsoThemeTokens.colors
    PulsoCard(modifier = modifier, contentPadding = PaddingValues(0.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    EyebrowLabel("Despeja tu mente")
                    Spacer(Modifier.height(3.dp))
                    Text("Notas y pequeñas ideas", style = MaterialTheme.typography.titleMedium, color = colors.text)
                }
                Icon(Icons.Rounded.Edit, contentDescription = null, tint = colors.subtle, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = notes,
                onValueChange = onNotesChange,
                placeholder = {
                    Text(
                        "¿Qué tienes en mente?\n\nIdeas, recordatorios, algo que no quieres olvidar…",
                        color = colors.subtle,
                    )
                },
                minLines = minLines,
                maxLines = 14,
                colors = pulsoTextFieldColors(),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("month_notes_input"),
            )
        }
        HorizontalDivider(color = colors.border)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(Icons.Rounded.Check, contentDescription = null, tint = colors.accent, modifier = Modifier.size(14.dp))
                Text("Guardado automático", style = MaterialTheme.typography.bodySmall, color = colors.subtle)
            }
            Text(
                text = "${PulsoEngine.formatNumber(notes.length)} caracteres",
                style = MaterialTheme.typography.bodySmall.merge(TabularStyle),
                color = colors.subtle,
            )
        }
    }
}
