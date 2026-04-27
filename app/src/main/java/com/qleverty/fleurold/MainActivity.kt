package com.qleverty.fleurold

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ─────────────────────────────────────────────────────
//  NAVIGATION ENUMS
// ─────────────────────────────────────────────────────
enum class FleurTab    { DIARY, STATS }
enum class FleurScreen { CALENDAR, NEW_MOMENT }

// ─────────────────────────────────────────────────────
//  ACTIVITY
// ─────────────────────────────────────────────────────
class MainActivity : ComponentActivity() {

    private val vm: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FleurTheme {
                FleurApp(vm)
            }
        }
    }
}

// ─────────────────────────────────────────────────────
//  THEME
// ─────────────────────────────────────────────────────
@Composable
fun FleurTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            background      = BgColor,
            surface         = Color.White,
            primary         = AccentColor,
            onPrimary       = Color.White,
            onBackground    = TextColor,
            onSurface       = TextColor,
            outline         = BorderColor,
            surfaceVariant  = SurfaceColor,
        ),
        content = content
    )
}

// ─────────────────────────────────────────────────────
//  ROOT COMPOSABLE
// ─────────────────────────────────────────────────────
val TAB_H    = 62.dp
val PANEL_H  = 296.dp

@Composable
fun FleurApp(vm: AppViewModel) {
    var tab    by remember { mutableStateOf(FleurTab.DIARY) }
    var screen by remember { mutableStateOf(FleurScreen.CALENDAR) }

    Box(
        Modifier
            .fillMaxSize()
            .background(BgColor)
    ) {
        // ── Screens ──
        when (tab) {
            FleurTab.DIARY -> when (screen) {
                FleurScreen.CALENDAR ->
                    CalendarScreen(
                        vm          = vm,
                        onAddMoment = { screen = FleurScreen.NEW_MOMENT },
                    )
                FleurScreen.NEW_MOMENT ->
                    NewMomentScreen(
                        vm     = vm,
                        onBack = { screen = FleurScreen.CALENDAR },
                    )
            }
            FleurTab.STATS -> StatsScreen()
        }

        // ── Tab bar (always visible except NewMoment) ──
        if (screen == FleurScreen.CALENDAR) {
            FleurTabBar(
                current  = tab,
                onDiary  = { tab = FleurTab.DIARY },
                onStats  = { tab = FleurTab.STATS },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

// ─────────────────────────────────────────────────────
//  TAB BAR
// ─────────────────────────────────────────────────────
@Composable
fun FleurTabBar(
    current:  FleurTab,
    onDiary:  () -> Unit,
    onStats:  () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier        = modifier.fillMaxWidth(),
        color           = Color.White,
        shadowElevation = 12.dp,
        tonalElevation  = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(TAB_H)
                .navigationBarsPadding(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            TabBtn(icon = "🗓", label = "Дневник",   selected = current == FleurTab.DIARY,  onClick = onDiary)
            TabBtn(icon = "📊", label = "Аналитика", selected = current == FleurTab.STATS,  onClick = onStats)
            TabBtn(icon = "⚙️", label = "Настройки", selected = false,                      onClick = {}, enabled = false)
        }
    }
}

@Composable
private fun RowScope.TabBtn(
    icon:     String,
    label:    String,
    selected: Boolean,
    onClick:  () -> Unit,
    enabled:  Boolean = true,
) {
    val tint = when {
        !enabled -> MutedColor.copy(alpha = .35f)
        selected -> AccentColor
        else     -> MutedColor
    }
    TextButton(
        onClick  = onClick,
        enabled  = enabled,
        modifier = Modifier.weight(1f).fillMaxHeight(),
        colors   = ButtonDefaults.textButtonColors(contentColor = tint),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(icon,  fontSize = 20.sp, lineHeight = 24.sp)
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Medium)
        }
    }
}

// ─────────────────────────────────────────────────────
//  STATS PLACEHOLDER
// ─────────────────────────────────────────────────────
@Composable
fun StatsScreen() {
    Box(
        modifier        = Modifier
            .fillMaxSize()
            .background(BgColor)
            .padding(bottom = TAB_H),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(40.dp),
        ) {
            Text("📊", fontSize = 48.sp)
            Text(
                text     = "Аналитика",
                fontSize = 28.sp,
                color    = TextColor,
                fontWeight = FontWeight.Light,
            )
            Text(
                text      = "Здесь будет полный анализ вашего настроения,\n" +
                            "активностей и событий по времени.\n" +
                            "Появится после накопления первых данных.",
                fontSize  = 14.sp,
                color     = MutedColor,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
            )
        }
    }
}