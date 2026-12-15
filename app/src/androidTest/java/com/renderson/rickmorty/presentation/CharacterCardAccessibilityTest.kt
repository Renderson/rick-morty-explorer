package com.renderson.rickmorty.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.renderson.rickmorty.R
import com.renderson.rickmorty.core.ui.theme.RickMortyTheme
import com.renderson.rickmorty.presentation.common.PreviewCharacters
import com.renderson.rickmorty.presentation.common.components.CharacterCard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CharacterCardAccessibilityTest {

    @get:Rule
    val rule = createComposeRule()

    private val rick = PreviewCharacters.first()

    @Test
    fun cardEUmUnicoItemComAcaoDeAbrirDetalhes() {
        var clicks = 0
        rule.setContent {
            RickMortyTheme {
                CharacterCard(character = rick, isFavorite = false, onClick = { clicks++ }, onToggleFavorite = {})
            }
        }

        rule.onNodeWithText(rick.name)
            .assert(hasClickLabel(str(R.string.action_open_details)))
            .performClick()
        assertEquals(1, clicks)
        // Status lido sem o separador visual "·".
        rule.onNodeWithContentDescription("${str(R.string.status_alive)}, ${rick.species}", useUnmergedTree = true)
            .assertExists()
    }

    @Test
    fun coracaoTemRotuloFixoEEstadoSeparado() {
        var favorite by mutableStateOf(false)
        rule.setContent {
            RickMortyTheme {
                CharacterCard(character = rick, isFavorite = favorite, onClick = {}, onToggleFavorite = { favorite = !favorite })
            }
        }
        val heart = rule.onNodeWithContentDescription(str(R.string.favorite_label, rick.name))

        heart.assertIsOff().assert(hasStateDescription(str(R.string.favorite_state_off)))
        heart.performClick()
        heart.assertIsOn().assert(hasStateDescription(str(R.string.favorite_state_on)))
    }

    @Test
    fun favoritoTambemEstaNasAcoesDoCard() {
        var favorite by mutableStateOf(false)
        rule.setContent {
            RickMortyTheme {
                CharacterCard(character = rick, isFavorite = favorite, onClick = {}, onToggleFavorite = { favorite = !favorite })
            }
        }

        rule.onNodeWithText(rick.name).performCustomAction(str(R.string.favorite_action_add))
        rule.waitForIdle()
        assertEquals(true, favorite)

        rule.onNodeWithText(rick.name).performCustomAction(str(R.string.favorite_action_remove))
        rule.waitForIdle()
        assertEquals(false, favorite)
    }

    @Test
    fun comFonteEmDobroNomeECoracaoContinuamVisiveis() {
        val longName = rick.copy(name = "Abradolf Lincler da Dimensão C-137 Original")
        rule.setContent {
            DeviceConfigurationOverride(DeviceConfigurationOverride.FontScale(2f)) {
                RickMortyTheme {
                    CharacterCard(character = longName, isFavorite = true, onClick = {}, onToggleFavorite = {})
                }
            }
        }

        rule.onNodeWithText(longName.name, useUnmergedTree = true).assertIsDisplayed()
        val heart = rule.onNodeWithContentDescription(str(R.string.favorite_label, longName.name))
            .assertIsDisplayed()
            .fetchSemanticsNode()
        // Área de toque mínima de 48dp (o ícone desenhado pode ser menor).
        val minTouchPx = with(rule.density) { 48.dp.toPx() } - 1f
        assertTrue(heart.touchBoundsInRoot.width >= minTouchPx)
        assertTrue(heart.touchBoundsInRoot.height >= minTouchPx)
    }
}
