package com.mediqueue.app

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Remembers the user's theme choice: "system" (default), "light" or "dark". */
object ThemeHelper {
    private const val PREFS = "mediqueue_prefs"
    private const val KEY = "theme_mode"

    var mode by mutableStateOf("system")
        private set

    fun load(context: Context) {
        mode = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "system") ?: "system"
    }

    fun set(context: Context, value: String) {
        mode = value
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, value).apply()
    }
}
