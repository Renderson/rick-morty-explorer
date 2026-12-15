package com.renderson.rickmorty.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import com.renderson.rickmorty.core.database.AppDatabase
import com.renderson.rickmorty.data.local.dao.FavoriteDao
import com.renderson.rickmorty.data.local.entity.FavoriteCharacterEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Teste instrumentado do DAO contra um banco Room em memória. */
@RunWith(AndroidJUnit4::class)
class FavoriteDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: FavoriteDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.favoriteDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun observeAllOrdenaDoMaisRecenteParaOMaisAntigo() = runTest {
        dao.upsert(entity(id = 1, addedAt = 10))
        dao.upsert(entity(id = 2, addedAt = 30))
        dao.upsert(entity(id = 3, addedAt = 20))

        dao.observeAll().test {
            assertEquals(listOf(2, 3, 1), awaitItem().map { it.id })
        }
    }

    @Test
    fun upsertSubstituiEPreservaListaDeEpisodios() = runTest {
        dao.upsert(entity(id = 1, addedAt = 10, name = "Antigo"))
        dao.upsert(entity(id = 1, addedAt = 20, name = "Novo", episodeIds = listOf(1, 28)))

        dao.observeAll().test {
            val stored = awaitItem().single()
            assertEquals("Novo", stored.name)
            assertEquals(listOf(1, 28), stored.episodeIds)
        }
    }

    @Test
    fun observeIsFavoriteReageAInsercaoERemocao() = runTest {
        dao.observeIsFavorite(1).test {
            assertFalse(awaitItem())
            dao.upsert(entity(id = 1, addedAt = 10))
            assertTrue(awaitItem())
            dao.delete(1)
            assertFalse(awaitItem())
        }
    }

    @Test
    fun isFavoriteEObserveIds() = runTest {
        dao.upsert(entity(id = 4, addedAt = 10))
        dao.upsert(entity(id = 9, addedAt = 20))

        assertTrue(dao.isFavorite(4))
        assertFalse(dao.isFavorite(5))
        dao.observeIds().test {
            assertEquals(setOf(4, 9), awaitItem().toSet())
        }
    }

    @Test
    fun toggleAlternaEntreFavoritoENaoFavorito() = runTest {
        assertTrue(dao.toggle(entity(id = 7, addedAt = 10)))
        assertTrue(dao.isFavorite(7))

        assertFalse(dao.toggle(entity(id = 7, addedAt = 20)))
        assertFalse(dao.isFavorite(7))
    }

    @Test
    fun togglesConcorrentesNaoDuplicamNemPerdemEstado() = runTest {
        // Número par de toques simultâneos deve terminar no estado inicial.
        coroutineScope {
            repeat(10) { launch(Dispatchers.IO) { dao.toggle(entity(id = 3, addedAt = 10)) } }
        }

        assertFalse(dao.isFavorite(3))
    }

    private fun entity(
        id: Int,
        addedAt: Long,
        name: String = "Character $id",
        episodeIds: List<Int> = listOf(1),
    ) = FavoriteCharacterEntity(
        id = id,
        name = name,
        status = "ALIVE",
        species = "Human",
        type = "",
        gender = "Male",
        imageUrl = "https://rickandmortyapi.com/api/character/avatar/$id.jpeg",
        originName = "Earth (C-137)",
        originId = 1,
        locationName = "Citadel of Ricks",
        locationId = 3,
        episodeIds = episodeIds,
        addedAt = addedAt,
    )
}
