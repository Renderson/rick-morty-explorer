package com.renderson.rickmorty.domain.repository

import com.renderson.rickmorty.core.common.AppResult
import com.renderson.rickmorty.domain.model.Character
import com.renderson.rickmorty.domain.model.CharacterPage
import com.renderson.rickmorty.domain.model.CharacterStatus

interface CharacterRepository {

    /** Busca uma página de personagens. Busca sem resultados retorna [CharacterPage.EMPTY]. */
    suspend fun getCharacters(
        page: Int,
        name: String? = null,
        status: CharacterStatus? = null,
    ): AppResult<CharacterPage>

    suspend fun getCharacter(id: Int): AppResult<Character>
}
