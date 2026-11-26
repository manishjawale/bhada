package com.bhada.app.data

import android.content.Context
import com.google.gson.Gson

/**
 * Saves the whole app state as JSON on the phone.
 * For production, replace with a server + local cache (see README).
 */
class Store(context: Context) {
    private val prefs = context.getSharedPreferences("bhada", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun load(): AppState = try {
        prefs.getString(KEY, null)?.let { gson.fromJson(it, AppState::class.java) } ?: AppState()
    } catch (e: Exception) {
        AppState()
    }

    fun save(state: AppState) {
        prefs.edit().putString(KEY, gson.toJson(state)).apply()
    }

    fun clear() {
        prefs.edit().remove(KEY).apply()
    }

    private companion object {
        const val KEY = "state_v1"
    }
}
