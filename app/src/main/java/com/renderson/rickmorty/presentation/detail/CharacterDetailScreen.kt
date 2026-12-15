package com.renderson.rickmorty.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Wc
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.renderson.rickmorty.R
import com.renderson.rickmorty.core.common.AppError
import com.renderson.rickmorty.core.ui.theme.RickMortyTheme
import com.renderson.rickmorty.domain.model.Character
import com.renderson.rickmorty.presentation.common.components.AppTopBar
import com.renderson.rickmorty.presentation.common.components.CharacterImage
import com.renderson.rickmorty.presentation.common.components.ErrorView
import com.renderson.rickmorty.presentation.common.components.FavoriteButton
import com.renderson.rickmorty.presentation.common.components.InfoDivider
import com.renderson.rickmorty.presentation.common.components.InfoRow
import com.renderson.rickmorty.presentation.common.components.LabelChip
import com.renderson.rickmorty.presentation.common.components.LoadingView
import com.renderson.rickmorty.presentation.common.components.SectionHeader
import com.renderson.rickmorty.presentation.common.components.StatusBadge
import com.renderson.rickmorty.presentation.common.genderLabel
import com.renderson.rickmorty.presentation.common.message
import com.renderson.rickmorty.presentation.common.placeLabel
import com.renderson.rickmorty.presentation.common.PreviewCharacters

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
        onToggleFavorite = viewModel::onToggleFavorite,
        modifier = modifier,
    )
}

@Composable
fun CharacterDetailContent(
    state: CharacterDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            AppTopBar(
                title = (state as? CharacterDetailUiState.Content)?.character?.name
                    ?: stringResource(R.string.title_detail),
                onBack = onBack,
                actions = {
                    if (state is CharacterDetailUiState.Content) {
                        FavoriteButton(
                            isFavorite = state.isFavorite,
                            onToggle = onToggleFavorite,
                            characterName = state.character.name,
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
        CharacterImage(
            imageUrl = character.imageUrl,
            contentDescription = stringResource(R.string.detail_image_description, character.name),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .widthIn(max = 320.dp)
                .fillMaxWidth()
                .aspectRatio(1f),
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
            StatusBadge(character.status)
        }

        InfoCard(character)
        EpisodesCard(character.episodeIds)
    }
}

@Composable
private fun InfoCard(character: Character) {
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EpisodesCard(episodeIds: List<Int>) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionHeader(
                icon = Icons.Outlined.Movie,
                title = pluralStringResource(R.plurals.detail_episode_count, episodeIds.size, episodeIds.size),
            )
            if (episodeIds.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    episodeIds.forEach { id ->
                        LabelChip(text = stringResource(R.string.detail_episode_label, id))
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
            state = CharacterDetailUiState.Content(PreviewCharacters.first(), isFavorite = true),
            onBack = {},
            onRetry = {},
            onToggleFavorite = {},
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
            onToggleFavorite = {},
        )
    }
}
