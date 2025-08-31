package com.keagan.plandemic.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment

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
    var selectedTab by remember { mutableStateOf(DashTab.Todo) }
    var pomodoroRunning by remember { mutableStateOf(false) }
    var pomodoroTime by remember { mutableIntStateOf(25) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Summary cards row
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SummaryCard("Today", "$todayTasks tasks", Modifier.weight(1f))
            SummaryCard("Focus", "$focusMinutes min", Modifier.weight(1f))
            SummaryCard("Streak", "$streakDays days", Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tabs
        TabRow(
            selectedTabIndex = selectedTab.ordinal,
            modifier = Modifier.fillMaxWidth()
        ) {
            Tab(selected = selectedTab == DashTab.Todo, onClick = {
                selectedTab = DashTab.Todo
                onOpenTodo()
            }) { Text("To-Do") }

            Tab(selected = selectedTab == DashTab.Schedule, onClick = {
                selectedTab = DashTab.Schedule
                onOpenSchedule()
            }) { Text("Schedule") }

            Tab(selected = selectedTab == DashTab.Pomodoro, onClick = {
                selectedTab = DashTab.Pomodoro
            }) { Text("Pomodoro") }

            Tab(selected = selectedTab == DashTab.Notes, onClick = {
                selectedTab = DashTab.Notes
                onOpenNotes()
            }) { Text("Notes") }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tab content
        when (selectedTab) {
            DashTab.Todo -> Text("To-Do preview here…")
            DashTab.Schedule -> Text("Schedule preview here…")
            DashTab.Pomodoro -> {
                PomodoroTimer(
                    time = pomodoroTime,
                    running = pomodoroRunning,
                    onStartStop = { pomodoroRunning = !pomodoroRunning },
                    onReset = { pomodoroTime = 25 }
                )
            }
            DashTab.Notes -> Text("Notes preview here…")
        }
    }
}

@Composable
fun SummaryCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.padding(4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary)
    ) {
        Column(Modifier.padding(8.dp)) {
            Text(text = title, style = MaterialTheme.typography.labelMedium)
            Text(text = value, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
fun PomodoroTimer(time: Int, running: Boolean, onStartStop: () -> Unit, onReset: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("$time:00", style = MaterialTheme.typography.displaySmall)
        Row {
            Button(onClick = onStartStop) { Text(if (running) "Pause" else "Start") }
            Spacer(Modifier.width(8.dp))
            Button(onClick = onReset) { Text("Reset") }
        }
    }
}
