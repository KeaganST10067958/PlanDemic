package com.keagan.plandemic.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.PermissionChecker

/**
 * Requests POST_NOTIFICATIONS on Android 13+ when [shouldRequest] is true.
 * Shows a one-time rationale dialog before the system sheet.
 */
@Composable
fun NotificationsPermissionGate(
    shouldRequest: Boolean
) {
    if (!shouldRequest) return
    if (Build.VERSION.SDK_INT < 33) return

    val context = LocalContext.current

    // already granted?
    val granted = remember(shouldRequest) {
        ContextCompat.checkSelfPermission(
            context, Manifest.permission.POST_NOTIFICATIONS
        ) == PermissionChecker.PERMISSION_GRANTED
    }
    if (granted) return

    var showDialog by remember { mutableStateOf(true) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { /* user decided; we won't loop */ }
    )

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Allow notifications?") },
            text = { Text("Plan-demic can remind you about tasks on their due date. You can change this later in Settings.") },
            confirmButton = {
                TextButton(onClick = {
                    showDialog = false
                    launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }) { Text("Allow") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Not now") }
            }
        )
    }
}
