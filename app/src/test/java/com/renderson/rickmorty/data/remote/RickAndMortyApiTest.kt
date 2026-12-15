package com.renderson.rickmorty.data.remote

import com.renderson.rickmorty.data.remote.api.RickAndMortyApi
import com.renderson.rickmorty.testutil.createApi
import com.renderson.rickmorty.testutil.jsonResponse
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class RickAndMortyApiTest {

    private lateinit var server: MockWebServer
    private lateinit var api: RickAndMortyApi

    @Before
    fun setUp() {
        server = MockWebServer().apply { start() }
        api = server.createApi()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `getCharacters envia page, name e status na query`() = runTest {
        server.enqueue(jsonResponse("responses/character_page.json"))

        api.getCharacters(page = 2, name = "rick", status = "alive")

        val request = server.takeRequest()
        assertEquals("GET", request.method)
        assertEquals("/character", request.requestUrl?.encodedPath)
        assertEquals("2", request.requestUrl?.queryParameter("page"))
        assertEquals("rick", request.requestUrl?.queryParameter("name"))
        assertEquals("alive", request.requestUrl?.queryParameter("status"))
    }

    @Test
    fun `getCharacters omite filtros nulos`() = runTest {
        server.enqueue(jsonResponse("responses/character_page.json"))

        api.getCharacters(page = 1)

        val url = server.takeRequest().requestUrl!!
        assertEquals(setOf("page"), url.queryParameterNames)
    }

    @Test
    fun `getCharacters desserializa info e resultados ignorando campos desconhecidos`() = runTest {
        server.enqueue(jsonResponse("responses/character_page.json"))

        val page = api.getCharacters(page = 1)

        assertEquals(826, page.info.count)
        assertEquals(42, page.info.pages)
        assertEquals("https://rickandmortyapi.com/api/character?page=2", page.info.next)
        assertNull(page.info.prev)
        assertEquals(2, page.results.size)

        val morty = page.results[1]
        assertEquals(2, morty.id)
        assertEquals("Morty Smith", morty.name)
        assertEquals("unknown", morty.origin.name)
        assertEquals("", morty.origin.url)
        assertEquals(1, morty.episode.size)
    }

    @Test
    fun `getCharacter chama o path com id e desserializa o personagem`() = runTest {
        server.enqueue(jsonResponse("responses/character.json"))

        val character = api.getCharacter(1)

        assertEquals("/character/1", server.takeRequest().requestUrl?.encodedPath)
        assertEquals(1, character.id)
        assertEquals("Rick Sanchez", character.name)
        assertEquals("Alive", character.status)
        assertEquals("Human", character.species)
        assertEquals("Male", character.gender)
        assertEquals("Earth (C-137)", character.origin.name)
        assertEquals("Citadel of Ricks", character.location.name)
        assertEquals("https://rickandmortyapi.com/api/character/avatar/1.jpeg", character.image)
    }
}
