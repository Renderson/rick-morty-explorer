package com.renderson.rickmorty.presentation.list

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.renderson.rickmorty.core.common.AppResult
import com.renderson.rickmorty.domain.model.Character
import com.renderson.rickmorty.domain.model.CharacterStatus
import com.renderson.rickmorty.domain.repository.CharacterRepository
import com.renderson.rickmorty.domain.repository.FavoritesRepository
import com.renderson.rickmorty.presentation.list.CharacterListUiState.Content
import com.renderson.rickmorty.presentation.list.CharacterListUiState.Empty
import com.renderson.rickmorty.presentation.list.CharacterListUiState.Error
import com.renderson.rickmorty.presentation.list.CharacterListUiState.Loading
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Lista de personagens com busca por nome, filtro por status e paginação manual (via `info.next`),
 * combinada com os ids favoritados do banco local.
 *
 * Fluxo: (query → debounce → trim/distinct) + status + retry → flatMapLatest { páginas do filtro }.
 * O `flatMapLatest` cancela a busca/paginação anterior assim que o filtro muda.
 */
@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class CharacterListViewModel @Inject constructor(
    private val repository: CharacterRepository,
    private val favoritesRepository: FavoritesRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    /** Texto do campo de busca, atualizado imediatamente (sem debounce) e salvo no SavedStateHandle. */
    val query: StateFlow<String> = savedStateHandle.getStateFlow(KEY_QUERY, "")

    /** Filtro de status selecionado (`null` = todos), salvo no SavedStateHandle pelo nome do enum. */
    val statusFilter: StateFlow<CharacterStatus?> = savedStateHandle.getStateFlow<String?>(KEY_STATUS, null)
        .map { name -> CharacterStatus.entries.firstOrNull { it.name == name } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, savedStateHandle.restoredStatus())

    private val retryTrigger = MutableStateFlow(0)

    /** Pedidos de próxima página; CONFLATED colapsa pedidos repetidos. */
    private val loadMoreRequests = Channel<Unit>(Channel.CONFLATED)

    private val debouncedQuery: Flow<String> = query
        // Sem espera ao limpar a busca (e na carga inicial); com debounce enquanto o usuário digita.
        .debounce { if (it.isBlank()) 0L else SEARCH_DEBOUNCE_MS }
        .map { it.trim() }
        .distinctUntilChanged()

    val uiState: StateFlow<CharacterListUiState> =
        // O status não tem debounce: um toque no chip recarrega na hora.
        combine(debouncedQuery, statusFilter, retryTrigger) { query, status, _ -> ListFilter(query, status) }
            .flatMapLatest { filter -> pagesFor(filter) }
        .combine(favoritesRepository.observeFavoriteIds()) { state, favoriteIds ->
            if (state is Content) state.copy(favoriteIds = favoriteIds) else state
        }
        // Eagerly: os dados carregados sobrevivem enquanto a tela está em segundo plano
        // (com WhileSubscribed a paginação recomeçaria da página 1 ao voltar).
        .stateIn(viewModelScope, SharingStarted.Eagerly, Loading)

    fun onQueryChange(value: String) {
        savedStateHandle[KEY_QUERY] = value
    }

    /** Seleciona um status (`null` = todos). */
    fun onStatusFilterChange(status: CharacterStatus?) {
        savedStateHandle[KEY_STATUS] = status?.name
    }

    /** Limpa busca e filtro (ação do estado vazio). */
    fun onClearFilters() {
        savedStateHandle[KEY_QUERY] = ""
        savedStateHandle[KEY_STATUS] = null
    }

    /** Recarrega a partir da primeira página (estado de erro). */
    fun onRetry() {
        retryTrigger.update { it + 1 }
    }

    /** Chamado pela UI ao se aproximar do fim da lista. Ignorado se não houver o que carregar. */
    fun onLoadMore() {
        val state = uiState.value
        if (state is Content && state.canLoadMore) loadMoreRequests.trySend(Unit)
    }

    /** Tenta novamente a página que falhou (botão no rodapé). */
    fun onRetryLoadMore() {
        val state = uiState.value
        if (state is Content && state.loadMoreError != null && !state.isLoadingMore) {
            loadMoreRequests.trySend(Unit)
        }
    }

    fun onToggleFavorite(character: Character) {
        viewModelScope.launch { favoritesRepository.toggleFavorite(character) }
    }

    private fun pagesFor(filter: ListFilter): Flow<CharacterListUiState> = flow {
        val (query, status) = filter
        emit(Loading)
        // Descarta pedidos de paginação pendentes da busca anterior.
        while (loadMoreRequests.tryReceive().isSuccess) Unit

        val name = query.ifEmpty { null }
        val first = when (val result = repository.getCharacters(page = 1, name = name, status = status)) {
            is AppResult.Failure -> {
                emit(Error(result.error))
                return@flow
            }
            is AppResult.Success -> result.data
        }
        if (first.characters.isEmpty()) {
            emit(Empty(query = query, status = status))
            return@flow
        }

        var nextPage = first.nextPage
        var content = Content(
            query = query,
            status = status,
            characters = first.characters.distinctBy { it.id },
            endReached = nextPage == null,
            staleBecause = first.staleBecause,
            totalCount = first.totalCount,
        )
        emit(content)

        // Suspende até o próximo pedido; é cancelado pelo flatMapLatest quando a query muda.
        for (request in loadMoreRequests) {
            val page = nextPage ?: continue
            content = content.copy(isLoadingMore = true, loadMoreError = null)
            emit(content)
            content = when (val result = repository.getCharacters(page = page, name = name, status = status)) {
                is AppResult.Success -> {
                    nextPage = result.data.nextPage
                    content.copy(
                        characters = (content.characters + result.data.characters).distinctBy { it.id },
                        isLoadingMore = false,
                        endReached = nextPage == null,
                    )
                }
                is AppResult.Failure -> content.copy(isLoadingMore = false, loadMoreError = result.error)
            }
            emit(content)
        }
    }

    private data class ListFilter(val query: String, val status: CharacterStatus?)

    companion object {
        const val SEARCH_DEBOUNCE_MS = 400L
        private const val KEY_QUERY = "query"
        private const val KEY_STATUS = "status"

        private fun SavedStateHandle.restoredStatus(): CharacterStatus? =
            get<String>(KEY_STATUS)?.let { name -> CharacterStatus.entries.firstOrNull { it.name == name } }
    }
}
