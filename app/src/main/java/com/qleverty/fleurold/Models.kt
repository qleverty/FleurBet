package com.qleverty.fleurold

import androidx.compose.ui.graphics.Color
import kotlin.math.roundToInt

// ─────────────────────────────────────────────────────
//  THEME COLORS
// ─────────────────────────────────────────────────────
val BgColor      = Color(0xFFF5F0E8)
val SurfaceColor = Color(0xFFEDE7DA)
val BorderColor  = Color(0xFFD9CFBE)
val TextColor    = Color(0xFF2C2420)
val MutedColor   = Color(0xFF9A8F84)
val AccentColor  = Color(0xFFC17B5C)
val GreenColor   = Color(0xFF8FAB8A)

fun moodColor(score: Float): Color = when (score.roundToInt()) {
    1  -> Color(0xFFD45C44)
    2  -> Color(0xFFD46A4A)
    3  -> Color(0xFFCC7A50)
    4  -> Color(0xFFC48A58)
    5  -> Color(0xFFB89060)
    6  -> Color(0xFFA09458)
    7  -> Color(0xFF889858)
    8  -> Color(0xFF70A068)
    9  -> Color(0xFF58A878)
    10 -> Color(0xFF3AAA88)
    else -> MutedColor
}

// ─────────────────────────────────────────────────────
//  DATA MODELS
// ─────────────────────────────────────────────────────
data class Activity(
    val id: String,
    val name: String,
    val icon: String,       // emoji
    val color: Color,
    val isSystem: Boolean = true
)

data class MomentEvent(
    val text: String,
    val isPositive: Boolean
)

data class Moment(
    val id: String,
    val date: String,       // "YYYY-MM-DD"
    val time: String,       // "HH:mm"
    val timestamp: Long,
    val moodScore: Float,   // 1..10
    val activityId: String,
    val events: List<MomentEvent> = emptyList(),
    val note: String = ""
)

// ─────────────────────────────────────────────────────
//  LOCALE HELPERS
// ─────────────────────────────────────────────────────
val MONTHS_RU = arrayOf(
    "Январь","Февраль","Март","Апрель","Май","Июнь",
    "Июль","Август","Сентябрь","Октябрь","Ноябрь","Декабрь"
)
val MONTHS_GEN_RU = arrayOf(
    "января","февраля","марта","апреля","мая","июня",
    "июля","августа","сентября","октября","ноября","декабря"
)
val DOW_RU = arrayOf("Пн","Вт","Ср","Чт","Пт","Сб","Вс")

fun pluralEntries(n: Int): String = when {
    n == 1          -> "1 запись"
    n in 2..4       -> "$n записи"
    else            -> "$n записей"
}

// ─────────────────────────────────────────────────────
//  DEFAULT ACTIVITIES
// ─────────────────────────────────────────────────────
val DefaultActivities = listOf(
    Activity("sleep",    "Сон",        "😴", Color(0xFFC8D8E8)),
    Activity("eat",      "Еда",        "🍽", Color(0xFFE8D5C8)),
    Activity("walk",     "Прогулка",   "🚶", Color(0xFFD4E4CC)),
    Activity("sport",    "Спорт",      "🏃", Color(0xFFD4E8D0)),
    Activity("work",     "Работа",     "💻", Color(0xFFD8DDE8)),
    Activity("read",     "Чтение",     "📚", Color(0xFFE4D4E8)),
    Activity("create",   "Творчество", "🎨", Color(0xFFEDD4E0)),
    Activity("music",    "Музыка",     "🎵", Color(0xFFD4E4EC)),
    Activity("games",    "Игры",       "🎮", Color(0xFFDDE4C8)),
    Activity("meditate", "Медитация",  "🧘", Color(0xFFE8E4C8)),
    Activity("series",   "Сериалы",   "📺", Color(0xFFE0D8E8)),
    Activity("drive",    "Дорога",    "🚗", Color(0xFFE8E0C4)),
)

val ActivityColorPalette = listOf(
    Color(0xFFE8D5C8), Color(0xFFD4E4CC), Color(0xFFC8D8E8), Color(0xFFE4D4E8),
    Color(0xFFE8E0C4), Color(0xFFD4E8E4), Color(0xFFECD4CC), Color(0xFFD8DDE8),
)

val EmojiPalette = listOf(
    "🎨","🎵","📚","💻","🏃","🚶","🍽","😴",
    "🧘","🎮","📺","🚗","🌿","☕","🛁","🎭",
    "🧹","🛒","🤝","📞","✏️","🎯","🌙","🌞",
)