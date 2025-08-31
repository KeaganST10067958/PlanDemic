package com.keagan.plandemic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import com.keagan.plandemic.data.PreferencesManager
import com.keagan.plandemic.ui.*
import com.keagan.plandemic.ui.theme.PlanDemicTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val prefs = PreferencesManager(this)

        setContent {
            PlanDemicApp(prefs = prefs)
        }
    }
}

/* ---------- Navigation states ---------- */
enum class Screen { Splash, Welcome, Login, Register, Main, Settings }

/* ---------- Root app composable ---------- */
@Composable
private fun PlanDemicApp(prefs: PreferencesManager) {
    PlanDemicTheme {
        var screen by remember { mutableStateOf(Screen.Splash) }

        // settings flows
        val darkMode by prefs.darkModeFlow.collectAsState(initial = false)
        val notifications by prefs.notificationsFlow.collectAsState(initial = true)
        val scope = rememberCoroutineScope()

        Crossfade(targetState = screen, animationSpec = tween(600)) { current ->
            when (current) {
                Screen.Splash -> SplashScreen { screen = Screen.Welcome }

                Screen.Welcome -> WelcomeScreen(
                    onLogin = { screen = Screen.Login },
                    onSignup = { screen = Screen.Register },
                    onForgot = { /* later */ }
                )

                Screen.Login -> LoginScreen(
                    onBack = { screen = Screen.Welcome },
                    onLoginClick = { _, _, _ -> screen = Screen.Main }, // hook real auth later
                    onSignupLink = { screen = Screen.Register },
                    onForgot = { /* later */ },
                    onGoogle = { screen = Screen.Main }
                )

                Screen.Register -> RegisterScreen(
                    onBackToLogin = { screen = Screen.Login },
                    onSignupClick = { _, _, _, _ -> screen = Screen.Main }, // hook real auth later
                    onGoogle = { screen = Screen.Main }
                )

                Screen.Main -> MainScaffold(
                    navigateToSettings = { screen = Screen.Settings },
                    openPlannerAddForDay = { /* PlannerScreen already handles add */ }
                )

                Screen.Settings -> SettingsScreen(
                    darkMode = darkMode,
                    notifications = notifications,
                    onBack = { screen = Screen.Main },
                    onToggleDark = { on ->
                        scope.launch { prefs.setDarkMode(on) }
                    },
                    onToggleNotifications = { on ->
                        scope.launch { prefs.setNotifications(on) }
                    }
                )
            }
        }
    }
}
