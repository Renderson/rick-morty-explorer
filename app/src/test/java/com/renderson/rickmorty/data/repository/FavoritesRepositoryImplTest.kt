package com.renderson.rickmorty.data.repository

import app.cash.turbine.test
import com.renderson.rickmorty.data.local.dao.FavoriteDao
import com.renderson.rickmorty.data.local.entity.FavoriteCharacterEntity
import com.renderson.rickmorty.data.mapper.toFavoriteEntity
import com.renderson.rickmorty.testutil.character
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FavoritesRepositoryImplTest {

    private val dao = mockk<FavoriteDao>(relaxUnitFun = true)
    private val repository = FavoritesRepositoryImpl(dao, clock = { 1_000L })

    @Test
    fun `addFavorite salva o snapshot com o horario do clock`() = runTest {
        val saved = slot<FavoriteCharacterEntity>()
        coEvery { dao.upsert(capture(saved)) } returns Unit

        repository.addFavorite(character(5))

        assertEquals(character(5).toFavoriteEntity(addedAt = 1_000L), saved.captured)
    }

    @Test
    fun `toggle adiciona quando nao e favorito`() = runTest {
        coEvery { dao.isFavorite(5) } returns false

        assertTrue(repository.toggleFavorite(character(5)))
        coVerify { dao.upsert(any()) }
        coVerify(exactly = 0) { dao.delete(any()) }
    }

    @Test
    fun `toggle remove quando ja e favorito`() = runTest {
        coEvery { dao.isFavorite(5) } returns true

        assertFalse(repository.toggleFavorite(character(5)))
        coVerify { dao.delete(5) }
        coVerify(exactly = 0) { dao.upsert(any()) }
    }

    @Test
    fun `observeFavorites converte entidades para dominio mantendo a ordem`() = runTest {
        every { dao.observeAll() } returns flowOf(
            listOf(character(2).toFavoriteEntity(20L), character(1).toFavoriteEntity(10L)),
        )

        repository.observeFavorites().test {
            assertEquals(listOf(character(2), character(1)), awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `observeFavoriteIds emite conjunto e ignora repeticoes`() = runTest {
        every { dao.observeIds() } returns flowOf(listOf(1, 2), listOf(2, 1), listOf(3))

        repository.observeFavoriteIds().test {
            assertEquals(setOf(1, 2), awaitItem())
            assertEquals(setOf(3), awaitItem())
            awaitComplete()
        }
    }
}
