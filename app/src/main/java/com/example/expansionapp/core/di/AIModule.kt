package com.example.expansionapp.core.di

import android.content.Context
import com.example.expansionapp.core.constants.AppConstants
import com.example.expansionapp.data.ai.AIWebAppGenerator
import com.example.expansionapp.data.ai.DirectWebGenerator
import com.example.expansionapp.data.ai.GemmaModelManager
import com.example.expansionapp.data.ai.HardwareAccelerationManager
import com.example.expansionapp.data.ai.LocalWebServer
import com.example.expansionapp.data.ai.LLMInference
import com.example.expansionapp.data.ai.MediaPipeLLMManager
import com.example.expansionapp.data.ai.ModelDiscoveryManager
import com.example.expansionapp.data.ai.ModelDownloader
import com.example.expansionapp.data.ai.WebAppPrompts
import com.example.expansionapp.data.local.preferences.AppPreferences
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import java.io.File
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ModelFilePath

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DefaultDispatcher

@Module
@InstallIn(SingletonComponent::class)
object AIModule {

    @Provides
    @IoDispatcher
    fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO

    @Provides
    @DefaultDispatcher  
    fun provideDefaultDispatcher(): CoroutineDispatcher = Dispatchers.Default

    @Provides
    @ModelFilePath
    fun provideModelFilePath(
        @ApplicationContext context: Context
    ): String {
        return File(
            File(context.filesDir, AppConstants.DIR_MODELS),
            AppConstants.MODEL_FILE_NAME
        ).absolutePath
    }

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return Gson()
    }

    @Provides
    @Singleton
    fun provideModelDownloader(
        @ApplicationContext context: Context,
        appPreferences: AppPreferences
    ): ModelDownloader {
        return ModelDownloader(context, appPreferences)
    }

    @Provides
    @Singleton
    fun provideGemmaModelManager(
        @ApplicationContext context: Context,
        modelDownloader: ModelDownloader
    ): GemmaModelManager {
        return GemmaModelManager(
            context = context,
            modelDownloader = modelDownloader
        )
    }

    @Provides
    @Singleton
    fun provideWebAppPrompts(): WebAppPrompts {
        return WebAppPrompts()
    }
    
    @Provides
    @Singleton
    fun provideModelDiscoveryManager(
        @ApplicationContext context: Context,
        appPreferences: AppPreferences
    ): ModelDiscoveryManager {
        return ModelDiscoveryManager(context, appPreferences)
    }

    @Provides
    @Singleton
    fun provideHardwareAccelerationManager(
        @ApplicationContext context: Context
    ): HardwareAccelerationManager {
        return HardwareAccelerationManager(context)
    }

    @Provides
    @Singleton
    fun provideLLMInference(
        gemmaModelManager: GemmaModelManager
    ): LLMInference {
        return LLMInference(gemmaModelManager)
    }
    
    @Provides
    @Singleton
    fun provideDirectWebGenerator(
        gemmaModelManager: GemmaModelManager
    ): DirectWebGenerator {
        return DirectWebGenerator(gemmaModelManager)
    }

    @Provides
    @Singleton
    fun provideLocalWebServer(
        @ApplicationContext context: Context
    ): LocalWebServer {
        return LocalWebServer(context)
    }

    @Provides
    @Singleton
    fun provideMediaPipeLLMManager(
        directWebGenerator: DirectWebGenerator,
        webAppPrompts: WebAppPrompts,
        @ApplicationContext context: Context
    ): MediaPipeLLMManager {
        return MediaPipeLLMManager(
            directWebGenerator = directWebGenerator,
            webAppPrompts = webAppPrompts,
            context = context
        )
    }

    @Provides
    @Singleton
    fun provideAIWebAppGenerator(
        llmInference: LLMInference,
        webPrompts: WebAppPrompts,
        directWebGenerator: DirectWebGenerator
    ): AIWebAppGenerator {
        return AIWebAppGenerator(
            llmInference = llmInference,
            webPrompts = webPrompts,
            directWebGenerator = directWebGenerator
        )
    }
}