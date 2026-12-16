package com.example.breathing.di

import android.content.Context
import com.example.breathing.audio.BreathAudioManager
import com.example.breathing.logic.HapticManager
import com.example.breathing.logic.SleepDetectionManager
import com.example.breathing.sensors.BleHeartRateManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Suppress("unused")
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideBreathAudioManager(@ApplicationContext context: Context): BreathAudioManager {
        return BreathAudioManager(context)
    }

    @Provides
    @Singleton
    fun provideHapticManager(@ApplicationContext context: Context): HapticManager {
        return HapticManager(context)
    }

    @Provides
    @Singleton
    fun provideSleepDetectionManager(@ApplicationContext context: Context): SleepDetectionManager {
        return SleepDetectionManager(context)
    }

    @Provides
    @Singleton
    fun provideBleHeartRateManager(@ApplicationContext context: Context): BleHeartRateManager {
        return BleHeartRateManager(context)
    }
}
