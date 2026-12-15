package com.renderson.rickmorty.presentation.detail

import com.renderson.rickmorty.core.common.AppError
import com.renderson.rickmorty.domain.model.Character

sealed interface CharacterDetailUiState {
    data object Loading : CharacterDetailUiState
    data class Content(
        val character: Character,
        val isFavorite: Boolean = false,
    ) : CharacterDetailUiState
    data class Error(val error: AppError) : CharacterDetailUiState
}
