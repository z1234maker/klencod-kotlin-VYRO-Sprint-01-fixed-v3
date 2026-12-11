package com.vyro.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vyro.app.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            VyroTheme {
                Surface(Modifier.fillMaxSize(), color = VyroColors.Black) { VyroRoot() }
            }
        }
    }
}

@Composable
fun VyroRoot(vm: AuthViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    var route by rememberSaveable { mutableStateOf("welcome") } // welcome | login | register

    if (state.loggedIn) {
        HomeScreen(state = state, onCheckApi = vm::checkApi, onLogout = {
            route = "welcome"
            vm.logout()
        })
        return
    }

    BackHandler(enabled = route != "welcome") { vm.clearError(); route = "welcome" }

    when (route) {
        "welcome" -> WelcomeScreen(onLogin = { route = "login" }, onRegister = { route = "register" })
        else -> AuthScreen(
            register = route == "register",
            state = state,
            onSubmitLogin = vm::login,
            onSubmitRegister = vm::register,
            onSwitchMode = { vm.clearError(); route = if (route == "register") "login" else "register" },
            onBack = { vm.clearError(); route = "welcome" }
        )
    }
}