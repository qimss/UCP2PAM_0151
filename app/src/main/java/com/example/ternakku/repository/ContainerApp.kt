package com.example.ternakku.repository

import android.app.Application
import android.content.Context
import com.example.ternakku.apiservice.AuthInterceptor
import com.example.ternakku.apiservice.ServiceApiAuth
import com.example.ternakku.apiservice.ServiceApiHewan
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

interface ContainerApp {
    val repositoryAuth: RepositoryAuth
    val repositoryHewan: RepositoryHewan
}

class DefaultContainerApp(context: Context) : ContainerApp {
    // http://<IP_LAPTOP>:<PORT>/api/v1/
    private val baseUrl = "http://192.168.100.10:3000/api/v1/"

    private val tokenManager = TokenManager(context)

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor { tokenManager.getToken() })
        .addInterceptor(loggingInterceptor)
        .build()

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        isLenient = true
    }

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    private val serviceApiAuth: ServiceApiAuth by lazy {
        retrofit.create(ServiceApiAuth::class.java)
    }

    private val serviceApiHewan: ServiceApiHewan by lazy {
        retrofit.create(ServiceApiHewan::class.java)
    }

    override val repositoryAuth: RepositoryAuth by lazy {
        JaringanRepositoryAuth(serviceApiAuth, tokenManager)
    }

    override val repositoryHewan: RepositoryHewan by lazy {
        JaringanRepositoryHewan(serviceApiHewan)
    }
}

class AplikasiTernakKU : Application() {
    lateinit var container: ContainerApp
    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
    }
}