package com.keagan.plandemic.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun PlannerScreen(
    onBack: () -> Unit,
    onAddForDay: (Long) -> Unit
) {
    val context = LocalContext.current
    val vm: TasksViewModel = viewModel(factory = TasksViewModel.factory(context))
    val tasks by vm.tasks.collectAsState()
    val subjects by vm.subjects.collectAsState()

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val bg = if (isDark)
        Brush.linearGradient(listOf(Color(0xFF1C1B2E), Color(0xFF0F1C2E)))
    else
        Brush.linearGradient(listOf(Color(0xFFFFD6E7), Color(0xFFD7E8FF)))

    val todayStart = remember { startOfDayMillis(System.currentTimeMillis()) }
    var weekOffset by remember { mutableStateOf(0) }
    val weekStart = todayStart + weekOffset * MILLIS_PER_WEEK
    val days = remember(weekStart) { (0..6).map { weekStart + it * MILLIS_PER_DAY } }
    var selectedDay by remember(weekStart) { mutableStateOf(if (weekOffset == 0) todayStart else weekStart) }

    // subject filter (null = All)
    var selectedSubject by remember { mutableStateOf<String?>(null) }

    val dayStart = selectedDay
    val dayEnd = dayStart + MILLIS_PER_DAY - 1
    val dayTasksRaw = tasks.filter { it.dueDate != null && it.dueDate in dayStart..dayEnd }
    val dayTasks = dayTasksRaw.filter { selectedSubject.isNullOrBlank() || it.subject.equals(selectedSubject, true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .padding(20.dp)
    ) {
        TextButton(onClick = onBack, modifier = Modifier.align(Alignment.TopStart)) { Text("‹ Back") }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.95f)
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.94f))
                .padding(22.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Planner",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(onClick = { weekOffset -= 1; selectedDay = weekStart - MILLIS_PER_WEEK }, shape = RoundedCornerShape(14.dp)) { Text("Previous") }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(onClick = { weekOffset = 0; selectedDay = todayStart }, shape = RoundedCornerShape(14.dp)) { Text("Today") }
                Spacer(Modifier.width(8.dp))
                OutlinedButton(onClick = { weekOffset += 1; selectedDay = weekStart + MILLIS_PER_WEEK }, shape = RoundedCornerShape(14.dp)) { Text("Next") }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = weekLabel(weekStart),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            Spacer(Modifier.height(12.dp))

            // subject filter row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                FilterChip(
                    selected = selectedSubject == null,
                    onClick = { selectedSubject = null },
                    label = { Text("All") },
                    shape = RoundedCornerShape(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                subjects.forEach { s ->
                    FilterChip(
                        selected = selectedSubject.equals(s, true),
                        onClick = { selectedSubject = s },
                        label = { Text(s) },
                        shape = RoundedCornerShape(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                days.forEach { d ->
                    DayChip(millis = d, selected = d == selectedDay, onClick = { selectedDay = d })
                }
            }

            Spacer(Modifier.height(16.dp))
            Divider()
            Spacer(Modifier.height(12.dp))

            Text(text = formatFullDate(dayStart), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { onAddForDay(dayStart) }, shape = RoundedCornerShape(14.dp)) { Text("Add task for this day") }
            Spacer(Modifier.height(12.dp))

            if (dayTasks.isEmpty()) {
                Text("No tasks due on this day.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    dayTasks.forEach { t ->
                        PlannerTaskCard(title = t.title, priority = t.priority, subject = t.subject)
                    }
                }
            }
        }
    }
}

@Composable
private fun DayChip(millis: Long, selected: Boolean, onClick: () -> Unit) {
    val dayName = SimpleDateFormat("EEE", Locale.getDefault()).format(Date(millis))
    val dayNum = SimpleDateFormat("d", Locale.getDefault()).format(Date(millis))
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(dayName)
                Text(dayNum, style = MaterialTheme.typography.labelSmall)
            }
        },
        shape = RoundedCornerShape(18.dp)
    )
}

@Composable
private fun PlannerTaskCard(title: String, priority: Int, subject: String?) {
    val priText = when (priority) { 2 -> "High"; 1 -> "Medium"; else -> "Low" }
    Surface(tonalElevation = 2.dp, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge)
                Row {
                    subject?.takeIf { it.isNotBlank() }?.let {
                        AssistChip(onClick = {}, label = { Text(it) }); Spacer(Modifier.width(6.dp))
                    }
                    AssistChip(onClick = {}, label = { Text(priText) })
                }
            }
        }
    }
}

/* helpers */
private const val MILLIS_PER_DAY = 24L * 60 * 60 * 1000
private const val MILLIS_PER_WEEK = 7L * MILLIS_PER_DAY

private fun startOfDayMillis(millis: Long): Long {
    val cal = Calendar.getInstance()
    cal.timeInMillis = millis
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}
private fun weekLabel(weekStart: Long): String {
    val end = weekStart + MILLIS_PER_WEEK - 1
    val fmt = SimpleDateFormat("d MMM", Locale.getDefault())
    val fmtYear = SimpleDateFormat("yyyy", Locale.getDefault())
    return "${fmt.format(Date(weekStart))} – ${fmt.format(Date(end))} ${fmtYear.format(Date(end))}"
}
private fun formatFullDate(millis: Long): String {
    val sdf = SimpleDateFormat("EEEE, d MMM yyyy", Locale.getDefault())
    return sdf.format(Date(millis))
}
