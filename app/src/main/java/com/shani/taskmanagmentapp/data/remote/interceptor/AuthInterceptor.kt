package com.shani.taskmanagmentapp.data.remote.interceptor


import com.shani.taskmanagmentapp.data.local.TokenManager
import com.shani.taskmanagmentapp.utils.Constants
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject


class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val supabaseKey = tokenManager.getSupabaseKey() ?: Constants.SUPABASE_KEY
        val dummyToken = tokenManager.getDummyToken() ?: "DUMMY_AUTH_TOKEN_123456"

        val request = chain.request().newBuilder()
            // ✅ Supabase required headers
            .addHeader("apikey", supabaseKey)
            .addHeader("Authorization", "Bearer $supabaseKey")

            // ✅ Assignment requirement: dummy token stored + sent
            .addHeader("X-Dummy-Token", dummyToken)

            .addHeader("Accept", "application/json")
            .build()

        return chain.proceed(request)
    }
}

