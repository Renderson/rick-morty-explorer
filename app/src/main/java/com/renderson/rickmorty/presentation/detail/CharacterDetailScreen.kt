package com.renderson.rickmorty.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Wc
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.renderson.rickmorty.R
import com.renderson.rickmorty.core.common.AppError
import com.renderson.rickmorty.core.ui.theme.RickMortyTheme
import com.renderson.rickmorty.domain.model.Character
import com.renderson.rickmorty.presentation.common.ErrorView
import com.renderson.rickmorty.presentation.common.LoadingView
import com.renderson.rickmorty.presentation.common.StatusDot
import com.renderson.rickmorty.presentation.common.genderLabel
import com.renderson.rickmorty.presentation.common.labelRes
import com.renderson.rickmorty.presentation.common.message
import com.renderson.rickmorty.presentation.common.placeLabel
import com.renderson.rickmorty.presentation.list.PreviewCharacters

@Composable
fun CharacterDetailScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CharacterDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CharacterDetailContent(
        state = state,
        onBack = onBack,
        onRetry = viewModel::onRetry,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterDetailContent(
    state: CharacterDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = (state as? CharacterDetailUiState.Content)?.character?.name
                            ?: stringResource(R.string.title_detail),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(padding)
        when (state) {
            CharacterDetailUiState.Loading -> LoadingView(contentModifier)
            is CharacterDetailUiState.Error -> ErrorView(
                message = state.error.message(),
                onRetry = onRetry,
                modifier = contentModifier,
            )
            is CharacterDetailUiState.Content -> CharacterDetails(state.character, contentModifier)
        }
    }
}

@Composable
private fun CharacterDetails(character: Character, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(character.imageUrl)
                .crossfade(true)
                .build(),
            contentDescription = stringResource(R.string.detail_image_description, character.name),
            error = rememberVectorPainter(Icons.Outlined.Person),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .widthIn(max = 320.dp)
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = character.name,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() },
            )
            StatusBadge(character)
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                InfoRow(Icons.Outlined.Category, stringResource(R.string.detail_species), character.species)
                if (character.type.isNotBlank()) {
                    InfoDivider()
                    InfoRow(Icons.Outlined.Category, stringResource(R.string.detail_type), character.type)
                }
                InfoDivider()
                InfoRow(Icons.Outlined.Wc, stringResource(R.string.detail_gender), genderLabel(character.gender))
                InfoDivider()
                InfoRow(Icons.Outlined.Public, stringResource(R.string.detail_origin), placeLabel(character.origin.name))
                InfoDivider()
                InfoRow(Icons.Outlined.Place, stringResource(R.string.detail_location), placeLabel(character.location.name))
            }
        }

        EpisodesCard(character.episodeIds)
    }
}

@Composable
private fun StatusBadge(character: Character) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StatusDot(character.status, size = 10.dp)
            Text(
                text = stringResource(character.status.labelRes),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp),
        )
        // Rótulo e valor ficam no mesmo nó de acessibilidade (lidos juntos pelo TalkBack).
        Column(modifier = Modifier.semantics(mergeDescendants = true) {}) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(text = value, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun InfoDivider() {
    HorizontalDivider(modifier = Modifier.padding(start = 56.dp, end = 16.dp))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EpisodesCard(episodeIds: List<Int>) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Movie,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = pluralStringResource(R.plurals.detail_episode_count, episodeIds.size, episodeIds.size),
                    style = MaterialTheme.typography.titleSmall,
                )
            }
            if (episodeIds.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    episodeIds.forEach { id ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface,
                        ) {
                            Text(
                                text = stringResource(R.string.detail_episode_label, id),
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun ContentPreview() {
    RickMortyTheme {
        CharacterDetailContent(
            state = CharacterDetailUiState.Content(PreviewCharacters.first()),
            onBack = {},
            onRetry = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorPreview() {
    RickMortyTheme {
        CharacterDetailContent(
            state = CharacterDetailUiState.Error(AppError.Http(404)),
            onBack = {},
            onRetry = {},
        )
    }
}
