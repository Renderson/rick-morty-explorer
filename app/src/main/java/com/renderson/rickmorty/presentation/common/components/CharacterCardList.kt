package com.renderson.rickmorty.presentation.common.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridItemScope
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.renderson.rickmorty.domain.model.Character

/**
 * Grade adaptativa de [CharacterCard]s, compartilhada pela lista principal e pelos favoritos:
 * uma coluna no celular em retrato, duas ou mais em paisagem e tablets.
 * [footer] acrescenta itens no fim (ex.: carregando/erro de paginação); use [fullWidthItem].
 */
@Composable
fun CharacterCardList(
    characters: List<Character>,
    isFavorite: (Int) -> Boolean,
    onCharacterClick: (Int) -> Unit,
    onToggleFavorite: (Character) -> Unit,
    modifier: Modifier = Modifier,
    state: LazyGridState = rememberLazyGridState(),
    footer: LazyGridScope.() -> Unit = {},
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = CardMinWidth),
        state = state,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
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

/** Item que ocupa a linha inteira da grade (rodapés, mensagens). */
fun LazyGridScope.fullWidthItem(
    key: Any,
    contentType: Any? = null,
    content: @Composable LazyGridItemScope.() -> Unit,
) {
    item(key = key, span = { GridItemSpan(maxLineSpan) }, contentType = contentType, content = content)
}

private val CardMinWidth = 340.dp
