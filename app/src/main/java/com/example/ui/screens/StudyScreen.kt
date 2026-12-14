package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.PulsoEngine
import com.example.domain.StudyCategory
import com.example.domain.StudySession
import com.example.ui.components.EyebrowLabel
import com.example.ui.components.MonthYearNavigator
import com.example.ui.components.PulsoCard
import com.example.ui.components.PulsoEmptyState
import com.example.ui.components.WeeklyLearningBars
import com.example.ui.state.PulsoUiState
import com.example.ui.theme.PulsoThemeTokens
import com.example.ui.theme.TabularStyle
import kotlin.math.ceil

@Composable
fun StudyScreen(
    state: PulsoUiState,
    onYearChange: (Int) -> Unit,
    onMonthChange: (Int) -> Unit,
    onGoToday: () -> Unit,
    onAddSession: () -> Unit,
    onEditSession: (StudySession) -> Unit,
    onDeleteSession: (StudySession) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PulsoThemeTokens.colors
    val stats = state.monthStats
    val rawSessions = state.currentRecord.sessions
    val sessions = remember(rawSessions) {
        rawSessions.sortedByDescending { it.date }
    }
    val weeklyMinutes = remember(rawSessions, state.daysInActiveMonth) {
        val numWeeks = ceil(state.daysInActiveMonth / 7.0).toInt()
        val totals = IntArray(numWeeks)
        rawSessions.forEach { s ->
            val day = s.date.substring(8, 10).toIntOrNull() ?: return@forEach
            val weekIdx = ((day - 1) / 7).coerceIn(0, numWeeks - 1)
            totals[weekIdx] += s.minutes
        }
        totals.toList()
    }
    val categoryTotals = remember(rawSessions) {
        StudyCategory.entries.associate { cat ->
            val list = rawSessions.filter { it.category == cat.id }
            cat.id to (list.size to list.sumOf { it.minutes })
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                EyebrowLabel("Tu disciplina, en otro nivel")
                Text(
                    text = buildAnnotatedString {
                        append("Mi aprendizaje")
                        withStyle(SpanStyle(color = colors.accent)) { append(".") }
                    },
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.text,
                )
                Text(
                    text = "Mide lo que practicas. Recuerda lo que aprendes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted,
                )
            }
        }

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

        // Monthly Learning Total Card
        item {
            PulsoCard {
                EyebrowLabel("${PulsoEngine.MONTHS[state.month]} en conocimiento")
                Spacer(Modifier.height(8.dp))
                Text(
                    text = PulsoEngine.formatMinutes(stats.minutes),
                    style = MaterialTheme.typography.displaySmall.merge(TabularStyle),
                    color = colors.text,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${sessions.size} ${if (sessions.size == 1) "sesión registrada" else "sesiones registradas"}. Cada minuto cuenta.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted,
                )
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = colors.border)
                Spacer(Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = colors.accent, modifier = Modifier.size(16.dp))
                    Text(
                        text = "Tu progreso va mucho más allá de una racha.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted,
                    )
                }
            }
        }

        // Weekly Bars Card
        item {
            PulsoCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Minutos por semana", style = MaterialTheme.typography.titleMedium, color = colors.text)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(colors.panel2)
                            .border(1.dp, colors.borderStrong, RoundedCornerShape(7.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text("Todas las áreas", style = MaterialTheme.typography.labelSmall, color = colors.text2)
                    }
                }
                Spacer(Modifier.height(14.dp))
                WeeklyLearningBars(weeklyMinutes = weeklyMinutes)
            }
        }

        // 5 Learning Areas Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val cats = StudyCategory.entries
                cats.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        pair.forEach { cat ->
                            val (catCount, catMins) = categoryTotals[cat.id] ?: (0 to 0)
                            val catColor = colors.categoryColor(cat.id)
                            PulsoCard(
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(14.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(catColor),
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(colors.panel2)
                                            .border(1.dp, colors.border, RoundedCornerShape(5.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp),
                                    ) {
                                        Text(cat.priority, style = MaterialTheme.typography.labelSmall, letterSpacing = 0.sp, color = colors.muted)
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = cat.displayName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.text2,
                                    minLines = 2,
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = PulsoEngine.formatMinutes(catMins),
                                    style = MaterialTheme.typography.titleLarge.merge(TabularStyle),
                                    fontWeight = FontWeight.Bold,
                                    color = catColor,
                                )
                                Text(
                                    text = "$catCount ${if (catCount == 1) "sesión" else "sesiones"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.subtle,
                                )
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Sessions Log CRUD Card
        item {
            PulsoCard(contentPadding = PaddingValues(0.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Mi bitácora de aprendizaje", style = MaterialTheme.typography.titleMedium, color = colors.text)
                        Text(
                            text = "El tiempo que dedicas. Las cosas que ahora sabes.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onAddSession,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accent,
                            contentColor = colors.accentInk,
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("study_add_session_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Sesión", fontWeight = FontWeight.Bold)
                    }
                }

                HorizontalDivider(color = colors.border)

                if (sessions.isEmpty()) {
                    PulsoEmptyState(
                        title = "Tu siguiente aprendizaje empieza aquí.",
                        description = "Registra los minutos reales y una idea de lo que aprendiste. Al final del mes podrás ver cuánto avanzaste.",
                        actionLabel = "Mi primera sesión",
                        onAction = onAddSession,
                    )
                } else {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        sessions.forEachIndexed { idx, s ->
                            val cat = StudyCategory.fromId(s.category) ?: StudyCategory.PYTHON
                            val catColor = colors.categoryColor(s.category)
                            val dayNum = s.date.substring(8, 10).toIntOrNull() ?: 1
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 14.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .size(width = 44.dp, height = 48.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(colors.accentSoft)
                                        .border(1.dp, colors.accentBorder, RoundedCornerShape(9.dp)),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = dayNum.toString(),
                                        style = MaterialTheme.typography.titleMedium.merge(TabularStyle),
                                        color = colors.text,
                                    )
                                    Text(
                                        text = PulsoEngine.MONTHS[state.month].take(3).uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        letterSpacing = 0.sp,
                                        color = colors.muted,
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(catColor))
                                        Text(
                                            text = cat.displayName,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.muted,
                                        )
                                    }
                                    Text(
                                        text = s.learning.ifBlank { "Sesión de práctica y aprendizaje." },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.text2,
                                    )
                                    Text(
                                        text = PulsoEngine.formatMinutes(s.minutes),
                                        style = MaterialTheme.typography.labelLarge.merge(TabularStyle),
                                        color = colors.text,
                                    )
                                }
                                Column {
                                    IconButton(onClick = { onEditSession(s) }) {
                                        Icon(
                                            Icons.Rounded.Edit,
                                            contentDescription = "Editar sesión del $dayNum",
                                            tint = colors.muted,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    IconButton(onClick = { onDeleteSession(s) }) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            contentDescription = "Eliminar sesión del $dayNum",
                                            tint = colors.muted,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                            if (idx < sessions.lastIndex) HorizontalDivider(color = colors.borderSubtle)
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = colors.accent, modifier = Modifier.size(16.dp))
                Text(
                    text = "Las sesiones miden tiempo real (+5 XP cada 15 min). Los checks de hábitos miden cumplimiento de forma independiente.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}
