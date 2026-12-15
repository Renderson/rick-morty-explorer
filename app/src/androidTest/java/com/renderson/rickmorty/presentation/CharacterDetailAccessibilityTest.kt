package com.renderson.rickmorty.presentation

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.renderson.rickmorty.R
import com.renderson.rickmorty.core.ui.theme.RickMortyTheme
import com.renderson.rickmorty.presentation.common.PreviewCharacters
import com.renderson.rickmorty.presentation.detail.CharacterDetailContent
import com.renderson.rickmorty.presentation.detail.CharacterDetailUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CharacterDetailAccessibilityTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun episodiosSaoLidosComoUmUnicoItem() {
        val character = PreviewCharacters.first().copy(episodeIds = listOf(1, 2, 3))
        rule.setContent {
            RickMortyTheme {
                CharacterDetailContent(
                    state = CharacterDetailUiState.Content(character),
                    onBack = {},
                    onRetry = {},
                    onToggleFavorite = {},
                )
            }
        }

        rule.onNodeWithContentDescription(str(R.string.detail_episode_list, "1, 2, 3")).assertExists()
        // Os chips individuais ficam fora da árvore de acessibilidade.
        rule.onAllNodesWithText(str(R.string.detail_episode_label, 1)).assertCountEquals(0)
    }
}
