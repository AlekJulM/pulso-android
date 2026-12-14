package com.example

import com.example.data.PulsoJsonCodec
import com.example.domain.Habit
import com.example.domain.MonthGoal
import com.example.domain.PulsoEngine
import com.example.domain.StudySession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Kotlin unit test suite mirroring test/model.test.mjs with 100% functional parity.
 */
class PulsoModelTest {

    @Test
    fun calendarRespectsShortMonthsLeapYearsAnd31Days() {
        assertEquals(28, PulsoEngine.daysInMonth(2026, 1))
        assertEquals(29, PulsoEngine.daysInMonth(2028, 1))
        assertEquals(31, PulsoEngine.daysInMonth(2026, 9))
        assertEquals(30, PulsoEngine.daysInMonth(2026, 10))
    }

    @Test
    fun goalsExcludeWeekendsFromWeekdayHabits() {
        val data = PulsoEngine.createInitialData()
        val stats = PulsoEngine.monthStats(data, 2026, 9)
        assertEquals(22, stats.habits.first { it.habit.id == "run" }.total)
        assertEquals(31, stats.habits.first { it.habit.id == "steps" }.total)
        assertFalse(PulsoEngine.isScheduled(data.habits.first { it.id == "run" }, 2026, 9, 18))
        assertEquals(31, stats.daily.size)
        assertEquals(0, stats.done)
        assertEquals(340, stats.total)
    }

    @Test
    fun checkingAndUncheckingUpdatesStatsAndXpWithoutDuplicates() {
        var data = PulsoEngine.createInitialData()
        val water = data.habits.first { it.id == "water" }

        data = PulsoEngine.toggleCheck(data, water, 2026, 9, 18)
        val stats = PulsoEngine.monthStats(data, 2026, 9)
        assertEquals(1, stats.done)
        assertEquals(1, stats.daily[17].done)
        assertEquals(100.0 / 31.0, stats.habits.first { it.habit.id == "water" }.percent, 1e-9)
        assertEquals(100.0 / 340.0, stats.percent, 1e-9)
        assertEquals(10, PulsoEngine.totalXP(data))

        data = PulsoEngine.toggleCheck(data, water, 2026, 9, 18)
        assertEquals(emptyList<Int>(), PulsoEngine.getMonthOrDefault(data, 2026, 9).checks["water"])
        assertEquals(0, PulsoEngine.monthStats(data, 2026, 9).done)
        assertEquals(0, PulsoEngine.totalXP(data))
    }

    @Test
    fun cannotCheckHabitsOnRestDays() {
        var data = PulsoEngine.createInitialData()
        val run = data.habits.first { it.id == "run" }
        data = PulsoEngine.toggleCheck(data, run, 2026, 9, 18)
        assertEquals(0, PulsoEngine.monthStats(data, 2026, 9).done)
        assertFalse(PulsoEngine.isChecked(run, PulsoEngine.getMonthOrDefault(data, 2026, 9), 18))
    }

    @Test
    fun stepsAndCheckboxStayBidirectionallySyncedAndRespectCustomStepGoal() {
        var data = PulsoEngine.createInitialData()
        val stepsHabit = data.habits.first { it.isStepsLinked }

        data = PulsoEngine.updateMonth(data, 2026, 9) { it.copy(steps = it.steps + (18 to 9999)) }
        assertFalse(PulsoEngine.isChecked(stepsHabit, PulsoEngine.getMonthOrDefault(data, 2026, 9), 18))

        data = PulsoEngine.updateMonth(data, 2026, 9) { it.copy(steps = it.steps + (18 to 12345)) }
        assertTrue(PulsoEngine.isChecked(stepsHabit, PulsoEngine.getMonthOrDefault(data, 2026, 9), 18))
        assertEquals(1, PulsoEngine.monthStats(data, 2026, 9).done)

        data = PulsoEngine.toggleCheck(data, stepsHabit, 2026, 9, 18)
        assertEquals(0, PulsoEngine.getMonthOrDefault(data, 2026, 9).steps[18])

        data = PulsoEngine.toggleCheck(data, stepsHabit, 2026, 9, 18)
        assertEquals(10000, PulsoEngine.getMonthOrDefault(data, 2026, 9).steps[18])

        // Custom step goal (8.000 steps)
        data = data.copy(profile = data.profile.copy(stepGoal = 8000))
        data = PulsoEngine.updateMonth(data, 2026, 9) { it.copy(steps = it.steps + (19 to 8200)) }
        assertTrue(PulsoEngine.isChecked(stepsHabit, PulsoEngine.getMonthOrDefault(data, 2026, 9), 19, 8000))
        assertEquals(2, PulsoEngine.monthStats(data, 2026, 9).done)
    }

    @Test
    fun weeklyFilterIncludesOnlyBlockDaysAndSumsToMonthlyTotal() {
        var data = PulsoEngine.createInitialData()
        val water = data.habits.first { it.id == "water" }
        listOf(1, 8, 15, 22, 31).forEach { day ->
            data = PulsoEngine.toggleCheck(data, water, 2026, 9, day)
        }
        val weeks = (1..5).map { week -> PulsoEngine.monthStats(data, 2026, 9, week) }
        assertEquals(listOf(1, 1, 1, 1, 1), weeks.map { it.done })
        assertEquals(PulsoEngine.monthStats(data, 2026, 9).total, weeks.sumOf { it.total })
        assertEquals(listOf(29, 30, 31), weeks[4].daily.map { it.day })
    }

    @Test
    fun recordsPerMonthAndYearRemainIsolated() {
        var data = PulsoEngine.createInitialData()
        val water = data.habits.first { it.id == "water" }
        data = PulsoEngine.toggleCheck(data, water, 2026, 9, 18)
        data = PulsoEngine.updateMonth(data, 2026, 9) { rec ->
            val updatedGoals = rec.goals.mapIndexed { idx, g -> if (idx == 0) g.copy(done = true) else g }
            rec.copy(notes = "Una nota de octubre", goals = updatedGoals)
        }

        val november = PulsoEngine.getMonthOrDefault(data, 2026, 10)
        assertEquals(0, PulsoEngine.monthStats(data, 2026, 10).done)
        assertEquals(0, PulsoEngine.monthStats(data, 2027, 9).done)
        assertEquals("", november.notes)
        assertFalse(november.goals.first().done)
        assertEquals("Una nota de octubre", PulsoEngine.getMonthOrDefault(data, 2026, 9).notes)
    }

    @Test
    fun studyTimeSumsByWeekAndGrantsXpIndependentlyOfChecks() {
        var data = PulsoEngine.createInitialData()
        data = PulsoEngine.updateMonth(data, 2026, 9) { rec ->
            rec.copy(
                sessions = listOf(
                    StudySession("s1", "2026-10-18", "python", 90, "Tests"),
                    StudySession("s2", "2026-10-19", "ingles", 45, "Listening"),
                ),
            )
        }
        assertEquals(135, PulsoEngine.monthStats(data, 2026, 9).minutes)
        assertEquals(135, PulsoEngine.monthStats(data, 2026, 9, 3).minutes)
        assertEquals(0, PulsoEngine.monthStats(data, 2026, 9, 2).minutes)
        assertEquals(0, PulsoEngine.monthStats(data, 2026, 9).done)
        assertEquals(45, PulsoEngine.totalXP(data))
    }

    @Test
    fun streakCrossesMonthBoundariesAndAllowsTodayWithoutActivity() {
        var data = PulsoEngine.createInitialData()
        val water = data.habits.first { it.id == "water" }
        data = PulsoEngine.toggleCheck(data, water, 2026, 8, 30)
        data = PulsoEngine.toggleCheck(data, water, 2026, 9, 1)
        assertEquals(2, PulsoEngine.streak(data, "2026-10-01"))
        assertEquals(2, PulsoEngine.streak(data, "2026-10-02"))
        assertEquals(0, PulsoEngine.streak(data, "2026-10-03"))
    }

    @Test
    fun recalculatingAfterFrequencyChangePreservesPreviousChecks() {
        var data = PulsoEngine.createInitialData()
        val water = data.habits.first { it.id == "water" }
        data = PulsoEngine.toggleCheck(data, water, 2026, 9, 18) // Sunday

        data = data.copy(
            habits = data.habits.map { h -> if (h.id == "water") h.copy(days = listOf(1, 2, 3, 4, 5)) else h },
        )
        assertEquals(0, PulsoEngine.monthStats(data, 2026, 9).done)

        data = data.copy(
            habits = data.habits.map { h -> if (h.id == "water") h.copy(days = listOf(0, 1, 2, 3, 4, 5, 6)) else h },
        )
        assertEquals(1, PulsoEngine.monthStats(data, 2026, 9).done)
    }

    @Test
    fun exportAndImportPreservesFullV2SchemaData() {
        var data = PulsoEngine.createInitialData("2026-10-18")
        data = data.copy(
            profile = data.profile.copy(userName = "Sofía", avatar = "🌸", stepGoal = 8500),
            preferences = data.preferences.copy(theme = "rose"),
        )
        data = PulsoEngine.updateMonth(data, 2026, 9) { rec ->
            rec.copy(
                steps = rec.steps + (18 to 10001),
                notes = "Ideas con tildes y emojis 🧠",
                goals = rec.goals.mapIndexed { i, g -> if (i == 0) g.copy(done = true) else g },
                sessions = rec.sessions + StudySession("s1", "2026-10-18", "ia", 75, "RAG y evaluación"),
            )
        }
        val json = PulsoJsonCodec.serialize(data)
        val restored = PulsoJsonCodec.parseAndValidate(json)
        assertEquals(data, restored)
    }

    @Test
    fun migratesLegacyV1BackupsToV2AndReplacesUkFlagEmoji() {
        val v1Json = """
            {
              "version": 1,
              "habits": [
                { "id": "english", "name": "Inglés · 30–45 min", "emoji": "🇬🇧", "days": [1, 2, 3, 4, 5], "group": "Aprendizaje" },
                { "id": "water", "name": "Tomar agua", "emoji": "💧", "days": [0, 1, 2, 3, 4, 5, 6], "group": "Bienestar" }
              ],
              "months": {
                "2026-10": {
                  "checks": { "water": [1, 2] },
                  "steps": { "1": 10200 },
                  "sessions": [],
                  "notes": "Respaldo anterior",
                  "goals": [{ "id": "g1", "text": "Leer", "done": true }]
                }
              },
              "preferences": { "year": 2026, "month": 9 }
            }
        """.trimIndent()

        val migrated = PulsoJsonCodec.parseAndValidate(v1Json)
        assertEquals(2, migrated.version)
        assertEquals("dark", migrated.preferences.theme)
        assertEquals(10000, migrated.profile.stepGoal)
        assertEquals(12, migrated.routine.size)
        assertEquals(5, migrated.studyPlan.size)
        assertEquals("🗣️", migrated.habits.first { it.id == "english" }.emoji)
        assertEquals("Respaldo anterior", migrated.months["2026-10"]?.notes)
    }

    @Test
    fun importRejectsCorruptedOrInvalidPayloads() {
        val base = PulsoEngine.createInitialData("2026-10-18")
        val baseJson = PulsoJsonCodec.serialize(base)

        val invalidPayloads = listOf(
            // __proto__ habit id
            PulsoJsonCodec.serialize(base.copy(habits = base.habits.mapIndexed { i, h -> if (i == 0) h.copy(id = "__proto__") else h })),
            // empty days
            PulsoJsonCodec.serialize(base.copy(habits = base.habits.mapIndexed { i, h -> if (i == 0) h.copy(days = emptyList()) else h })),
            // invalid weekday 7
            PulsoJsonCodec.serialize(base.copy(habits = base.habits.mapIndexed { i, h -> if (i == 0) h.copy(days = listOf(7)) else h })),
            // invalid group
            PulsoJsonCodec.serialize(base.copy(habits = base.habits.mapIndexed { i, h -> if (i == 0) h.copy(group = "Otro") else h })),
            // blank emoji
            PulsoJsonCodec.serialize(base.copy(habits = base.habits.mapIndexed { i, h -> if (i == 0) h.copy(emoji = "   ") else h })),
            // two steps habits
            PulsoJsonCodec.serialize(base.copy(habits = base.habits.mapIndexed { i, h -> if (i == 0) h.copy(type = "steps") else h })),
            // duplicate habit ids
            PulsoJsonCodec.serialize(base.copy(habits = base.habits.mapIndexed { i, h -> if (i == 1) h.copy(id = base.habits[0].id) else h })),
            // negative steps
            PulsoJsonCodec.serialize(PulsoEngine.updateMonth(base, 2026, 9) { it.copy(steps = mapOf(18 to -10)) }),
            // zero-padded step day key "05"
            baseJson.replace("\"months\": {}", "\"months\": {\"2026-10\": {\"checks\": {}, \"steps\": {\"05\": 5000}, \"sessions\": [], \"notes\": \"\", \"goals\": []}}"),
            // day 31 in February
            PulsoJsonCodec.serialize(PulsoEngine.updateMonth(base, 2026, 1) { it.copy(checks = mapOf("water" to listOf(31))) }),
            // check for unknown habit id
            PulsoJsonCodec.serialize(PulsoEngine.updateMonth(base, 2026, 9) { it.copy(checks = mapOf("inexistente" to listOf(1))) }),
            // year 1999 out of range
            baseJson.replace("\"months\": {}", "\"months\": {\"1999-12\": {\"checks\": {}, \"steps\": {}, \"sessions\": [], \"notes\": \"\", \"goals\": []}}"),
            // invalid session category "constructor"
            PulsoJsonCodec.serialize(PulsoEngine.updateMonth(base, 2026, 9) { it.copy(sessions = listOf(StudySession("s1", "2026-10-18", "constructor", 30, ""))) }),
            // preference month 12
            PulsoJsonCodec.serialize(base.copy(preferences = base.preferences.copy(month = 12))),
            // invalid theme "neon"
            PulsoJsonCodec.serialize(base.copy(preferences = base.preferences.copy(theme = "neon"))),
            // stepGoal below 500
            PulsoJsonCodec.serialize(base.copy(profile = base.profile.copy(stepGoal = 100))),
            // invalid routine time 25:99
            PulsoJsonCodec.serialize(base.copy(routine = base.routine.mapIndexed { i, r -> if (i == 0) r.copy(start = "25:99") else r })),
            // studyPlan truncated to 3 days
            PulsoJsonCodec.serialize(base.copy(studyPlan = base.studyPlan.take(3))),
            // 26 habits (> 25)
            PulsoJsonCodec.serialize(base.copy(habits = (1..26).map { idx -> Habit("h$idx", "H $idx", "✨", listOf(1), "Personal") })),
        )

        invalidPayloads.forEachIndexed { idx, payload ->
            assertThrows("Variant #$idx should be rejected", IllegalArgumentException::class.java) {
                PulsoJsonCodec.parseAndValidate(payload)
            }
        }
    }

    @Test
    fun formatNumberComputeDurationLabelAndWeeklyStudyGoalMinutesWorkCorrectly() {
        assertEquals("2.500", PulsoEngine.formatNumber(2500))
        assertEquals("10.000", PulsoEngine.formatNumber(10000))
        assertEquals("30 min", PulsoEngine.computeDurationLabel("07:00", "07:30"))
        assertEquals("5 h", PulsoEngine.computeDurationLabel("08:00", "13:00"))
        assertEquals("1 h 30", PulsoEngine.computeDurationLabel("19:30", "21:00"))
        assertEquals("8 h", PulsoEngine.computeDurationLabel("23:00", "07:00"))
        assertEquals(825, PulsoEngine.weeklyStudyGoalMinutes(PulsoEngine.createDefaultStudyPlan()))
    }

    @Test
    fun defaultGoalsInNewMonthHaveStableIdsAndWorkOnFirstAttempt() {
        var data = PulsoEngine.createInitialData("2026-10-18")
        // Month 2026-11 has not been materialized in data.months yet
        val initialView = PulsoEngine.getMonthOrDefault(data, 2026, 10)
        val firstGoalId = initialView.goals.first().id
        val secondGoalId = initialView.goals[1].id

        // Toggling the first goal on the first click should succeed immediately
        data = PulsoEngine.updateMonth(data, 2026, 10) { rec ->
            rec.copy(goals = rec.goals.map { g -> if (g.id == firstGoalId) g.copy(done = !g.done) else g })
        }
        assertTrue(PulsoEngine.getMonthOrDefault(data, 2026, 10).goals.first { it.id == firstGoalId }.done)

        // Editing the second goal on a freshly materialized month should also match
        data = PulsoEngine.updateMonth(data, 2026, 10) { rec ->
            rec.copy(goals = rec.goals.map { g -> if (g.id == secondGoalId) g.copy(text = "Meta actualizada") else g })
        }
        assertEquals("Meta actualizada", PulsoEngine.getMonthOrDefault(data, 2026, 10).goals.first { it.id == secondGoalId }.text)

        // Another untouched month still starts clean and independent
        assertFalse(PulsoEngine.getMonthOrDefault(data, 2026, 11).goals.first().done)
    }

    @Test
    fun fastTotalXpMatchesMultiMonthStatsAndHandlesEdgeCases() {
        var data = PulsoEngine.createInitialData("2026-10-18")
        val water = data.habits.first { it.id == "water" }
        val run = data.habits.first { it.id == "run" } // Mon-Fri only
        assertFalse(PulsoEngine.isScheduled(run, 2026, 9, 18)) // Sunday
        assertTrue(PulsoEngine.isScheduled(run, 2026, 9, 19))  // Monday

        // Month 1: 2026-10 (Oct) — water on day 18, steps >= 10000 on day 19, session 45 min (+15 XP)
        data = PulsoEngine.toggleCheck(data, water, 2026, 9, 18)
        data = PulsoEngine.updateMonth(data, 2026, 9) { rec ->
            rec.copy(
                // Inject duplicate day 18 and unscheduled Sunday day 18 for "run" to verify deduplication & schedule filtering
                checks = rec.checks + ("water" to listOf(18, 18)) + ("run" to listOf(18, 19)),
                steps = rec.steps + (19 to 10500) + (20 to 4000),
                sessions = listOf(StudySession("s1", "2026-10-19", "python", 45, "Práctica")),
            )
        }
        // Month 2: 2026-11 (Nov) — water on day 1, session 30 min (+10 XP)
        data = PulsoEngine.toggleCheck(data, water, 2026, 10, 1)
        data = PulsoEngine.updateMonth(data, 2026, 10) { rec ->
            rec.copy(
                sessions = listOf(StudySession("s2", "2026-11-01", "ia", 30, "Modelos")),
            )
        }

        val octStats = PulsoEngine.monthStats(data, 2026, 9)
        val novStats = PulsoEngine.monthStats(data, 2026, 10)
        val expectedXp =
            (octStats.done * 10 + (octStats.minutes / 15) * 5) +
                (novStats.done * 10 + (novStats.minutes / 15) * 5)

        // Oct: water(18) + run(19) + steps(19) = 3 checks (30 XP) + 45m (15 XP) = 45 XP
        // Nov: water(1) = 1 check (10 XP) + 30m (10 XP) = 20 XP -> Total = 65 XP
        assertEquals(65, expectedXp)
        assertEquals(expectedXp, PulsoEngine.totalXP(data))
    }

    @Test
    fun formatNumberAndFormatPercentProduceConsistentSpanishOutput() {
        assertEquals("0", PulsoEngine.formatNumber(0))
        assertEquals("2.500", PulsoEngine.formatNumber(2500))
        assertEquals("10.000", PulsoEngine.formatNumber(10000))
        assertEquals("0,0%", PulsoEngine.formatPercent(0.0))
        assertEquals("66,7%", PulsoEngine.formatPercent(200.0 / 3.0))
        assertEquals("100,0%", PulsoEngine.formatPercent(100.0))
    }
}
