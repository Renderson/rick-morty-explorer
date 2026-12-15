package com.renderson.rickmorty.presentation

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.renderson.rickmorty.R
import com.renderson.rickmorty.core.common.AppError
import com.renderson.rickmorty.core.ui.theme.RickMortyTheme
import com.renderson.rickmorty.domain.model.CharacterStatus
import com.renderson.rickmorty.presentation.common.PreviewCharacters
import com.renderson.rickmorty.presentation.list.CharacterListContent
import com.renderson.rickmorty.presentation.list.CharacterListUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CharacterListContentTest {

    @get:Rule
    val rule = createComposeRule()

    private val selectedStatuses = mutableListOf<CharacterStatus?>()
    private var clearFilters = 0
    private var retries = 0

    private fun setContent(state: CharacterListUiState, query: String = "", status: CharacterStatus? = null) {
        rule.setContent {
            RickMortyTheme {
                CharacterListContent(
                    state = state,
                    query = query,
                    statusFilter = status,
                    onQueryChange = {},
                    onStatusFilterChange = { selectedStatuses += it },
                    onClearFilters = { clearFilters++ },
                    onCharacterClick = {},
                    onRetry = { retries++ },
                    onLoadMore = {},
                    onRetryLoadMore = {},
                    onToggleFavorite = {},
                )
            }
        }
    }

    private fun content(staleBecause: AppError? = null) = CharacterListUiState.Content(
        query = "",
        characters = PreviewCharacters,
        totalCount = 826,
        endReached = true,
        staleBecause = staleBecause,
    )

    @Test
    fun chipsDeStatusExpoemSelecaoEAlternam() {
        setContent(content(), status = CharacterStatus.DEAD)

        rule.onNodeWithText(str(R.string.filter_all)).assertIsNotSelected()
        rule.onNodeWithText(str(R.string.status_dead)).assertIsSelected().performClick()
        rule.onNodeWithText(str(R.string.status_alive)).performClick()
        rule.onNodeWithText(str(R.string.filter_all)).performClick()

        // Tocar no chip selecionado volta para "Todos".
        assertEquals(listOf(null, CharacterStatus.ALIVE, null), selectedStatuses)
    }

    @Test
    fun totalDeResultadosEAnunciado() {
        setContent(content())

        rule.onNodeWithText(plural(R.plurals.list_result_count, 826)).assertIsDisplayed().assert(hasLiveRegion())
    }

    @Test
    fun listaSalvaMostraAvisoComRetry() {
        setContent(content(staleBecause = AppError.Network))

        rule.onNodeWithText(str(R.string.stale_title), substring = true).assertIsDisplayed().assert(hasLiveRegion())
        rule.onNodeWithText(str(R.string.action_retry)).performClick()
        assertEquals(1, retries)
    }

    @Test
    fun vazioComFiltrosOfereceLimpar() {
        setContent(CharacterListUiState.Empty(query = "xyz", status = CharacterStatus.DEAD), query = "xyz", status = CharacterStatus.DEAD)

        rule.onNodeWithText(str(R.string.list_empty_search_status, "xyz", str(R.string.status_dead))).assertIsDisplayed()
        rule.onNodeWithText(str(R.string.filter_clear)).performClick()
        assertEquals(1, clearFilters)
    }

    @Test
    fun vazioSemFiltrosNaoMostraLimpar() {
        setContent(CharacterListUiState.Empty(query = ""))

        rule.onNodeWithText(str(R.string.list_empty_title)).assertIsDisplayed()
        rule.onNodeWithText(str(R.string.filter_clear)).assertDoesNotExist()
    }
}
