package com.example.expansionapp.core.di

import android.content.Context
import androidx.room.Room
import com.example.expansionapp.core.constants.AppConstants
import com.example.expansionapp.data.ai.AIWebAppGenerator
import com.example.expansionapp.data.ai.LLMInference
import com.example.expansionapp.data.ai.LocalWebServer
import com.example.expansionapp.data.ai.MediaPipeLLMManager
import com.example.expansionapp.data.ai.ModelDownloader
import com.example.expansionapp.data.local.database.ExpansionDatabase
import com.example.expansionapp.data.local.database.dao.ComponentDao
import com.example.expansionapp.data.local.database.dao.MiniAppDao
import com.example.expansionapp.data.local.filemanager.LocalFileManager
import com.example.expansionapp.data.local.preferences.AppPreferences
import com.example.expansionapp.data.repositories.AIRepositoryImpl
import com.example.expansionapp.data.repositories.MiniAppRepositoryImpl
import com.example.expansionapp.data.repositories.TemplateRepositoryImpl
import com.example.expansionapp.domain.repositories.AIRepository
import com.example.expansionapp.domain.repositories.MiniAppRepository
import com.example.expansionapp.domain.repositories.TemplateRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideExpansionDatabase(
        @ApplicationContext context: Context
    ): ExpansionDatabase {
        return Room.databaseBuilder(
            context,
            ExpansionDatabase::class.java,
            AppConstants.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideMiniAppDao(database: ExpansionDatabase): MiniAppDao {
        return database.miniAppDao()
    }

    @Provides
    fun provideComponentDao(database: ExpansionDatabase): ComponentDao {
        return database.componentDao()
    }

    @Provides
    @Singleton
    fun provideAppPreferences(
        @ApplicationContext context: Context
    ): AppPreferences {
        return AppPreferences(context)
    }

    @Provides
    @Singleton
    fun provideLocalFileManager(
        @ApplicationContext context: Context,
        gson: Gson
    ): LocalFileManager {
        return LocalFileManager(context, gson)
    }

    @Provides
    @Singleton
    fun provideMiniAppRepository(
        miniAppDao: MiniAppDao,
        componentDao: ComponentDao,
        fileManager: LocalFileManager,
        @ApplicationContext context: Context,
        gson: Gson
    ): MiniAppRepository {
        return MiniAppRepositoryImpl(
            miniAppDao = miniAppDao,
            componentDao = componentDao,
            fileManager = fileManager,
            context = context,
            gson = gson
        )
    }

    // NOTE: Web App Generation System dependencies moved to AIModule to avoid duplicates

    @Provides
    @Singleton
    fun provideAIRepository(
        preferences: AppPreferences,
        @ApplicationContext context: Context,
        // Web App Generation System (provided by AIModule)
        aiWebAppGenerator: AIWebAppGenerator,
        localWebServer: LocalWebServer,
        llmInference: LLMInference,
        modelDownloader: ModelDownloader,
        miniAppRepository: MiniAppRepository,
        mediaPipeManager: MediaPipeLLMManager
    ): AIRepository {
        return AIRepositoryImpl(
            preferences = preferences,
            context = context,
            // NEW: Web App Generation System!
            aiWebAppGenerator = aiWebAppGenerator,
            localWebServer = localWebServer,
            llmInference = llmInference,
            modelDownloader = modelDownloader,
            miniAppRepository = miniAppRepository,
            mediaPipeManager = mediaPipeManager
        )
    }

    @Provides
    @Singleton
    fun provideTemplateRepository(
        fileManager: LocalFileManager
    ): TemplateRepository {
        return TemplateRepositoryImpl(
            fileManager = fileManager
        )
    }

}