package com.renderson.rickmorty.presentation.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.renderson.rickmorty.R
import com.renderson.rickmorty.core.common.AppError
import com.renderson.rickmorty.core.ui.theme.RickMortyTheme
import com.renderson.rickmorty.presentation.common.ErrorView
import com.renderson.rickmorty.presentation.common.LoadingView
import com.renderson.rickmorty.presentation.common.MessageView
import com.renderson.rickmorty.presentation.common.message

@Composable
fun CharacterListScreen(
    onCharacterClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CharacterListViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()

    CharacterListContent(
        state = state,
        query = query,
        onQueryChange = viewModel::onQueryChange,
        onCharacterClick = onCharacterClick,
        onRetry = viewModel::onRetry,
        onLoadMore = viewModel::onLoadMore,
        onRetryLoadMore = viewModel::onRetryLoadMore,
        modifier = modifier,
    )
}

/** Tela stateless: recebe estado e callbacks (facilita previews e testes de UI). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterListContent(
    state: CharacterListUiState,
    query: String,
    onQueryChange: (String) -> Unit,
    onCharacterClick: (Int) -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onRetryLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(R.string.title_characters)) }) },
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
            Box(modifier = Modifier.weight(1f)) {
                when (state) {
                    CharacterListUiState.Loading -> LoadingView()
                    is CharacterListUiState.Error -> ErrorView(message = state.error.message(), onRetry = onRetry)
                    is CharacterListUiState.Empty -> MessageView(
                        icon = Icons.Outlined.PersonSearch,
                        title = stringResource(R.string.list_empty_title),
                        description = if (state.query.isNotEmpty()) {
                            stringResource(R.string.list_empty_search, state.query)
                        } else {
                            null
                        },
                    )
                    is CharacterListUiState.Content ->
                        // Nova busca → novo estado de scroll (começa do topo).
                        key(state.query) {
                            CharacterList(
                                state = state,
                                onCharacterClick = onCharacterClick,
                                onLoadMore = onLoadMore,
                                onRetryLoadMore = onRetryLoadMore,
                            )
                        }
                }
            }
        }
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
    listState: LazyListState = rememberLazyListState(),
) {
    val shouldLoadMore by remember {
        derivedStateOf {
            val layout = listState.layoutInfo
            val lastVisible = layout.visibleItemsInfo.lastOrNull()?.index ?: return@derivedStateOf false
            lastVisible >= layout.totalItemsCount - 1 - LOAD_MORE_THRESHOLD
        }
    }
    // Reavalia também quando uma página nova chega e o fim continua visível.
    LaunchedEffect(shouldLoadMore, state.characters.size) {
        if (shouldLoadMore) onLoadMore()
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(items = state.characters, key = { it.id }, contentType = { "character" }) { character ->
            CharacterListItem(character = character, onClick = { onCharacterClick(character.id) })
        }
        when {
            state.isLoadingMore -> item(key = "footer-loading", contentType = "footer") {
                Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            state.loadMoreError != null -> item(key = "footer-error", contentType = "footer") {
                LoadMoreError(error = state.loadMoreError, onRetry = onRetryLoadMore)
            }
        }
    }
}

@Composable
private fun LoadMoreError(error: AppError, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = error.message(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
        )
        OutlinedButton(onClick = onRetry) { Text(stringResource(R.string.action_retry)) }
    }
}

/** Quantos itens antes do fim a próxima página começa a ser pedida. */
private const val LOAD_MORE_THRESHOLD = 4

@Preview(showBackground = true)
@Composable
private fun ContentPreview() {
    RickMortyTheme {
        CharacterListContent(
            state = CharacterListUiState.Content(
                query = "",
                characters = PreviewCharacters,
                loadMoreError = AppError.Network,
            ),
            query = "",
            onQueryChange = {},
            onCharacterClick = {},
            onRetry = {},
            onLoadMore = {},
            onRetryLoadMore = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EmptyPreview() {
    RickMortyTheme {
        CharacterListContent(
            state = CharacterListUiState.Empty(query = "xyz"),
            query = "xyz",
            onQueryChange = {},
            onCharacterClick = {},
            onRetry = {},
            onLoadMore = {},
            onRetryLoadMore = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorPreview() {
    RickMortyTheme {
        CharacterListContent(
            state = CharacterListUiState.Error(AppError.Network),
            query = "",
            onQueryChange = {},
            onCharacterClick = {},
            onRetry = {},
            onLoadMore = {},
            onRetryLoadMore = {},
        )
    }
}
