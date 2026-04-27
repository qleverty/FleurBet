package com.qleverty.fleurold

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalTime
import java.time.format.DateTimeFormatter

// ─────────────────────────────────────────────────────
//  SCREEN STATES
// ─────────────────────────────────────────────────────
private enum class NMView { FORM, NEW_ACTIVITY }

// ─────────────────────────────────────────────────────
//  NEW MOMENT  (top-level screen)
// ─────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewMomentScreen(
    vm:     AppViewModel,
    onBack: () -> Unit,
) {
    var view by remember { mutableStateOf(NMView.FORM) }

    // Form state
    var moodScore       by remember { mutableFloatStateOf(7f) }
    var selectedAct     by remember { mutableStateOf<Activity?>(null) }
    var showActPicker   by remember { mutableStateOf(false) }
    var events          by remember { mutableStateOf(listOf<DraftEvent>()) }
    var noteText        by remember { mutableStateOf("") }

    val now = remember {
        LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
    }

    when (view) {
        NMView.FORM -> {
            Surface(
                Modifier.fillMaxSize(),
                color = Color.White,
            ) {
                Column(Modifier.fillMaxSize().imePadding()) {

                    // ── Header ──
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text     = "←",
                            fontSize = 22.sp,
                            color    = MutedColor,
                            modifier = Modifier.clickable(onClick = onBack),
                        )
                        Text("Новая запись", fontSize = 18.sp, color = TextColor)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = BgColor,
                        ) {
                            Text(
                                text     = now,
                                fontSize = 12.sp,
                                color    = MutedColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }

                    // ── Body (scrollable) ──
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(24.dp),
                    ) {

                        // MOOD
                        SectionBlock(label = "Настроение", required = true) {
                            MoodSelector(
                                score    = moodScore,
                                onChange = { moodScore = it },
                            )
                        }

                        // ACTIVITY
                        SectionBlock(label = "Активность", required = true) {
                            ActivityPromptButton(
                                selected = selectedAct,
                                onClick  = { showActPicker = true },
                            )
                        }

                        // EVENTS
                        SectionBlock(label = "События", required = false) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                events.forEach { ev ->
                                    EventRow(
                                        ev       = ev,
                                        onChange = { updated ->
                                            events = events.map { if (it.id == ev.id) updated else it }
                                        },
                                        onDelete = {
                                            events = events.filter { it.id != ev.id }
                                        },
                                    )
                                }
                                AddEventButton {
                                    events = events + DraftEvent()
                                }
                            }
                        }

                        // NOTE
                        SectionBlock(label = "Заметка", required = false) {
                            OutlinedTextField(
                                value         = noteText,
                                onValueChange = { noteText = it },
                                modifier      = Modifier.fillMaxWidth().defaultMinSize(minHeight = 80.dp),
                                placeholder   = { Text("Что-нибудь ещё на уме...", color = MutedColor, fontSize = 13.sp) },
                                shape         = RoundedCornerShape(12.dp),
                                colors        = OutlinedTextFieldDefaults.colors(
                                    unfocusedBorderColor = BorderColor,
                                    focusedBorderColor   = AccentColor,
                                    unfocusedContainerColor = BgColor,
                                    focusedContainerColor   = BgColor,
                                    cursorColor          = AccentColor,
                                ),
                                textStyle     = LocalTextStyle.current.copy(fontSize = 13.sp),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
                            )
                        }

                        Spacer(Modifier.height(8.dp))
                    }

                    // ── Footer ──
                    Surface(
                        modifier        = Modifier.fillMaxWidth(),
                        color           = Color.White,
                        shadowElevation = 4.dp,
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 20.dp, vertical = 14.dp)
                        ) {
                            FleurButton(
                                text    = "Сохранить запись",
                                enabled = selectedAct != null,
                                onClick = {
                                    vm.addMoment(
                                        moodScore  = moodScore,
                                        activityId = selectedAct!!.id,
                                        events     = events
                                            .filter { it.text.isNotBlank() }
                                            .map { MomentEvent(it.text, it.isPositive) },
                                        note       = noteText,
                                    )
                                    onBack()
                                },
                            )
                        }
                    }
                }
            }

            // ── Activity picker sheet ──
            if (showActPicker) {
                ActivityPickerSheet(
                    activities = vm.activities,
                    selected   = selectedAct,
                    onSelect   = { act ->
                        selectedAct = act
                        showActPicker = false
                    },
                    onCreateNew = {
                        showActPicker = false
                        view = NMView.NEW_ACTIVITY
                    },
                    onDismiss  = { showActPicker = false },
                )
            }
        }

        NMView.NEW_ACTIVITY -> {
            NewActivityScreen(
                onBack = { view = NMView.FORM },
                onSave = { name, icon, color ->
                    val act = vm.addActivity(name, icon, color)
                    selectedAct = act
                    view = NMView.FORM
                },
            )
        }
    }
}

// ─────────────────────────────────────────────────────
//  SECTION BLOCK
// ─────────────────────────────────────────────────────
@Composable
private fun SectionBlock(
    label:    String,
    required: Boolean,
    content:  @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text          = label.uppercase(),
                fontSize      = 10.sp,
                fontWeight    = FontWeight.Medium,
                letterSpacing = 0.8.sp,
                color         = MutedColor,
            )
            if (required) {
                Text("*", fontSize = 10.sp, color = AccentColor)
            } else {
                Text("— опционально", fontSize = 9.sp, color = MutedColor)
            }
        }
        content()
    }
}

// ─────────────────────────────────────────────────────
//  MOOD SELECTOR
// ─────────────────────────────────────────────────────
@Composable
private fun MoodSelector(score: Float, onChange: (Float) -> Unit) {
    val intScore = score.toInt().coerceIn(1, 10)
    val col      = moodColor(score)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Big number + adj buttons
        Row(
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            AdjButton("−") { onChange((intScore - 1).coerceAtLeast(1).toFloat()) }

            Text(
                text      = intScore.toString(),
                fontSize  = 76.sp,
                fontWeight = FontWeight.Light,
                color     = col,
                modifier  = Modifier.widthIn(min = 80.dp),
                textAlign = TextAlign.Center,
            )

            AdjButton("+") { onChange((intScore + 1).coerceAtMost(10).toFloat()) }
        }

        // Dot row
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            (1..10).forEach { i ->
                val isActive = i == intScore
                val dotCol   = moodColor(i.toFloat())
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .border(
                            2.dp,
                            if (isActive) dotCol else BorderColor,
                            CircleShape
                        )
                        .background(if (isActive) dotCol else Color.Transparent, CircleShape)
                        .clickable { onChange(i.toFloat()) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text     = i.toString(),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium,
                        color    = if (isActive) Color.White else MutedColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun AdjButton(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .border(1.5.dp, BorderColor, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, fontSize = 20.sp, color = TextColor)
    }
}

// ─────────────────────────────────────────────────────
//  ACTIVITY PROMPT BUTTON
// ─────────────────────────────────────────────────────
@Composable
private fun ActivityPromptButton(selected: Activity?, onClick: () -> Unit) {
    val bg = selected?.color ?: BgColor

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(
                2.dp,
                if (selected == null) BorderColor else Color.Transparent,
                RoundedCornerShape(12.dp)
            )
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text     = selected?.icon ?: "🎯",
            fontSize = 24.sp,
        )
        Column(Modifier.weight(1f)) {
            Text(
                text       = selected?.name ?: "Выбрать активность",
                fontSize   = 14.sp,
                color      = TextColor,
                fontWeight = FontWeight.Normal,
            )
            Text(
                text     = if (selected == null) "Что вы сейчас делаете?" else "Активность выбрана",
                fontSize = 11.sp,
                color    = MutedColor,
            )
        }
        Text("›", fontSize = 18.sp, color = MutedColor)
    }
}

// ─────────────────────────────────────────────────────
//  EVENTS
// ─────────────────────────────────────────────────────
data class DraftEvent(
    val id:         String   = java.util.UUID.randomUUID().toString(),
    val text:       String   = "",
    val isPositive: Boolean  = true,
)

@Composable
private fun EventRow(ev: DraftEvent, onChange: (DraftEvent) -> Unit, onDelete: () -> Unit) {
    val fr = remember { FocusRequester() }
    LaunchedEffect(ev.id) { fr.requestFocus() }

    Row(
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        // +/- toggle
        val toggleBg   = if (ev.isPositive) Color(0xFFD4EACC) else Color(0xFFF0D4CC)
        val toggleText = if (ev.isPositive) Color(0xFF3A7A34) else Color(0xFF8A3A2C)
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(toggleBg)
                .clickable { onChange(ev.copy(isPositive = !ev.isPositive)) },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text     = if (ev.isPositive) "↑" else "↓",
                fontSize = 16.sp,
                color    = toggleText,
                fontWeight = FontWeight.Medium,
            )
        }

        // Text input
        OutlinedTextField(
            value         = ev.text,
            onValueChange = { onChange(ev.copy(text = it)) },
            modifier      = Modifier.weight(1f).focusRequester(fr),
            placeholder   = { Text("Что произошло?", color = MutedColor, fontSize = 12.sp) },
            shape         = RoundedCornerShape(8.dp),
            singleLine    = true,
            colors        = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor    = BorderColor,
                focusedBorderColor      = AccentColor,
                unfocusedContainerColor = BgColor,
                focusedContainerColor   = BgColor,
                cursorColor             = AccentColor,
            ),
            textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
        )

        // Delete
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .clickable(onClick = onDelete),
            contentAlignment = Alignment.Center,
        ) {
            Text("×", fontSize = 18.sp, color = MutedColor)
        }
    }
}

@Composable
private fun AddEventButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .border(1.5.dp, BorderColor, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text("+ Добавить событие", fontSize = 12.sp, color = MutedColor)
    }
}

// ─────────────────────────────────────────────────────
//  ACTIVITY PICKER  (ModalBottomSheet)
// ─────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityPickerSheet(
    activities:  List<Activity>,
    selected:    Activity?,
    onSelect:    (Activity) -> Unit,
    onCreateNew: () -> Unit,
    onDismiss:   () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest   = onDismiss,
        sheetState         = sheetState,
        containerColor     = Color.White,
        dragHandle         = { BottomSheetDefaults.DragHandle(color = BorderColor) },
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            // Title
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically,
            ) {
                Text("Активность", fontSize = 20.sp, color = TextColor, fontWeight = FontWeight.Light)
                Text("×", fontSize = 22.sp, color = MutedColor, modifier = Modifier.clickable(onClick = onDismiss))
            }

            HorizontalDivider(color = BorderColor, thickness = 1.dp)

            // Grid of activities
            LazyVerticalGrid(
                columns             = GridCells.Fixed(2),
                modifier            = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp)
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement   = Arrangement.spacedBy(8.dp),
            ) {
                items(activities) { act ->
                    ActivityCard(
                        act      = act,
                        isSelected = act.id == selected?.id,
                        onClick  = { onSelect(act) },
                    )
                }
            }

            HorizontalDivider(color = BorderColor, thickness = 1.dp)

            // Create new button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.5.dp, BorderColor, RoundedCornerShape(12.dp))
                    .clickable(onClick = onCreateNew)
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text("+ Создать свою активность", fontSize = 13.sp, color = MutedColor)
            }
        }
    }
}

@Composable
private fun ActivityCard(act: Activity, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(
                2.dp,
                if (isSelected) TextColor.copy(alpha = .2f) else Color.Transparent,
                RoundedCornerShape(12.dp)
            )
            .background(act.color)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(act.icon, fontSize = 22.sp)
        Text(act.name, fontSize = 13.sp, color = TextColor, fontWeight = FontWeight.Normal)
    }
}

// ─────────────────────────────────────────────────────
//  NEW ACTIVITY SCREEN
// ─────────────────────────────────────────────────────
@Composable
fun NewActivityScreen(
    onBack: () -> Unit,
    onSave: (name: String, icon: String, color: Color) -> Unit,
) {
    var name         by remember { mutableStateOf("") }
    var selectedIcon  by remember { mutableStateOf(EmojiPalette.first()) }
    var selectedColor by remember { mutableStateOf(ActivityColorPalette.first()) }

    Surface(Modifier.fillMaxSize(), color = Color.White) {
        Column(Modifier.fillMaxSize().imePadding()) {

            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("←", fontSize = 20.sp, color = MutedColor)
                }
                Text("Новая активность", fontSize = 20.sp, color = TextColor, fontWeight = FontWeight.Light)
            }

            // Body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp),
            ) {

                // Preview
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    NaLabel("Предпросмотр")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(BgColor)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(selectedColor),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(selectedIcon, fontSize = 24.sp)
                        }
                        Column {
                            Text(name.ifBlank { "Название" }, fontSize = 15.sp, color = if (name.isBlank()) MutedColor else TextColor)
                            Text("Пользовательская активность", fontSize = 10.sp, color = MutedColor)
                        }
                    }
                }

                // Name
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    NaLabel("Название")
                    OutlinedTextField(
                        value         = name,
                        onValueChange = { name = it },
                        modifier      = Modifier.fillMaxWidth(),
                        placeholder   = { Text("Рисование, Прогулка, Чтение...", color = MutedColor, fontSize = 14.sp) },
                        shape         = RoundedCornerShape(10.dp),
                        singleLine    = true,
                        colors        = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor    = BorderColor,
                            focusedBorderColor      = AccentColor,
                            unfocusedContainerColor = BgColor,
                            focusedContainerColor   = BgColor,
                            cursorColor             = AccentColor,
                        ),
                        textStyle = LocalTextStyle.current.copy(fontSize = 15.sp),
                    )
                }

                // Emoji picker
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    NaLabel("Иконка")
                    LazyVerticalGrid(
                        columns             = GridCells.Fixed(6),
                        modifier            = Modifier.heightIn(max = 200.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement   = Arrangement.spacedBy(6.dp),
                    ) {
                        items(EmojiPalette) { em ->
                            Box(
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(9.dp))
                                    .border(
                                        2.dp,
                                        if (em == selectedIcon) AccentColor else Color.Transparent,
                                        RoundedCornerShape(9.dp)
                                    )
                                    .background(if (em == selectedIcon) SurfaceColor else BgColor)
                                    .clickable { selectedIcon = em },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(em, fontSize = 20.sp)
                            }
                        }
                    }
                }

                // Color picker
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    NaLabel("Цвет")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ActivityColorPalette.forEach { c ->
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .border(
                                        3.dp,
                                        if (c == selectedColor) TextColor else Color.Transparent,
                                        CircleShape
                                    )
                                    .background(c, CircleShape)
                                    .clickable { selectedColor = c },
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
            }

            // Footer
            Surface(Modifier.fillMaxWidth(), color = Color.White, shadowElevation = 4.dp) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    FleurButton(
                        text    = "Создать активность",
                        enabled = name.isNotBlank(),
                        onClick = { onSave(name.trim(), selectedIcon, selectedColor) },
                    )
                }
            }
        }
    }
}

@Composable
private fun NaLabel(text: String) {
    Text(
        text          = text.uppercase(),
        fontSize      = 10.sp,
        fontWeight    = FontWeight.Medium,
        letterSpacing = 0.8.sp,
        color         = MutedColor,
    )
}