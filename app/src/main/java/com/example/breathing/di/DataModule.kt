package com.example.breathing.di

import android.content.Context
import com.example.breathing.data.AppDatabase
import com.example.breathing.data.HealthConnectManager
import com.example.breathing.data.PreferenceManager
import com.example.breathing.data.PresetDao
import com.example.breathing.data.QuestDao
import com.example.breathing.data.ReminderDao
import com.example.breathing.data.SessionDao
import com.example.breathing.data.InsightDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Suppress("unused")
@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getDatabase(context)
    }

    @Provides
    fun provideSessionDao(database: AppDatabase): SessionDao {
        return database.sessionDao()
    }

    @Provides
    fun provideReminderDao(database: AppDatabase): ReminderDao {
        return database.reminderDao()
    }

    @Provides
    fun providePresetDao(database: AppDatabase): PresetDao {
        return database.presetDao()
    }

    @Provides
    fun provideQuestDao(database: AppDatabase): QuestDao {
        return database.questDao()
    }

    @Provides
    fun provideInsightDao(database: AppDatabase): InsightDao {
        return database.insightDao()
    }

    @Provides
    @Singleton
    fun providePreferenceManager(@ApplicationContext context: Context): PreferenceManager {
        return PreferenceManager(context)
    }

    @Provides
    @Singleton
    fun provideHealthConnectManager(@ApplicationContext context: Context): HealthConnectManager {
        return HealthConnectManager(context)
    }
}
