package com.renderson.rickmorty.domain.model

/** Uma página de personagens. [nextPage] nulo indica que não há mais páginas. */
data class CharacterPage(
    val characters: List<Character>,
    val nextPage: Int?,
    val totalCount: Int,
) {
    val hasNextPage: Boolean get() = nextPage != null

    companion object {
        val EMPTY = CharacterPage(characters = emptyList(), nextPage = null, totalCount = 0)
    }
}
