package com.renderson.rickmorty.testutil

import com.renderson.rickmorty.core.common.AppResult
import com.renderson.rickmorty.domain.model.Character
import com.renderson.rickmorty.domain.model.CharacterPage
import com.renderson.rickmorty.domain.model.CharacterStatus
import com.renderson.rickmorty.domain.model.Origin
import com.renderson.rickmorty.domain.repository.CharacterRepository
import kotlinx.coroutines.delay
import kotlin.coroutines.cancellation.CancellationException

/** Repositório programável: [pageHandler] decide a resposta e [calls] registra as chamadas. */
class FakeCharacterRepository : CharacterRepository {

    data class Call(val page: Int, val name: String?, val status: CharacterStatus?)

    val calls = mutableListOf<Call>()

    /** Chamadas canceladas antes de responder (ex.: busca substituída por outra). */
    val cancelledCalls = mutableListOf<Call>()

    /** Atraso simulado de rede (tempo virtual). */
    var delayMs: (Call) -> Long = { 0L }

    var pageHandler: (Call) -> AppResult<CharacterPage> = { call -> AppResult.Success(page(call.page)) }

    var characterHandler: (Int) -> AppResult<Character> = { id -> AppResult.Success(character(id)) }

    override suspend fun getCharacters(page: Int, name: String?, status: CharacterStatus?): AppResult<CharacterPage> {
        val call = Call(page, name, status)
        calls += call
        try {
            delay(delayMs(call))
        } catch (e: CancellationException) {
            cancelledCalls += call
            throw e
        }
        return pageHandler(call)
    }

    val characterCalls = mutableListOf<Int>()
    val cancelledCharacterCalls = mutableListOf<Int>()

    override suspend fun getCharacter(id: Int): AppResult<Character> {
        characterCalls += id
        try {
            delay(delayMs(Call(page = 0, name = null, status = null)))
        } catch (e: CancellationException) {
            cancelledCharacterCalls += id
            throw e
        }
        return characterHandler(id)
    }
}

fun character(id: Int, name: String = "Character $id") = Character(
    id = id,
    name = name,
    status = CharacterStatus.ALIVE,
    species = "Human",
    type = "",
    gender = "Male",
    imageUrl = "https://rickandmortyapi.com/api/character/avatar/$id.jpeg",
    origin = Origin("Earth (C-137)", 1),
    location = Origin("Citadel of Ricks", 3),
    episodeIds = listOf(1),
)

/** Página [number] com [size] personagens de ids sequenciais; [lastPage] define o fim. */
fun page(number: Int, size: Int = 20, lastPage: Int = 3): CharacterPage = CharacterPage(
    characters = (1..size).map { character((number - 1) * size + it) },
    nextPage = if (number < lastPage) number + 1 else null,
    totalCount = size * lastPage,
)
