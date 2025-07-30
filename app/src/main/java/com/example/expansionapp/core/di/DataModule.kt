package com.expansion.core.di

import android.content.Context
import androidx.room.Room
import com.expansion.core.constants.AppConstants
import com.expansion.data.local.database.ExpansionDatabase
import com.expansion.data.local.database.dao.ComponentDao
import com.expansion.data.local.database.dao.MiniAppDao
import com.expansion.data.local.filemanager.LocalFileManager
import com.expansion.data.local.preferences.AppPreferences
import com.expansion.data.repositories.AIRepositoryImpl
import com.expansion.data.repositories.MiniAppRepositoryImpl
import com.expansion.data.repositories.TemplateRepositoryImpl
import com.expansion.domain.repositories.AIRepository
import com.expansion.domain.repositories.MiniAppRepository
import com.expansion.domain.repositories.TemplateRepository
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
        fileManager: LocalFileManager
    ): MiniAppRepository {
        return MiniAppRepositoryImpl(
            miniAppDao = miniAppDao,
            componentDao = componentDao,
            fileManager = fileManager
        )
    }

    @Provides
    @Singleton
    fun provideAIRepository(
        preferences: AppPreferences,
        @ApplicationContext context: Context,
        llmInference: com.expansion.data.ai.LLMInference,
        templateRepository: TemplateRepository
    ): AIRepository {
        return AIRepositoryImpl(
            preferences = preferences,
            context = context,
            llmInference = llmInference,
            templateRepository = templateRepository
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

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return Gson()
    }
}