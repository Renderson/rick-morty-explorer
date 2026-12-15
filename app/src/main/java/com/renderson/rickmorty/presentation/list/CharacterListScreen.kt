package com.renderson.rickmorty.presentation.list

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.renderson.rickmorty.R
import com.renderson.rickmorty.core.common.AppError
import com.renderson.rickmorty.core.ui.theme.RickMortyTheme
import com.renderson.rickmorty.domain.model.Character
import com.renderson.rickmorty.domain.model.CharacterStatus
import com.renderson.rickmorty.presentation.common.PreviewCharacters
import com.renderson.rickmorty.presentation.common.ScreenPreviews
import com.renderson.rickmorty.presentation.common.ThemePreviews
import com.renderson.rickmorty.presentation.common.labelRes
import com.renderson.rickmorty.presentation.common.components.AppTopBar
import com.renderson.rickmorty.presentation.common.components.CharacterCardList
import com.renderson.rickmorty.presentation.common.components.ErrorFooter
import com.renderson.rickmorty.presentation.common.components.ErrorView
import com.renderson.rickmorty.presentation.common.components.LoadingFooter
import com.renderson.rickmorty.presentation.common.components.LoadingView
import com.renderson.rickmorty.presentation.common.components.MessageView
import com.renderson.rickmorty.presentation.common.components.StaleDataBanner
import com.renderson.rickmorty.presentation.common.components.fullWidthItem
import kotlinx.coroutines.flow.filter
import com.renderson.rickmorty.presentation.common.message

@Composable
fun CharacterListScreen(
    onCharacterClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CharacterListViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val statusFilter by viewModel.statusFilter.collectAsStateWithLifecycle()

    CharacterListContent(
        state = state,
        query = query,
        statusFilter = statusFilter,
        onQueryChange = viewModel::onQueryChange,
        onStatusFilterChange = viewModel::onStatusFilterChange,
        onClearFilters = viewModel::onClearFilters,
        onCharacterClick = onCharacterClick,
        onRetry = viewModel::onRetry,
        onLoadMore = viewModel::onLoadMore,
        onRetryLoadMore = viewModel::onRetryLoadMore,
        onToggleFavorite = viewModel::onToggleFavorite,
        modifier = modifier,
    )
}

/** Tela stateless: recebe estado e callbacks (facilita previews e testes de UI). */
@Composable
fun CharacterListContent(
    state: CharacterListUiState,
    query: String,
    statusFilter: CharacterStatus?,
    onQueryChange: (String) -> Unit,
    onStatusFilterChange: (CharacterStatus?) -> Unit,
    onClearFilters: () -> Unit,
    onCharacterClick: (Int) -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onRetryLoadMore: () -> Unit,
    onToggleFavorite: (Character) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = { AppTopBar(title = stringResource(R.string.title_characters)) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            SearchField(
                query = query,
                onQueryChange = onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
            StatusFilterRow(
                selected = statusFilter,
                onSelect = onStatusFilterChange,
                modifier = Modifier.fillMaxWidth(),
            )
            Box(modifier = Modifier.weight(1f)) {
                when (state) {
                    CharacterListUiState.Loading -> LoadingView()
                    is CharacterListUiState.Error -> ErrorView(message = state.error.message(), onRetry = onRetry)
                    is CharacterListUiState.Empty -> MessageView(
                        icon = Icons.Outlined.PersonSearch,
                        title = stringResource(R.string.list_empty_title),
                        description = emptyDescription(state),
                        actionLabel = if (state.hasFilters) stringResource(R.string.filter_clear) else null,
                        onAction = onClearFilters,
                    )
                    is CharacterListUiState.Content ->
                        // Nova busca ou filtro → novo estado de scroll (começa do topo).
                        key(state.query, state.status) {
                            Column {
                                state.staleBecause?.let { error ->
                                    StaleDataBanner(
                                        reason = error.message(),
                                        onRetry = onRetry,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                    )
                                }
                                ResultCount(
                                    count = state.totalCount,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                )
                                CharacterList(
                                    state = state,
                                    onCharacterClick = onCharacterClick,
                                    onLoadMore = onLoadMore,
                                    onRetryLoadMore = onRetryLoadMore,
                                    onToggleFavorite = onToggleFavorite,
                                )
                            }
                        }
                }
            }
        }
    }
}

/** "826 personagens": anunciado pelo TalkBack a cada nova busca ou filtro. */
@Composable
private fun ResultCount(count: Int, modifier: Modifier = Modifier) {
    Text(
        text = pluralStringResource(R.plurals.list_result_count, count, count),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}

@Composable
private fun emptyDescription(state: CharacterListUiState.Empty): String? {
    val status = state.status?.let { stringResource(it.labelRes) }
    return when {
        state.query.isNotEmpty() && status != null ->
            stringResource(R.string.list_empty_search_status, state.query, status)
        state.query.isNotEmpty() -> stringResource(R.string.list_empty_search, state.query)
        status != null -> stringResource(R.string.list_empty_status, status)
        else -> null
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val keyboard = LocalSoftwareKeyboardController.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        placeholder = { Text(stringResource(R.string.search_placeholder)) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.search_clear))
                }
            }
        },
        singleLine = true,
        shape = MaterialTheme.shapes.extraLarge,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
    )
}

@Composable
private fun CharacterList(
    state: CharacterListUiState.Content,
    onCharacterClick: (Int) -> Unit,
    onLoadMore: () -> Unit,
    onRetryLoadMore: () -> Unit,
    onToggleFavorite: (Character) -> Unit,
    gridState: LazyGridState = rememberLazyGridState(),
) {
    val shouldLoadMore by remember {
        derivedStateOf {
            val layout = gridState.layoutInfo
            val lastVisible = layout.visibleItemsInfo.lastOrNull()?.index ?: return@derivedStateOf false
            lastVisible >= layout.totalItemsCount - 1 - LOAD_MORE_THRESHOLD
        }
    }
    // Reavalia também quando uma página nova chega e o fim continua visível.
    LaunchedEffect(shouldLoadMore, state.characters.size) {
        if (shouldLoadMore) onLoadMore()
    }
    // Rolar a lista tira o foco da busca e fecha o teclado.
    val focusManager = LocalFocusManager.current
    LaunchedEffect(gridState) {
        snapshotFlow { gridState.isScrollInProgress }
            .filter { it }
            .collect { focusManager.clearFocus() }
    }

    CharacterCardList(
        characters = state.characters,
        isFavorite = { it in state.favoriteIds },
        onCharacterClick = onCharacterClick,
        onToggleFavorite = onToggleFavorite,
        state = gridState,
    ) {
        when {
            state.isLoadingMore -> fullWidthItem(key = "footer-loading", contentType = "footer") {
                LoadingFooter()
            }
            state.loadMoreError != null -> fullWidthItem(key = "footer-error", contentType = "footer") {
                ErrorFooter(message = state.loadMoreError.message(), onRetry = onRetryLoadMore)
            }
        }
    }
}

/** Quantos itens antes do fim a próxima página começa a ser pedida. */
private const val LOAD_MORE_THRESHOLD = 4

@ScreenPreviews
@ThemePreviews
@Composable
private fun ContentPreview() {
    RickMortyTheme {
        CharacterListContent(
            state = CharacterListUiState.Content(
                query = "",
                characters = PreviewCharacters,
                loadMoreError = AppError.Network,
                favoriteIds = setOf(1),
            ),
            query = "",
            statusFilter = null,
            onQueryChange = {},
            onStatusFilterChange = {},
            onClearFilters = {},
            onCharacterClick = {},
            onRetry = {},
            onLoadMore = {},
            onRetryLoadMore = {},
            onToggleFavorite = {},
        )
    }
}

@ThemePreviews
@Composable
private fun EmptyPreview() {
    RickMortyTheme {
        CharacterListContent(
            state = CharacterListUiState.Empty(query = "xyz", status = CharacterStatus.DEAD),
            query = "xyz",
            statusFilter = CharacterStatus.DEAD,
            onQueryChange = {},
            onStatusFilterChange = {},
            onClearFilters = {},
            onCharacterClick = {},
            onRetry = {},
            onLoadMore = {},
            onRetryLoadMore = {},
            onToggleFavorite = {},
        )
    }
}

@ScreenPreviews
@Composable
private fun ErrorPreview() {
    RickMortyTheme {
        CharacterListContent(
            state = CharacterListUiState.Error(AppError.Network),
            query = "",
            statusFilter = null,
            onQueryChange = {},
            onStatusFilterChange = {},
            onClearFilters = {},
            onCharacterClick = {},
            onRetry = {},
            onLoadMore = {},
            onRetryLoadMore = {},
            onToggleFavorite = {},
        )
    }
}

@ThemePreviews
@Composable
private fun LoadingPreview() {
    RickMortyTheme {
        CharacterListContent(
            state = CharacterListUiState.Loading,
            query = "rick",
            statusFilter = null,
            onQueryChange = {},
            onStatusFilterChange = {},
            onClearFilters = {},
            onCharacterClick = {},
            onRetry = {},
            onLoadMore = {},
            onRetryLoadMore = {},
            onToggleFavorite = {},
        )
    }
}

@ThemePreviews
@Composable
private fun StaleContentPreview() {
    RickMortyTheme {
        CharacterListContent(
            state = CharacterListUiState.Content(
                query = "",
                characters = PreviewCharacters,
                endReached = true,
                staleBecause = AppError.Network,
            ),
            query = "",
            statusFilter = null,
            onQueryChange = {},
            onStatusFilterChange = {},
            onClearFilters = {},
            onCharacterClick = {},
            onRetry = {},
            onLoadMore = {},
            onRetryLoadMore = {},
            onToggleFavorite = {},
        )
    }
}
