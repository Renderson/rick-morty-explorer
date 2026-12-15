package com.renderson.rickmorty.data.mapper

import com.renderson.rickmorty.domain.model.CharacterStatus
import com.renderson.rickmorty.domain.model.Origin
import com.renderson.rickmorty.testutil.character
import org.junit.Assert.assertEquals
import org.junit.Test

class FavoriteMapperTest {

    @Test
    fun `ida e volta preserva todos os campos`() {
        val original = character(7).copy(
            status = CharacterStatus.DEAD,
            type = "Parasite",
            origin = Origin("unknown", null),
            location = Origin("Earth (Replacement Dimension)", 20),
            episodeIds = listOf(1, 28, 51),
        )

        val entity = original.toFavoriteEntity(addedAt = 123L)

        assertEquals(123L, entity.addedAt)
        assertEquals("DEAD", entity.status)
        assertEquals(original, entity.toDomain())
    }

    @Test
    fun `status desconhecido no banco vira UNKNOWN`() {
        val entity = character(1).toFavoriteEntity(addedAt = 0L).copy(status = "ZOMBIE")

        assertEquals(CharacterStatus.UNKNOWN, entity.toDomain().status)
    }
}
