package com.renderson.rickmorty.data.remote

import com.renderson.rickmorty.data.remote.api.RickAndMortyApi
import com.renderson.rickmorty.data.remote.dto.CharacterDto
import com.renderson.rickmorty.data.remote.dto.CharacterPageDto
import retrofit2.HttpException
import javax.inject.Inject

/**
 * Acesso remoto a personagens. Normaliza a peculiaridade da API de responder
 * HTTP 404 quando a busca não encontra resultados: nesse caso devolve uma página vazia.
 * Demais erros são propagados para serem mapeados pelo repositório.
 */
class CharacterRemoteDataSource @Inject constructor(
    private val api: RickAndMortyApi,
) {

    suspend fun getCharacters(
        page: Int,
        name: String? = null,
        status: String? = null,
    ): CharacterPageDto = try {
        api.getCharacters(
            page = page,
            name = name?.trim()?.takeIf { it.isNotEmpty() },
            status = status?.takeIf { it.isNotBlank() },
        )
    } catch (e: HttpException) {
        if (e.code() == HTTP_NOT_FOUND) CharacterPageDto.EMPTY else throw e
    }

    suspend fun getCharacter(id: Int): CharacterDto = api.getCharacter(id)

    private companion object {
        const val HTTP_NOT_FOUND = 404
    }
}
