package com.example.domain

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Calendar
import java.util.Locale
import java.util.UUID
import kotlin.math.ceil

object PulsoEngine {
    const val MIN_YEAR = 2000
    const val MAX_YEAR = 2100
    const val MAX_HABITS = 25
    const val MAX_ROUTINE_BLOCKS = 40
    const val MAX_NOTES_LENGTH = 30000
    const val DEFAULT_STEP_GOAL = 10000

    val MONTHS = listOf(
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre",
    )

    val WEEKDAY_SHORT = listOf("D", "L", "M", "X", "J", "V", "S")
    val WEEKDAY_NAMES = listOf("domingo", "lunes", "martes", "miércoles", "jueves", "viernes", "sábado")
    val WEEKDAY_EDIT_ORDER = listOf(1, 2, 3, 4, 5, 6, 0)
    val WEEKDAY_EDIT_LABELS = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")

    val HABIT_GROUPS = listOf("Aprendizaje", "Movimiento", "Bienestar", "Personal")
    val ROUTINE_TYPES = listOf("Trabajo", "Estudio", "Movimiento", "Lectura", "Descanso", "Personal")
    val THEMES = PulsoThemeMode.entries.map { it.id }

    private val WEEKDAYS = listOf(1, 2, 3, 4, 5)
    private val EVERYDAY = listOf(0, 1, 2, 3, 4, 5, 6)

    fun uid(): String = UUID.randomUUID().toString()

    fun todayISO(): String {
        val cal = Calendar.getInstance()
        return dateKey(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH),
        )
    }

    fun isLeapYear(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    /**
     * Exact parity with JS Date(year, month + 1, 0).getDate() where month is 0..11.
     */
    fun daysInMonth(year: Int, month: Int): Int = when (month) {
        0, 2, 4, 6, 7, 9, 11 -> 31
        3, 5, 8, 10 -> 30
        1 -> if (isLeapYear(year)) 29 else 28
        else -> throw IllegalArgumentException("Mes fuera de rango: $month")
    }

    /**
     * Exact parity with JS Date(year, month, day).getDay(): 0=Sunday .. 6=Saturday.
     * Pure proleptic Gregorian Sakamoto formula, immune to timezone/DST shifts.
     */
    fun weekday(year: Int, month: Int, day: Int): Int {
        val offsets = intArrayOf(0, 3, 2, 5, 0, 3, 5, 1, 4, 6, 2, 4)
        val m = month + 1
        val y = if (m < 3) year - 1 else year
        return (y + y / 4 - y / 100 + y / 400 + offsets[m - 1] + day) % 7
    }

    fun monthKey(year: Int, month: Int): String =
        "%04d-%02d".format(Locale.US, year, month + 1)

    fun dateKey(year: Int, month: Int, day: Int): String =
        "%04d-%02d-%02d".format(Locale.US, year, month + 1, day)

    fun pct(done: Int, total: Int): Double =
        if (total > 0) (done.toDouble() / total.toDouble()) * 100.0 else 0.0

    private val esLocale: Locale = Locale.forLanguageTag("es-ES")

    private fun createSpanishSymbols(): DecimalFormatSymbols =
        DecimalFormatSymbols(esLocale).apply {
            groupingSeparator = '.'
            decimalSeparator = ','
        }

    private val numberFormatHolder = object : ThreadLocal<DecimalFormat>() {
        override fun initialValue(): DecimalFormat = DecimalFormat("#,##0", createSpanishSymbols())
    }

    private val percentFormatHolder = object : ThreadLocal<DecimalFormat>() {
        override fun initialValue(): DecimalFormat = DecimalFormat("0.0", createSpanishSymbols())
    }

    fun formatNumber(n: Int): String =
        (numberFormatHolder.get() ?: DecimalFormat("#,##0", createSpanishSymbols())).format(n)

    fun formatPercent(value: Double): String =
        "${(percentFormatHolder.get() ?: DecimalFormat("0.0", createSpanishSymbols())).format(value)}%"

    fun formatMinutes(totalMinutes: Int): String {
        val safe = totalMinutes.coerceAtLeast(0)
        val hours = safe / 60
        val mins = safe % 60
        return "$hours h ${"%02d".format(Locale.US, mins)} min"
    }

    fun formatShortDuration(totalMinutes: Int): String {
        val safe = totalMinutes.coerceAtLeast(0)
        val hours = safe / 60
        val mins = safe % 60
        if (hours == 0) return "$mins min"
        if (mins == 0) return "$hours h"
        return "$hours h ${"%02d".format(Locale.US, mins)}"
    }

    fun computeDurationLabel(start: String, end: String): String {
        val (sh, sm) = start.split(":").map { it.toInt() }
        val (eh, em) = end.split(":").map { it.toInt() }
        var diff = eh * 60 + em - (sh * 60 + sm)
        if (diff <= 0) diff += 24 * 60
        return formatShortDuration(diff)
    }

    fun weeklyStudyGoalMinutes(studyPlan: List<StudyPlanDay>): Int =
        studyPlan.sumOf { it.block1Minutes + it.block2Minutes }

    fun createDefaultRoutine(): List<RoutineBlock> = listOf(
        RoutineBlock("r-1", "07:00", "07:30", "Desayuno y lectura breve", "30 min", "Lectura", "📖", "Empieza la mañana con calma y sin pantallas"),
        RoutineBlock("r-2", "07:30", "08:00", "Preparar el día", "30 min", "Personal", "☀️", "Define tus 3 prioridades antes de comenzar"),
        RoutineBlock("r-3", "08:00", "13:00", "Jornada principal · mañana", "5 h", "Trabajo", "💻", "Bloque principal de trabajo o clases con pausas activas"),
        RoutineBlock("r-4", "13:00", "14:00", "Almuerzo y descanso", "1 h", "Descanso", "🍽️", "Desconexión real para recargar energía"),
        RoutineBlock("r-5", "14:00", "18:00", "Jornada principal · tarde", "4 h", "Trabajo", "💻", "Cierra tareas clave y aprovecha espacios breves para repaso"),
        RoutineBlock("r-6", "18:00", "19:00", "Actividad física", "1 h", "Movimiento", "🏃", "Caminar, correr, gimnasio o entrenar a tu ritmo"),
        RoutineBlock("r-7", "19:00", "19:30", "Cena y descanso", "30 min", "Descanso", "🥗", "Cena ligera antes de tu bloque de aprendizaje"),
        RoutineBlock("r-8", "19:30", "21:00", "Enfoque profundo · bloque 1", "1 h 30", "Estudio", "🎯", "Concentración sin notificaciones ni interrupciones"),
        RoutineBlock("r-9", "21:00", "21:15", "Pausa activa", "15 min", "Descanso", "☕", "Estira las piernas, hidrátate y descansa la vista"),
        RoutineBlock("r-10", "21:15", "22:30", "Enfoque profundo · bloque 2", "1 h 15", "Estudio", "🧠", "Práctica aplicada, ejercicios o proyecto personal"),
        RoutineBlock("r-11", "22:30", "23:00", "Lectura y cierre del día", "30 min", "Lectura", "🌙", "Desconexión digital y preparación para mañana"),
        RoutineBlock("r-12", "23:00", "07:00", "Descanso nocturno", "8 h", "Descanso", "💤", "Sueño reparador para sostener tu ritmo"),
    )

    fun createDefaultStudyPlan(): List<StudyPlanDay> = listOf(
        StudyPlanDay(
            day = "Lunes",
            emoji = "🎯",
            title = "Habilidad principal · práctica",
            category = StudyCategory.PYTHON.id,
            block1Time = "19:30 – 21:00",
            block1 = "Teoría y práctica guiada",
            block1Minutes = 90,
            breakLabel = "15 min de descanso",
            block2Time = "21:15 – 22:30",
            block2 = "Ejercicios aplicados",
            block2Minutes = 75,
            detail = "Dedica el inicio de la semana a tu habilidad más importante: aprende un concepto y ponlo en práctica de inmediato.",
        ),
        StudyPlanDay(
            day = "Martes",
            emoji = "📐",
            title = "Fundamentos y teoría",
            category = StudyCategory.MATEMATICAS.id,
            block1Time = "19:30 – 21:00",
            block1 = "Conceptos base y apuntes",
            block1Minutes = 90,
            breakLabel = "15 min de descanso",
            block2Time = "21:15 – 22:30",
            block2 = "Resolución de problemas",
            block2Minutes = 75,
            detail = "Refuerza las bases que sostienen tu progreso a mediano plazo con ejercicios activos y notas propias.",
        ),
        StudyPlanDay(
            day = "Miércoles",
            emoji = "🚀",
            title = "Proyecto aplicado",
            category = StudyCategory.IA.id,
            block1Time = "19:30 – 21:00",
            block1 = "Construcción de proyecto",
            block1Minutes = 90,
            breakLabel = "15 min de descanso",
            block2Time = "21:15 – 22:30",
            block2 = "Revisión, mejoras y pruebas",
            block2Minutes = 75,
            detail = "Lleva lo aprendido a un resultado tangible. Construir, iterar y documentar también cuenta como estudiar.",
        ),
        StudyPlanDay(
            day = "Jueves",
            emoji = "🗣️",
            title = "Idiomas y comunicación",
            category = StudyCategory.INGLES.id,
            block1Time = "19:30 – 21:00",
            block1 = "Comprensión auditiva y lectura",
            block1Minutes = 90,
            breakLabel = "15 min de descanso",
            block2Time = "21:15 – 22:30",
            block2 = "Vocabulario y práctica activa",
            block2Minutes = 75,
            detail = "Combina escucha activa, lectura y expresión en voz alta para mejorar fluidez sin saturarte.",
        ),
        StudyPlanDay(
            day = "Viernes",
            emoji = "🛠️",
            title = "Exploración creativa",
            category = StudyCategory.EXPLORACION.id,
            block1Time = "19:30 – 21:00",
            block1 = "Tema libre o curiosidad",
            block1Minutes = 90,
            breakLabel = "15 min de descanso",
            block2Time = "21:15 – 22:30",
            block2 = "Síntesis y cierre semanal",
            block2Minutes = 75,
            detail = "Espacio flexible para explorar nuevas ideas, continuar un proyecto o repasar lo que más te interesó en la semana.",
        ),
    )

    fun createDefaultHabits(): List<Habit> = listOf(
        Habit("wake", "Despertar a hora fija", "⏰", WEEKDAYS, "Bienestar"),
        Habit("kindle", "Leer 20 minutos", "📖", EVERYDAY, "Personal"),
        Habit("english", "Practicar idiomas · 30 min", "🗣️", WEEKDAYS, "Aprendizaje"),
        Habit("breaks", "Pausas activas cada hora", "🧍", WEEKDAYS, "Bienestar"),
        Habit("run", "Ejercicio · 30 minutos", "🏃", WEEKDAYS, "Movimiento"),
        Habit("steps", "Caminar 10.000 pasos", "👟", EVERYDAY, "Movimiento", type = "steps"),
        Habit("study1", "Enfoque profundo · bloque 1", "🎯", WEEKDAYS, "Aprendizaje"),
        Habit("study2", "Enfoque profundo · bloque 2", "🧠", WEEKDAYS, "Aprendizaje"),
        Habit("water", "Hidratación diaria", "💧", EVERYDAY, "Bienestar"),
        Habit("macros", "Alimentación consciente", "🥗", EVERYDAY, "Bienestar"),
        Habit("social", "Estudio sin distracciones", "📵", WEEKDAYS, "Personal"),
        Habit("sleep", "Dormir 7–8 horas", "🌙", EVERYDAY, "Bienestar"),
        Habit("gratitude", "Diario o reflexión breve", "✨", EVERYDAY, "Personal"),
    )

    fun defaultMonth(): MonthRecord = MonthRecord(
        checks = emptyMap(),
        steps = emptyMap(),
        sessions = emptyList(),
        notes = "",
        goals = listOf(
            MonthGoal("default-goal-1", "Terminar la lectura de un libro 📚", false),
            MonthGoal("default-goal-2", "Organizar mis finanzas y plan del mes", false),
            MonthGoal("default-goal-3", "Completar un proyecto personal clave ✨", false),
            MonthGoal("default-goal-4", "Sostener al menos 80 % de constancia semanal", false),
        ),
    )

    fun createInitialData(today: String = todayISO()): PulsoData {
        val year = today.substring(0, 4).toInt().coerceIn(MIN_YEAR, MAX_YEAR)
        val month = (today.substring(5, 7).toInt() - 1).coerceIn(0, 11)
        return PulsoData(
            version = 2,
            profile = Profile(),
            habits = createDefaultHabits(),
            routine = createDefaultRoutine(),
            studyPlan = createDefaultStudyPlan(),
            months = emptyMap(),
            preferences = Preferences(year = year, month = month, theme = PulsoThemeMode.DARK.id),
        )
    }

    fun getMonthOrDefault(data: PulsoData, year: Int, month: Int): MonthRecord =
        data.months[monthKey(year, month)] ?: defaultMonth()

    fun updateMonth(
        data: PulsoData,
        year: Int,
        month: Int,
        transform: (MonthRecord) -> MonthRecord,
    ): PulsoData {
        val key = monthKey(year, month)
        val current = data.months[key] ?: defaultMonth()
        val updated = transform(current)
        return data.copy(months = data.months + (key to updated))
    }

    fun isScheduled(habit: Habit, year: Int, month: Int, day: Int): Boolean =
        habit.days.contains(weekday(year, month, day))

    fun isChecked(
        habit: Habit,
        record: MonthRecord,
        day: Int,
        stepGoal: Int = DEFAULT_STEP_GOAL,
    ): Boolean = if (habit.isStepsLinked) {
        (record.steps[day] ?: 0) >= stepGoal
    } else {
        (record.checks[habit.id] ?: emptyList()).contains(day)
    }

    fun toggleCheck(
        data: PulsoData,
        habit: Habit,
        year: Int,
        month: Int,
        day: Int,
        stepGoal: Int = data.profile.stepGoal,
    ): PulsoData {
        if (!isScheduled(habit, year, month, day)) return data
        return updateMonth(data, year, month) { rec ->
            if (habit.isStepsLinked) {
                val nextSteps = if (isChecked(habit, rec, day, stepGoal)) 0 else stepGoal
                rec.copy(steps = rec.steps + (day to nextSteps))
            } else {
                val currentSet = (rec.checks[habit.id] ?: emptyList()).toMutableSet()
                if (!currentSet.add(day)) currentSet.remove(day)
                val sorted = currentSet.sorted()
                rec.copy(checks = rec.checks + (habit.id to sorted))
            }
        }
    }

    fun monthStats(
        data: PulsoData,
        year: Int,
        month: Int,
        selectedWeek: Int = 0,
    ): MonthStats {
        val record = data.months[monthKey(year, month)] ?: MonthRecord()
        val stepGoal = data.profile.stepGoal
        val count = daysInMonth(year, month)
        val days = (1..count).filter { day ->
            selectedWeek == 0 || ceil(day / 7.0).toInt() == selectedWeek
        }
        val habitStats = data.habits.map { habit ->
            val planned = days.filter { day -> isScheduled(habit, year, month, day) }
            val done = planned.count { day -> isChecked(habit, record, day, stepGoal) }
            HabitStat(
                habit = habit,
                done = done,
                total = planned.size,
                percent = pct(done, planned.size),
            )
        }
        val dailyStats = days.map { day ->
            val planned = data.habits.filter { h -> isScheduled(h, year, month, day) }
            val done = planned.count { h -> isChecked(h, record, day, stepGoal) }
            DailyStat(
                day = day,
                done = done,
                total = planned.size,
                percent = pct(done, planned.size),
            )
        }
        val totalDone = habitStats.sumOf { it.done }
        val totalPlanned = habitStats.sumOf { it.total }
        val sessions = record.sessions.filter { s ->
            if (selectedWeek == 0) {
                true
            } else {
                val day = if (s.date.length >= 10) s.date.substring(8, 10).toIntOrNull() else null
                day != null && ceil(day / 7.0).toInt() == selectedWeek
            }
        }
        return MonthStats(
            habits = habitStats,
            daily = dailyStats,
            done = totalDone,
            total = totalPlanned,
            incomplete = totalPlanned - totalDone,
            percent = pct(totalDone, totalPlanned),
            minutes = sessions.sumOf { it.minutes },
        )
    }

    fun streak(data: PulsoData, today: String = todayISO()): Int {
        val stepGoal = data.profile.stepGoal
        var year = today.substring(0, 4).toInt()
        var month = today.substring(5, 7).toInt() - 1
        var day = today.substring(8, 10).toInt()

        fun hasActivity(y: Int, m: Int, d: Int): Boolean {
            val rec = data.months[monthKey(y, m)] ?: return false
            return data.habits.any { h -> isScheduled(h, y, m, d) && isChecked(h, rec, d, stepGoal) }
        }

        fun stepBackOneDay() {
            if (day > 1) {
                day -= 1
            } else {
                if (month > 0) {
                    month -= 1
                } else {
                    year -= 1
                    month = 11
                }
                day = daysInMonth(year, month)
            }
        }

        if (!hasActivity(year, month, day)) {
            stepBackOneDay()
        }
        var count = 0
        while (year >= MIN_YEAR && hasActivity(year, month, day) && count < 36500) {
            count += 1
            stepBackOneDay()
        }
        return count
    }

    fun totalXP(data: PulsoData): Int {
        val stepGoal = data.profile.stepGoal
        val habits = data.habits
        var sum = 0
        for ((key, record) in data.months) {
            val parts = key.split("-")
            if (parts.size != 2) continue
            val y = parts[0].toIntOrNull() ?: continue
            val m = (parts[1].toIntOrNull() ?: continue) - 1
            if (m !in 0..11) continue
            val maxDay = daysInMonth(y, m)
            var monthDone = 0
            for (habit in habits) {
                if (habit.isStepsLinked) {
                    for ((day, count) in record.steps) {
                        if (day in 1..maxDay && count >= stepGoal && isScheduled(habit, y, m, day)) {
                            monthDone++
                        }
                    }
                } else {
                    val checkedDays = record.checks[habit.id] ?: continue
                    if (checkedDays.isEmpty()) continue
                    val seen = HashSet<Int>(checkedDays.size)
                    for (day in checkedDays) {
                        if (day in 1..maxDay && seen.add(day) && isScheduled(habit, y, m, day)) {
                            monthDone++
                        }
                    }
                }
            }
            var monthMinutes = 0
            for (s in record.sessions) {
                monthMinutes += s.minutes
            }
            sum += monthDone * 10 + (monthMinutes / 15) * 5
        }
        return sum
    }

    fun levelInfo(data: PulsoData): LevelInfo {
        val xp = totalXP(data)
        val level = xp / 500 + 1
        val currentLevelXp = xp % 500
        val title = when {
            level < 3 -> "Explorador"
            level < 6 -> "Constante"
            else -> "Imparable"
        }
        return LevelInfo(
            xp = xp,
            level = level,
            currentLevelXp = currentLevelXp,
            nextLevelXp = 500,
            title = title,
            progressPercent = currentLevelXp / 5.0,
        )
    }

    fun habitFrequencyLabel(days: List<Int>): String = when {
        days.size == 7 -> "Cada día"
        days.size == 5 && !days.contains(0) && !days.contains(6) -> "Lun – Vie"
        else -> days.mapNotNull { WEEKDAY_SHORT.getOrNull(it) }.joinToString(" · ")
    }
}
