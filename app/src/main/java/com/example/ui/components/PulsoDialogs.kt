package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.Habit
import com.example.domain.MonthGoal
import com.example.domain.PulsoData
import com.example.domain.PulsoEngine
import com.example.domain.RoutineBlock
import com.example.domain.StudyCategory
import com.example.domain.StudyPlanDay
import com.example.domain.StudySession
import com.example.ui.theme.PulsoThemeTokens
import com.example.ui.theme.TabularStyle
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
private fun PulsoModalShell(
    title: String,
    subtitle: String,
    submitLabel: String,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSubmit: () -> Unit,
    isDestructive: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = PulsoThemeTokens.colors
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            shape = RoundedCornerShape(18.dp),
            color = colors.panel,
            border = BorderStroke(1.dp, colors.borderStrong),
            shadowElevation = 12.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        EyebrowLabel("Tu espacio, a tu medida")
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = colors.text,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cerrar diálogo",
                            tint = colors.muted,
                        )
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
                )

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    content()
                }

                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.danger,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 10.dp),
                    )
                }

                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = colors.border)
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, colors.borderStrong),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    ) {
                        Text(
                            text = "Cancelar",
                            color = colors.text2,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Button(
                        onClick = onSubmit,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDestructive) colors.danger else colors.accent,
                            contentColor = colors.accentInk,
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("modal_submit_button"),
                    ) {
                        Icon(
                            imageVector = if (isDestructive) Icons.Rounded.DeleteOutline else Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = submitLabel,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HabitEditorDialog(
    existing: Habit?,
    hasStepsHabit: Boolean,
    stepGoal: Int,
    onDismiss: () -> Unit,
    onSave: (emoji: String, name: String, group: String, days: List<Int>, linkSteps: Boolean) -> String?,
    onRequestDelete: (Habit) -> Unit,
) {
    val colors = PulsoThemeTokens.colors
    var emoji by rememberSaveable(existing?.id) { mutableStateOf(existing?.emoji ?: "✨") }
    var name by rememberSaveable(existing?.id) { mutableStateOf(existing?.name ?: "") }
    var group by rememberSaveable(existing?.id) { mutableStateOf(existing?.group ?: PulsoEngine.HABIT_GROUPS.first()) }
    var selectedDaysCsv by rememberSaveable(existing?.id) {
        mutableStateOf((existing?.days ?: listOf(1, 2, 3, 4, 5)).joinToString(","))
    }
    val selectedDays = remember(selectedDaysCsv) {
        selectedDaysCsv.split(",").mapNotNull { it.toIntOrNull() }.toSet()
    }
    var linkSteps by rememberSaveable(existing?.id) { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    PulsoModalShell(
        title = if (existing != null) "Editar hábito" else "Un nuevo hábito",
        subtitle = if (existing != null) {
            "Los cambios de nombre y frecuencia se aplican a todos los meses."
        } else {
            "Elige algo pequeño que quieras repetir. Cada acción cuenta."
        },
        submitLabel = if (existing != null) "Guardar hábito" else "Crear hábito",
        errorMessage = error,
        onDismiss = onDismiss,
        onSubmit = {
            error = onSave(emoji, name, group, selectedDays.toList(), linkSteps)
            if (error == null) onDismiss()
        },
    ) {
        val tfColors = pulsoTextFieldColors()
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = emoji,
                onValueChange = { if (it.length <= 20) emoji = it },
                label = { Text("Emoji") },
                singleLine = true,
                colors = tfColors,
                modifier = Modifier.width(86.dp),
            )
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 80) name = it },
                label = { Text("Nombre del hábito") },
                placeholder = { Text("Ej. Meditar 10 min") },
                singleLine = true,
                colors = tfColors,
                modifier = Modifier
                    .weight(1f)
                    .testTag("habit_name_input"),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Categoría", style = MaterialTheme.typography.labelLarge, color = colors.text2)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PulsoEngine.HABIT_GROUPS.forEach { g ->
                    val selected = g == group
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) colors.accentSoftStrong else colors.panel2)
                            .border(
                                1.dp,
                                if (selected) colors.accent else colors.borderStrong,
                                RoundedCornerShape(8.dp),
                            )
                            .clickable { group = g }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                    ) {
                        Text(
                            text = g,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) colors.accent else colors.muted,
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("¿Qué días quieres hacerlo?", style = MaterialTheme.typography.labelLarge, color = colors.text2)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                PulsoEngine.WEEKDAY_EDIT_ORDER.forEachIndexed { idx, dayVal ->
                    val active = dayVal in selectedDays
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) colors.accentSoftStrong else colors.panel2)
                            .border(
                                1.dp,
                                if (active) colors.accent else colors.borderStrong,
                                RoundedCornerShape(8.dp),
                            )
                            .clickable {
                                val nextDays = if (active) selectedDays - dayVal else selectedDays + dayVal
                                selectedDaysCsv = nextDays.sorted().joinToString(",")
                            }
                            .defaultMinSize(minHeight = 42.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = PulsoEngine.WEEKDAY_EDIT_LABELS[idx],
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) colors.accent else colors.muted,
                        )
                    }
                }
            }
        }

        if (existing?.isStepsLinked == true) {
            Text(
                text = "Este hábito está conectado al registro de pasos. Meta actual: ${PulsoEngine.formatNumber(stepGoal)} pasos/día.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
            )
        } else if (existing == null && !hasStepsHabit) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.panel2)
                    .border(1.dp, colors.borderStrong, RoundedCornerShape(10.dp))
                    .clickable { linkSteps = !linkSteps }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = linkSteps,
                    onCheckedChange = { linkSteps = it },
                    colors = CheckboxDefaults.colors(checkedColor = colors.accent, checkmarkColor = colors.accentInk),
                )
                Text(
                    text = "Vincular al registro diario de ${PulsoEngine.formatNumber(stepGoal)} pasos",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.text2,
                )
            }
        }

        if (existing != null) {
            TextButton(
                onClick = {
                    onDismiss()
                    onRequestDelete(existing)
                },
                modifier = Modifier.defaultMinSize(minHeight = 44.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = null,
                    tint = colors.danger,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text("Eliminar este hábito", color = colors.danger)
            }
        }
    }
}

@Composable
fun StepsEditorDialog(
    year: Int,
    month: Int,
    initialDay: Int,
    daysInMonth: Int,
    stepsByDay: Map<Int, Int>,
    stepGoal: Int,
    onDismiss: () -> Unit,
    onSave: (day: Int, steps: Int) -> String?,
) {
    val colors = PulsoThemeTokens.colors
    var selectedDay by rememberSaveable(year, month) { mutableStateOf(initialDay) }
    var stepsText by rememberSaveable(year, month) { mutableStateOf((stepsByDay[initialDay] ?: 0).toString()) }
    var error by remember { mutableStateOf<String?>(null) }

    val presets = remember(stepGoal) {
        listOf(0.25, 0.5, 0.75, 1.0)
            .map { f -> max(100, ((stepGoal * f) / 100.0).roundToInt() * 100) }
            .distinct()
    }

    PulsoModalShell(
        title = "Cada paso suma.",
        subtitle = "Registra tu movimiento del $selectedDay de ${PulsoEngine.MONTHS[month].lowercase()} de $year.",
        submitLabel = "Guardar pasos",
        errorMessage = error,
        onDismiss = onDismiss,
        onSubmit = {
            val count = stepsText.trim().toIntOrNull()
            if (count == null) {
                error = "Escribe un número entero válido de pasos."
            } else {
                error = onSave(selectedDay, count)
                if (error == null) onDismiss()
            }
        },
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .align(Alignment.CenterHorizontally)
                .clip(RoundedCornerShape(14.dp))
                .background(colors.kpiCyanBg)
                .border(1.dp, colors.accentCyan.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.DirectionsWalk,
                contentDescription = null,
                tint = colors.accentCyan,
                modifier = Modifier.size(28.dp),
            )
        }

        OutlinedTextField(
            value = stepsText,
            onValueChange = { if (it.all { ch -> ch.isDigit() } && it.length <= 6) stepsText = it },
            label = { Text("Pasos reales del día") },
            singleLine = true,
            colors = pulsoTextFieldColors(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("steps_input"),
        )

        Text(
            text = "Meta diaria: ${PulsoEngine.formatNumber(stepGoal)} pasos. El hábito se marca automáticamente al llegar.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.muted,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            presets.forEach { preset ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.panel2)
                        .border(1.dp, colors.borderStrong, RoundedCornerShape(8.dp))
                        .clickable { stepsText = preset.toString() }
                        .defaultMinSize(minHeight = 42.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = PulsoEngine.formatNumber(preset),
                        style = MaterialTheme.typography.labelMedium.merge(TabularStyle),
                        color = colors.text2,
                    )
                }
            }
        }

        DayPickerRow(
            label = "Día de ${PulsoEngine.MONTHS[month].lowercase()}",
            day = selectedDay,
            maxDay = daysInMonth,
            onDayChange = { newDay ->
                selectedDay = newDay
                stepsText = (stepsByDay[newDay] ?: 0).toString()
                error = null
            },
        )
    }
}

@Composable
private fun DayPickerRow(
    label: String,
    day: Int,
    maxDay: Int,
    onDayChange: (Int) -> Unit,
) {
    val colors = PulsoThemeTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(colors.panel2)
            .border(1.dp, colors.border, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = colors.muted,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = { onDayChange((day - 1).coerceAtLeast(1)) },
                enabled = day > 1,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.defaultMinSize(minWidth = 44.dp, minHeight = 40.dp),
            ) {
                Text("−", color = colors.text)
            }
            Text(
                text = day.toString().padStart(2, '0'),
                style = MaterialTheme.typography.titleMedium.merge(TabularStyle),
                color = colors.text,
            )
            OutlinedButton(
                onClick = { onDayChange((day + 1).coerceAtMost(maxDay)) },
                enabled = day < maxDay,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.defaultMinSize(minWidth = 44.dp, minHeight = 40.dp),
            ) {
                Text("+", color = colors.text)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SessionEditorDialog(
    year: Int,
    month: Int,
    defaultDay: Int,
    daysInMonth: Int,
    existing: StudySession?,
    onDismiss: () -> Unit,
    onSave: (day: Int, minutes: Int, categoryId: String, learning: String) -> String?,
) {
    val colors = PulsoThemeTokens.colors
    val initialDay = existing?.date?.substring(8, 10)?.toIntOrNull() ?: defaultDay
    val defaultCat = remember(year, month, initialDay) {
        existing?.category ?: listOf(
            "exploracion", "python", "matematicas", "python", "ia", "exploracion", "exploracion",
        )[PulsoEngine.weekday(year, month, initialDay)]
    }
    var day by rememberSaveable(existing?.id, year, month) { mutableStateOf(initialDay) }
    var minutesText by rememberSaveable(existing?.id) { mutableStateOf(existing?.minutes?.toString() ?: "") }
    var category by rememberSaveable(existing?.id) { mutableStateOf(defaultCat) }
    var learning by rememberSaveable(existing?.id) { mutableStateOf(existing?.learning ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    PulsoModalShell(
        title = if (existing != null) "Editar sesión" else "Hoy aprendiste algo.",
        subtitle = "Los minutos reales importan. Y lo que te llevas, todavía más.",
        submitLabel = if (existing != null) "Guardar sesión" else "Guardar aprendizaje",
        errorMessage = error,
        onDismiss = onDismiss,
        onSubmit = {
            val mins = minutesText.trim().toIntOrNull()
            if (mins == null) {
                error = "Escribe los minutos reales (1 – 1.440)."
            } else {
                error = onSave(day, mins, category, learning)
                if (error == null) onDismiss()
            }
        },
    ) {
        val tfColors = pulsoTextFieldColors()
        DayPickerRow(
            label = "Fecha (${PulsoEngine.MONTHS[month]} $year)",
            day = day,
            maxDay = daysInMonth,
            onDayChange = { day = it },
        )

        OutlinedTextField(
            value = minutesText,
            onValueChange = { if (it.all { ch -> ch.isDigit() } && it.length <= 4) minutesText = it },
            label = { Text("Minutos reales") },
            placeholder = { Text("90") },
            singleLine = true,
            colors = tfColors,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("session_minutes_input"),
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Área de aprendizaje", style = MaterialTheme.typography.labelLarge, color = colors.text2)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                StudyCategory.entries.forEach { cat ->
                    val selected = cat.id == category
                    val catColor = colors.categoryColor(cat.id)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) catColor.copy(alpha = 0.16f) else colors.panel2)
                            .border(
                                1.dp,
                                if (selected) catColor else colors.borderStrong,
                                RoundedCornerShape(8.dp),
                            )
                            .clickable { category = cat.id }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(catColor),
                        )
                        Text(
                            text = cat.displayName,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) colors.text else colors.muted,
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = learning,
            onValueChange = { if (it.length <= 3000) learning = it },
            label = { Text("¿Qué aprendí hoy?") },
            placeholder = { Text("Ej. Resumí un capítulo clave y completé 3 ejercicios prácticos…") },
            minLines = 3,
            maxLines = 6,
            colors = tfColors,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun GoalEditorDialog(
    year: Int,
    month: Int,
    existing: MonthGoal?,
    onDismiss: () -> Unit,
    onSave: (String) -> String?,
) {
    var text by rememberSaveable(existing?.id) { mutableStateOf(existing?.text ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    PulsoModalShell(
        title = if (existing != null) "Editar objetivo" else "Una meta para este mes",
        subtitle = "${PulsoEngine.MONTHS[month]} $year · Puedes avanzar a tu ritmo.",
        submitLabel = if (existing != null) "Guardar objetivo" else "Añadir objetivo",
        errorMessage = error,
        onDismiss = onDismiss,
        onSubmit = {
            error = onSave(text)
            if (error == null) onDismiss()
        },
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = { if (it.length <= 180) text = it },
            label = { Text("¿Qué quieres conseguir?") },
            placeholder = { Text("Ej. Terminar la lectura de un libro 📚") },
            minLines = 2,
            maxLines = 4,
            colors = pulsoTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("goal_text_input"),
        )
    }
}

private enum class TimePickerTarget { START, END }

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun RoutineBlockEditorDialog(
    existing: RoutineBlock?,
    onDismiss: () -> Unit,
    onSave: (emoji: String, title: String, start: String, end: String, type: String, note: String) -> String?,
) {
    val colors = PulsoThemeTokens.colors
    val tfColors = pulsoTextFieldColors()
    var emoji by rememberSaveable(existing?.id) { mutableStateOf(existing?.emoji ?: "✨") }
    var title by rememberSaveable(existing?.id) { mutableStateOf(existing?.title ?: "") }
    var start by rememberSaveable(existing?.id) { mutableStateOf(existing?.start ?: "09:00") }
    var end by rememberSaveable(existing?.id) { mutableStateOf(existing?.end ?: "10:00") }
    var type by rememberSaveable(existing?.id) { mutableStateOf(existing?.type ?: "Personal") }
    var note by rememberSaveable(existing?.id) { mutableStateOf(existing?.note ?: "") }
    var error by remember { mutableStateOf<String?>(null) }
    var pickerTarget by remember { mutableStateOf<TimePickerTarget?>(null) }

    val timeRegex = remember { Regex("^([01]\\d|2[0-3]):[0-5]\\d$") }
    val computedDuration = if (timeRegex.matches(start) && timeRegex.matches(end)) {
        PulsoEngine.computeDurationLabel(start, end)
    } else {
        "—"
    }

    PulsoModalShell(
        title = if (existing != null) "Editar bloque de horario" else "Nuevo bloque de horario",
        subtitle = "Se ordenan automáticamente por hora de inicio. Duración calculada: $computedDuration.",
        submitLabel = if (existing != null) "Guardar bloque" else "Añadir bloque",
        errorMessage = error,
        onDismiss = onDismiss,
        onSubmit = {
            error = onSave(emoji, title, start.trim(), end.trim(), type, note)
            if (error == null) onDismiss()
        },
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = emoji,
                onValueChange = { if (it.length <= 20) emoji = it },
                label = { Text("Emoji") },
                singleLine = true,
                colors = tfColors,
                modifier = Modifier.width(86.dp),
            )
            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 80) title = it },
                label = { Text("Actividad") },
                placeholder = { Text("Ej. Estudio profundo") },
                singleLine = true,
                colors = tfColors,
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TimeSelectorField(
                label = "Inicio",
                timeText = start,
                onClick = { pickerTarget = TimePickerTarget.START },
                modifier = Modifier
                    .weight(1f)
                    .testTag("routine_start_time_picker"),
            )
            TimeSelectorField(
                label = "Fin",
                timeText = end,
                onClick = { pickerTarget = TimePickerTarget.END },
                modifier = Modifier
                    .weight(1f)
                    .testTag("routine_end_time_picker"),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Tipo de bloque", style = MaterialTheme.typography.labelLarge, color = colors.text2)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                PulsoEngine.ROUTINE_TYPES.forEach { t ->
                    val selected = t == type
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) colors.accentSoftStrong else colors.panel2)
                            .border(
                                1.dp,
                                if (selected) colors.accent else colors.borderStrong,
                                RoundedCornerShape(8.dp),
                            )
                            .clickable { type = t }
                            .padding(horizontal = 11.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = t,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) colors.accent else colors.muted,
                        )
                    }
                }
            }
        }
        OutlinedTextField(
            value = note,
            onValueChange = { if (it.length <= 200) note = it },
            label = { Text("Nota breve") },
            placeholder = { Text("Ej. Sin distracciones ni notificaciones") },
            singleLine = true,
            colors = tfColors,
            modifier = Modifier.fillMaxWidth(),
        )
    }

    pickerTarget?.let { target ->
        val currentValue = if (target == TimePickerTarget.START) start else end
        val parts = currentValue.split(":")
        val initHour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 9
        val initMin = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
        val timePickerState = rememberTimePickerState(
            initialHour = initHour,
            initialMinute = initMin,
            is24Hour = true,
        )
        var useKeyboardInput by remember(target) { mutableStateOf(false) }
        val pickerColors = TimePickerDefaults.colors(
            clockDialColor = colors.panel2,
            clockDialSelectedContentColor = colors.accentInk,
            clockDialUnselectedContentColor = colors.text,
            selectorColor = colors.accent,
            containerColor = colors.panel,
            timeSelectorSelectedContainerColor = colors.accentSoftStrong,
            timeSelectorUnselectedContainerColor = colors.panel2,
            timeSelectorSelectedContentColor = colors.accent,
            timeSelectorUnselectedContentColor = colors.text2,
        )
        AlertDialog(
            onDismissRequest = { pickerTarget = null },
            containerColor = colors.panel,
            titleContentColor = colors.text,
            textContentColor = colors.text,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (target == TimePickerTarget.START) "Hora de inicio" else "Hora de fin",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.text,
                    )
                    IconButton(
                        onClick = { useKeyboardInput = !useKeyboardInput },
                        modifier = Modifier.testTag("toggle_time_input_mode"),
                    ) {
                        Icon(
                            imageVector = if (useKeyboardInput) Icons.Rounded.AccessTime else Icons.Rounded.Keyboard,
                            contentDescription = if (useKeyboardInput) "Cambiar a reloj" else "Cambiar a entrada numérica",
                            tint = colors.accent,
                        )
                    }
                }
            },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center,
                ) {
                    if (useKeyboardInput) {
                        TimeInput(
                            state = timePickerState,
                            colors = pickerColors,
                        )
                    } else {
                        TimePicker(
                            state = timePickerState,
                            colors = pickerColors,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val formatted = String.format(
                            Locale.US,
                            "%02d:%02d",
                            timePickerState.hour,
                            timePickerState.minute,
                        )
                        if (target == TimePickerTarget.START) start = formatted else end = formatted
                        error = null
                        pickerTarget = null
                    },
                ) {
                    Text("Aplicar", color = colors.accent, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pickerTarget = null }) {
                    Text("Cancelar", color = colors.muted)
                }
            },
        )
    }
}

@Composable
private fun TimeSelectorField(
    label: String,
    timeText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PulsoThemeTokens.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(colors.inputBg)
            .border(1.dp, colors.borderStrong, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .defaultMinSize(minHeight = 54.dp)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.muted,
            letterSpacing = 0.sp,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = timeText,
                style = MaterialTheme.typography.titleMedium.merge(TabularStyle),
                color = colors.text,
            )
            Icon(
                imageVector = Icons.Rounded.AccessTime,
                contentDescription = "Elegir $label",
                tint = colors.accent,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudyPlanDayEditorDialog(
    plan: StudyPlanDay,
    onDismiss: () -> Unit,
    onSave: (
        emoji: String,
        title: String,
        categoryId: String,
        block1Time: String,
        block1: String,
        block1Minutes: Int,
        breakLabel: String,
        block2Time: String,
        block2: String,
        block2Minutes: Int,
        detail: String,
    ) -> String?,
) {
    val colors = PulsoThemeTokens.colors
    val tfColors = pulsoTextFieldColors()
    var emoji by rememberSaveable(plan.day) { mutableStateOf(plan.emoji) }
    var title by rememberSaveable(plan.day) { mutableStateOf(plan.title) }
    var category by rememberSaveable(plan.day) { mutableStateOf(plan.category) }
    var b1Time by rememberSaveable(plan.day) { mutableStateOf(plan.block1Time) }
    var b1 by rememberSaveable(plan.day) { mutableStateOf(plan.block1) }
    var b1Min by rememberSaveable(plan.day) { mutableStateOf(plan.block1Minutes.toString()) }
    var brk by rememberSaveable(plan.day) { mutableStateOf(plan.breakLabel) }
    var b2Time by rememberSaveable(plan.day) { mutableStateOf(plan.block2Time) }
    var b2 by rememberSaveable(plan.day) { mutableStateOf(plan.block2) }
    var b2Min by rememberSaveable(plan.day) { mutableStateOf(plan.block2Minutes.toString()) }
    var detail by rememberSaveable(plan.day) { mutableStateOf(plan.detail) }
    var error by remember { mutableStateOf<String?>(null) }

    PulsoModalShell(
        title = "Editar estudio · ${plan.day}",
        subtitle = "Personaliza los bloques nocturnos y el enfoque de este día.",
        submitLabel = "Guardar día",
        errorMessage = error,
        onDismiss = onDismiss,
        onSubmit = {
            val m1 = b1Min.trim().toIntOrNull()
            val m2 = b2Min.trim().toIntOrNull()
            if (m1 == null || m2 == null) {
                error = "Indica los minutos de ambos bloques (5 – 480)."
            } else {
                error = onSave(emoji, title, category, b1Time, b1, m1, brk, b2Time, b2, m2, detail)
                if (error == null) onDismiss()
            }
        },
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = emoji,
                onValueChange = { if (it.length <= 20) emoji = it },
                label = { Text("Emoji") },
                singleLine = true,
                colors = tfColors,
                modifier = Modifier.width(86.dp),
            )
            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 80) title = it },
                label = { Text("Tema principal") },
                singleLine = true,
                colors = tfColors,
                modifier = Modifier.weight(1f),
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            StudyCategory.entries.forEach { cat ->
                val selected = cat.id == category
                val catColor = colors.categoryColor(cat.id)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) catColor.copy(alpha = 0.16f) else colors.panel2)
                        .border(1.dp, if (selected) catColor else colors.borderStrong, RoundedCornerShape(8.dp))
                        .clickable { category = cat.id }
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                ) {
                    Text(
                        text = cat.displayName,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) colors.text else colors.muted,
                    )
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = b1Time,
                onValueChange = { if (it.length <= 30) b1Time = it },
                label = { Text("Horario bloque 1") },
                singleLine = true,
                colors = tfColors,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = b1Min,
                onValueChange = { if (it.all { c -> c.isDigit() } && it.length <= 3) b1Min = it },
                label = { Text("Minutos") },
                singleLine = true,
                colors = tfColors,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.width(96.dp),
            )
        }
        OutlinedTextField(
            value = b1,
            onValueChange = { if (it.length <= 100) b1 = it },
            label = { Text("Bloque 1") },
            singleLine = true,
            colors = tfColors,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = brk,
            onValueChange = { if (it.length <= 60) brk = it },
            label = { Text("Descanso entre bloques") },
            singleLine = true,
            colors = tfColors,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = b2Time,
                onValueChange = { if (it.length <= 30) b2Time = it },
                label = { Text("Horario bloque 2") },
                singleLine = true,
                colors = tfColors,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = b2Min,
                onValueChange = { if (it.all { c -> c.isDigit() } && it.length <= 3) b2Min = it },
                label = { Text("Minutos") },
                singleLine = true,
                colors = tfColors,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.width(96.dp),
            )
        }
        OutlinedTextField(
            value = b2,
            onValueChange = { if (it.length <= 100) b2 = it },
            label = { Text("Bloque 2") },
            singleLine = true,
            colors = tfColors,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = detail,
            onValueChange = { if (it.length <= 600) detail = it },
            label = { Text("Enfoque y notas") },
            minLines = 2,
            maxLines = 4,
            colors = tfColors,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    description: String,
    previewText: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val colors = PulsoThemeTokens.colors
    PulsoModalShell(
        title = title,
        subtitle = description,
        submitLabel = "Eliminar",
        errorMessage = null,
        isDestructive = true,
        onDismiss = onDismiss,
        onSubmit = {
            onConfirm()
            onDismiss()
        },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(colors.dangerBg)
                .border(1.dp, colors.dangerBorder, RoundedCornerShape(10.dp))
                .padding(14.dp),
        ) {
            Text(
                text = previewText,
                style = MaterialTheme.typography.titleSmall,
                color = colors.danger,
            )
        }
    }
}

@Composable
fun ImportBackupConfirmDialog(
    incoming: PulsoData,
    onExportCurrentFirst: () -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val colors = PulsoThemeTokens.colors
    val habitCount = incoming.habits.size
    val monthCount = incoming.months.size

    PulsoModalShell(
        title = "Restaurar tu progreso",
        subtitle = "El respaldo reemplazará tus datos actuales. Puedes exportar una copia antes de continuar.",
        submitLabel = "Restaurar respaldo",
        errorMessage = null,
        onDismiss = onDismiss,
        onSubmit = onConfirm,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(colors.accentSoft)
                .border(1.dp, colors.accentBorder, RoundedCornerShape(12.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(28.dp),
            )
            Column {
                Text(
                    text = "$habitCount ${if (habitCount == 1) "hábito" else "hábitos"}",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.text,
                )
                Text(
                    text = "$monthCount ${if (monthCount == 1) "mes de registros" else "meses de registros"} · Esquema v${incoming.version}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                )
            }
        }
        TextButton(
            onClick = onExportCurrentFirst,
            modifier = Modifier.defaultMinSize(minHeight = 44.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Download,
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text("Exportar mis datos actuales primero", color = colors.accent)
        }
    }
}
