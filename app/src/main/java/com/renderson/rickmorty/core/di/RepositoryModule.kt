package com.renderson.rickmorty.core.di

import com.renderson.rickmorty.data.repository.CharacterRepositoryImpl
import com.renderson.rickmorty.data.repository.Clock
import com.renderson.rickmorty.data.repository.FavoritesRepositoryImpl
import com.renderson.rickmorty.domain.repository.CharacterRepository
import com.renderson.rickmorty.domain.repository.FavoritesRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCharacterRepository(impl: CharacterRepositoryImpl): CharacterRepository

    @Binds
    @Singleton
    abstract fun bindFavoritesRepository(impl: FavoritesRepositoryImpl): FavoritesRepository

    companion object {
        @Provides
        fun provideClock(): Clock = Clock { System.currentTimeMillis() }
    }
}
