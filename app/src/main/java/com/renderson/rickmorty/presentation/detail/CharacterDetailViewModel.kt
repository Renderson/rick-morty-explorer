package com.renderson.rickmorty.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.renderson.rickmorty.core.common.AppResult
import com.renderson.rickmorty.domain.repository.CharacterRepository
import com.renderson.rickmorty.domain.repository.FavoritesRepository
import com.renderson.rickmorty.presentation.navigation.Route
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Detalhe de um personagem. O id vem do argumento da rota [Route.CharacterDetail],
 * que o Navigation Compose coloca no [SavedStateHandle] (sobrevive a rotação e morte de processo).
 */
@HiltViewModel
class CharacterDetailViewModel @Inject constructor(
    private val repository: CharacterRepository,
    private val favoritesRepository: FavoritesRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val characterId: Int = requireNotNull(savedStateHandle.get<Int>(ARG_CHARACTER_ID)) {
        "Argumento '$ARG_CHARACTER_ID' ausente na rota de detalhe"
    }

    private val loadState = MutableStateFlow<CharacterDetailUiState>(CharacterDetailUiState.Loading)

    /** Estado remoto do personagem combinado com o favorito no banco local. */
    val uiState: StateFlow<CharacterDetailUiState> = combine(
        loadState,
        favoritesRepository.observeIsFavorite(characterId),
    ) { state, isFavorite ->
        if (state is CharacterDetailUiState.Content) state.copy(isFavorite = isFavorite) else state
    }.stateIn(viewModelScope, SharingStarted.Eagerly, CharacterDetailUiState.Loading)

    private var loadJob: Job? = null

    init {
        load()
    }

    fun onRetry() {
        load()
    }

    fun onToggleFavorite() {
        val state = uiState.value as? CharacterDetailUiState.Content ?: return
        viewModelScope.launch { favoritesRepository.toggleFavorite(state.character) }
    }

    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            loadState.value = CharacterDetailUiState.Loading
            loadState.value = when (val result = repository.getCharacter(characterId)) {
                is AppResult.Success -> CharacterDetailUiState.Content(result.data)
                is AppResult.Failure -> CharacterDetailUiState.Error(result.error)
            }
        }
    }

    companion object {
        /** Mesmo nome da propriedade em [Route.CharacterDetail.characterId]. */
        const val ARG_CHARACTER_ID = "characterId"
    }
}
