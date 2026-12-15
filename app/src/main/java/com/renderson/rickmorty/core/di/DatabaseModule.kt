package com.renderson.rickmorty.core.di

import android.content.Context
import androidx.room.Room
import com.renderson.rickmorty.core.database.AppDatabase
import com.renderson.rickmorty.data.local.dao.CharacterCacheDao
import com.renderson.rickmorty.data.local.dao.FavoriteDao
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
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.NAME).build()

    @Provides
    fun provideFavoriteDao(database: AppDatabase): FavoriteDao = database.favoriteDao()

    @Provides
    fun provideCharacterCacheDao(database: AppDatabase): CharacterCacheDao = database.characterCacheDao()
}
