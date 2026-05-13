package com.example.mobile.data

import android.content.Context
import com.example.mobile.BuildConfig
import com.example.mobile.data.api.AuthApi
import com.example.mobile.data.api.CoursesApi
import com.example.mobile.data.repo.AuthRepository
import com.example.mobile.data.repo.CoursesRepository
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class AppContainer(context: Context) {
    val sessionManager = SessionManager(context.applicationContext)

    private val moshi: Moshi =
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()

    private val okHttpClient: OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(sessionManager))
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = if (BuildConfig.DEBUG) {
                        HttpLoggingInterceptor.Level.BODY
                    } else {
                        HttpLoggingInterceptor.Level.NONE
                    }
                }
            )
            .build()

    private val retrofit: Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

    private val authApi: AuthApi = retrofit.create(AuthApi::class.java)
    private val coursesApi: CoursesApi = retrofit.create(CoursesApi::class.java)

    val authRepository = AuthRepository(authApi, sessionManager)
    val coursesRepository = CoursesRepository(coursesApi)
}

