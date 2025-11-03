package com.example.spellowordgame.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.example.spellowordgame.data.models.LeaderboardEntry
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveUserName(name: String) {
        prefs.edit {
            putString(KEY_USER_NAME, name)
        }
    }

    fun getUserName(): String? {
        return prefs.getString(KEY_USER_NAME, null)
    }

    fun clearUserName() {
        prefs.edit {
            remove(KEY_USER_NAME)
        }
    }

    fun saveLevel(level: Int) {
        prefs.edit {
            putInt(KEY_LEVEL, level)
        }
    }

    fun getLevel(): Int {
        return prefs.getInt(KEY_LEVEL, 1)
    }

    fun saveLeaderboardEntry(entry: LeaderboardEntry) {
        val entries = loadLeaderboardEntries().toMutableList()
        entries.add(entry)
        val json = gson.toJson(entries)
        prefs.edit {
            putString(KEY_LEADERBOARD, json)
        }
    }

    fun loadLeaderboardEntries(): List<LeaderboardEntry> {
        val json = prefs.getString(KEY_LEADERBOARD, null) ?: return emptyList()
        val type = object : TypeToken<List<LeaderboardEntry>>() {}.type
        return try {
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    companion object {
        private const val PREFS_NAME = "spello_prefs"
        private const val KEY_USER_NAME = "key_user_name"
        private const val KEY_LEVEL = "key_level"
        private const val KEY_LEADERBOARD = "key_leaderboard"
    }
}
