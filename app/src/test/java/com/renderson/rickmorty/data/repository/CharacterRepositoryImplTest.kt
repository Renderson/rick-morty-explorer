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
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class CharacterRepositoryImplTest {

    private val remote = mockk<CharacterRemoteDataSource>()
    private val repository = CharacterRepositoryImpl(remote)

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
            val repo = CharacterRepositoryImpl(CharacterRemoteDataSource(server.createApi()))
            server.enqueue(jsonResponse("responses/not_found.json", code = 404))
            server.enqueue(MockResponse().setBody("{ isso nao e json"))

            assertEquals(AppResult.Success(CharacterPage.EMPTY), repo.getCharacters(page = 1, name = "xyz"))
            val invalid = repo.getCharacters(page = 1)
            assertTrue((invalid as AppResult.Failure).error is AppError.Unknown)
        } finally {
            server.shutdown()
        }
    }
}
