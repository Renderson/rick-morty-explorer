package com.renderson.rickmorty.presentation.favorites

import app.cash.turbine.test
import com.renderson.rickmorty.testutil.FakeFavoritesRepository
import com.renderson.rickmorty.testutil.MainDispatcherRule
import com.renderson.rickmorty.testutil.character
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    @Test
    fun `sem favoritos emite Empty`() = runTest(mainRule.testDispatcher) {
        val viewModel = FavoritesViewModel(FakeFavoritesRepository())

        viewModel.uiState.test {
            assertEquals(FavoritesUiState.Loading, awaitItem())
            assertEquals(FavoritesUiState.Empty, awaitItem())
        }
    }

    @Test
    fun `lista favoritos na ordem do repositorio e reage a novos`() = runTest(mainRule.testDispatcher) {
        val repository = FakeFavoritesRepository(listOf(character(2), character(1)))
        val viewModel = FavoritesViewModel(repository)

        viewModel.uiState.test {
            assertEquals(FavoritesUiState.Loading, awaitItem())
            assertEquals(FavoritesUiState.Content(listOf(character(2), character(1))), awaitItem())

            repository.addFavorite(character(9))
            assertEquals(
                FavoritesUiState.Content(listOf(character(9), character(2), character(1))),
                awaitItem(),
            )
        }
    }

    @Test
    fun `remover o ultimo favorito volta para Empty`() = runTest(mainRule.testDispatcher) {
        val repository = FakeFavoritesRepository(listOf(character(1)))
        val viewModel = FavoritesViewModel(repository)

        viewModel.uiState.test {
            skipItems(1) // Loading
            assertEquals(FavoritesUiState.Content(listOf(character(1))), awaitItem())

            viewModel.onRemoveFavorite(1)
            assertEquals(FavoritesUiState.Empty, awaitItem())
        }
    }
}
