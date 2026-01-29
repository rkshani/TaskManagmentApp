package com.shani.taskmanagmentapp


import android.app.Application
import com.shani.taskmanagmentapp.data.local.TokenManager
import com.shani.taskmanagmentapp.utils.Constants
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class TaskManagerApp : Application() {

    @Inject lateinit var tokenManager: TokenManager

    override fun onCreate() {
        super.onCreate()

        if (tokenManager.getSupabaseKey().isNullOrBlank()) {
            tokenManager.saveSupabaseKey(Constants.SUPABASE_KEY)
        }
        if (tokenManager.getDummyToken().isNullOrBlank()) {
            tokenManager.saveDummyToken("DUMMY_AUTH_TOKEN_123456")
        }
    }
}

