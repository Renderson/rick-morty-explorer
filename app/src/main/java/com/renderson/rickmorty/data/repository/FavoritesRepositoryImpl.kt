package com.renderson.rickmorty.data.repository

import com.renderson.rickmorty.data.local.dao.FavoriteDao
import com.renderson.rickmorty.data.mapper.toDomain
import com.renderson.rickmorty.data.mapper.toFavoriteEntity
import com.renderson.rickmorty.domain.model.Character
import com.renderson.rickmorty.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class FavoritesRepositoryImpl @Inject constructor(
    private val dao: FavoriteDao,
    private val clock: Clock,
) : FavoritesRepository {

    override fun observeFavorites(): Flow<List<Character>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeFavoriteIds(): Flow<Set<Int>> =
        dao.observeIds().map { it.toSet() }.distinctUntilChanged()

    override fun observeIsFavorite(id: Int): Flow<Boolean> =
        dao.observeIsFavorite(id).distinctUntilChanged()

    override suspend fun addFavorite(character: Character) {
        dao.upsert(character.toFavoriteEntity(addedAt = clock.now()))
    }

    override suspend fun removeFavorite(id: Int) {
        dao.delete(id)
    }

    override suspend fun toggleFavorite(character: Character): Boolean =
        if (dao.isFavorite(character.id)) {
            removeFavorite(character.id)
            false
        } else {
            addFavorite(character)
            true
        }
}

/** Fonte de tempo injetável (facilita testes determinísticos). */
fun interface Clock {
    fun now(): Long
}
