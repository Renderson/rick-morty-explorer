package com.renderson.rickmorty.presentation.list

import com.renderson.rickmorty.core.common.AppError
import com.renderson.rickmorty.domain.model.Character
import com.renderson.rickmorty.domain.model.CharacterStatus

sealed interface CharacterListUiState {

    /** Carregando a primeira página (carga inicial, nova busca ou retry). */
    data object Loading : CharacterListUiState

    /**
     * Lista com resultados para [query] e [status] (`null` = todos os status).
     * [isLoadingMore] e [loadMoreError] descrevem o rodapé de paginação.
     */
    data class Content(
        val query: String,
        val characters: List<Character>,
        val status: CharacterStatus? = null,
        /** Total de personagens para a busca/filtro, segundo a API (não só os já carregados). */
        val totalCount: Int = characters.size,
        val isLoadingMore: Boolean = false,
        val loadMoreError: AppError? = null,
        val endReached: Boolean = false,
        /** Ids favoritados (vêm do banco local, combinados com a lista remota). */
        val favoriteIds: Set<Int> = emptySet(),
        /** Não nulo quando a lista veio do cache porque a rede falhou com esse erro. */
        val staleBecause: AppError? = null,
    ) : CharacterListUiState {
        val canLoadMore: Boolean get() = !endReached && !isLoadingMore && loadMoreError == null
    }

    /** Nenhum personagem encontrado para [query] e [status]. */
    data class Empty(val query: String, val status: CharacterStatus? = null) : CharacterListUiState {
        val hasFilters: Boolean get() = query.isNotEmpty() || status != null
    }

    /** Falha ao carregar a primeira página. */
    data class Error(val error: AppError) : CharacterListUiState
}
