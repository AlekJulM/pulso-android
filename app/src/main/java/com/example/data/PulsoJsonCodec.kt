package com.example.data

import com.example.domain.Habit
import com.example.domain.MonthGoal
import com.example.domain.MonthRecord
import com.example.domain.Preferences
import com.example.domain.Profile
import com.example.domain.PulsoData
import com.example.domain.PulsoEngine
import com.example.domain.PulsoThemeMode
import com.example.domain.RoutineBlock
import com.example.domain.StudyCategory
import com.example.domain.StudyPlanDay
import com.example.domain.StudySession
import com.squareup.moshi.JsonReader
import com.squareup.moshi.JsonWriter
import okio.Buffer
import kotlin.math.floor

/**
 * Exact JSON serializer, validator, and v1->v2 migrator matching dist/model.js `validateData`.
 * Works identically on Android and pure JVM unit tests with zero Android framework dependency.
 */
object PulsoJsonCodec {
    private val ID_REGEX = Regex("^[a-zA-Z0-9_-]{1,100}$")
    private val FORBIDDEN_IDS = setOf("__proto__", "constructor", "prototype")
    private val TIME_REGEX = Regex("^([01]\\d|2[0-3]):[0-5]\\d$")
    private val MONTH_KEY_REGEX = Regex("^\\d{4}-(0[1-9]|1[0-2])$")
    private val STEP_DAY_REGEX = Regex("^[1-9]\\d?$")
    private val DATE_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")

    private sealed interface JVal {
        data class JObj(val entries: LinkedHashMap<String, JVal>) : JVal
        data class JArr(val items: List<JVal>) : JVal
        data class JStr(val value: String) : JVal
        data class JNum(val value: Double, val raw: String) : JVal
        data class JBool(val value: Boolean) : JVal
        data object JNull : JVal
    }

    fun parseAndValidate(jsonText: String): PulsoData {
        val root = try {
            val buffer = Buffer().writeUtf8(jsonText)
            val reader = JsonReader.of(buffer)
            val parsed = readValue(reader)
            if (reader.peek() != JsonReader.Token.END_DOCUMENT) {
                throw IllegalArgumentException("No se pudo leer el archivo JSON.")
            }
            parsed
        } catch (e: IllegalArgumentException) {
            throw e
        } catch (_: Exception) {
            throw IllegalArgumentException("No se pudo leer el archivo JSON.")
        }
        return validateRoot(root)
    }

    fun serialize(data: PulsoData): String {
        val buffer = Buffer()
        val writer = JsonWriter.of(buffer)
        writer.indent = "  "
        writer.beginObject()
        writer.name("version").value(2)

        // profile
        writer.name("profile").beginObject()
        writer.name("workspaceName").value(data.profile.workspaceName)
        writer.name("tagline").value(data.profile.tagline)
        writer.name("userName").value(data.profile.userName)
        writer.name("avatar").value(data.profile.avatar)
        writer.name("stepGoal").value(data.profile.stepGoal)
        writer.endObject()

        // habits
        writer.name("habits").beginArray()
        for (h in data.habits) {
            writer.beginObject()
            writer.name("id").value(h.id)
            writer.name("name").value(h.name)
            writer.name("emoji").value(h.emoji)
            writer.name("days").beginArray()
            for (d in h.days) writer.value(d)
            writer.endArray()
            writer.name("group").value(h.group)
            if (h.type != null) {
                writer.name("type").value(h.type)
            }
            writer.endObject()
        }
        writer.endArray()

        // routine
        writer.name("routine").beginArray()
        for (r in data.routine) {
            writer.beginObject()
            writer.name("id").value(r.id)
            writer.name("start").value(r.start)
            writer.name("end").value(r.end)
            writer.name("title").value(r.title)
            writer.name("duration").value(r.duration)
            writer.name("type").value(r.type)
            writer.name("emoji").value(r.emoji)
            writer.name("note").value(r.note)
            writer.endObject()
        }
        writer.endArray()

        // studyPlan
        writer.name("studyPlan").beginArray()
        for (sp in data.studyPlan) {
            writer.beginObject()
            writer.name("day").value(sp.day)
            writer.name("emoji").value(sp.emoji)
            writer.name("title").value(sp.title)
            writer.name("category").value(sp.category)
            writer.name("block1Time").value(sp.block1Time)
            writer.name("block1").value(sp.block1)
            writer.name("block1Minutes").value(sp.block1Minutes)
            writer.name("breakLabel").value(sp.breakLabel)
            writer.name("block2Time").value(sp.block2Time)
            writer.name("block2").value(sp.block2)
            writer.name("block2Minutes").value(sp.block2Minutes)
            writer.name("detail").value(sp.detail)
            writer.endObject()
        }
        writer.endArray()

        // months
        writer.name("months").beginObject()
        for ((key, rec) in data.months) {
            writer.name(key).beginObject()
            writer.name("checks").beginObject()
            for ((habitId, days) in rec.checks) {
                writer.name(habitId).beginArray()
                for (d in days) writer.value(d)
                writer.endArray()
            }
            writer.endObject()

            writer.name("steps").beginObject()
            for ((day, count) in rec.steps) {
                writer.name(day.toString()).value(count)
            }
            writer.endObject()

            writer.name("sessions").beginArray()
            for (s in rec.sessions) {
                writer.beginObject()
                writer.name("id").value(s.id)
                writer.name("date").value(s.date)
                writer.name("category").value(s.category)
                writer.name("minutes").value(s.minutes)
                writer.name("learning").value(s.learning)
                writer.endObject()
            }
            writer.endArray()

            writer.name("notes").value(rec.notes)

            writer.name("goals").beginArray()
            for (g in rec.goals) {
                writer.beginObject()
                writer.name("id").value(g.id)
                writer.name("text").value(g.text)
                writer.name("done").value(g.done)
                writer.endObject()
            }
            writer.endArray()
            writer.endObject()
        }
        writer.endObject()

        // preferences
        writer.name("preferences").beginObject()
        writer.name("year").value(data.preferences.year)
        writer.name("month").value(data.preferences.month)
        writer.name("theme").value(data.preferences.theme)
        writer.endObject()

        writer.endObject()
        writer.flush()
        return buffer.readUtf8()
    }

    private fun readValue(reader: JsonReader): JVal = when (reader.peek()) {
        JsonReader.Token.BEGIN_OBJECT -> {
            val map = LinkedHashMap<String, JVal>()
            reader.beginObject()
            while (reader.hasNext()) {
                val name = reader.nextName()
                map[name] = readValue(reader)
            }
            reader.endObject()
            JVal.JObj(map)
        }
        JsonReader.Token.BEGIN_ARRAY -> {
            val list = mutableListOf<JVal>()
            reader.beginArray()
            while (reader.hasNext()) {
                list.add(readValue(reader))
            }
            reader.endArray()
            JVal.JArr(list)
        }
        JsonReader.Token.STRING -> JVal.JStr(reader.nextString())
        JsonReader.Token.NUMBER -> {
            val raw = reader.nextString()
            JVal.JNum(raw.toDouble(), raw)
        }
        JsonReader.Token.BOOLEAN -> JVal.JBool(reader.nextBoolean())
        JsonReader.Token.NULL -> {
            reader.nextNull<Unit>()
            JVal.JNull
        }
        else -> throw IllegalArgumentException("JSON inesperado.")
    }

    private fun checkValid(condition: Boolean, message: String) {
        if (!condition) throw IllegalArgumentException(message)
    }

    private fun isValidId(id: String?): Boolean =
        id != null && ID_REGEX.matches(id) && id !in FORBIDDEN_IDS

    private fun isValidTime(t: String?): Boolean =
        t != null && TIME_REGEX.matches(t)

    private fun JVal?.asIntOrNull(): Int? {
        val num = this as? JVal.JNum ?: return null
        val d = num.value
        if (!d.isFinite() || floor(d) != d) return null
        if (d < Int.MIN_VALUE || d > Int.MAX_VALUE) return null
        return d.toInt()
    }

    private fun JVal?.asStrOrNull(): String? = (this as? JVal.JStr)?.value
    private fun JVal?.asBoolOrNull(): Boolean? = (this as? JVal.JBool)?.value
    private fun JVal?.asObjOrNull(): JVal.JObj? = this as? JVal.JObj
    private fun JVal?.asArrOrNull(): JVal.JArr? = this as? JVal.JArr

    private fun validateRoot(root: JVal): PulsoData {
        val obj = root.asObjOrNull()
            ?: throw IllegalArgumentException("Archivo de PULSO no válido.")

        val version = obj.entries["version"].asIntOrNull()
        val habitsArr = obj.entries["habits"].asArrOrNull()
        checkValid(
            (version == 1 || version == 2) &&
                habitsArr != null &&
                habitsArr.items.size <= PulsoEngine.MAX_HABITS,
            "Archivo de PULSO no válido.",
        )

        val monthsObj = obj.entries["months"].asObjOrNull()
        checkValid(monthsObj != null, "Los registros no son válidos.")
        checkValid(monthsObj!!.entries.size <= 1200, "Demasiados meses en el archivo de respaldo.")

        // Validate habits
        val ids = HashSet<String>()
        var stepsHabits = 0
        val parsedHabits = mutableListOf<Habit>()
        for (item in habitsArr!!.items) {
            val h = item.asObjOrNull()
            val id = h?.entries?.get("id").asStrOrNull()
            val name = h?.entries?.get("name").asStrOrNull()
            val emoji = h?.entries?.get("emoji").asStrOrNull()
            val group = h?.entries?.get("group").asStrOrNull()
            checkValid(
                h != null &&
                    isValidId(id) &&
                    !ids.contains(id) &&
                    name != null && name.trim().isNotEmpty() && name.length <= 80 &&
                    emoji != null && emoji.trim().isNotEmpty() && emoji.length <= 20 &&
                    group != null && group in PulsoEngine.HABIT_GROUPS,
                "Hay un hábito no válido.",
            )
            val daysArr = h!!.entries["days"].asArrOrNull()
            val parsedDays = mutableListOf<Int>()
            val seenDays = HashSet<Int>()
            checkValid(daysArr != null && daysArr.items.isNotEmpty(), "La frecuencia no es válida.")
            for (dVal in daysArr!!.items) {
                val d = dVal.asIntOrNull()
                checkValid(d != null && d in 0..6 && seenDays.add(d), "La frecuencia no es válida.")
                parsedDays.add(d!!)
            }
            val typeRaw = h.entries["type"]
            val typeStr = when (typeRaw) {
                null, JVal.JNull -> null
                is JVal.JStr -> typeRaw.value.ifEmpty { null }
                else -> throw IllegalArgumentException("Tipo de hábito no válido.")
            }
            checkValid(typeStr == null || typeStr == "steps", "Tipo de hábito no válido.")
            if (typeStr == "steps") stepsHabits++
            checkValid(stepsHabits <= 1, "Solo puede existir un hábito vinculado a pasos.")

            ids.add(id!!)
            val migratedEmoji = if (version == 1 && id == "english" && emoji == "🇬🇧") "🗣️" else emoji!!
            parsedHabits.add(
                Habit(
                    id = id,
                    name = name!!,
                    emoji = migratedEmoji,
                    days = parsedDays,
                    group = group!!,
                    type = typeStr,
                ),
            )
        }

        // Validate months
        val parsedMonths = LinkedHashMap<String, MonthRecord>()
        for ((key, recVal) in monthsObj.entries) {
            val recObj = recVal.asObjOrNull()
            checkValid(MONTH_KEY_REGEX.matches(key) && recObj != null, "El mes no es válido.")
            val year = key.substring(0, 4).toInt()
            val month = key.substring(5, 7).toInt() - 1
            checkValid(
                year in PulsoEngine.MIN_YEAR..PulsoEngine.MAX_YEAR,
                "El año del registro está fuera del rango permitido (2000–2100).",
            )
            val maxDay = PulsoEngine.daysInMonth(year, month)

            val checksObj = recObj!!.entries["checks"].asObjOrNull()
            val stepsObj = recObj.entries["steps"].asObjOrNull()
            val sessionsArr = recObj.entries["sessions"].asArrOrNull()
            val goalsArr = recObj.entries["goals"].asArrOrNull()
            val notesStr = recObj.entries["notes"].asStrOrNull()

            checkValid(
                checksObj != null &&
                    stepsObj != null &&
                    sessionsArr != null && sessionsArr.items.size <= 2000 &&
                    goalsArr != null && goalsArr.items.size <= 200 &&
                    notesStr != null && notesStr.length <= PulsoEngine.MAX_NOTES_LENGTH,
                "Registro mensual incompleto.",
            )

            val parsedChecks = LinkedHashMap<String, List<Int>>()
            for ((habitId, daysVal) in checksObj!!.entries) {
                val daysList = daysVal.asArrOrNull()
                checkValid(
                    isValidId(habitId) && ids.contains(habitId) && daysList != null,
                    "Casillas no válidas.",
                )
                val seen = HashSet<Int>()
                val outDays = mutableListOf<Int>()
                for (dv in daysList!!.items) {
                    val d = dv.asIntOrNull()
                    checkValid(d != null && d in 1..maxDay && seen.add(d), "Casillas no válidas.")
                    outDays.add(d!!)
                }
                parsedChecks[habitId] = outDays
            }

            val parsedSteps = LinkedHashMap<Int, Int>()
            for ((dayKey, stepVal) in stepsObj!!.entries) {
                val n = stepVal.asIntOrNull()
                val dayInt = dayKey.toIntOrNull()
                checkValid(
                    STEP_DAY_REGEX.matches(dayKey) &&
                        dayInt != null && dayInt in 1..maxDay &&
                        n != null && n in 0..200000,
                    "Pasos no válidos.",
                )
                parsedSteps[dayInt!!] = n!!
            }

            val sessionIds = HashSet<String>()
            val parsedSessions = mutableListOf<StudySession>()
            for (sv in sessionsArr!!.items) {
                val s = sv.asObjOrNull()
                val sid = s?.entries?.get("id").asStrOrNull()
                val date = s?.entries?.get("date").asStrOrNull()
                val category = s?.entries?.get("category").asStrOrNull()
                val mins = s?.entries?.get("minutes").asIntOrNull()
                val learning = s?.entries?.get("learning").asStrOrNull()
                val dayPart = if (date != null && DATE_REGEX.matches(date)) date.substring(8, 10).toIntOrNull() else null
                checkValid(
                    s != null &&
                        isValidId(sid) && sessionIds.add(sid!!) &&
                        date != null && date.startsWith(key) && DATE_REGEX.matches(date) &&
                        dayPart != null && dayPart in 1..maxDay &&
                        StudyCategory.fromId(category) != null &&
                        mins != null && mins in 1..1440 &&
                        learning != null && learning.length <= 3000,
                    "Sesión de estudio no válida.",
                )
                parsedSessions.add(
                    StudySession(
                        id = sid!!,
                        date = date!!,
                        category = category!!,
                        minutes = mins!!,
                        learning = learning!!,
                    ),
                )
            }

            val goalIds = HashSet<String>()
            val parsedGoals = mutableListOf<MonthGoal>()
            for (gv in goalsArr!!.items) {
                val g = gv.asObjOrNull()
                val gid = g?.entries?.get("id").asStrOrNull()
                val text = g?.entries?.get("text").asStrOrNull()
                val done = g?.entries?.get("done").asBoolOrNull()
                checkValid(
                    g != null &&
                        isValidId(gid) && goalIds.add(gid!!) &&
                        text != null && text.trim().isNotEmpty() && text.length <= 180 &&
                        done != null,
                    "Objetivo no válido.",
                )
                parsedGoals.add(MonthGoal(id = gid!!, text = text!!, done = done!!))
            }

            parsedMonths[key] = MonthRecord(
                checks = parsedChecks,
                steps = parsedSteps,
                sessions = parsedSessions,
                notes = notesStr!!,
                goals = parsedGoals,
            )
        }

        // Validate preferences
        val prefsObj = obj.entries["preferences"].asObjOrNull()
        val prefYear = prefsObj?.entries?.get("year").asIntOrNull()
        val prefMonth = prefsObj?.entries?.get("month").asIntOrNull()
        checkValid(
            prefsObj != null &&
                prefYear != null && prefYear in PulsoEngine.MIN_YEAR..PulsoEngine.MAX_YEAR &&
                prefMonth != null && prefMonth in 0..11,
            "Preferencias no válidas.",
        )
        val themeVal = prefsObj!!.entries["theme"]
        val themeStr = if (themeVal == null) {
            PulsoThemeMode.DARK.id
        } else {
            val str = themeVal.asStrOrNull()
            checkValid(str != null && str in PulsoEngine.THEMES, "Tema visual no válido.")
            str!!
        }

        // Optional v2: profile
        val profileVal = obj.entries["profile"]
        val profile = if (profileVal == null) {
            Profile()
        } else {
            val pr = profileVal.asObjOrNull()
            val ws = pr?.entries?.get("workspaceName").asStrOrNull()
            val tagline = pr?.entries?.get("tagline").asStrOrNull()
            val userName = pr?.entries?.get("userName").asStrOrNull()
            val avatar = pr?.entries?.get("avatar").asStrOrNull()
            val stepGoal = pr?.entries?.get("stepGoal").asIntOrNull()
            checkValid(
                pr != null &&
                    ws != null && ws.trim().isNotEmpty() && ws.length <= 60 &&
                    tagline != null && tagline.length <= 100 &&
                    userName != null && userName.trim().isNotEmpty() && userName.length <= 60 &&
                    avatar != null && avatar.trim().isNotEmpty() && avatar.length <= 8 &&
                    stepGoal != null && stepGoal in 500..200000,
                "Perfil no válido.",
            )
            Profile(
                workspaceName = ws!!,
                tagline = tagline!!,
                userName = userName!!,
                avatar = avatar!!,
                stepGoal = stepGoal!!,
            )
        }

        // Optional v2: routine
        val routineVal = obj.entries["routine"]
        val routine = if (routineVal == null) {
            PulsoEngine.createDefaultRoutine()
        } else {
            val rArr = routineVal.asArrOrNull()
            checkValid(rArr != null && rArr.items.size <= PulsoEngine.MAX_ROUTINE_BLOCKS, "Horario no válido.")
            val rIds = HashSet<String>()
            val out = mutableListOf<RoutineBlock>()
            for (rv in rArr!!.items) {
                val r = rv.asObjOrNull()
                val rid = r?.entries?.get("id").asStrOrNull()
                val start = r?.entries?.get("start").asStrOrNull()
                val end = r?.entries?.get("end").asStrOrNull()
                val title = r?.entries?.get("title").asStrOrNull()
                val duration = r?.entries?.get("duration").asStrOrNull()
                val type = r?.entries?.get("type").asStrOrNull()
                val emoji = r?.entries?.get("emoji").asStrOrNull()
                val note = r?.entries?.get("note").asStrOrNull()
                checkValid(
                    r != null &&
                        isValidId(rid) && rIds.add(rid!!) &&
                        isValidTime(start) && isValidTime(end) &&
                        title != null && title.trim().isNotEmpty() && title.length <= 80 &&
                        duration != null && duration.trim().isNotEmpty() && duration.length <= 30 &&
                        type != null && type in PulsoEngine.ROUTINE_TYPES &&
                        emoji != null && emoji.trim().isNotEmpty() && emoji.length <= 20 &&
                        note != null && note.length <= 200,
                    "Bloque de horario no válido.",
                )
                out.add(
                    RoutineBlock(
                        id = rid!!,
                        start = start!!,
                        end = end!!,
                        title = title!!,
                        duration = duration!!,
                        type = type!!,
                        emoji = emoji!!,
                        note = note!!,
                    ),
                )
            }
            out
        }

        // Optional v2: studyPlan
        val spVal = obj.entries["studyPlan"]
        val studyPlan = if (spVal == null) {
            PulsoEngine.createDefaultStudyPlan()
        } else {
            val spArr = spVal.asArrOrNull()
            checkValid(spArr != null && spArr.items.size == 5, "Plan de estudio no válido.")
            val out = mutableListOf<StudyPlanDay>()
            for (item in spArr!!.items) {
                val sp = item.asObjOrNull()
                val day = sp?.entries?.get("day").asStrOrNull()
                val emoji = sp?.entries?.get("emoji").asStrOrNull()
                val title = sp?.entries?.get("title").asStrOrNull()
                val category = sp?.entries?.get("category").asStrOrNull()
                val b1Time = sp?.entries?.get("block1Time").asStrOrNull()
                val b1 = sp?.entries?.get("block1").asStrOrNull()
                val b1Min = sp?.entries?.get("block1Minutes").asIntOrNull()
                val brk = sp?.entries?.get("breakLabel").asStrOrNull()
                val b2Time = sp?.entries?.get("block2Time").asStrOrNull()
                val b2 = sp?.entries?.get("block2").asStrOrNull()
                val b2Min = sp?.entries?.get("block2Minutes").asIntOrNull()
                val detail = sp?.entries?.get("detail").asStrOrNull()
                checkValid(
                    sp != null &&
                        day != null && day.trim().isNotEmpty() && day.length <= 20 &&
                        emoji != null && emoji.trim().isNotEmpty() && emoji.length <= 20 &&
                        title != null && title.trim().isNotEmpty() && title.length <= 80 &&
                        StudyCategory.fromId(category) != null &&
                        b1Time != null && b1Time.length <= 30 &&
                        b1 != null && b1.trim().isNotEmpty() && b1.length <= 100 &&
                        b1Min != null && b1Min in 5..480 &&
                        brk != null && brk.length <= 60 &&
                        b2Time != null && b2Time.length <= 30 &&
                        b2 != null && b2.trim().isNotEmpty() && b2.length <= 100 &&
                        b2Min != null && b2Min in 5..480 &&
                        detail != null && detail.length <= 600,
                    "Día del plan de estudio no válido.",
                )
                out.add(
                    StudyPlanDay(
                        day = day!!,
                        emoji = emoji!!,
                        title = title!!,
                        category = category!!,
                        block1Time = b1Time!!,
                        block1 = b1!!,
                        block1Minutes = b1Min!!,
                        breakLabel = brk!!,
                        block2Time = b2Time!!,
                        block2 = b2!!,
                        block2Minutes = b2Min!!,
                        detail = detail!!,
                    ),
                )
            }
            out
        }

        return PulsoData(
            version = 2,
            profile = profile,
            habits = parsedHabits,
            routine = routine,
            studyPlan = studyPlan,
            months = parsedMonths,
            preferences = Preferences(year = prefYear!!, month = prefMonth!!, theme = themeStr),
        )
    }
}
