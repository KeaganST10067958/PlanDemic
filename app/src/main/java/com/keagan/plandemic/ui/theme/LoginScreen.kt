package com.keagan.plandemic.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.keagan.plandemic.R

@Composable
fun LoginScreen(
    onBack: () -> Unit,
    onLoginClick: (email: String, password: String, remember: Boolean) -> Unit,
    onSignupLink: () -> Unit,
    onForgot: () -> Unit,
    onGoogle: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var pwd by remember { mutableStateOf("") }
    var remember by remember { mutableStateOf(false) }

    // choose gradient + colors by theme
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val bg = if (isDark)
        Brush.linearGradient(listOf(Color(0xFF1C1B2E), Color(0xFF0F1C2E)))
    else
        Brush.linearGradient(listOf(Color(0xFFFFD6E7), Color(0xFFD7E8FF)))
    val accent = if (isDark) Color(0xFFFF8EA6) else Color(0xFFFF7A99)
    val titleColor = if (isDark) Color(0xFFFF9AB0) else Color(0xFFFF7A99)
    val subtitleColor = if (isDark) Color(0xFFEAEAEA) else Color(0xFF4A4A4A)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .padding(20.dp)
    ) {
        TextButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.TopStart)
        ) { Text("‹ Back", fontSize = 16.sp) }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "Logo",
                    modifier = Modifier.size(56.dp)
                )
            }

            Spacer(Modifier.height(12.dp))
            Text(
                "Plan-demic",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = titleColor
            )
            Text("Organize. Study. Thrive.", color = subtitleColor)
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = pwd,
                onValueChange = { pwd = it },
                label = { Text("Password") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions.Default,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = remember, onCheckedChange = { remember = it })
                    Text("Remember me")
                }
                TextButton(onClick = onForgot) { Text("Forgot password?") }
            }

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { onLoginClick(email, pwd, remember) },
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent)
            ) { Text("Log in", fontWeight = FontWeight.SemiBold) }

            Spacer(Modifier.height(12.dp))
            TextButton(onClick = onSignupLink) { Text("Sign up") }

            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onGoogle,
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text("Continue with Google") }
        }
    }
}
