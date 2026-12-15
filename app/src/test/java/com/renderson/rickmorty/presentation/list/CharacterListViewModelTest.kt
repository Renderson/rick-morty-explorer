package com.renderson.rickmorty.presentation.list

import androidx.lifecycle.SavedStateHandle
import com.renderson.rickmorty.core.common.AppError
import com.renderson.rickmorty.core.common.AppResult
import com.renderson.rickmorty.domain.model.CharacterPage
import com.renderson.rickmorty.domain.model.CharacterStatus
import com.renderson.rickmorty.presentation.list.CharacterListUiState.Content
import com.renderson.rickmorty.presentation.list.CharacterListUiState.Empty
import com.renderson.rickmorty.presentation.list.CharacterListUiState.Error
import com.renderson.rickmorty.presentation.list.CharacterListUiState.Loading
import com.renderson.rickmorty.presentation.list.CharacterListViewModel.Companion.SEARCH_DEBOUNCE_MS
import com.renderson.rickmorty.testutil.FakeCharacterRepository
import com.renderson.rickmorty.testutil.FakeFavoritesRepository
import com.renderson.rickmorty.testutil.MainDispatcherRule
import com.renderson.rickmorty.testutil.character
import com.renderson.rickmorty.testutil.page
import app.cash.turbine.test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CharacterListViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = FakeCharacterRepository()
    private val favorites = FakeFavoritesRepository()

    private fun createViewModel(savedState: SavedStateHandle = SavedStateHandle()) =
        CharacterListViewModel(repository, favorites, savedState)

    private val CharacterListViewModel.content get() = uiState.value as Content

    @Test
    fun `carga inicial emite Loading e depois Content com a primeira pagina`() = runTest(mainRule.testDispatcher) {
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(Loading, awaitItem())
            val content = awaitItem() as Content
            assertEquals(20, content.characters.size)
            assertEquals("", content.query)
            assertTrue(content.canLoadMore)
        }
        assertEquals(listOf(FakeCharacterRepository.Call(1, null, null)), repository.calls)
    }

    @Test
    fun `falha na primeira pagina emite Error e retry recarrega`() = runTest(mainRule.testDispatcher) {
        repository.pageHandler = { AppResult.Failure(AppError.Network) }
        val viewModel = createViewModel()
        advanceUntilIdle()
        assertEquals(Error(AppError.Network), viewModel.uiState.value)

        repository.pageHandler = { AppResult.Success(page(it.page)) }
        viewModel.uiState.test {
            skipItems(1) // Error atual
            viewModel.onRetry()
            assertEquals(Loading, awaitItem())
            assertEquals(20, (awaitItem() as Content).characters.size)
        }
        assertEquals(2, repository.calls.size)
    }

    @Test
    fun `resultado vazio emite Empty com a query`() = runTest(mainRule.testDispatcher) {
        repository.pageHandler = { AppResult.Success(CharacterPage.EMPTY) }
        val viewModel = createViewModel()

        viewModel.onQueryChange("xyz")
        advanceUntilIdle()

        assertEquals(Empty("xyz"), viewModel.uiState.value)
    }

    @Test
    fun `onLoadMore acrescenta a proxima pagina ate o fim`() = runTest(mainRule.testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onLoadMore()
        advanceUntilIdle()
        assertEquals(40, viewModel.content.characters.size)
        assertTrue(viewModel.content.canLoadMore)

        viewModel.onLoadMore()
        advanceUntilIdle()
        assertEquals(60, viewModel.content.characters.size)
        assertTrue(viewModel.content.endReached)

        viewModel.onLoadMore() // fim: não deve chamar o repositório
        advanceUntilIdle()
        assertEquals(listOf(1, 2, 3), repository.calls.map { it.page })
    }

    @Test
    fun `rodape mostra carregando durante a paginacao`() = runTest(mainRule.testDispatcher) {
        repository.delayMs = { if (it.page > 1) 1_000 else 0 }
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onLoadMore()
        runCurrent()
        assertTrue(viewModel.content.isLoadingMore)

        viewModel.onLoadMore() // ignorado enquanto carrega
        advanceUntilIdle()
        assertEquals(listOf(1, 2), repository.calls.map { it.page })
        assertEquals(false, viewModel.content.isLoadingMore)
    }

    @Test
    fun `erro na paginacao mantem itens e permite retry da pagina`() = runTest(mainRule.testDispatcher) {
        repository.pageHandler = { call ->
            if (call.page == 2) AppResult.Failure(AppError.Http(500)) else AppResult.Success(page(call.page))
        }
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onLoadMore()
        advanceUntilIdle()
        assertEquals(20, viewModel.content.characters.size)
        assertEquals(AppError.Http(500), viewModel.content.loadMoreError)

        viewModel.onLoadMore() // não tenta sozinho enquanto há erro no rodapé
        advanceUntilIdle()
        assertEquals(2, repository.calls.size)

        repository.pageHandler = { AppResult.Success(page(it.page)) }
        viewModel.onRetryLoadMore()
        advanceUntilIdle()
        assertEquals(40, viewModel.content.characters.size)
        assertNull(viewModel.content.loadMoreError)
        assertEquals(listOf(1, 2, 2), repository.calls.map { it.page })
    }

    @Test
    fun `busca aplica debounce e consulta apenas o ultimo texto`() = runTest(mainRule.testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()
        repository.calls.clear()

        viewModel.onQueryChange("r")
        advanceTimeBy(100)
        viewModel.onQueryChange("ri")
        advanceTimeBy(100)
        viewModel.onQueryChange("rick")
        assertEquals("rick", viewModel.query.value) // campo atualiza na hora

        advanceTimeBy(SEARCH_DEBOUNCE_MS - 1)
        runCurrent()
        assertTrue(repository.calls.isEmpty())

        advanceUntilIdle()
        assertEquals(listOf(FakeCharacterRepository.Call(1, "rick", null)), repository.calls)
        assertEquals("rick", viewModel.content.query)
    }

    @Test
    fun `nova busca cancela a anterior em andamento`() = runTest(mainRule.testDispatcher) {
        repository.delayMs = { if (it.name == "morty") 5_000 else 0 }
        repository.pageHandler = { call ->
            AppResult.Success(CharacterPage(listOf(character(1, name = call.name ?: "")), null, 1))
        }
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onQueryChange("morty")
        advanceTimeBy(SEARCH_DEBOUNCE_MS + 1_000) // busca por "morty" em andamento
        assertEquals(Loading, viewModel.uiState.value)

        viewModel.onQueryChange("rick")
        advanceUntilIdle()

        assertEquals("rick", viewModel.content.characters.single().name)
        assertEquals("rick", viewModel.content.query)
    }

    @Test
    fun `query e aparada e espacos nao disparam nova busca`() = runTest(mainRule.testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onQueryChange("   ")
        advanceUntilIdle()
        assertEquals(1, repository.calls.size)

        viewModel.onQueryChange("  rick  ")
        advanceUntilIdle()
        assertEquals("rick", repository.calls.last().name)
    }

    @Test
    fun `limpar a busca recarrega sem debounce`() = runTest(mainRule.testDispatcher) {
        val viewModel = createViewModel(SavedStateHandle(mapOf("query" to "rick")))
        advanceUntilIdle()
        assertEquals("rick", repository.calls.single().name)

        viewModel.onQueryChange("")
        runCurrent()

        assertEquals(null, repository.calls.last().name)
    }

    @Test
    fun `paginacao continua com a mesma query`() = runTest(mainRule.testDispatcher) {
        val viewModel = createViewModel()
        viewModel.onQueryChange("rick")
        advanceUntilIdle()

        viewModel.onLoadMore()
        advanceUntilIdle()

        assertEquals(FakeCharacterRepository.Call(2, "rick", null), repository.calls.last())
    }

    @Test
    fun `favoritos do banco aparecem no Content e acompanham mudancas`() = runTest(mainRule.testDispatcher) {
        favorites.addFavorite(character(3))
        val viewModel = createViewModel()
        advanceUntilIdle()
        assertEquals(setOf(3), viewModel.content.favoriteIds)

        favorites.addFavorite(character(5))
        advanceUntilIdle()
        assertEquals(setOf(3, 5), viewModel.content.favoriteIds)
    }

    @Test
    fun `onToggleFavorite alterna o favorito sem recarregar a lista`() = runTest(mainRule.testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onToggleFavorite(character(2))
        advanceUntilIdle()
        assertEquals(setOf(2), viewModel.content.favoriteIds)

        viewModel.onToggleFavorite(character(2))
        advanceUntilIdle()
        assertEquals(emptySet<Int>(), viewModel.content.favoriteIds)
        assertEquals(20, viewModel.content.characters.size)
        assertEquals(1, repository.calls.size)
    }

    @Test
    fun `nova busca cancela a requisicao em andamento da busca anterior`() = runTest(mainRule.testDispatcher) {
        repository.delayMs = { if (it.name == "morty") 5_000 else 0 }
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onQueryChange("morty")
        advanceTimeBy(SEARCH_DEBOUNCE_MS + 100) // requisição de "morty" em voo
        viewModel.onQueryChange("rick")
        advanceUntilIdle()

        assertEquals(listOf(FakeCharacterRepository.Call(1, "morty", null)), repository.cancelledCalls)
        assertEquals("rick", viewModel.content.query)
    }

    @Test
    fun `nova busca cancela a paginacao em andamento e descarta o resultado`() = runTest(mainRule.testDispatcher) {
        repository.delayMs = { if (it.page == 2) 5_000 else 0 }
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onLoadMore()
        runCurrent()
        assertTrue(viewModel.content.isLoadingMore)

        viewModel.onQueryChange("rick")
        advanceUntilIdle()

        assertEquals(listOf(FakeCharacterRepository.Call(2, null, null)), repository.cancelledCalls)
        assertEquals("rick", viewModel.content.query)
        assertEquals(20, viewModel.content.characters.size)
        assertEquals(false, viewModel.content.isLoadingMore)
    }

    @Test
    fun `pagina da busca antiga carregada durante o debounce nao se mistura a nova busca`() =
        runTest(mainRule.testDispatcher) {
            val viewModel = createViewModel()
            advanceUntilIdle()

            viewModel.onQueryChange("rick")
            viewModel.onLoadMore() // usuário ainda rolando a lista antiga enquanto digita
            advanceUntilIdle()

            assertEquals(listOf(1, 2, 1), repository.calls.map { it.page })
            assertEquals("rick", repository.calls.last().name)
            assertEquals("rick", viewModel.content.query)
            assertEquals((1..20).toList(), viewModel.content.characters.map { it.id })
        }

    @Test
    fun `query e restaurada do SavedStateHandle apos morte de processo`() = runTest(mainRule.testDispatcher) {
        val savedState = SavedStateHandle(mapOf("query" to "summer"))
        val viewModel = createViewModel(savedState)
        advanceUntilIdle()

        assertEquals("summer", viewModel.query.value)
        assertEquals(FakeCharacterRepository.Call(1, "summer", null), repository.calls.single())

        viewModel.onQueryChange("beth")
        assertEquals("beth", savedState.get<String>("query"))
    }

    @Test
    fun `filtro de status recarrega da primeira pagina sem debounce`() = runTest(mainRule.testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onStatusFilterChange(CharacterStatus.DEAD)
        runCurrent() // sem esperar o debounce da busca

        assertEquals(FakeCharacterRepository.Call(1, null, CharacterStatus.DEAD), repository.calls.last())
        advanceUntilIdle()
        assertEquals(CharacterStatus.DEAD, viewModel.content.status)
        assertEquals(CharacterStatus.DEAD, viewModel.statusFilter.value)
    }

    @Test
    fun `filtro e busca sao combinados inclusive na paginacao`() = runTest(mainRule.testDispatcher) {
        val viewModel = createViewModel()
        viewModel.onStatusFilterChange(CharacterStatus.ALIVE)
        viewModel.onQueryChange("rick")
        advanceUntilIdle()

        viewModel.onLoadMore()
        advanceUntilIdle()

        assertEquals(
            listOf(
                FakeCharacterRepository.Call(1, "rick", CharacterStatus.ALIVE),
                FakeCharacterRepository.Call(2, "rick", CharacterStatus.ALIVE),
            ),
            repository.calls.takeLast(2),
        )
        assertEquals(40, viewModel.content.characters.size)
    }

    @Test
    fun `trocar o filtro cancela a paginacao em andamento`() = runTest(mainRule.testDispatcher) {
        repository.delayMs = { if (it.page == 2) 5_000 else 0 }
        val viewModel = createViewModel()
        advanceUntilIdle()
        viewModel.onLoadMore()
        runCurrent()

        viewModel.onStatusFilterChange(CharacterStatus.UNKNOWN)
        advanceUntilIdle()

        assertEquals(listOf(FakeCharacterRepository.Call(2, null, null)), repository.cancelledCalls)
        assertEquals(CharacterStatus.UNKNOWN, viewModel.content.status)
        assertEquals(20, viewModel.content.characters.size)
    }

    @Test
    fun `resultado vazio com filtro guarda o status e limpar filtros recarrega tudo`() =
        runTest(mainRule.testDispatcher) {
            repository.pageHandler = {
                if (it.status != null) AppResult.Success(CharacterPage.EMPTY) else AppResult.Success(page(it.page))
            }
            val viewModel = createViewModel()
            viewModel.onQueryChange("xyz")
            viewModel.onStatusFilterChange(CharacterStatus.DEAD)
            advanceUntilIdle()

            val empty = viewModel.uiState.value as Empty
            assertEquals(Empty("xyz", CharacterStatus.DEAD), empty)
            assertTrue(empty.hasFilters)

            viewModel.onClearFilters()
            advanceUntilIdle()

            assertEquals("", viewModel.query.value)
            assertNull(viewModel.statusFilter.value)
            assertEquals(FakeCharacterRepository.Call(1, null, null), repository.calls.last())
            assertEquals(20, viewModel.content.characters.size)
        }

    @Test
    fun `filtro e restaurado do SavedStateHandle e salvo pelo nome do enum`() = runTest(mainRule.testDispatcher) {
        val savedState = SavedStateHandle(mapOf("status" to "ALIVE"))
        val viewModel = createViewModel(savedState)
        assertEquals(CharacterStatus.ALIVE, viewModel.statusFilter.value)
        advanceUntilIdle()

        assertEquals(FakeCharacterRepository.Call(1, null, CharacterStatus.ALIVE), repository.calls.single())

        viewModel.onStatusFilterChange(null)
        assertNull(savedState.get<String>("status"))
    }

    @Test
    fun `lista salva vira Content desatualizado sem paginacao`() = runTest(mainRule.testDispatcher) {
        repository.pageHandler = {
            AppResult.Success(page(1).copy(nextPage = null, staleBecause = AppError.Network))
        }
        val viewModel = createViewModel()
        advanceUntilIdle()

        val content = viewModel.content
        assertEquals(AppError.Network, content.staleBecause)
        assertTrue(content.endReached)

        viewModel.onLoadMore()
        advanceUntilIdle()
        assertEquals(1, repository.calls.size)

        repository.pageHandler = { AppResult.Success(page(it.page)) }
        viewModel.onRetry()
        advanceUntilIdle()
        assertNull(viewModel.content.staleBecause)
        assertTrue(viewModel.content.canLoadMore)
    }

    @Test
    fun `Content traz o total de resultados informado pela API`() = runTest(mainRule.testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        assertEquals(60, viewModel.content.totalCount)
        assertEquals(20, viewModel.content.characters.size)
    }
}
