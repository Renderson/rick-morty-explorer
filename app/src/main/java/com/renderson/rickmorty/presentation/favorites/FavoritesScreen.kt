package com.renderson.rickmorty.presentation.favorites

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.renderson.rickmorty.R
import com.renderson.rickmorty.core.ui.theme.RickMortyTheme
import com.renderson.rickmorty.presentation.common.PreviewCharacters
import com.renderson.rickmorty.presentation.common.ScreenPreviews
import com.renderson.rickmorty.presentation.common.ThemePreviews
import com.renderson.rickmorty.presentation.common.components.AppTopBar
import com.renderson.rickmorty.presentation.common.components.CharacterCardList
import com.renderson.rickmorty.presentation.common.components.LoadingView
import com.renderson.rickmorty.presentation.common.components.MessageView

@Composable
fun FavoritesScreen(
    onCharacterClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FavoritesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    FavoritesContent(
        state = state,
        onCharacterClick = onCharacterClick,
        onRemoveFavorite = viewModel::onRemoveFavorite,
        modifier = modifier,
    )
}

@Composable
fun FavoritesContent(
    state: FavoritesUiState,
    onCharacterClick: (Int) -> Unit,
    onRemoveFavorite: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = { AppTopBar(title = stringResource(R.string.title_favorites)) },
    ) { padding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(padding)
        when (state) {
            FavoritesUiState.Loading -> LoadingView(contentModifier)
            FavoritesUiState.Empty -> MessageView(
                icon = Icons.Outlined.FavoriteBorder,
                title = stringResource(R.string.favorites_empty_title),
                description = stringResource(R.string.favorites_empty_description),
                modifier = contentModifier,
            )
            is FavoritesUiState.Content -> CharacterCardList(
                characters = state.characters,
                isFavorite = { true },
                onCharacterClick = onCharacterClick,
                onToggleFavorite = { onRemoveFavorite(it.id) },
                modifier = contentModifier,
            )
        }
    }
}

@ScreenPreviews
@ThemePreviews
@Composable
private fun ContentPreview() {
    RickMortyTheme {
        FavoritesContent(
            state = FavoritesUiState.Content(PreviewCharacters),
            onCharacterClick = {},
            onRemoveFavorite = {},
        )
    }
}

@ScreenPreviews
@Composable
private fun EmptyPreview() {
    RickMortyTheme {
        FavoritesContent(state = FavoritesUiState.Empty, onCharacterClick = {}, onRemoveFavorite = {})
    }
}
