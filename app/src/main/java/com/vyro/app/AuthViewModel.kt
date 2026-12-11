package com.vyro.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vyro.app.data.AuthResponse
import com.vyro.app.data.LoginRequest
import com.vyro.app.data.MeResponse
import com.vyro.app.data.RegisterRequest
import com.vyro.app.data.SessionStore
import com.vyro.app.data.VyroApi
import com.vyro.app.data.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class UiState(
    val loggedIn: Boolean = false,
    val loading: Boolean = false,
    val error: String? = null,
    val me: MeResponse? = null,
    val apiStatus: String = "Not checked"
)

class AuthViewModel(app: Application) : AndroidViewModel(app) {
    private val store = SessionStore(app)
    private val _state = MutableStateFlow(UiState(loggedIn = store.token != null))
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        if (store.token != null) loadMe()
    }

    fun login(email: String, password: String) =
        authenticate { VyroApi.service.login(LoginRequest(email.trim(), password)) }

    fun register(email: String, username: String, displayName: String, password: String) =
        authenticate {
            VyroApi.service.register(RegisterRequest(email.trim(), username.trim(), password, displayName.trim()))
        }

    private fun authenticate(call: suspend () -> AuthResponse) {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            try {
                val response = call()
                store.token = response.accessToken
                _state.update { it.copy(loading = false, loggedIn = true) }
                loadMe()
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = e.toUserMessage()) }
            }
        }
    }

    fun loadMe() {
        val token = store.token ?: return
        viewModelScope.launch {
            try {
                val me = VyroApi.service.me("Bearer $token")
                _state.update { it.copy(me = me) }
            } catch (e: HttpException) {
                if (e.code() == 401) logout()
            } catch (e: Exception) {
                // offline: keep the session, retry later
            }
        }
    }

    fun checkApi() {
        viewModelScope.launch {
            _state.update { it.copy(apiStatus = "Checking…") }
            val result = runCatching { VyroApi.service.health() }
            _state.update {
                it.copy(
                    apiStatus = result.fold(
                        onSuccess = { h -> "API online · ${h.status}" },
                        onFailure = { e -> "Offline · ${e.toUserMessage()}" }
                    )
                )
            }
        }
    }

    fun clearError() = _state.update { it.copy(error = null) }

    fun logout() {
        store.token = null
        _state.value = UiState()
    }
}
