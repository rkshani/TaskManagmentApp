package com.shani.taskmanagmentapp.di

import com.shani.taskmanagmentapp.data.remote.api.StorageApiService
import com.shani.taskmanagmentapp.data.remote.api.TaskApiService
import com.shani.taskmanagmentapp.data.remote.interceptor.AuthInterceptor
import com.shani.taskmanagmentapp.utils.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttp(authInterceptor: AuthInterceptor): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(Constants.SUPABASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideTaskApi(retrofit: Retrofit): TaskApiService {
        return retrofit.create(TaskApiService::class.java)
    }
    @Provides
    @Singleton
    fun provideStorageApi(retrofit: Retrofit): StorageApiService {
        return retrofit.create(StorageApiService::class.java)
    }

}
