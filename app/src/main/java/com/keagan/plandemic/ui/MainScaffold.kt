@file:Suppress("UnusedMaterialScaffoldPaddingParameter")

package com.keagan.plandemic.ui

import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.NoteAlt
import androidx.compose.material.icons.outlined.Person
import androidx.compose.runtime.*

enum class MainTab { Dashboard, Todo, Calendar, Notes, Me }

@Composable
fun MainScaffold(
    navigateToSettings: () -> Unit = {},
    openPlannerAddForDay: (Long) -> Unit = {}
) {
    var tab by remember { mutableStateOf(MainTab.Dashboard) }

    GradientBackground {
        Scaffold(
            backgroundColor = androidx.compose.ui.graphics.Color.Transparent,
            bottomBar = {
                PastelBottomBar(
                    selectedIndex = tab.ordinal,
                    onSelect = { tab = MainTab.values()[it] },
                    items = listOf(
                        ImageVectorWrapper(Icons.Outlined.Home) to "Dashboard",
                        ImageVectorWrapper(Icons.Outlined.CheckCircle) to "To-Do",
                        ImageVectorWrapper(Icons.Outlined.CalendarMonth) to "Calendar",
                        ImageVectorWrapper(Icons.Outlined.NoteAlt) to "Notes",
                        ImageVectorWrapper(Icons.Outlined.Person) to "Me"
                    )
                )
            }
        ) { _ ->
            when (tab) {
                MainTab.Dashboard -> DashboardScreen(
                    todayTasks = 4,
                    focusMinutes = 0,
                    streakDays = 3,
                    onOpenTodo = { tab = MainTab.Todo },
                    onOpenSchedule = { tab = MainTab.Calendar },
                    onOpenNotes = { tab = MainTab.Notes }
                )
                MainTab.Todo -> TasksScreen(
                    onBack = { tab = MainTab.Dashboard },
                    prefillDueDate = null,
                    onConsumedPrefill = {}
                )
                MainTab.Calendar -> PlannerScreen(
                    onBack = { tab = MainTab.Dashboard },
                    onAddForDay = { day -> openPlannerAddForDay(day) }
                )
                MainTab.Notes -> Text("Notes screen coming soon ✍️")
                MainTab.Me -> Text("Profile screen coming soon. Open Settings from Dashboard for now.")
            }
        }
    }
}
