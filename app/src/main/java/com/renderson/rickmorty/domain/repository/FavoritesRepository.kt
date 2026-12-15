package com.renderson.rickmorty.domain.repository

import com.renderson.rickmorty.domain.model.Character
import kotlinx.coroutines.flow.Flow

/** Favoritos persistidos localmente (funcionam sem rede). */
interface FavoritesRepository {

    /** Favoritos do mais recente para o mais antigo. */
    fun observeFavorites(): Flow<List<Character>>

    fun observeFavoriteIds(): Flow<Set<Int>>

    fun observeIsFavorite(id: Int): Flow<Boolean>

    suspend fun addFavorite(character: Character)

    suspend fun removeFavorite(id: Int)

    /** Alterna o favorito e retorna o novo estado (`true` = agora é favorito). */
    suspend fun toggleFavorite(character: Character): Boolean
}
