@file:Suppress("UnusedMaterialScaffoldPaddingParameter")

package com.keagan.plandemic.ui

import androidx.compose.material.BottomNavigation
import androidx.compose.material.BottomNavigationItem
import androidx.compose.material.Icon
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.NoteAlt
import androidx.compose.material.icons.outlined.Person
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

enum class MainTab { Dashboard, Todo, Calendar, Notes, Me }

@Composable
fun MainScaffold(
    navigateToSettings: () -> Unit = {},
    openPlannerAddForDay: (Long) -> Unit = {}
) {
    var tab by remember { mutableStateOf(MainTab.Dashboard) }

    Scaffold(
        bottomBar = {
            BottomNavigation {
                BottomNavigationItem(
                    selected = tab == MainTab.Dashboard,
                    onClick = { tab = MainTab.Dashboard },
                    icon = { Icon(Icons.Outlined.Home, contentDescription = "Dashboard") },
                    label = { Text("Dashboard") }
                )
                BottomNavigationItem(
                    selected = tab == MainTab.Todo,
                    onClick = { tab = MainTab.Todo },
                    icon = { Icon(Icons.Outlined.CheckCircle, contentDescription = "To-Do") },
                    label = { Text("To-Do") }
                )
                BottomNavigationItem(
                    selected = tab == MainTab.Calendar,
                    onClick = { tab = MainTab.Calendar },
                    icon = { Icon(Icons.Outlined.CalendarMonth, contentDescription = "Calendar") },
                    label = { Text("Calendar") }
                )
                BottomNavigationItem(
                    selected = tab == MainTab.Notes,
                    onClick = { tab = MainTab.Notes },
                    icon = { Icon(Icons.Outlined.NoteAlt, contentDescription = "Notes") },
                    label = { Text("Notes") }
                )
                BottomNavigationItem(
                    selected = tab == MainTab.Me,
                    onClick = { tab = MainTab.Me },
                    icon = { Icon(Icons.Outlined.Person, contentDescription = "Me") },
                    label = { Text("Me") }
                )
            }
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
