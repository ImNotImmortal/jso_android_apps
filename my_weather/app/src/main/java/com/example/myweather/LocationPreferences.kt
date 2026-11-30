package com.example.myweather

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object LocationPreferences {
    private const val PREFS_NAME = "weather_prefs"
    private const val KEY_CURRENT_LOCATION = "current_location"
    private const val KEY_SEARCH_HISTORY = "search_history"

    private val gson = Gson()

    fun saveCurrentLocation(context: Context, location: LocationInfo) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = gson.toJson(location)
        prefs.edit().putString(KEY_CURRENT_LOCATION, json).apply()
        addSearchHistory(context, location)
    }

    fun loadCurrentLocation(context: Context): LocationInfo? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_CURRENT_LOCATION, null) ?: return null
        return try {
            gson.fromJson(json, LocationInfo::class.java)
        } catch (_: Exception) {
            null
        }
    }

    fun addSearchHistory(context: Context, location: LocationInfo) {
        val history = loadSearchHistory(context).toMutableList()
        history.removeAll { it.name.equals(location.name, true) && kotlin.math.abs(it.latitude - location.latitude) < 0.01 && kotlin.math.abs(it.longitude - location.longitude) < 0.01 }
        history.add(0, location)
        if (history.size > 20) {
            history.removeAt(history.size - 1)
        }
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_SEARCH_HISTORY, gson.toJson(history)).apply()
    }

    fun loadSearchHistory(context: Context): List<LocationInfo> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_SEARCH_HISTORY, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<LocationInfo>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }
}
