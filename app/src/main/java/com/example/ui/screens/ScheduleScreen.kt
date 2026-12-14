package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.PulsoEngine
import com.example.domain.RoutineBlock
import com.example.domain.StudyCategory
import com.example.ui.components.EyebrowLabel
import com.example.ui.components.PulsoCard
import com.example.ui.components.PulsoEmptyState
import com.example.ui.state.PulsoUiState
import com.example.ui.theme.PulsoThemeTokens
import com.example.ui.theme.TabularStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScheduleScreen(
    state: PulsoUiState,
    onAddRoutine: () -> Unit,
    onEditRoutine: (RoutineBlock) -> Unit,
    onDeleteRoutine: (RoutineBlock) -> Unit,
    onSelectStudyDay: (Int) -> Unit,
    onEditStudyDay: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PulsoThemeTokens.colors
    val routine = state.data.routine
    val studyPlan = state.data.studyPlan
    val activePlan = studyPlan.getOrElse(state.selectedStudyDay) { studyPlan.first() }
    val startDay = routine.firstOrNull()?.start ?: "07:00"
    val endDay = routine.lastOrNull()?.start ?: "23:00"
    val weeklyStudy = PulsoEngine.formatShortDuration(PulsoEngine.weeklyStudyGoalMinutes(studyPlan))
    val stepGoal = state.data.profile.stepGoal

    val priorityLabel = when (StudyCategory.fromId(activePlan.category)?.priority) {
        "Alta" -> "Prioridad alta"
        "Media" -> "Prioridad media"
        else -> "Exploración flexible"
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Heading
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                EyebrowLabel("Tu disciplina, en otro nivel")
                Text(
                    text = buildAnnotatedString {
                        append("Mi horario")
                        withStyle(SpanStyle(color = colors.accent)) { append(".") }
                    },
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.text,
                )
                Text(
                    text = "Tiempo para lo que importa. Un plan editable que también deja espacio para vivir.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted,
                )
            }
        }

        // Banner
        item {
            PulsoCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.accentSoft)
                            .border(1.dp, colors.accentBorder, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Una rutina con intención.", style = MaterialTheme.typography.titleLarge, color = colors.text)
                        Text(
                            text = "$startDay inicio · $endDay cierre · Lun a Vie",
                            style = MaterialTheme.typography.bodySmall.merge(TabularStyle),
                            color = colors.muted,
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = colors.border)
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = weeklyStudy,
                            style = MaterialTheme.typography.headlineSmall.merge(TabularStyle),
                            fontWeight = FontWeight.Bold,
                            color = colors.accent,
                        )
                        Text(
                            text = "estudio profundo / semana",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = PulsoEngine.formatNumber(stepGoal),
                            style = MaterialTheme.typography.headlineSmall.merge(TabularStyle),
                            fontWeight = FontWeight.Bold,
                            color = colors.accent,
                        )
                        Text(
                            text = "pasos de meta diaria",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted,
                        )
                    }
                }
            }
        }

        // Editable Nightly Study Plan (Lun–Vie)
        item {
            PulsoCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        EyebrowLabel("Aprender con dirección")
                        Spacer(Modifier.height(3.dp))
                        Text("Tu foco de cada noche", style = MaterialTheme.typography.titleMedium, color = colors.text)
                    }
                    Surface(
                        onClick = { onEditStudyDay(state.selectedStudyDay) },
                        shape = RoundedCornerShape(9.dp),
                        color = colors.panel2,
                        border = BorderStroke(1.dp, colors.borderStrong),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 42.dp)
                            .testTag("edit_study_day_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, tint = colors.accent, modifier = Modifier.size(14.dp))
                            Text(
                                text = "Editar ${activePlan.day.lowercase()}",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.text2,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))

                // Day Tabs Lun–Vie
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    studyPlan.forEachIndexed { idx, p ->
                        val active = idx == state.selectedStudyDay
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) colors.panelActive else colors.panel2)
                                .border(
                                    1.dp,
                                    if (active) colors.accentBorder else colors.border,
                                    RoundedCornerShape(8.dp),
                                )
                                .clickable { onSelectStudyDay(idx) }
                                .defaultMinSize(minHeight = 42.dp)
                                .testTag("study_day_tab_$idx"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = p.day.take(3),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) colors.accent else colors.muted,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(activePlan.emoji, fontSize = 28.sp)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(colors.streakBg)
                            .border(1.dp, colors.streakBorder, RoundedCornerShape(6.dp))
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                    ) {
                        Text(priorityLabel, style = MaterialTheme.typography.labelMedium, color = colors.streakText)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(activePlan.title, style = MaterialTheme.typography.titleLarge, color = colors.text)
                Spacer(Modifier.height(12.dp))

                StudyBlockBox(
                    time = activePlan.block1Time,
                    title = activePlan.block1,
                    minutes = activePlan.block1Minutes,
                    accentColor = colors.accent,
                    bgColor = colors.accentSoft,
                )
                Text(
                    text = activePlan.breakLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.subtle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
                StudyBlockBox(
                    time = activePlan.block2Time,
                    title = activePlan.block2,
                    minutes = activePlan.block2Minutes,
                    accentColor = colors.accentPurple,
                    bgColor = colors.kpiPurpleBg,
                )
                if (activePlan.detail.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Text(activePlan.detail, style = MaterialTheme.typography.bodySmall, color = colors.muted)
                }
            }
        }

        // Editable Monday-Friday Routine
        item {
            PulsoCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        EyebrowLabel("Tu día base")
                        Spacer(Modifier.height(3.dp))
                        Text("Lunes a viernes", style = MaterialTheme.typography.titleMedium, color = colors.text)
                    }
                    Surface(
                        onClick = onAddRoutine,
                        shape = RoundedCornerShape(9.dp),
                        color = colors.panel2,
                        border = BorderStroke(1.dp, colors.accentBorder),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("add_routine_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = colors.accent, modifier = Modifier.size(16.dp))
                            Text("Bloque", style = MaterialTheme.typography.labelLarge, color = colors.accent)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))

                if (routine.isEmpty()) {
                    PulsoEmptyState(
                        title = "Tu horario está vacío.",
                        description = "Añade bloques de tiempo para diseñar tu día ideal de lunes a viernes.",
                        actionLabel = "Crear primer bloque",
                        onAction = onAddRoutine,
                    )
                } else {
                    routine.forEachIndexed { idx, block ->
                        val isStudy = block.type == "Estudio"
                        val markerColor = if (isStudy) colors.accentPurple else colors.accent
                        val durationBg = if (isStudy) colors.kpiPurpleBg else colors.accentSoft
                        val durationText = if (isStudy) colors.accentPurple else colors.accent

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.End,
                                modifier = Modifier
                                    .width(44.dp)
                                    .padding(top = 2.dp),
                            ) {
                                Text(
                                    text = block.start,
                                    style = MaterialTheme.typography.labelMedium.merge(TabularStyle),
                                    color = colors.text2,
                                )
                                Text(
                                    text = block.end,
                                    style = MaterialTheme.typography.labelSmall.merge(TabularStyle),
                                    letterSpacing = 0.sp,
                                    color = colors.subtle,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .padding(top = 7.dp)
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(markerColor),
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(block.emoji, fontSize = 17.sp)
                                    Text(
                                        text = block.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isStudy) colors.accent else colors.text,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                Text(
                                    text = block.note.ifBlank { block.type },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.muted,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(durationBg)
                                            .padding(horizontal = 7.dp, vertical = 3.dp),
                                    ) {
                                        Text(
                                            text = block.duration,
                                            style = MaterialTheme.typography.labelSmall.merge(TabularStyle),
                                            letterSpacing = 0.sp,
                                            color = durationText,
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { onEditRoutine(block) }) {
                                            Icon(
                                                Icons.Rounded.Edit,
                                                contentDescription = "Editar bloque ${block.title}",
                                                tint = colors.muted,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                        IconButton(onClick = { onDeleteRoutine(block) }) {
                                            Icon(
                                                Icons.Rounded.DeleteOutline,
                                                contentDescription = "Eliminar bloque ${block.title}",
                                                tint = colors.muted,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        if (idx < routine.lastIndex) HorizontalDivider(color = colors.borderSubtle)
                    }
                }
            }
        }

        // Flexible Micro-Sessions Card
        item {
            PulsoCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("🗣️ Micro-sesiones entre bloques", style = MaterialTheme.typography.titleMedium, color = colors.text)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(colors.panel2)
                            .border(1.dp, colors.borderStrong, RoundedCornerShape(7.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text("30–45 min / día", style = MaterialTheme.typography.labelSmall, color = colors.text2)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Aprovecha los espacios libres del día con prácticas cortas. Divide tu objetivo en bloques de 10 + 15 + 15 minutos cuando tengas una jornada agitada.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                )
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf("Repaso", "Audio / lectura", "Práctica breve").forEach { tag ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(7.dp))
                                .background(colors.kpiCyanBg)
                                .border(1.dp, colors.accentCyan.copy(alpha = 0.3f), RoundedCornerShape(7.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            Text(tag, style = MaterialTheme.typography.labelMedium, color = colors.accentCyan)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Úsalos para idiomas, lectura o tarjetas de repaso, y reserva los bloques profundos para tus proyectos que requieren máxima concentración.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.subtle,
                )
            }
        }

        // Weekend Card
        item {
            PulsoCard(
                containerColor = colors.weekendBg,
                borderColor = colors.weekendBorder,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(Icons.Rounded.Eco, contentDescription = null, tint = colors.accent, modifier = Modifier.size(22.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("El fin de semana es tuyo.", style = MaterialTheme.typography.titleSmall, color = colors.text)
                        Text(
                            text = "Sábado libre: planes, proyectos o descanso. Domingo: revisión opcional de 20–30 min. Tu base de constancia está de lunes a viernes.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted,
                        )
                    }
                }
            }
        }

        // Priorities Card
        item {
            PulsoCard {
                EyebrowLabel("Un camino a largo plazo")
                Spacer(Modifier.height(3.dp))
                Text("Tus prioridades", style = MaterialTheme.typography.titleMedium, color = colors.text)
                Spacer(Modifier.height(12.dp))
                PriorityItem(
                    dotColor = colors.accentPeach,
                    title = "Tu próximo salto profesional",
                    level = "PRIORIDAD ALTA",
                    body = "Tu habilidad principal, idiomas y proyectos aplicados que impulsan directamente tus metas actuales.",
                )
                HorizontalDivider(color = colors.borderSubtle, modifier = Modifier.padding(vertical = 10.dp))
                PriorityItem(
                    dotColor = colors.priorityMedium,
                    title = "Las bases que multiplican",
                    level = "PRIORIDAD MEDIA",
                    body = "Fundamentos teóricos y repaso estructurado. Una inversión duradera que fortalece todo lo demás.",
                )
                HorizontalDivider(color = colors.borderSubtle, modifier = Modifier.padding(vertical = 10.dp))
                PriorityItem(
                    dotColor = colors.accent,
                    title = "Curiosidad sin prisa",
                    level = "LARGO PLAZO",
                    body = "Exploración creativa y proyectos personales: avanza paso a paso y disfruta el proceso.",
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun StudyBlockBox(
    time: String,
    title: String,
    minutes: Int,
    accentColor: Color,
    bgColor: Color,
) {
    val colors = PulsoThemeTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor),
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(accentColor),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 13.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(time, style = MaterialTheme.typography.labelMedium.merge(TabularStyle), color = accentColor)
            Text(title, style = MaterialTheme.typography.titleSmall, color = colors.text)
            Text("$minutes minutos", style = MaterialTheme.typography.bodySmall.merge(TabularStyle), color = colors.muted)
        }
    }
}

@Composable
private fun PriorityItem(
    dotColor: Color,
    title: String,
    level: String,
    body: String,
) {
    val colors = PulsoThemeTokens.colors
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor),
        )
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = colors.text)
            EyebrowLabel(level)
            Text(body, style = MaterialTheme.typography.bodySmall, color = colors.muted)
        }
    }
}
