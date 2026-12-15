package com.renderson.rickmorty.data.mapper

import com.renderson.rickmorty.domain.model.Character
import com.renderson.rickmorty.domain.model.CharacterStatus
import com.renderson.rickmorty.domain.model.Origin
import org.junit.Assert.assertEquals
import org.junit.Test

class CacheMapperTest {

    private val character = Character(
        id = 2,
        name = "Morty Smith",
        status = CharacterStatus.DEAD,
        species = "Human",
        type = "",
        gender = "Male",
        imageUrl = "https://rickandmortyapi.com/api/character/avatar/2.jpeg",
        origin = Origin(name = "unknown", id = null),
        location = Origin(name = "Citadel of Ricks", id = 3),
        episodeIds = listOf(1, 2, 3),
    )

    @Test
    fun `snapshot ida e volta preserva o personagem`() {
        assertEquals(character, character.toSnapshot().toDomain())
    }

    @Test
    fun `entidades da pagina guardam a chave e a ordem da API`() {
        val entities = listOf(character, character.copy(id = 3)).toCachedEntities("rick|ALIVE")

        assertEquals(listOf(0, 1), entities.map { it.position })
        assertEquals(setOf("rick|ALIVE"), entities.map { it.listKey }.toSet())
        assertEquals(listOf(2, 3), entities.map { it.toDomain().id })
    }

    @Test
    fun `favorito e cache compartilham o mesmo snapshot`() {
        assertEquals(character.toSnapshot(), character.toFavoriteEntity(addedAt = 5L).toSnapshot())
    }
}
