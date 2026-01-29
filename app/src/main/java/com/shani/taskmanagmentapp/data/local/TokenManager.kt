package com.shani.taskmanagmentapp.data.local

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_DUMMY = "dummy_auth_token"
        private const val KEY_SUPABASE = "supabase_anon_key"
    }

    fun saveDummyToken(token: String) {
        prefs.edit().putString(KEY_DUMMY, token).apply()
    }

    fun getDummyToken(): String? = prefs.getString(KEY_DUMMY, null)

    fun saveSupabaseKey(key: String) {
        prefs.edit().putString(KEY_SUPABASE, key).apply()
    }

    fun getSupabaseKey(): String? = prefs.getString(KEY_SUPABASE, null)
}

