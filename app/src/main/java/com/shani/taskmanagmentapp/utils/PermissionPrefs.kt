package com.shani.taskmanagmentapp.utils

import android.content.Context

class PermissionPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("perm_prefs", Context.MODE_PRIVATE)

    fun getDenyCount(key: String): Int = prefs.getInt(key, 0)

    fun increaseDenyCount(key: String) {
        prefs.edit().putInt(key, getDenyCount(key) + 1).apply()
    }

    fun reset(key: String) {
        prefs.edit().putInt(key, 0).apply()
    }
}
