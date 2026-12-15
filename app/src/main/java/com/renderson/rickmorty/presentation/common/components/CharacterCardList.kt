package com.renderson.rickmorty.presentation.common.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.renderson.rickmorty.domain.model.Character

/**
 * Lista vertical de [CharacterCard]s, compartilhada pela lista principal e pelos favoritos.
 * [footer] permite acrescentar itens no fim (ex.: carregando/erro de paginação).
 */
@Composable
fun CharacterCardList(
    characters: List<Character>,
    isFavorite: (Int) -> Boolean,
    onCharacterClick: (Int) -> Unit,
    onToggleFavorite: (Character) -> Unit,
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    footer: LazyListScope.() -> Unit = {},
) {
    LazyColumn(
        state = state,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(items = characters, key = { it.id }, contentType = { "character" }) { character ->
            CharacterCard(
                character = character,
                isFavorite = isFavorite(character.id),
                onClick = { onCharacterClick(character.id) },
                onToggleFavorite = { onToggleFavorite(character) },
                modifier = Modifier.animateItem(),
            )
        }
        footer()
    }
}
