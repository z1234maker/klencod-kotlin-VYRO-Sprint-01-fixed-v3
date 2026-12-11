package com.vyro.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun WelcomeScreen(onLogin: () -> Unit, onRegister: () -> Unit) {
    Column(
        Modifier.fillMaxSize().systemBarsPadding().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(Modifier.height(1.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            VyroMark(150.dp)
            Spacer(Modifier.height(12.dp))
            Text(
                "VYRO", fontFamily = VyroFont, fontWeight = FontWeight.Black,
                fontSize = 44.sp, letterSpacing = 6.sp
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "CREATE. SHARE. EXPLODE.", color = VyroColors.Silver,
                fontSize = 12.sp, letterSpacing = 4.sp
            )
            Spacer(Modifier.height(28.dp))
            Text(
                "A global social platform where great content reaches everyone.",
                color = VyroColors.Silver, fontSize = 15.sp,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = onRegister, modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) { Text("CREATE ACCOUNT", fontWeight = FontWeight.Bold, letterSpacing = 1.sp) }
            OutlinedButton(
                onClick = onLogin, modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) { Text("LOG IN", color = VyroColors.White, fontWeight = FontWeight.Bold, letterSpacing = 1.sp) }
        }
    }
}

@Composable
fun AuthScreen(
    register: Boolean,
    state: com.vyro.app.UiState,
    onSubmitLogin: (String, String) -> Unit,
    onSubmitRegister: (String, String, String, String) -> Unit,
    onSwitchMode: () -> Unit,
    onBack: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var username by rememberSaveable { mutableStateOf("") }
    var displayName by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    fun submit() {
        localError = null
        if (email.isBlank() || password.isBlank()) { localError = "Email and password are required"; return }
        if (register) {
            if (username.length < 3) { localError = "Username must be at least 3 characters"; return }
            if (displayName.isBlank()) { localError = "Display name is required"; return }
            if (password.length < 12) { localError = "Password must be at least 12 characters"; return }
            onSubmitRegister(email, username, displayName, password)
        } else onSubmitLogin(email, password)
    }

    Column(
        Modifier.fillMaxSize().systemBarsPadding().imePadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = 28.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TextButton(onClick = onBack) { Text("‹ Back", color = VyroColors.Silver) }
        VyroWordmark(markSize = 36.dp, textSize = 26.sp)
        Spacer(Modifier.height(8.dp))
        Text(
            if (register) "Create your account" else "Welcome back",
            fontSize = 24.sp, fontWeight = FontWeight.SemiBold
        )
        Field("Email", email, { email = it }, KeyboardType.Email)
        if (register) {
            Field("Username", username, { username = it.filter { c -> c.isLetterOrDigit() || c == '_' || c == '.' } })
            Field("Display name", displayName, { displayName = it })
        }
        Field("Password", password, { password = it }, KeyboardType.Password, hidden = true)
        if (register) Text("At least 12 characters.", color = VyroColors.Silver, fontSize = 12.sp)

        (localError ?: state.error)?.let {
            Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
        }

        Button(
            onClick = ::submit, enabled = !state.loading,
            modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)
        ) {
            if (state.loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = VyroColors.Black)
            else Text(if (register) "CREATE ACCOUNT" else "LOG IN", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }
        TextButton(onClick = { localError = null; onSwitchMode() }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text(
                if (register) "Already have an account? Log in" else "New to VYRO? Create an account",
                color = VyroColors.Silver
            )
        }
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    keyboard: KeyboardType = KeyboardType.Text,
    hidden: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        visualTransformation = if (hidden) PasswordVisualTransformation() else VisualTransformation.None,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = VyroColors.White,
            unfocusedBorderColor = VyroColors.Graphite,
            focusedLabelColor = VyroColors.Silver,
            unfocusedLabelColor = VyroColors.Silver,
            cursorColor = VyroColors.White
        )
    )
}
