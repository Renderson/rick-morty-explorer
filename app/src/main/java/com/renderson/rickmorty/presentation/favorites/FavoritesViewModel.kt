package com.renderson.rickmorty.presentation.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.renderson.rickmorty.domain.repository.FavoritesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Favoritos vindos do Room: atualizam sozinhos quando o usuário favorita em outra tela. */
@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val favoritesRepository: FavoritesRepository,
) : ViewModel() {

    val uiState: StateFlow<FavoritesUiState> = favoritesRepository.observeFavorites()
        .map { favorites ->
            if (favorites.isEmpty()) FavoritesUiState.Empty else FavoritesUiState.Content(favorites)
        }
        // Fonte local e barata: pode parar de observar em segundo plano.
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), FavoritesUiState.Loading)

    fun onRemoveFavorite(id: Int) {
        viewModelScope.launch { favoritesRepository.removeFavorite(id) }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
