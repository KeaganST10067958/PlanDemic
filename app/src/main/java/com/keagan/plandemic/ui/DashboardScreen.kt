package com.keagan.plandemic.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

enum class DashTab { Todo, Schedule, Pomodoro, Notes }

@Composable
fun DashboardScreen(
    todayTasks: Int,
    focusMinutes: Int,
    streakDays: Int,
    onOpenTodo: () -> Unit,
    onOpenSchedule: () -> Unit,
    onOpenNotes: () -> Unit
) {
    var tab by remember { mutableStateOf(DashTab.Todo) }

    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 18.dp, start = 18.dp, end = 18.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            /* Header */
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Hi, Keagan 👋", fontSize = 14.sp, color = Subtle)
                    Spacer(Modifier.height(2.dp))
                    Text("Plan-demic", fontSize = 26.sp, color = Pink, fontWeight = FontWeight.ExtraBold)
                }
                Surface(shape = CircleShape, color = Blue, tonalElevation = 0.dp, shadowElevation = 8.dp) {
                    Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                        Text("KS", fontWeight = FontWeight.Bold, color = TextDark, fontSize = 12.sp)
                    }
                }
            }

            /* Stat pills */
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatPill("Today", "$todayTasks tasks", modifier = Modifier.weight(1f), color = Pink)
                StatPill("Focus", "$focusMinutes min", modifier = Modifier.weight(1f), color = Mint)
                StatPill("Streak", "$streakDays days", modifier = Modifier.weight(1f), color = Lav)
            }

            /* Tabs */
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                SegmentedTabs(
                    items = listOf(
                        SegmentedItem("todo", "To-Do"),
                        SegmentedItem("schedule", "Schedule"),
                        SegmentedItem("pomodoro", "Pomodoro"),
                        SegmentedItem("notes", "Notes")
                    ),
                    selectedId = when (tab) {
                        DashTab.Todo -> "todo"
                        DashTab.Schedule -> "schedule"
                        DashTab.Pomodoro -> "pomodoro"
                        DashTab.Notes -> "notes"
                    },
                    onSelect = {
                        tab = when (it) {
                            "todo" -> DashTab.Todo
                            "schedule" -> DashTab.Schedule
                            "pomodoro" -> DashTab.Pomodoro
                            else -> DashTab.Notes
                        }
                        when (tab) {
                            DashTab.Todo -> onOpenTodo()
                            DashTab.Schedule -> onOpenSchedule()
                            DashTab.Notes -> onOpenNotes()
                            else -> {}
                        }
                    }
                )
            }

            /* Main card area */
            when (tab) {
                DashTab.Todo -> TodoPreviewCard()
                DashTab.Schedule -> SchedulePreviewCard()
                DashTab.Pomodoro -> PomodoroCard()
                DashTab.Notes -> NotesPreviewCard()
            }

            if (tab == DashTab.Notes) StickyNotesBoard()
        }
    }
}

/* -------------------- To-Do preview -------------------- */

private data class TodoRow(val title: String, val subtitle: String, val tag: String)

@Composable
private fun TodoPreviewCard() {
    SoftCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("To-Do", fontWeight = FontWeight.Bold, color = TextDark, fontSize = 16.sp)
            Spacer(Modifier.weight(1f))
            AssistChip(
                onClick = {},
                label = { Text("+ Quick add") },
                colors = AssistChipDefaults.assistChipColors(
                    labelColor = TextDark, containerColor = Color(0xFFF5F6FA)
                )
            )
        }
        Spacer(Modifier.height(12.dp))
        HorizontalDivider(thickness = 1.dp, color = Color(0x11000000))
        Spacer(Modifier.height(12.dp))

        val demo = listOf(
            TodoRow("Revise Chemistry Ch. 4", "30 mins • Flashcards", "Study"),
            TodoRow("Write ENG essay outline", "Due today 8pm", "Writing")
        )
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { demo.forEach { TodoItem(it) } }
    }
}

@Composable
private fun TodoItem(row: TodoRow) {
    Surface(shape = RoundedCornerShape(16.dp), color = SoftWhite, tonalElevation = 0.dp, shadowElevation = 4.dp) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(Modifier.size(20.dp), shape = CircleShape, color = Color(0xFFEFEFF5)) {}
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(row.title, fontWeight = FontWeight.SemiBold, color = TextDark, fontSize = 15.sp)
                Spacer(Modifier.height(2.dp))
                Text(row.subtitle, fontSize = 12.sp, color = Subtle)
            }
            Spacer(Modifier.width(8.dp))
            TagChip(row.tag, tint = Mint)
        }
    }
}

/* -------------------- Schedule preview -------------------- */

private data class ScheduleRow(val time: String, val title: String)

@Composable
private fun SchedulePreviewCard() {
    SoftCard(Modifier.fillMaxWidth()) {
        Text("Today", fontWeight = FontWeight.Bold, color = TextDark, fontSize = 16.sp)
        Spacer(Modifier.height(12.dp))

        val items = listOf(
            ScheduleRow("09:00", "CS Lecture"),
            ScheduleRow("12:30", "Study: Math Past Paper"),
            ScheduleRow("15:00", "Group project sync"),
            ScheduleRow("18:00", "Gym"),
            ScheduleRow("20:00", "Revise Chem")
        )
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { items.forEach { ScheduleItem(it) } }
    }
}

@Composable
private fun ScheduleItem(row: ScheduleRow) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF7F8FC))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(shape = RoundedCornerShape(8.dp), color = Blue) {
            Text(row.time, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), fontSize = 12.sp, color = TextDark)
        }
        Spacer(Modifier.width(10.dp))
        Text(row.title, color = TextDark, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.weight(1f))
        Icon(Icons.Outlined.Schedule, contentDescription = null, tint = Color(0x44000000))
    }
}

/* -------------------- Pomodoro -------------------- */

@Composable
private fun PomodoroCard() {
    var mode by remember { mutableStateOf("Pomodoro") }
    var running by remember { mutableStateOf(false) }
    var secondsLeft by remember { mutableIntStateOf(25 * 60) }

    LaunchedEffect(running, mode) {
        if (!running) secondsLeft = when (mode) {
            "Pomodoro" -> 25 * 60
            "Short" -> 5 * 60
            else -> 15 * 60
        }
        while (running && secondsLeft > 0) { delay(1000); secondsLeft-- }
        if (secondsLeft == 0) running = false
    }

    SoftCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            SegmentedTabs(
                items = listOf(
                    SegmentedItem("Pomodoro", "Pomodoro"),
                    SegmentedItem("Short", "Short"),
                    SegmentedItem("Long", "Long")
                ),
                selectedId = mode,
                onSelect = { mode = it }
            )
        }
        Spacer(Modifier.height(16.dp))

        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            PomodoroRing(progress = secondsLeft / secondsFor(mode).toFloat(), size = 210.dp)
            Text(formatSeconds(secondsLeft), fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
        }

        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = { running = !running }, colors = ButtonDefaults.buttonColors(containerColor = Pink)) {
                Text(if (running) "Pause" else "Start", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.width(16.dp))
            Text("Reset", color = Subtle)
        }
    }
}

private fun secondsFor(mode: String) = when (mode) {
    "Pomodoro" -> 25 * 60
    "Short" -> 5 * 60
    else -> 15 * 60
}

private fun formatSeconds(total: Int): String {
    val m = (total / 60).toString().padStart(2, '0')
    val s = (total % 60).toString().padStart(2, '0')
    return "$m:$s"
}

@Composable
private fun PomodoroRing(progress: Float, size: Dp) {
    Box(Modifier.size(size).padding(8.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            progress = { 1f },
            trackColor = Color(0x11000000),
            color = Color(0x11000000),
            strokeCap = StrokeCap.Round,
            strokeWidth = 18.dp
        )
        CircularProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            color = Pink,
            trackColor = Color.Transparent,
            strokeCap = StrokeCap.Round,
            strokeWidth = 18.dp,
            modifier = Modifier.matchParentSize()
        )
    }
}

/* -------------------- Notes preview & sticky board -------------------- */

private data class Sticky(val title: String, val body: String, val color: Color, val pinned: Boolean)

@Composable
private fun NotesPreviewCard() {
    SoftCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Notes", fontWeight = FontWeight.Bold, color = TextDark, fontSize = 16.sp)
            Spacer(Modifier.weight(1f))
            IconButton(onClick = {}) { Icon(Icons.Outlined.MoreVert, contentDescription = null, tint = Color(0x66000000)) }
        }
        Spacer(Modifier.height(10.dp))
        val notes = listOf(
            Sticky("Exam dates", "• 12 Sep – CS\n• 18 Sep – Math", Mint, true),
            Sticky("Groceries", "Highlighters (pastel), sticky tabs, snacks", Lav, false)
        )
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { notes.forEach { StickyNote(it) } }
    }
}

@Composable
private fun StickyNote(sticky: Sticky) {
    Surface(shape = RoundedCornerShape(16.dp), color = sticky.color, tonalElevation = 0.dp, shadowElevation = 2.dp) {
        Column(Modifier.padding(12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(sticky.title, fontWeight = FontWeight.SemiBold, color = TextDark)
                Spacer(Modifier.weight(1f))
                if (sticky.pinned) Icon(Icons.Outlined.PushPin, contentDescription = null, tint = Color(0x66000000))
            }
            Spacer(Modifier.height(6.dp))
            Text(sticky.body, color = Color(0xCC000000), fontSize = 13.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun StickyNotesBoard() {
    SoftCard(Modifier.fillMaxWidth()) {
        Text("Sticky Notes", fontWeight = FontWeight.Bold, color = TextDark, fontSize = 16.sp)
        Spacer(Modifier.height(12.dp))
        val notes = listOf(
            Sticky("Exam dates", "• 12 Sep – CS\n• 18 Sep – Math", Mint, true),
            Sticky("Buy highlighters", "Pastel only :)", Lav, false)
        )
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { notes.forEach { StickyNote(it) } }
    }
}
