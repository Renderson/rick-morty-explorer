package com.renderson.rickmorty.domain.model

import com.renderson.rickmorty.core.common.AppError

/**
 * Uma página de personagens. [nextPage] nulo indica que não há mais páginas.
 * [staleBecause] não nulo indica dados salvos, devolvidos porque a rede falhou com esse erro.
 */
data class CharacterPage(
    val characters: List<Character>,
    val nextPage: Int?,
    val totalCount: Int,
    val staleBecause: AppError? = null,
) {
    val hasNextPage: Boolean get() = nextPage != null
    val isStale: Boolean get() = staleBecause != null

    companion object {
        val EMPTY = CharacterPage(characters = emptyList(), nextPage = null, totalCount = 0)
    }
}
