package com.qleverty.fleurold

import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.UUID

class AppViewModel : ViewModel() {

    // ── Navigation state ─────────────────────────────
    var currentMonth by mutableStateOf(YearMonth.now())
        private set

    // ── Data ─────────────────────────────────────────
    val activities = mutableStateListOf<Activity>().apply { addAll(DefaultActivities) }
    val moments    = mutableStateListOf<Moment>()

    // ── Month navigation ─────────────────────────────
    fun prevMonth() { currentMonth = currentMonth.minusMonths(1) }
    fun nextMonth() { currentMonth = currentMonth.plusMonths(1) }

    // ── Queries ──────────────────────────────────────
    fun getActivity(id: String): Activity =
        activities.find { it.id == id } ?: Activity("?", "?", "❓", Color.Gray)

    fun getMomentsForDate(date: String): List<Moment> =
        moments.filter { it.date == date }.sortedBy { it.time }

    /** Returns day-of-month numbers that have at least one moment in [ym]. */
    fun daysWithMoments(ym: YearMonth): Set<Int> {
        val prefix = ym.toString()          // "YYYY-MM"
        return moments
            .filter { it.date.startsWith(prefix) }
            .mapNotNull { it.date.substring(8, 10).toIntOrNull() }
            .toSet()
    }

    /** Recent moments grouped by date, newest date first. */
    fun recentByDate(): List<Pair<String, List<Moment>>> =
        moments
            .groupBy { it.date }
            .entries
            .sortedByDescending { it.key }
            .map { it.key to it.value.sortedBy { m -> m.time } }

    // ── Mutations ────────────────────────────────────
    fun addMoment(
        moodScore: Float,
        activityId: String,
        events: List<MomentEvent>,
        note: String
    ) {
        val now  = LocalDate.now()
        val time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        moments.add(
            Moment(
                id          = UUID.randomUUID().toString(),
                date        = now.toString(),
                time        = time,
                timestamp   = System.currentTimeMillis(),
                moodScore   = moodScore,
                activityId  = activityId,
                events      = events,
                note        = note.trim()
            )
        )
    }

    fun addActivity(name: String, icon: String, color: Color): Activity {
        val act = Activity(
            id       = UUID.randomUUID().toString(),
            name     = name,
            icon     = icon,
            color    = color,
            isSystem = false
        )
        activities.add(act)
        return act
    }

    // ── Sample data ──────────────────────────────────
    init { seedData() }

    private fun seedData() {
        val today = LocalDate.now()
        fun ago(n: Long) = today.minusDays(n).toString()

        listOf(
            // Today — 4 moments (min / mid / full / light)
            Moment("d0a", ago(0), "09:08", 0L, 6f, "sleep"),
            Moment("d0b", ago(0), "12:30", 0L, 7f, "eat",
                listOf(MomentEvent("Написал старому другу", true))),
            Moment("d0c", ago(0), "15:40", 0L, 9f, "create",
                listOf(
                    MomentEvent("Получил вдохновение", true),
                    MomentEvent("Сломался любимый карандаш", false)
                ),
                "Работал над акварелью — время пролетело незаметно"),
            Moment("d0d", ago(0), "21:15", 0L, 8f, "read",
                note = "Дочитал главу перед сном"),

            // Yesterday
            Moment("d1a", ago(1), "08:20", 0L, 4f, "sleep",
                listOf(MomentEvent("Плохой сон, кошмары", false))),
            Moment("d1b", ago(1), "13:00", 0L, 5f, "work"),
            Moment("d1c", ago(1), "18:30", 0L, 7f, "sport",
                listOf(MomentEvent("Пробежал 5 км — личный рекорд", true))),

            // 3 days ago
            Moment("d3a", ago(3), "10:00", 0L, 8f, "walk",
                listOf(MomentEvent("Встретил знакомого случайно", true)),
                "Погода была идеальной"),
            Moment("d3b", ago(3), "20:00", 0L, 9f, "meditate"),

            // 5 days ago
            Moment("d5a", ago(5), "09:30", 0L, 3f, "work",
                listOf(
                    MomentEvent("Жёсткий дедлайн", false),
                    MomentEvent("Коллега неожиданно помог", true)
                )),
            Moment("d5b", ago(5), "22:00", 0L, 5f, "sleep"),

            // 8 days ago
            Moment("d8a", ago(8), "15:00", 0L, 8f, "games",
                note = "Провёл вечер с братом"),
        ).forEach { moments.add(it) }
    }
}