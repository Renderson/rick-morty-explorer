package com.renderson.rickmorty.testutil

import com.renderson.rickmorty.domain.model.Character
import com.renderson.rickmorty.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Favoritos em memória; a lista mantém a ordem "mais recente primeiro" como o Room. */
class FakeFavoritesRepository(initial: List<Character> = emptyList()) : FavoritesRepository {

    val favorites = MutableStateFlow(initial)

    override fun observeFavorites(): Flow<List<Character>> = favorites

    override fun observeFavoriteIds(): Flow<Set<Int>> =
        favorites.map { list -> list.map { it.id }.toSet() }.distinctUntilChanged()

    override fun observeIsFavorite(id: Int): Flow<Boolean> =
        favorites.map { list -> list.any { it.id == id } }.distinctUntilChanged()

    override suspend fun addFavorite(character: Character) {
        favorites.update { list -> listOf(character) + list.filterNot { it.id == character.id } }
    }

    override suspend fun removeFavorite(id: Int) {
        favorites.update { list -> list.filterNot { it.id == id } }
    }

    override suspend fun toggleFavorite(character: Character): Boolean {
        val isFavorite = favorites.value.any { it.id == character.id }
        if (isFavorite) removeFavorite(character.id) else addFavorite(character)
        return !isFavorite
    }
}
