package com.renderson.rickmorty.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.renderson.rickmorty.core.database.AppDatabase
import com.renderson.rickmorty.data.local.dao.CharacterCacheDao
import com.renderson.rickmorty.data.local.entity.CachedCharacterEntity
import com.renderson.rickmorty.data.local.entity.CachedListEntity
import com.renderson.rickmorty.data.local.entity.CharacterSnapshot
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Teste instrumentado do cache de listas contra um banco Room em memória. */
@RunWith(AndroidJUnit4::class)
class CharacterCacheDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: CharacterCacheDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.characterCacheDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun replaceListSubstituiOsPersonagensDaMesmaLista() = runTest {
        dao.replaceList(list("rick|", updatedAt = 1), characters("rick|", 1, 2, 3), keep = 5)
        dao.replaceList(list("rick|", updatedAt = 2), characters("rick|", 9), keep = 5)

        assertEquals(listOf(9), dao.getCharacters("rick|").map { it.character.id })
        assertEquals(2L, dao.getList("rick|")?.updatedAt)
    }

    @Test
    fun appendPageContinuaAPosicaoEAtualizaAProximaPagina() = runTest {
        dao.replaceList(list("|", nextPage = 2), characters("|", 1, 2), keep = 5)

        dao.appendPage(list("|", nextPage = 3), characters("|", 3, 4))

        val saved = dao.getCharacters("|")
        assertEquals(listOf(1, 2, 3, 4), saved.map { it.character.id })
        assertEquals(listOf(0, 1, 2, 3), saved.map { it.position })
        assertEquals(3, dao.getList("|")?.nextPage)
    }

    @Test
    fun appendPageSemPrimeiraPaginaEIgnorado() = runTest {
        dao.appendPage(list("|", nextPage = 3), characters("|", 3, 4))

        assertNull(dao.getList("|"))
        assertEquals(emptyList<CachedCharacterEntity>(), dao.getCharacters("|"))
    }

    @Test
    fun mantemSoAsListasMaisRecentes() = runTest {
        (1..4).forEach { n -> dao.replaceList(list("q$n|", updatedAt = n.toLong()), characters("q$n|", n), keep = 3) }

        assertNull(dao.getList("q1|"))
        assertEquals(emptyList<CachedCharacterEntity>(), dao.getCharacters("q1|"))
        assertEquals(listOf(4), dao.getCharacters("q4|").map { it.character.id })
    }

    @Test
    fun findCharacterAchaEmQualquerLista() = runTest {
        dao.replaceList(list("a|"), characters("a|", 1), keep = 5)
        dao.replaceList(list("b|"), characters("b|", 42), keep = 5)

        assertEquals("Character 42", dao.findCharacter(42)?.character?.name)
        assertNull(dao.findCharacter(7))
    }

    private fun list(key: String, nextPage: Int? = null, updatedAt: Long = 1L) =
        CachedListEntity(listKey = key, nextPage = nextPage, totalCount = 100, updatedAt = updatedAt)

    private fun characters(key: String, vararg ids: Int) = ids.mapIndexed { index, id ->
        CachedCharacterEntity(
            listKey = key,
            position = index,
            character = CharacterSnapshot(
                id = id,
                name = "Character $id",
                status = "ALIVE",
                species = "Human",
                type = "",
                gender = "Male",
                imageUrl = "https://example.com/$id.jpeg",
                originName = "Earth",
                originId = 1,
                locationName = "Citadel",
                locationId = 3,
                episodeIds = listOf(1, 2),
            ),
        )
    }
}
