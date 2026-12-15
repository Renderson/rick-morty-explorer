package com.renderson.rickmorty.presentation.list

import com.renderson.rickmorty.core.common.AppError
import com.renderson.rickmorty.domain.model.Character

sealed interface CharacterListUiState {

    /** Carregando a primeira página (carga inicial, nova busca ou retry). */
    data object Loading : CharacterListUiState

    /**
     * Lista com resultados para [query].
     * [isLoadingMore] e [loadMoreError] descrevem o rodapé de paginação.
     */
    data class Content(
        val query: String,
        val characters: List<Character>,
        val isLoadingMore: Boolean = false,
        val loadMoreError: AppError? = null,
        val endReached: Boolean = false,
        /** Ids favoritados (vêm do banco local, combinados com a lista remota). */
        val favoriteIds: Set<Int> = emptySet(),
    ) : CharacterListUiState {
        val canLoadMore: Boolean get() = !endReached && !isLoadingMore && loadMoreError == null
    }

    /** Nenhum personagem encontrado para [query]. */
    data class Empty(val query: String) : CharacterListUiState

    /** Falha ao carregar a primeira página. */
    data class Error(val error: AppError) : CharacterListUiState
}
