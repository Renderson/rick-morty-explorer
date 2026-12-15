package com.renderson.rickmorty.data.repository

import com.renderson.rickmorty.core.common.AppResult
import com.renderson.rickmorty.core.network.safeCall
import com.renderson.rickmorty.data.mapper.toDomain
import com.renderson.rickmorty.data.remote.CharacterRemoteDataSource
import com.renderson.rickmorty.domain.model.Character
import com.renderson.rickmorty.domain.model.CharacterPage
import com.renderson.rickmorty.domain.model.CharacterStatus
import com.renderson.rickmorty.domain.repository.CharacterRepository
import javax.inject.Inject

class CharacterRepositoryImpl @Inject constructor(
    private val remote: CharacterRemoteDataSource,
) : CharacterRepository {

    override suspend fun getCharacters(
        page: Int,
        name: String?,
        status: CharacterStatus?,
    ): AppResult<CharacterPage> = safeCall {
        remote.getCharacters(page = page, name = name, status = status?.apiValue).toDomain()
    }

    override suspend fun getCharacter(id: Int): AppResult<Character> = safeCall {
        remote.getCharacter(id).toDomain()
    }
}
