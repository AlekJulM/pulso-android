package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.domain.MonthGoal
import com.example.domain.PulsoEngine
import com.example.ui.components.DonutRing
import com.example.ui.components.EyebrowLabel
import com.example.ui.components.MonthYearNavigator
import com.example.ui.components.PulsoCard
import com.example.ui.state.PulsoUiState
import com.example.ui.theme.PulsoThemeTokens

@Composable
fun GoalsScreen(
    state: PulsoUiState,
    onYearChange: (Int) -> Unit,
    onMonthChange: (Int) -> Unit,
    onGoToday: () -> Unit,
    onAddGoal: () -> Unit,
    onEditGoal: (MonthGoal) -> Unit,
    onToggleGoal: (String) -> Unit,
    onDeleteGoal: (MonthGoal) -> Unit,
    onNotesChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PulsoThemeTokens.colors
    val goals = state.currentRecord.goals
    val done = goals.count { it.done }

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
                        append("Mis objetivos")
                        withStyle(SpanStyle(color = colors.accent)) { append(".") }
                    },
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.text,
                )
                Text(
                    text = "Dale dirección a tu esfuerzo. Una meta, un paso, un logro.",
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

        item {
            PulsoCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        EyebrowLabel("${PulsoEngine.MONTHS[state.month]} ${state.year}")
                        Text(
                            text = "Cosas que quieres hacer realidad.",
                            style = MaterialTheme.typography.headlineSmall,
                            color = colors.text,
                        )
                        Text(
                            text = "Que cada objetivo tenga un lugar. Y cada avance, su momento.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted,
                        )
                    }
                    DonutRing(
                        percent = PulsoEngine.pct(done, goals.size),
                        label = "Conseguido",
                        color = colors.accentPeach,
                        size = 116.dp,
                        strokeWidth = 9.dp,
                    )
                }
            }
        }

        item {
            GoalsSectionCard(
                monthName = PulsoEngine.MONTHS[state.month],
                goals = goals,
                onToggleGoal = onToggleGoal,
                onAddGoal = onAddGoal,
                onEditGoal = onEditGoal,
                onDeleteGoal = onDeleteGoal,
            )
        }

        item {
            NotesSectionCard(
                notes = state.currentRecord.notes,
                onNotesChange = onNotesChange,
                minLines = 7,
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = colors.accent, modifier = Modifier.size(16.dp))
                Spacer(Modifier.size(8.dp))
                Text(
                    text = "Avanzar también es ajustar el plan. Tus objetivos pueden cambiar contigo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}
