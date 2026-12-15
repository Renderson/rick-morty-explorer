package com.renderson.rickmorty.data.remote

import com.renderson.rickmorty.data.remote.dto.CharacterPageDto
import com.renderson.rickmorty.testutil.createApi
import com.renderson.rickmorty.testutil.jsonResponse
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException

class CharacterRemoteDataSourceTest {

    private lateinit var server: MockWebServer
    private lateinit var dataSource: CharacterRemoteDataSource

    @Before
    fun setUp() {
        server = MockWebServer().apply { start() }
        dataSource = CharacterRemoteDataSource(server.createApi())
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `busca sem resultado (404) retorna pagina vazia`() = runTest {
        server.enqueue(jsonResponse("responses/not_found.json", code = 404))

        val page = dataSource.getCharacters(page = 1, name = "xyzxyz")

        assertEquals(CharacterPageDto.EMPTY, page)
        assertTrue(page.results.isEmpty())
    }

    @Test
    fun `nome vazio ou com espacos nao e enviado e nome e aparado`() = runTest {
        server.enqueue(jsonResponse("responses/character_page.json"))
        server.enqueue(jsonResponse("responses/character_page.json"))

        dataSource.getCharacters(page = 1, name = "   ", status = "")
        dataSource.getCharacters(page = 1, name = "  rick ")

        assertEquals(setOf("page"), server.takeRequest().requestUrl!!.queryParameterNames)
        assertEquals("rick", server.takeRequest().requestUrl!!.queryParameter("name"))
    }

    @Test
    fun `erro de servidor na lista e propagado`() = runTest {
        server.enqueue(MockResponse().setResponseCode(500))

        try {
            dataSource.getCharacters(page = 1)
            fail("Esperava HttpException")
        } catch (e: HttpException) {
            assertEquals(500, e.code())
        }
    }

    @Test
    fun `404 no detalhe nao e convertido e e propagado`() = runTest {
        server.enqueue(jsonResponse("responses/not_found.json", code = 404))

        try {
            dataSource.getCharacter(999_999)
            fail("Esperava HttpException")
        } catch (e: HttpException) {
            assertEquals(404, e.code())
        }
    }
}
