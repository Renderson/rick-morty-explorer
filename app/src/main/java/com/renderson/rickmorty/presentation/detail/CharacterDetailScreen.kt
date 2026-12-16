package com.renderson.rickmorty.presentation.detail

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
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
import com.renderson.rickmorty.presentation.common.ScreenPreviews
import com.renderson.rickmorty.presentation.common.ThemePreviews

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

/**
 * Coluna única no celular em retrato; em telas largas (paisagem, tablet) a imagem fica
 * à esquerda e as informações à direita, cada lado com sua rolagem.
 */
@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
private fun CharacterDetails(character: Character, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier = modifier) {
        if (maxWidth >= TwoPaneMinWidth) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                DetailColumn(modifier = Modifier.weight(0.4f)) { CharacterHeader(character) }
                DetailColumn(modifier = Modifier.weight(0.6f)) {
                    InfoCard(character)
                    EpisodesCard(character.episodeIds)
                }
            }
        } else {
            DetailColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                CharacterHeader(character)
                InfoCard(character)
                EpisodesCard(character.episodeIds)
            }
        }
    }
}

@Composable
private fun DetailColumn(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = content,
    )
}

@Composable
private fun CharacterHeader(character: Character) {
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
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        StatusBadge(character.status)
    }
}

private val TwoPaneMinWidth = 600.dp

@Composable
private fun InfoCard(character: Character) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            InfoRow(icon = Icons.Outlined.Category, label = stringResource(R.string.detail_species), value = character.species)
            if (character.type.isNotBlank()) {
                InfoDivider()
                InfoRow(icon = Icons.Outlined.Category, label = stringResource(R.string.detail_type), value = character.type)
            }
            InfoDivider()
            InfoRow(icon = Icons.Outlined.Wc, label = stringResource(R.string.detail_gender), value = genderLabel(character.gender))
            InfoDivider()
            InfoRow(icon = Icons.Outlined.Public, label = stringResource(R.string.detail_origin), value = placeLabel(character.origin.name))
            InfoDivider()
            InfoRow(icon = Icons.Outlined.Place, label = stringResource(R.string.detail_location), value = placeLabel(character.location.name))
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
                // Um único item para o TalkBack em vez de um por episódio (há personagens com 50+).
                val episodesDescription = stringResource(R.string.detail_episode_list, episodeIds.joinToString(", "))
                FlowRow(
                    modifier = Modifier.clearAndSetSemantics { contentDescription = episodesDescription },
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

@ScreenPreviews
@ThemePreviews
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

@ThemePreviews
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

@ThemePreviews
@Composable
private fun LoadingPreview() {
    RickMortyTheme {
        CharacterDetailContent(
            state = CharacterDetailUiState.Loading,
            onBack = {},
            onRetry = {},
            onToggleFavorite = {},
        )
    }
}
