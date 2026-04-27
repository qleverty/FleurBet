package com.qleverty.fleurold

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.YearMonth

// ─────────────────────────────────────────────────────
//  SCREEN
// ─────────────────────────────────────────────────────
@Composable
fun CalendarScreen(
    vm: AppViewModel,
    onAddMoment: () -> Unit,
) {
    val today     = LocalDate.now().toString()
    var selDate   by remember { mutableStateOf<String?>(null) }
    val daysWithM = vm.daysWithMoments(vm.currentMonth)

    Box(Modifier.fillMaxSize().background(BgColor)) {

        // ── Main content (calendar above panel) ──
        Column(
            Modifier
                .fillMaxSize()
                .padding(bottom = PANEL_H + TAB_H)
        ) {
            CalendarHeader(vm)
            Spacer(Modifier.height(4.dp))
            CalendarGrid(
                ym         = vm.currentMonth,
                today      = today,
                selected   = selDate,
                daysWithM  = daysWithM,
                onDayClick = { key ->
                    selDate = if (selDate == key) null else key
                }
            )
        }

        // ── Bottom panel ──
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(PANEL_H + TAB_H)
                .padding(bottom = TAB_H),
            shape           = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            color           = Color.White,
            shadowElevation = 10.dp,
            tonalElevation  = 0.dp,
        ) {
            AnimatedContent(
                targetState         = selDate,
                transitionSpec      = {
                    (fadeIn() + slideInVertically { it / 10 }).togetherWith(
                        fadeOut() + slideOutVertically { -it / 10 }
                    )
                },
                label = "panel"
            ) { date ->
                if (date == null) {
                    DefaultPanelContent(vm = vm, onAddMoment = onAddMoment)
                } else {
                    DayPanelContent(
                        vm          = vm,
                        date        = date,
                        today       = today,
                        onAddMoment = onAddMoment,
                        onBack      = { selDate = null },
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────
//  CALENDAR HEADER
// ─────────────────────────────────────────────────────
@Composable
fun CalendarHeader(vm: AppViewModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 22.dp, vertical = 12.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        // App name
        Text(
            text       = "fleur",
            fontSize   = 32.sp,
            fontWeight = FontWeight.Light,
            color      = TextColor,
            letterSpacing = (-0.5).sp,
        )

        // Month navigation
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NavArrow("<") { vm.prevMonth() }
            Text(
                text      = "${MONTHS_RU[vm.currentMonth.monthValue - 1]} ${vm.currentMonth.year}",
                fontSize  = 15.sp,
                color     = MutedColor,
                modifier  = Modifier.widthIn(min = 130.dp),
                textAlign = TextAlign.Center,
            )
            NavArrow(">") { vm.nextMonth() }
        }
    }
}

@Composable
private fun NavArrow(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .border(1.5.dp, BorderColor, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, fontSize = 14.sp, color = TextColor)
    }
}

// ─────────────────────────────────────────────────────
//  CALENDAR GRID
// ─────────────────────────────────────────────────────
@Composable
fun CalendarGrid(
    ym:        YearMonth,
    today:     String,
    selected:  String?,
    daysWithM: Set<Int>,
    onDayClick: (String) -> Unit,
) {
    // Build weeks: list of 7 cells (null = empty)
    val firstDow    = (ym.atDay(1).dayOfWeek.value - 1) // 0=Mon
    val daysInMonth = ym.lengthOfMonth()
    val cells: MutableList<Int?> = MutableList(firstDow) { null }
    (1..daysInMonth).forEach { cells.add(it) }
    while (cells.size % 7 != 0) cells.add(null)
    val weeks = cells.chunked(7)

    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp)) {
        // DOW headers
        Row(Modifier.fillMaxWidth()) {
            DOW_RU.forEach { d ->
                Text(
                    text      = d,
                    modifier  = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontSize  = 10.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.5.sp,
                    color     = MutedColor,
                )
            }
        }
        Spacer(Modifier.height(4.dp))

        weeks.forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                week.forEach { day ->
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        if (day != null) {
                            val dateKey = "${ym.year}-${ym.monthValue.toString().padStart(2,'0')}-${day.toString().padStart(2,'0')}"
                            DayCell(
                                day       = day,
                                dateKey   = dateKey,
                                isToday   = dateKey == today,
                                isSelected = dateKey == selected,
                                hasMoment  = day in daysWithM,
                                onClick   = { onDayClick(dateKey) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    day:        Int,
    dateKey:    String,
    isToday:    Boolean,
    isSelected: Boolean,
    hasMoment:  Boolean,
    onClick:    () -> Unit,
) {
    val bgColor = when {
        isToday    -> AccentColor
        isSelected -> SurfaceColor
        else       -> Color.Transparent
    }
    val textColor = when {
        isToday -> Color.White
        else    -> TextColor
    }
    val border = if (isSelected && !isToday)
        BorderFactory.create(AccentColor, 2.dp)
    else null

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(CircleShape)
            .then(
                if (isSelected && !isToday)
                    Modifier.border(2.dp, AccentColor, CircleShape)
                else Modifier
            )
            .background(bgColor, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text       = day.toString(),
                fontSize   = 13.sp,
                fontWeight = if (isToday) FontWeight.SemiBold else FontWeight.Normal,
                color      = textColor,
            )
        }
        // Mood dot
        if (hasMoment) {
            val dotColor = if (isToday) Color.White.copy(alpha = .65f) else GreenColor
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 3.dp)
                    .size(4.dp)
                    .background(dotColor, CircleShape)
            )
        }
    }
}

// Dummy to satisfy unused ref (border factory not needed, using Compose directly)
private object BorderFactory {
    fun create(color: Color, width: androidx.compose.ui.unit.Dp) = Unit
}

// ─────────────────────────────────────────────────────
//  BOTTOM PANEL — DEFAULT (recent entries)
// ─────────────────────────────────────────────────────
@Composable
fun DefaultPanelContent(vm: AppViewModel, onAddMoment: () -> Unit) {
    val recent = remember(vm.moments.size) { vm.recentByDate() }

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp)
            .padding(top = 18.dp, bottom = 14.dp)
    ) {
        Text(
            text       = "Последние записи",
            fontSize   = 19.sp,
            fontWeight = FontWeight.Normal,
            color      = TextColor,
            modifier   = Modifier.padding(bottom = 12.dp),
        )

        if (recent.isEmpty()) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("🌸", fontSize = 28.sp)
                    Text("Пока нет записей", fontSize = 13.sp, color = MutedColor)
                }
            }
        } else {
            LazyColumn(
                modifier            = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                recent.forEach { (date, moments) ->
                    val d    = java.time.LocalDate.parse(date)
                    val lbl  = "${d.dayOfMonth} ${MONTHS_GEN_RU[d.monthValue - 1]}"
                    item {
                        Text(
                            text     = lbl,
                            fontSize = 10.sp,
                            color    = MutedColor,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.6.sp,
                            modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
                        )
                    }
                    items(moments) { moment ->
                        MomentCard(vm = vm, moment = moment)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        FleurButton("+ Добавить запись", onClick = onAddMoment)
    }
}

// ─────────────────────────────────────────────────────
//  BOTTOM PANEL — DAY DETAIL
// ─────────────────────────────────────────────────────
@Composable
fun DayPanelContent(
    vm:          AppViewModel,
    date:        String,
    today:       String,
    onAddMoment: () -> Unit,
    onBack:      () -> Unit,
) {
    val moments  = remember(vm.moments.size, date) { vm.getMomentsForDate(date) }
    val isToday  = date == today
    val d        = java.time.LocalDate.parse(date)
    val dayLabel = "${d.dayOfMonth} ${MONTHS_GEN_RU[d.monthValue - 1]}"
    val cntLabel = if (moments.isEmpty()) "нет записей" else pluralEntries(moments.size)

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp)
            .padding(top = 18.dp, bottom = 14.dp)
    ) {
        // Header row
        Row(
            Modifier.fillMaxWidth().padding(bottom = 12.dp),
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(dayLabel, fontSize = 19.sp, color = TextColor)
                Text("— $cntLabel", fontSize = 13.sp, color = MutedColor)
            }
            Text(
                text     = "← назад",
                fontSize = 12.sp,
                color    = MutedColor,
                modifier = Modifier.clickable(onClick = onBack),
            )
        }

        if (moments.isEmpty()) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("🌱", fontSize = 28.sp)
                    Text("В этот день нет записей", fontSize = 13.sp, color = MutedColor)
                }
            }
        } else {
            LazyColumn(
                modifier            = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                items(moments) { moment ->
                    MomentCard(vm = vm, moment = moment)
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        FleurButton(
            text    = if (isToday) "+ Добавить запись" else "Только текущий день",
            enabled = isToday,
            onClick = onAddMoment,
        )
    }
}

// ─────────────────────────────────────────────────────
//  MOMENT CARD  (adaptive — shows only filled fields)
// ─────────────────────────────────────────────────────
@Composable
fun MomentCard(vm: AppViewModel, moment: Moment) {
    val act = vm.getActivity(moment.activityId)
    val col = moodColor(moment.moodScore)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(10.dp),
        color    = BgColor,
    ) {
        Column(
            Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            // Row 1: time | activity badge | mood bubble
            Row(
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text     = moment.time,
                    fontSize = 11.sp,
                    color    = MutedColor,
                    modifier = Modifier.widthIn(min = 34.dp),
                )

                // Activity badge
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(act.color)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(act.icon, fontSize = 13.sp)
                    Text(act.name, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }

                Spacer(Modifier.weight(1f))

                // Mood bubble
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(col),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text      = moment.moodScore.toInt().toString(),
                        fontSize  = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color     = Color.White,
                    )
                }
            }

            // Events (if any)
            if (moment.events.isNotEmpty()) {
                Row(
                    modifier            = Modifier.padding(start = 42.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    moment.events.forEach { ev ->
                        val evBg   = if (ev.isPositive) Color(0xFFD4EACC) else Color(0xFFF0D4CC)
                        val evText = if (ev.isPositive) Color(0xFF4A7A44) else Color(0xFF8A3A2C)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(evBg)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text     = if (ev.isPositive) "↑" else "↓",
                                fontSize = 10.sp,
                                color    = evText,
                            )
                            Text(
                                text     = ev.text,
                                fontSize = 10.sp,
                                color    = evText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Note preview (if any)
            if (moment.note.isNotBlank()) {
                Text(
                    text      = "📝 ${moment.note}",
                    fontSize  = 11.sp,
                    color     = MutedColor,
                    fontStyle = FontStyle.Italic,
                    maxLines  = 1,
                    overflow  = TextOverflow.Ellipsis,
                    modifier  = Modifier.padding(start = 42.dp),
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────
//  SHARED: PRIMARY BUTTON
// ─────────────────────────────────────────────────────
@Composable
fun FleurButton(text: String, onClick: () -> Unit, enabled: Boolean = true) {
    Button(
        onClick  = onClick,
        enabled  = enabled,
        modifier = Modifier.fillMaxWidth().height(46.dp),
        shape    = RoundedCornerShape(12.dp),
        colors   = ButtonDefaults.buttonColors(
            containerColor         = TextColor,
            contentColor           = Color.White,
            disabledContainerColor = TextColor.copy(alpha = .25f),
            disabledContentColor   = Color.White.copy(alpha = .6f),
        ),
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
    ) {
        Text(text, fontSize = 14.sp, fontWeight = FontWeight.Normal, letterSpacing = 0.3.sp)
    }
}