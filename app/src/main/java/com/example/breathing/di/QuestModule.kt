package com.example.breathing.di

import android.content.Context
import com.example.breathing.data.QuestDao
import com.example.breathing.data.SessionDao
import com.example.breathing.logic.QuestManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object QuestModule {

    @Provides
    @Singleton
    fun provideQuestManager(
        @ApplicationContext context: Context,
        questDao: QuestDao, 
        sessionDao: SessionDao
    ): QuestManager {
        return QuestManager(context, questDao, sessionDao)
    }
}
