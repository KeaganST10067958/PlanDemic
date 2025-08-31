package com.keagan.plandemic.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.keagan.plandemic.data.TaskRepository
import com.keagan.plandemic.util.ExportUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen(
    darkMode: Boolean,
    notifications: Boolean,
    onBack: () -> Unit,
    onToggleDark: (Boolean) -> Unit,
    onToggleNotifications: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val bg = if (isDark)
        Brush.linearGradient(listOf(Color(0xFF1C1B2E), Color(0xFF0F1C2E)))
    else
        Brush.linearGradient(listOf(Color(0xFFFFD6E7), Color(0xFFD7E8FF)))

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
            Text("Settings", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
            Spacer(Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Dark Mode", style = MaterialTheme.typography.bodyLarge)
                    Text("Use a darker theme to reduce eye strain.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                }
                Switch(checked = darkMode, onCheckedChange = onToggleDark)
            }

            Spacer(Modifier.height(12.dp))
            Divider()
            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Notifications", style = MaterialTheme.typography.bodyLarge)
                    Text("Remind me about tasks (7pm before & 9am on the day).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                }
                Switch(checked = notifications, onCheckedChange = onToggleNotifications)
            }

            Spacer(Modifier.height(12.dp))
            Divider()
            Spacer(Modifier.height(12.dp))

            Text("Data", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
            Spacer(Modifier.height(8.dp))

            // CSV
            Button(
                onClick = {
                    scope.launch {
                        val repo = TaskRepository.get(context)
                        val allTasks = withContext(Dispatchers.IO) { repo.observe().first() }
                        withContext(Dispatchers.IO) {
                            ExportUtils.exportToCsv(context, allTasks)
                        }
                    }
                },
                shape = RoundedCornerShape(18.dp)
            ) { Text("Export Tasks to CSV") }

            Spacer(Modifier.height(8.dp))

            // PDF
            Button(
                onClick = {
                    scope.launch {
                        val repo = TaskRepository.get(context)
                        val allTasks = withContext(Dispatchers.IO) { repo.observe().first() }
                        withContext(Dispatchers.IO) {
                            ExportUtils.exportToPdf(context, allTasks)
                        }
                    }
                },
                shape = RoundedCornerShape(18.dp)
            ) { Text("Export Tasks to PDF") }

            Spacer(Modifier.height(8.dp))
            Text(
                "Files are saved to your Downloads folder.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}
