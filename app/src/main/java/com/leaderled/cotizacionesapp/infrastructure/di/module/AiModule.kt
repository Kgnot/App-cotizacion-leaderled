package com.leaderled.cotizacionesapp.infrastructure.di.module

import com.leaderled.cotizacionesapp.BuildConfig
import com.leaderled.cotizacionesapp.application.port.out.EmbeddingProvider
import com.leaderled.cotizacionesapp.infrastructure.ai.GeminiEmbeddingProvider
import com.leaderled.cotizacionesapp.infrastructure.ai.retrofit.GeminiEmbeddingApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AiModule {

    @Provides
    @Singleton
    fun provideGeminiApi(): GeminiEmbeddingApi {
        return Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GeminiEmbeddingApi::class.java)
    }

    @Provides
    @Singleton
    fun provideEmbeddingProvider(api: GeminiEmbeddingApi): EmbeddingProvider {
        return GeminiEmbeddingProvider(api, apiKey = BuildConfig.GEMINI_API_KEY)
    }
}