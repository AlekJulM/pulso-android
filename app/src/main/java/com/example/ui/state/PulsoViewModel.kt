package com.example.ui.state

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PulsoRepository
import com.example.domain.Habit
import com.example.domain.LevelInfo
import com.example.domain.MonthGoal
import com.example.domain.MonthRecord
import com.example.domain.MonthStats
import com.example.domain.Preferences
import com.example.domain.Profile
import com.example.domain.PulsoData
import com.example.domain.PulsoEngine
import com.example.domain.PulsoThemeMode
import com.example.domain.RoutineBlock
import com.example.domain.StudyCategory
import com.example.domain.StudySession
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class PulsoTab(val label: String) {
    DASHBOARD("Resumen"),
    SCHEDULE("Horario"),
    STUDY("Estudio"),
    GOALS("Objetivos"),
    SETTINGS("Ajustes"),
}

data class ToastMessage(
    val id: Long = System.nanoTime(),
    val text: String,
    val isError: Boolean = false,
)

sealed interface PulsoDialog {
    data class HabitEditor(val existing: Habit?) : PulsoDialog
    data object StepsEditor : PulsoDialog
    data class SessionEditor(val existing: StudySession?) : PulsoDialog
    data class GoalEditor(val existing: MonthGoal?) : PulsoDialog
    data class RoutineEditor(val existing: RoutineBlock?) : PulsoDialog
    data class StudyPlanDayEditor(val dayIndex: Int) : PulsoDialog
    data class DeleteConfirm(
        val title: String,
        val description: String,
        val preview: String,
        val onConfirm: () -> Unit,
    ) : PulsoDialog
}

data class PulsoUiState(
    val isLoaded: Boolean = false,
    val data: PulsoData,
    val activeTab: PulsoTab = PulsoTab.DASHBOARD,
    val year: Int,
    val month: Int,
    val selectedDay: Int,
    val selectedWeek: Int = 0,
    val semester: Int,
    val selectedStudyDay: Int,
    val habitGroupFilter: String = "Todos",
    val todayIso: String,
    val scrollToDayTrigger: Int = 0,
    val storageError: Boolean = false,
    val toast: ToastMessage? = null,
    val pendingImportData: PulsoData? = null,
    // Precomputed derived state to avoid recomputing stats on every recomposition / keystroke
    val currentRecord: MonthRecord,
    val monthStats: MonthStats,
    val weeklyStats: MonthStats,
    val currentStreak: Int,
    val levelInfo: LevelInfo,
    val daysInActiveMonth: Int,
) {
    val themeMode: PulsoThemeMode get() = PulsoThemeMode.fromId(data.preferences.theme)

    companion object {
        fun initial(): PulsoUiState {
            val today = PulsoEngine.todayISO()
            val data = PulsoEngine.createInitialData(today)
            val year = data.preferences.year
            val month = data.preferences.month
            val day = today.substring(8, 10).toInt().coerceAtMost(PulsoEngine.daysInMonth(year, month))
            return buildDerived(
                isLoaded = false,
                data = data,
                year = year,
                month = month,
                selectedDay = day,
                selectedWeek = 0,
                semester = month / 6,
                selectedStudyDay = defaultStudyDayIndex(today),
                todayIso = today,
            )
        }

        fun buildDerived(
            isLoaded: Boolean,
            data: PulsoData,
            activeTab: PulsoTab = PulsoTab.DASHBOARD,
            year: Int,
            month: Int,
            selectedDay: Int,
            selectedWeek: Int,
            semester: Int,
            selectedStudyDay: Int,
            habitGroupFilter: String = "Todos",
            todayIso: String,
            scrollToDayTrigger: Int = 0,
            storageError: Boolean = false,
            toast: ToastMessage? = null,
            pendingImportData: PulsoData? = null,
        ): PulsoUiState {
            val mStats = PulsoEngine.monthStats(data, year, month)
            val wStats = if (selectedWeek == 0) mStats else PulsoEngine.monthStats(data, year, month, selectedWeek)
            return PulsoUiState(
                isLoaded = isLoaded,
                data = data,
                activeTab = activeTab,
                year = year,
                month = month,
                selectedDay = selectedDay,
                selectedWeek = selectedWeek,
                semester = semester,
                selectedStudyDay = selectedStudyDay,
                habitGroupFilter = habitGroupFilter,
                todayIso = todayIso,
                scrollToDayTrigger = scrollToDayTrigger,
                storageError = storageError,
                toast = toast,
                pendingImportData = pendingImportData,
                currentRecord = PulsoEngine.getMonthOrDefault(data, year, month),
                monthStats = mStats,
                weeklyStats = wStats,
                currentStreak = PulsoEngine.streak(data, todayIso),
                levelInfo = PulsoEngine.levelInfo(data),
                daysInActiveMonth = PulsoEngine.daysInMonth(year, month),
            )
        }
    }
}

private fun PulsoUiState.withRecomputedStats(
    data: PulsoData = this.data,
    year: Int = this.year,
    month: Int = this.month,
    selectedDay: Int = this.selectedDay,
    selectedWeek: Int = this.selectedWeek,
    semester: Int = this.semester,
    activeTab: PulsoTab = this.activeTab,
    todayIso: String = this.todayIso,
    scrollToDayTrigger: Int = this.scrollToDayTrigger,
    pendingImportData: PulsoData? = this.pendingImportData,
): PulsoUiState = PulsoUiState.buildDerived(
    isLoaded = isLoaded,
    data = data,
    activeTab = activeTab,
    year = year,
    month = month,
    selectedDay = selectedDay,
    selectedWeek = selectedWeek,
    semester = semester,
    selectedStudyDay = selectedStudyDay,
    habitGroupFilter = habitGroupFilter,
    todayIso = todayIso,
    scrollToDayTrigger = scrollToDayTrigger,
    storageError = storageError,
    toast = toast,
    pendingImportData = pendingImportData,
)

private fun defaultStudyDayIndex(todayIso: String): Int {
    val y = todayIso.substring(0, 4).toInt()
    val m = todayIso.substring(5, 7).toInt() - 1
    val d = todayIso.substring(8, 10).toInt()
    val wd = PulsoEngine.weekday(y, m, d) // 0=Sun..6=Sat
    return (wd - 1).coerceIn(0, 4)
}

class PulsoViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PulsoRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(PulsoUiState.initial())
    val uiState: StateFlow<PulsoUiState> = _uiState.asStateFlow()

    // Survives configuration changes (e.g., screen rotation) so open dialogs are not dismissed.
    private val _activeDialog = MutableStateFlow<PulsoDialog?>(null)
    val activeDialog: StateFlow<PulsoDialog?> = _activeDialog.asStateFlow()

    fun openDialog(dialog: PulsoDialog) {
        _activeDialog.value = dialog
    }

    fun dismissDialog() {
        _activeDialog.value = null
    }

    // Sequential conflated save pipeline: guarantees latest state is written in strict order
    // without racing or overwriting newer edits with older snapshots.
    private val saveRequests = MutableSharedFlow<Unit>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    private var notesSaveJob: Job? = null

    init {
        viewModelScope.launch {
            saveRequests.collect {
                val snapshot = _uiState.value.data
                val ok = withContext(NonCancellable) {
                    repository.save(snapshot)
                }
                if (!ok) {
                    _uiState.update {
                        it.copy(
                            storageError = true,
                            toast = ToastMessage(
                                text = "No se pudo guardar localmente. Exporta una copia de tus datos.",
                                isError = true,
                            ),
                        )
                    }
                } else if (_uiState.value.storageError) {
                    _uiState.update { it.copy(storageError = false) }
                }
            }
        }

        viewModelScope.launch {
            val loaded = repository.load()
            val today = PulsoEngine.todayISO()
            val todayDay = today.substring(8, 10).toInt()
            val prefYear = loaded.data.preferences.year.coerceIn(PulsoEngine.MIN_YEAR, PulsoEngine.MAX_YEAR)
            val prefMonth = loaded.data.preferences.month.coerceIn(0, 11)
            val clampedDay = todayDay.coerceAtMost(PulsoEngine.daysInMonth(prefYear, prefMonth))
            _uiState.update { current ->
                PulsoUiState.buildDerived(
                    isLoaded = true,
                    data = loaded.data,
                    activeTab = current.activeTab,
                    year = prefYear,
                    month = prefMonth,
                    selectedDay = clampedDay,
                    selectedWeek = 0,
                    semester = prefMonth / 6,
                    selectedStudyDay = defaultStudyDayIndex(today),
                    habitGroupFilter = current.habitGroupFilter,
                    todayIso = today,
                    scrollToDayTrigger = current.scrollToDayTrigger + 1,
                    storageError = loaded.hadStorageError,
                    toast = when {
                        loaded.hadStorageError -> ToastMessage(
                            text = "No se pudo cargar el respaldo local. Puedes restaurar un archivo JSON.",
                            isError = true,
                        )
                        loaded.recoveredFromBackup -> ToastMessage(
                            text = "Se recuperó tu progreso desde la copia de seguridad local.",
                            isError = false,
                        )
                        else -> null
                    },
                )
            }
        }
    }

    fun refreshToday() {
        val nowIso = PulsoEngine.todayISO()
        val current = _uiState.value
        if (nowIso != current.todayIso) {
            _uiState.update {
                it.copy(
                    todayIso = nowIso,
                    currentStreak = PulsoEngine.streak(it.data, nowIso),
                )
            }
        }
    }

    fun selectTab(tab: PulsoTab) {
        flushNotesSave()
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun dismissToast() {
        _uiState.update { it.copy(toast = null) }
    }

    private fun showToast(text: String, isError: Boolean = false) {
        _uiState.update { it.copy(toast = ToastMessage(text = text, isError = isError)) }
    }

    private fun enqueueSave() {
        saveRequests.tryEmit(Unit)
    }

    private fun persist(
        updatedData: PulsoData,
        year: Int = _uiState.value.year,
        month: Int = _uiState.value.month,
        recomputeAllStats: Boolean = true,
    ) {
        notesSaveJob?.cancel()
        notesSaveJob = null
        val withPrefs = updatedData.copy(
            preferences = Preferences(
                year = year,
                month = month,
                theme = updatedData.preferences.theme,
            ),
        )
        _uiState.update { current ->
            if (recomputeAllStats) {
                current.withRecomputedStats(data = withPrefs, year = year, month = month)
            } else {
                current.copy(
                    data = withPrefs,
                    currentRecord = PulsoEngine.getMonthOrDefault(withPrefs, year, month),
                )
            }
        }
        enqueueSave()
    }

    fun flushNotesSave() {
        if (notesSaveJob?.isActive == true) {
            notesSaveJob?.cancel()
            notesSaveJob = null
            enqueueSave()
        }
    }

    fun setTheme(mode: PulsoThemeMode) {
        val current = _uiState.value
        if (current.themeMode == mode) return
        val next = current.data.copy(
            preferences = current.data.preferences.copy(theme = mode.id),
        )
        persist(next, recomputeAllStats = false)
    }

    fun changeMonth(newMonth: Int, newYear: Int = _uiState.value.year) {
        notesSaveJob?.cancel()
        notesSaveJob = null
        val safeYear = newYear.coerceIn(PulsoEngine.MIN_YEAR, PulsoEngine.MAX_YEAR)
        val safeMonth = newMonth.coerceIn(0, 11)
        val maxDay = PulsoEngine.daysInMonth(safeYear, safeMonth)
        val clampedDay = _uiState.value.selectedDay.coerceAtMost(maxDay)
        val nextData = _uiState.value.data.copy(
            preferences = _uiState.value.data.preferences.copy(year = safeYear, month = safeMonth),
        )
        _uiState.update { current ->
            current.withRecomputedStats(
                data = nextData,
                year = safeYear,
                month = safeMonth,
                selectedDay = clampedDay,
                selectedWeek = 0,
                semester = safeMonth / 6,
                scrollToDayTrigger = current.scrollToDayTrigger + 1,
            )
        }
        enqueueSave()
    }

    fun goToday() {
        notesSaveJob?.cancel()
        notesSaveJob = null
        val today = PulsoEngine.todayISO()
        val y = today.substring(0, 4).toInt()
        val m = today.substring(5, 7).toInt() - 1
        val d = today.substring(8, 10).toInt()
        val nextData = _uiState.value.data.copy(
            preferences = _uiState.value.data.preferences.copy(year = y, month = m),
        )
        _uiState.update { current ->
            current.withRecomputedStats(
                data = nextData,
                year = y,
                month = m,
                selectedDay = d,
                selectedWeek = 0,
                semester = m / 6,
                activeTab = PulsoTab.DASHBOARD,
                todayIso = today,
                scrollToDayTrigger = current.scrollToDayTrigger + 1,
            )
        }
        enqueueSave()
    }

    fun selectDay(day: Int) {
        val clamped = day.coerceIn(1, _uiState.value.daysInActiveMonth)
        _uiState.update { it.copy(selectedDay = clamped) }
    }

    fun selectWeek(week: Int) {
        val safeWeek = week.coerceAtLeast(0)
        _uiState.update { current ->
            val wStats = if (safeWeek == 0) {
                current.monthStats
            } else {
                PulsoEngine.monthStats(current.data, current.year, current.month, safeWeek)
            }
            current.copy(selectedWeek = safeWeek, weeklyStats = wStats)
        }
    }

    fun toggleSemester() {
        _uiState.update { it.copy(semester = if (it.semester == 0) 1 else 0) }
    }

    fun selectHabitGroup(group: String) {
        _uiState.update { it.copy(habitGroupFilter = group) }
    }

    fun selectStudyDay(index: Int) {
        _uiState.update { it.copy(selectedStudyDay = index.coerceIn(0, 4)) }
    }

    fun toggleHabitCheck(habit: Habit, day: Int) {
        val state = _uiState.value
        val goal = state.data.profile.stepGoal
        val updated = PulsoEngine.toggleCheck(state.data, habit, state.year, state.month, day, goal)
        if (updated === state.data) return
        persist(updated)
        if (habit.isStepsLinked) {
            val rec = PulsoEngine.getMonthOrDefault(updated, state.year, state.month)
            val checked = PulsoEngine.isChecked(habit, rec, day, goal)
            showToast(
                if (checked) "${PulsoEngine.formatNumber(goal)} pasos registrados. ¡Meta conseguida!"
                else "Pasos restablecidos a cero.",
            )
        }
    }

    fun saveSteps(day: Int, count: Int): String? {
        val state = _uiState.value
        if (count !in 0..200000) return "Escribe un número de pasos válido (0 – 200.000)."
        val safeDay = day.coerceIn(1, state.daysInActiveMonth)
        val updated = PulsoEngine.updateMonth(state.data, state.year, state.month) { rec ->
            rec.copy(steps = rec.steps + (safeDay to count))
        }
        _uiState.update { it.copy(selectedDay = safeDay) }
        persist(updated)
        val goal = state.data.profile.stepGoal
        showToast(
            if (count >= goal) "¡${PulsoEngine.formatNumber(goal)} pasos! Meta diaria conseguida."
            else "Pasos guardados. Sigue a tu ritmo.",
        )
        return null
    }

    fun saveHabit(
        existingId: String?,
        emoji: String,
        name: String,
        group: String,
        days: List<Int>,
        linkSteps: Boolean,
    ): String? {
        val state = _uiState.value
        val cleanName = name.trim()
        val cleanEmoji = emoji.trim()
        if (cleanName.isEmpty() || cleanEmoji.isEmpty()) return "Escribe un nombre y un emoji."
        if (cleanName.length > 80) return "El nombre no puede superar 80 caracteres."
        if (cleanEmoji.length > 20) return "El emoji es demasiado largo."
        if (group !in PulsoEngine.HABIT_GROUPS) return "Elige una categoría válida."
        val cleanDays = days.distinct().filter { it in 0..6 }.sorted()
        if (cleanDays.isEmpty()) return "Elige al menos un día de la semana."

        val habits = state.data.habits
        val updatedHabits = if (existingId != null) {
            habits.map { h ->
                if (h.id == existingId) {
                    h.copy(name = cleanName, emoji = cleanEmoji, group = group, days = cleanDays)
                } else {
                    h
                }
            }
        } else {
            if (habits.size >= PulsoEngine.MAX_HABITS) {
                return "Puedes tener hasta 25 hábitos. Edita o elimina uno para añadir otro."
            }
            val canLinkSteps = linkSteps && habits.none { it.isStepsLinked }
            habits + Habit(
                id = PulsoEngine.uid(),
                name = cleanName,
                emoji = cleanEmoji,
                days = cleanDays,
                group = group,
                type = if (canLinkSteps) "steps" else null,
            )
        }
        persist(state.data.copy(habits = updatedHabits))
        showToast(if (existingId != null) "Hábito actualizado." else "Un nuevo paso para tu mejor versión.")
        return null
    }

    fun deleteHabit(habitId: String) {
        val state = _uiState.value
        val nextHabits = state.data.habits.filterNot { it.id == habitId }
        val nextMonths = state.data.months.mapValues { (_, rec) ->
            rec.copy(checks = rec.checks - habitId)
        }
        persist(state.data.copy(habits = nextHabits, months = nextMonths))
        showToast("Hábito eliminado.")
    }

    fun saveGoal(existingId: String?, text: String): String? {
        val clean = text.trim()
        if (clean.isEmpty()) return "Escribe tu objetivo."
        if (clean.length > 180) return "Máximo 180 caracteres."
        val state = _uiState.value
        val updated = PulsoEngine.updateMonth(state.data, state.year, state.month) { rec ->
            val nextGoals = if (existingId != null) {
                rec.goals.map { g -> if (g.id == existingId) g.copy(text = clean) else g }
            } else {
                rec.goals + MonthGoal(id = PulsoEngine.uid(), text = clean, done = false)
            }
            rec.copy(goals = nextGoals)
        }
        persist(updated, recomputeAllStats = false)
        showToast(if (existingId != null) "Objetivo actualizado." else "Objetivo añadido. Un paso a la vez.")
        return null
    }

    fun toggleGoal(goalId: String) {
        val state = _uiState.value
        var becameDone = false
        val updated = PulsoEngine.updateMonth(state.data, state.year, state.month) { rec ->
            rec.copy(
                goals = rec.goals.map { g ->
                    if (g.id == goalId) {
                        becameDone = !g.done
                        g.copy(done = !g.done)
                    } else {
                        g
                    }
                },
            )
        }
        persist(updated, recomputeAllStats = false)
        if (becameDone) showToast("Una meta conseguida. Disfruta este momento.")
    }

    fun deleteGoal(goalId: String) {
        val state = _uiState.value
        val updated = PulsoEngine.updateMonth(state.data, state.year, state.month) { rec ->
            rec.copy(goals = rec.goals.filterNot { it.id == goalId })
        }
        persist(updated, recomputeAllStats = false)
        showToast("Objetivo eliminado.")
    }

    fun updateNotes(text: String) {
        val clamped = text.take(PulsoEngine.MAX_NOTES_LENGTH)
        val state = _uiState.value
        val updated = PulsoEngine.updateMonth(state.data, state.year, state.month) { rec ->
            rec.copy(notes = clamped)
        }
        // Only update data + currentRecord; stats/streak/XP do not depend on notes.
        _uiState.update {
            it.copy(
                data = updated,
                currentRecord = PulsoEngine.getMonthOrDefault(updated, state.year, state.month),
            )
        }
        notesSaveJob?.cancel()
        notesSaveJob = viewModelScope.launch {
            delay(300)
            enqueueSave()
        }
    }

    fun saveSession(
        existingId: String?,
        day: Int,
        minutes: Int,
        categoryId: String,
        learning: String,
    ): String? {
        val state = _uiState.value
        if (minutes !in 1..1440) return "Registra entre 1 y 1.440 minutos."
        if (StudyCategory.fromId(categoryId) == null) return "Elige una categoría válida."
        val safeDay = day.coerceIn(1, state.daysInActiveMonth)
        val dateStr = PulsoEngine.dateKey(state.year, state.month, safeDay)
        val cleanLearning = learning.trim().take(3000)
        val updated = PulsoEngine.updateMonth(state.data, state.year, state.month) { rec ->
            val next = if (existingId != null) {
                rec.sessions.map { s ->
                    if (s.id == existingId) {
                        s.copy(date = dateStr, minutes = minutes, category = categoryId, learning = cleanLearning)
                    } else {
                        s
                    }
                }
            } else {
                rec.sessions + StudySession(
                    id = PulsoEngine.uid(),
                    date = dateStr,
                    category = categoryId,
                    minutes = minutes,
                    learning = cleanLearning,
                )
            }
            rec.copy(sessions = next)
        }
        persist(updated)
        showToast(
            if (existingId != null) "Sesión actualizada."
            else "${PulsoEngine.formatMinutes(minutes)} más cerca de tu siguiente versión.",
        )
        return null
    }

    fun deleteSession(sessionId: String) {
        val state = _uiState.value
        val updated = PulsoEngine.updateMonth(state.data, state.year, state.month) { rec ->
            rec.copy(sessions = rec.sessions.filterNot { it.id == sessionId })
        }
        persist(updated)
        showToast("Sesión eliminada.")
    }

    fun saveRoutineBlock(
        existingId: String?,
        emoji: String,
        title: String,
        start: String,
        end: String,
        type: String,
        note: String,
    ): String? {
        val cleanEmoji = emoji.trim()
        val cleanTitle = title.trim()
        val cleanNote = note.trim().take(200)
        val timeRegex = Regex("^([01]\\d|2[0-3]):[0-5]\\d$")
        if (cleanEmoji.isEmpty() || cleanTitle.isEmpty()) return "Escribe un emoji y un título para el bloque."
        if (!timeRegex.matches(start) || !timeRegex.matches(end)) return "Usa formato HH:MM válido (ej. 09:00)."
        if (type !in PulsoEngine.ROUTINE_TYPES) return "Elige un tipo de bloque válido."
        val duration = PulsoEngine.computeDurationLabel(start, end)
        val state = _uiState.value
        if (existingId == null && state.data.routine.size >= PulsoEngine.MAX_ROUTINE_BLOCKS) {
            return "Puedes tener hasta 40 bloques en tu horario."
        }
        val nextRoutine = (if (existingId != null) {
            state.data.routine.map { r ->
                if (r.id == existingId) {
                    r.copy(emoji = cleanEmoji, title = cleanTitle, start = start, end = end, duration = duration, type = type, note = cleanNote)
                } else {
                    r
                }
            }
        } else {
            state.data.routine + RoutineBlock(
                id = PulsoEngine.uid(),
                start = start,
                end = end,
                title = cleanTitle,
                duration = duration,
                type = type,
                emoji = cleanEmoji,
                note = cleanNote,
            )
        }).sortedBy { it.start }

        persist(state.data.copy(routine = nextRoutine), recomputeAllStats = false)
        showToast(if (existingId != null) "Bloque actualizado." else "Bloque añadido a tu horario.")
        return null
    }

    fun deleteRoutineBlock(id: String) {
        val state = _uiState.value
        persist(state.data.copy(routine = state.data.routine.filterNot { it.id == id }), recomputeAllStats = false)
        showToast("Bloque eliminado.")
    }

    fun saveStudyPlanDay(
        dayIndex: Int,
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
    ): String? {
        val state = _uiState.value
        val existing = state.data.studyPlan.getOrNull(dayIndex) ?: return "Día no válido."
        if (emoji.trim().isEmpty() || title.trim().isEmpty() || block1.trim().isEmpty() || block2.trim().isEmpty()) {
            return "Completa el tema y ambos bloques de estudio."
        }
        if (StudyCategory.fromId(categoryId) == null) return "Elige una categoría válida."
        if (block1Minutes !in 5..480 || block2Minutes !in 5..480) {
            return "Los minutos deben estar entre 5 y 480."
        }
        val updatedPlan = state.data.studyPlan.mapIndexed { idx, item ->
            if (idx == dayIndex) {
                item.copy(
                    emoji = emoji.trim().take(20),
                    title = title.trim().take(80),
                    category = categoryId,
                    block1Time = block1Time.trim().take(30),
                    block1 = block1.trim().take(100),
                    block1Minutes = block1Minutes,
                    breakLabel = breakLabel.trim().ifEmpty { "Descanso" }.take(60),
                    block2Time = block2Time.trim().take(30),
                    block2 = block2.trim().take(100),
                    block2Minutes = block2Minutes,
                    detail = detail.trim().take(600),
                )
            } else {
                item
            }
        }
        persist(state.data.copy(studyPlan = updatedPlan), recomputeAllStats = false)
        showToast("Plan de ${existing.day.lowercase()} actualizado.")
        return null
    }

    fun saveProfile(
        avatar: String,
        userName: String,
        workspaceName: String,
        tagline: String,
        stepGoal: Int,
        themeMode: PulsoThemeMode,
    ): String? {
        val cleanAvatar = avatar.trim()
        val cleanUser = userName.trim()
        val cleanWs = workspaceName.trim()
        val cleanTagline = tagline.trim()
        if (cleanAvatar.isEmpty() || cleanUser.isEmpty() || cleanWs.isEmpty()) {
            return "Completa tu avatar, nombre y nombre del espacio."
        }
        if (cleanAvatar.length > 8) return "Usa una inicial o un emoji (máximo 8 caracteres)."
        if (stepGoal !in 500..200000) return "Define una meta diaria entre 500 y 200.000 pasos."
        val state = _uiState.value
        val stepGoalChanged = state.data.profile.stepGoal != stepGoal
        val next = state.data.copy(
            profile = Profile(
                workspaceName = cleanWs.take(60),
                tagline = cleanTagline.take(100),
                userName = cleanUser.take(60),
                avatar = cleanAvatar,
                stepGoal = stepGoal,
            ),
            preferences = state.data.preferences.copy(theme = themeMode.id),
        )
        persist(next, recomputeAllStats = stepGoalChanged)
        showToast("Preferencias guardadas.")
        return null
    }

    fun exportBackupToUri(uri: Uri) {
        flushNotesSave()
        val snapshot = _uiState.value.data
        viewModelScope.launch {
            val res = repository.exportToUri(uri, snapshot)
            if (res.isSuccess) {
                showToast("Respaldo exportado. Tu progreso va contigo.")
            } else {
                showToast(res.exceptionOrNull()?.message ?: "No se pudo exportar el respaldo.", isError = true)
            }
        }
    }

    fun inspectImportUri(uri: Uri) {
        viewModelScope.launch {
            val res = repository.importFromUri(uri)
            if (res.isSuccess) {
                _uiState.update { it.copy(pendingImportData = res.getOrNull()) }
            } else {
                showToast(res.exceptionOrNull()?.message ?: "No se pudo leer el archivo JSON.", isError = true)
            }
        }
    }

    fun cancelPendingImport() {
        _uiState.update { it.copy(pendingImportData = null) }
    }

    fun confirmPendingImport() {
        val incoming = _uiState.value.pendingImportData ?: return
        notesSaveJob?.cancel()
        notesSaveJob = null
        val y = incoming.preferences.year.coerceIn(PulsoEngine.MIN_YEAR, PulsoEngine.MAX_YEAR)
        val m = incoming.preferences.month.coerceIn(0, 11)
        val d = _uiState.value.selectedDay.coerceAtMost(PulsoEngine.daysInMonth(y, m))
        _uiState.update { current ->
            current.withRecomputedStats(
                data = incoming,
                year = y,
                month = m,
                selectedDay = d,
                selectedWeek = 0,
                semester = m / 6,
                scrollToDayTrigger = current.scrollToDayTrigger + 1,
                pendingImportData = null,
            )
        }
        enqueueSave()
        showToast("Tu progreso está de vuelta.")
    }
}
