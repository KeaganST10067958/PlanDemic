package com.keagan.plandemic.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keagan.plandemic.R
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    // Navigate after 2.5 sec
    LaunchedEffect(Unit) {
        delay(2500)
        onFinished()
    }

    // Detect if current theme is dark by checking background luminance
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    // Light vs Dark gradients
    val gradient = if (isDark) {
        Brush.linearGradient(
            listOf(
                Color(0xFF1C1B2E), // deep violet
                Color(0xFF0F1C2E)  // deep blue
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color(0xFFFFD6E7), // pastel pink
                Color(0xFFD7E8FF)  // pastel blue
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Plan-demic Logo",
                modifier = Modifier.size(200.dp)
            )
            Spacer(Modifier.height(24.dp))
            Text(
                text = "Plan-demic",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 38.sp
                ),
                color = if (isDark) Color(0xFFFF9AB0) else Color(0xFFFF7A99)
            )
            Text(
                text = "Organize. Study. Thrive.",
                style = MaterialTheme.typography.bodyLarge,
                color = if (isDark) Color(0xFFEAEAEA) else Color(0xFF4A4A4A)
            )
        }
    }
}
