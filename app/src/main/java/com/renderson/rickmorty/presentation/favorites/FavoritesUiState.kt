package com.renderson.rickmorty.presentation.favorites

import com.renderson.rickmorty.domain.model.Character

sealed interface FavoritesUiState {
    data object Loading : FavoritesUiState
    data object Empty : FavoritesUiState
    data class Content(val characters: List<Character>) : FavoritesUiState
}
