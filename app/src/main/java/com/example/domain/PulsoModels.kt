package com.example.domain

enum class PulsoThemeMode(
    val id: String,
    val label: String,
    val shortLabel: String,
    val description: String,
) {
    DARK("dark", "Oscuro", "Oscuro", "Profundo y sereno"),
    LIGHT("light", "Blanco neutro", "Claro", "Limpio y luminoso"),
    ROSE("rose", "Rosado", "Rosado", "Suave y editorial");

    companion object {
        fun fromId(id: String?): PulsoThemeMode = entries.firstOrNull { it.id == id } ?: DARK
    }
}

enum class StudyCategory(
    val id: String,
    val displayName: String,
    val priority: String,
) {
    PYTHON("python", "Habilidad principal", "Alta"),
    IA("ia", "Proyectos aplicados", "Alta"),
    INGLES("ingles", "Idiomas", "Alta"),
    MATEMATICAS("matematicas", "Fundamentos y teoría", "Media"),
    EXPLORACION("exploracion", "Exploración creativa", "Largo plazo");

    companion object {
        fun fromId(id: String?): StudyCategory? = entries.firstOrNull { it.id == id }
    }
}

data class Profile(
    val workspaceName: String = "Mi espacio personal",
    val tagline: String = "Un poco mejor, cada día",
    val userName: String = "Tu mejor versión",
    val avatar: String = "P",
    val stepGoal: Int = 10000,
)

data class Habit(
    val id: String,
    val name: String,
    val emoji: String,
    val days: List<Int>,
    val group: String,
    val type: String? = null, // "steps" or null
) {
    val isStepsLinked: Boolean get() = type == "steps"
}

data class RoutineBlock(
    val id: String,
    val start: String,
    val end: String,
    val title: String,
    val duration: String,
    val type: String,
    val emoji: String,
    val note: String,
)

data class StudyPlanDay(
    val day: String,
    val emoji: String,
    val title: String,
    val category: String,
    val block1Time: String,
    val block1: String,
    val block1Minutes: Int,
    val breakLabel: String,
    val block2Time: String,
    val block2: String,
    val block2Minutes: Int,
    val detail: String,
)

data class StudySession(
    val id: String,
    val date: String, // YYYY-MM-DD
    val category: String,
    val minutes: Int,
    val learning: String,
)

data class MonthGoal(
    val id: String,
    val text: String,
    val done: Boolean,
)

data class MonthRecord(
    val checks: Map<String, List<Int>> = emptyMap(),
    val steps: Map<Int, Int> = emptyMap(),
    val sessions: List<StudySession> = emptyList(),
    val notes: String = "",
    val goals: List<MonthGoal> = emptyList(),
)

data class Preferences(
    val year: Int,
    val month: Int, // 0..11
    val theme: String = PulsoThemeMode.DARK.id,
)

data class PulsoData(
    val version: Int = 2,
    val profile: Profile = Profile(),
    val habits: List<Habit> = emptyList(),
    val routine: List<RoutineBlock> = emptyList(),
    val studyPlan: List<StudyPlanDay> = emptyList(),
    val months: Map<String, MonthRecord> = emptyMap(),
    val preferences: Preferences,
)

data class HabitStat(
    val habit: Habit,
    val done: Int,
    val total: Int,
    val percent: Double,
)

data class DailyStat(
    val day: Int,
    val done: Int,
    val total: Int,
    val percent: Double,
)

data class MonthStats(
    val habits: List<HabitStat>,
    val daily: List<DailyStat>,
    val done: Int,
    val total: Int,
    val incomplete: Int,
    val percent: Double,
    val minutes: Int,
)

data class LevelInfo(
    val xp: Int,
    val level: Int,
    val currentLevelXp: Int,
    val nextLevelXp: Int,
    val title: String,
    val progressPercent: Double,
)
