package com.keagan.plandemic.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keagan.plandemic.R

@Composable
fun WelcomeScreen(
    onLogin: () -> Unit,
    onSignup: () -> Unit,
    onForgot: () -> Unit
) {
    // choose gradient based on current theme
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val bg = if (isDark) {
        Brush.linearGradient(listOf(Color(0xFF1C1B2E), Color(0xFF0F1C2E)))
    } else {
        Brush.linearGradient(listOf(Color(0xFFFFD6E7), Color(0xFFD7E8FF)))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = "Logo",
                    modifier = Modifier.size(72.dp)
                )
            }

            Spacer(Modifier.height(16.dp))
            Text(
                "Plan-demic",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDark) Color(0xFFFF9AB0) else Color(0xFFFF7A99)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Organize. Study. Thrive.",
                color = if (isDark) Color(0xFFEAEAEA) else Color(0xFF4A4A4A)
            )
            Spacer(Modifier.height(24.dp))

            Button(
                onClick = onLogin,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) Color(0xFFFF8EA6) else Color(0xFFFF7A99),
                    contentColor = Color.White
                )
            ) { Text("Log in", fontWeight = FontWeight.SemiBold) }

            Spacer(Modifier.height(12.dp))

            OutlinedButton(
                onClick = onSignup,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(26.dp)
            ) { Text("Sign up", fontWeight = FontWeight.SemiBold) }

            Spacer(Modifier.height(12.dp))
            TextButton(onClick = onForgot) { Text("Forgot password?") }
        }
    }
}
