package com.renderson.rickmorty.data.repository

import com.renderson.rickmorty.core.common.AppError
import com.renderson.rickmorty.core.common.AppResult
import com.renderson.rickmorty.data.remote.CharacterRemoteDataSource
import com.renderson.rickmorty.data.remote.dto.CharacterPageDto
import com.renderson.rickmorty.domain.model.CharacterPage
import com.renderson.rickmorty.domain.model.CharacterStatus
import com.renderson.rickmorty.testutil.characterDto
import com.renderson.rickmorty.testutil.characterPageDto
import com.renderson.rickmorty.testutil.createApi
import com.renderson.rickmorty.testutil.jsonResponse
import com.renderson.rickmorty.core.common.Clock
import com.renderson.rickmorty.data.local.dao.CharacterCacheDao
import com.renderson.rickmorty.data.local.dao.FavoriteDao
import com.renderson.rickmorty.data.local.entity.CachedListEntity
import com.renderson.rickmorty.data.mapper.toCachedEntities
import com.renderson.rickmorty.data.mapper.toDomain
import com.renderson.rickmorty.data.mapper.toFavoriteEntity
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class CharacterRepositoryImplTest {

    private val remote = mockk<CharacterRemoteDataSource>()
    private val cacheDao = mockk<CharacterCacheDao>(relaxUnitFun = true)
    private val favoriteDao = mockk<FavoriteDao>()
    private val clock = Clock { 1_000L }
    private val repository = CharacterRepositoryImpl(remote, cacheDao, favoriteDao, clock)

    @Before
    fun setUp() {
        coEvery { cacheDao.getList(any()) } returns null
        coEvery { cacheDao.getCharacters(any()) } returns emptyList()
        coEvery { cacheDao.findCharacter(any()) } returns null
        coEvery { favoriteDao.getById(any()) } returns null
    }

    @Test
    fun `getCharacters mapeia a pagina e repassa filtros com o valor da API`() = runTest {
        coEvery { remote.getCharacters(2, "rick", "dead") } returns characterPageDto(
            next = "https://rickandmortyapi.com/api/character?page=3&name=rick&status=dead",
        )

        val result = repository.getCharacters(page = 2, name = "rick", status = CharacterStatus.DEAD)

        val page = (result as AppResult.Success).data
        assertEquals(3, page.nextPage)
        assertEquals("Rick Sanchez", page.characters.single().name)
        coVerify(exactly = 1) { remote.getCharacters(2, "rick", "dead") }
    }

    @Test
    fun `getCharacters sem status envia filtro nulo`() = runTest {
        coEvery { remote.getCharacters(1, null, null) } returns CharacterPageDto.EMPTY

        val result = repository.getCharacters(page = 1)

        assertEquals(AppResult.Success(CharacterPage.EMPTY), result)
    }

    @Test
    fun `sem conexao vira falha Network`() = runTest {
        coEvery { remote.getCharacters(any(), any(), any()) } throws IOException("offline")

        assertEquals(AppResult.Failure(AppError.Network), repository.getCharacters(page = 1))
    }

    @Test
    fun `erro HTTP vira falha Http`() = runTest {
        coEvery { remote.getCharacter(999) } throws
            HttpException(Response.error<Any>(404, "".toResponseBody(null)))

        assertEquals(AppResult.Failure(AppError.Http(404)), repository.getCharacter(999))
    }

    @Test
    fun `getCharacter mapeia o personagem`() = runTest {
        coEvery { remote.getCharacter(7) } returns characterDto(id = 7, name = "Abradolf Lincler")

        val result = repository.getCharacter(7)

        assertEquals("Abradolf Lincler", (result as AppResult.Success).data.name)
    }

    @Test
    fun `integracao com MockWebServer - busca sem resultado e resposta invalida`() = runTest {
        val server = MockWebServer().apply { start() }
        try {
            val repo = CharacterRepositoryImpl(
                CharacterRemoteDataSource(server.createApi()),
                cacheDao,
                favoriteDao,
                clock,
            )
            server.enqueue(jsonResponse("responses/not_found.json", code = 404))
            server.enqueue(MockResponse().setBody("{ isso nao e json"))

            assertEquals(AppResult.Success(CharacterPage.EMPTY), repo.getCharacters(page = 1, name = "xyz"))
            val invalid = repo.getCharacters(page = 1)
            assertTrue((invalid as AppResult.Failure).error is AppError.Unknown)
        } finally {
            server.shutdown()
        }
    }

    // --- Cache offline ---

    @Test
    fun `primeira pagina recebida substitui a lista no cache`() = runTest {
        coEvery { remote.getCharacters(1, "Rick ", "alive") } returns characterPageDto(
            next = "https://rickandmortyapi.com/api/character?page=2",
        )

        val page = (repository.getCharacters(1, "Rick ", CharacterStatus.ALIVE) as AppResult.Success).data

        val key = CharacterRepositoryImpl.listKey("rick", CharacterStatus.ALIVE)
        coVerify(exactly = 1) {
            cacheDao.replaceList(
                CachedListEntity(listKey = key, nextPage = 2, totalCount = page.totalCount, updatedAt = 1_000L),
                page.characters.toCachedEntities(key),
                CharacterRepositoryImpl.MAX_CACHED_LISTS,
            )
        }
        coVerify(exactly = 0) { cacheDao.appendPage(any(), any()) }
    }

    @Test
    fun `paginas seguintes sao acrescentadas ao cache`() = runTest {
        coEvery { remote.getCharacters(2, null, null) } returns characterPageDto(next = null)

        repository.getCharacters(page = 2)

        coVerify(exactly = 1) { cacheDao.appendPage(match { it.nextPage == null && it.listKey == "|" }, any()) }
        coVerify(exactly = 0) { cacheDao.replaceList(any(), any(), any()) }
    }

    @Test
    fun `busca sem resultado nao mexe no cache`() = runTest {
        coEvery { remote.getCharacters(1, "xyz", null) } returns CharacterPageDto.EMPTY

        repository.getCharacters(page = 1, name = "xyz")

        coVerify(exactly = 0) { cacheDao.replaceList(any(), any(), any()) }
    }

    @Test
    fun `primeira pagina sem rede devolve a lista salva marcada como desatualizada`() = runTest {
        val key = CharacterRepositoryImpl.listKey(null, CharacterStatus.DEAD)
        val saved = listOf(characterDto(id = 1).toDomain(), characterDto(id = 2).toDomain())
        coEvery { remote.getCharacters(1, null, "dead") } throws IOException("offline")
        coEvery { cacheDao.getList(key) } returns CachedListEntity(key, nextPage = 5, totalCount = 90, updatedAt = 1L)
        coEvery { cacheDao.getCharacters(key) } returns saved.toCachedEntities(key)

        val page = (repository.getCharacters(1, status = CharacterStatus.DEAD) as AppResult.Success).data

        assertEquals(saved, page.characters)
        assertEquals(AppError.Network, page.staleBecause)
        assertEquals(90, page.totalCount)
        assertNull("sem rede nao ha como paginar", page.nextPage)
    }

    @Test
    fun `sem rede e sem cache a falha e mantida`() = runTest {
        coEvery { remote.getCharacters(any(), any(), any()) } throws IOException("offline")

        assertEquals(AppResult.Failure(AppError.Network), repository.getCharacters(page = 1, name = "beth"))
    }

    @Test
    fun `falha em paginas seguintes nao usa o cache`() = runTest {
        coEvery { remote.getCharacters(2, null, null) } throws IOException("offline")
        coEvery { cacheDao.getList(any()) } returns CachedListEntity("|", nextPage = 3, totalCount = 60, updatedAt = 1L)

        assertEquals(AppResult.Failure(AppError.Network), repository.getCharacters(page = 2))
        coVerify(exactly = 0) { cacheDao.getCharacters(any()) }
    }

    @Test
    fun `chave da lista ignora maiusculas e espacos nas pontas`() {
        assertEquals(
            CharacterRepositoryImpl.listKey("rick", CharacterStatus.ALIVE),
            CharacterRepositoryImpl.listKey("  RICK ", CharacterStatus.ALIVE),
        )
        assertEquals("|", CharacterRepositoryImpl.listKey(null, null))
        assertTrue(CharacterRepositoryImpl.listKey("rick", null) != CharacterRepositoryImpl.listKey("rick", CharacterStatus.DEAD))
    }

    @Test
    fun `detalhe sem rede usa o personagem do cache`() = runTest {
        val cached = characterDto(id = 7, name = "Abradolf Lincler").toDomain()
        coEvery { remote.getCharacter(7) } throws IOException("offline")
        coEvery { cacheDao.findCharacter(7) } returns listOf(cached).toCachedEntities("|").single()

        assertEquals(AppResult.Success(cached), repository.getCharacter(7))
    }

    @Test
    fun `detalhe sem rede e fora do cache usa o favorito`() = runTest {
        val favorite = characterDto(id = 8, name = "Squanchy").toDomain()
        coEvery { remote.getCharacter(8) } throws IOException("offline")
        coEvery { favoriteDao.getById(8) } returns favorite.toFavoriteEntity(addedAt = 1L)

        assertEquals(AppResult.Success(favorite), repository.getCharacter(8))
    }

    @Test
    fun `detalhe sem rede e sem copia salva mantem a falha`() = runTest {
        coEvery { remote.getCharacter(9) } throws IOException("offline")

        assertEquals(AppResult.Failure(AppError.Network), repository.getCharacter(9))
    }
}
