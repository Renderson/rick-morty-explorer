package com.renderson.rickmorty.presentation.detail

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.renderson.rickmorty.core.common.AppError
import com.renderson.rickmorty.core.common.AppResult
import com.renderson.rickmorty.presentation.detail.CharacterDetailUiState.Content
import com.renderson.rickmorty.presentation.detail.CharacterDetailUiState.Error
import com.renderson.rickmorty.presentation.detail.CharacterDetailUiState.Loading
import com.renderson.rickmorty.testutil.FakeCharacterRepository
import com.renderson.rickmorty.testutil.MainDispatcherRule
import com.renderson.rickmorty.testutil.character
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CharacterDetailViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = FakeCharacterRepository()

    private fun createViewModel(id: Int = 42) = CharacterDetailViewModel(
        repository = repository,
        savedStateHandle = SavedStateHandle(mapOf(CharacterDetailViewModel.ARG_CHARACTER_ID to id)),
    )

    @Test
    fun `carrega o personagem do id recebido na rota`() = runTest(mainRule.testDispatcher) {
        val viewModel = createViewModel(id = 42)

        viewModel.uiState.test {
            assertEquals(Loading, awaitItem())
            assertEquals(Content(character(42)), awaitItem())
        }
        assertEquals(listOf(42), repository.characterCalls)
    }

    @Test
    fun `falha emite Error e retry recarrega`() = runTest(mainRule.testDispatcher) {
        repository.characterHandler = { AppResult.Failure(AppError.Network) }
        val viewModel = createViewModel()
        advanceUntilIdle()
        assertEquals(Error(AppError.Network), viewModel.uiState.value)

        repository.characterHandler = { AppResult.Success(character(it)) }
        viewModel.onRetry()
        runCurrent()
        assertEquals(Content(character(42)), viewModel.uiState.value)
        assertEquals(listOf(42, 42), repository.characterCalls)
    }

    @Test
    fun `retry mostra Loading enquanto recarrega`() = runTest(mainRule.testDispatcher) {
        repository.characterHandler = { AppResult.Failure(AppError.Http(500)) }
        val viewModel = createViewModel()
        advanceUntilIdle()

        repository.delayMs = { 1_000 }
        repository.characterHandler = { AppResult.Success(character(it)) }
        viewModel.onRetry()
        runCurrent()
        assertEquals(Loading, viewModel.uiState.value)

        advanceUntilIdle()
        assertEquals(Content(character(42)), viewModel.uiState.value)
    }

    @Test
    fun `personagem inexistente emite Error com 404`() = runTest(mainRule.testDispatcher) {
        repository.characterHandler = { AppResult.Failure(AppError.Http(404)) }
        val viewModel = createViewModel(id = 999_999)
        advanceUntilIdle()

        assertEquals(Error(AppError.Http(404)), viewModel.uiState.value)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `sem argumento de id falha rapido`() {
        CharacterDetailViewModel(repository, SavedStateHandle())
    }
}
