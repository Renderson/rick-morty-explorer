package com.renderson.rickmorty.presentation.common.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.renderson.rickmorty.R
import com.renderson.rickmorty.core.ui.theme.RickMortyTheme
import com.renderson.rickmorty.domain.model.Character
import com.renderson.rickmorty.presentation.common.PreviewCharacters
import com.renderson.rickmorty.presentation.common.ThemePreviews

/** Card de personagem usado na lista e nos favoritos: imagem, nome, status e coração. */
@Composable
fun CharacterCard(
    character: Character,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Com o foco no card, o favorito também fica no menu de ações do TalkBack.
    val favoriteAction = stringResource(if (isFavorite) R.string.favorite_action_remove else R.string.favorite_action_add)
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardShape)
            .clickable(
                role = Role.Button,
                onClickLabel = stringResource(R.string.action_open_details),
                onClick = onClick,
            )
            .semantics {
                customActions = listOf(
                    CustomAccessibilityAction(favoriteAction) {
                        onToggleFavorite()
                        true
                    },
                )
            },
        shape = CardShape,
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // O nome ao lado já identifica o personagem para leitores de tela.
            CharacterImage(
                imageUrl = character.imageUrl,
                contentDescription = null,
                modifier = Modifier.size(72.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = character.name,
                    style = MaterialTheme.typography.titleMedium,
                    // Duas linhas para nomes longos com fonte ampliada.
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                StatusLabel(status = character.status, supportingText = character.species)
            }
            FavoriteButton(
                isFavorite = isFavorite,
                onToggle = onToggleFavorite,
                characterName = character.name,
            )
        }
    }
}

private val CardShape = RoundedCornerShape(16.dp)

@ThemePreviews
@Composable
private fun CharacterCardPreview() {
    RickMortyTheme {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PreviewCharacters.forEachIndexed { index, character ->
                CharacterCard(
                    character = character,
                    isFavorite = index == 0,
                    onClick = {},
                    onToggleFavorite = {},
                )
            }
        }
    }
}
