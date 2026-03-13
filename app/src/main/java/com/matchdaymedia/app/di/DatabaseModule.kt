package com.matchdaymedia.app.di

import android.content.Context
import androidx.room.Room
import com.matchdaymedia.app.data.local.MatchdayDatabase
import com.matchdaymedia.app.data.local.preferences.BrandingDataStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MatchdayDatabase {
        return Room.databaseBuilder(
            context,
            MatchdayDatabase::class.java,
            "matchday_media.db",
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    @Singleton
    fun provideBrandingDataStore(@ApplicationContext context: Context): BrandingDataStore {
        return BrandingDataStore(context)
    }
}

