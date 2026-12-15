package com.renderson.rickmorty.data.mapper

import com.renderson.rickmorty.data.remote.dto.CharacterPageDto
import com.renderson.rickmorty.data.remote.dto.LocationRefDto
import com.renderson.rickmorty.domain.model.CharacterPage
import com.renderson.rickmorty.domain.model.CharacterStatus
import com.renderson.rickmorty.domain.model.Origin
import com.renderson.rickmorty.testutil.characterDto
import com.renderson.rickmorty.testutil.characterPageDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CharacterMapperTest {

    @Test
    fun `mapeia personagem completo`() {
        val character = characterDto(status = "Dead").toDomain()

        assertEquals(1, character.id)
        assertEquals("Rick Sanchez", character.name)
        assertEquals(CharacterStatus.DEAD, character.status)
        assertEquals("Human", character.species)
        assertEquals("Male", character.gender)
        assertEquals("https://rickandmortyapi.com/api/character/avatar/1.jpeg", character.imageUrl)
        assertEquals(Origin(name = "Earth (C-137)", id = 1), character.origin)
        assertEquals(Origin(name = "Citadel of Ricks", id = 3), character.location)
        assertEquals(listOf(1, 28), character.episodeIds)
    }

    @Test
    fun `local desconhecido com url vazia tem id nulo`() {
        val character = characterDto(origin = LocationRefDto(name = "unknown", url = "")).toDomain()

        assertEquals(Origin(name = "unknown", id = null), character.origin)
    }

    @Test
    fun `urls de episodio invalidas sao descartadas`() {
        val character = characterDto(
            episode = listOf("https://rickandmortyapi.com/api/episode/5/", "lixo", ""),
        ).toDomain()

        assertEquals(listOf(5), character.episodeIds)
    }

    @Test
    fun `pagina extrai numero da proxima pagina mantendo filtros`() {
        val page = characterPageDto(
            next = "https://rickandmortyapi.com/api/character?page=3&name=rick&status=alive",
            count = 29,
        ).toDomain()

        assertEquals(3, page.nextPage)
        assertTrue(page.hasNextPage)
        assertEquals(29, page.totalCount)
        assertEquals(1, page.characters.size)
    }

    @Test
    fun `ultima pagina nao tem proxima`() {
        val page = characterPageDto(next = null).toDomain()

        assertNull(page.nextPage)
        assertFalse(page.hasNextPage)
    }

    @Test
    fun `pagina vazia da busca sem resultado vira CharacterPage EMPTY`() {
        assertEquals(CharacterPage.EMPTY, CharacterPageDto.EMPTY.toDomain())
    }
}
