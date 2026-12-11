package com.vyro.app.data

import android.content.Context

class SessionStore(context: Context) {
    private val prefs = context.getSharedPreferences("vyro_session", Context.MODE_PRIVATE)

    var token: String?
        get() = prefs.getString("token", null)
        set(value) {
            prefs.edit().also { if (value == null) it.remove("token") else it.putString("token", value) }.apply()
        }
}
