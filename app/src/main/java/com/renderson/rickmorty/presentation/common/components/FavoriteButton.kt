package com.renderson.rickmorty.presentation.common.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.renderson.rickmorty.R

/**
 * Coração de favorito. [characterName] entra na descrição de acessibilidade
 * ("Adicionar Rick Sanchez aos favoritos").
 */
@Composable
fun FavoriteButton(
    isFavorite: Boolean,
    onToggle: () -> Unit,
    characterName: String,
    modifier: Modifier = Modifier,
) {
    IconToggleButton(
        checked = isFavorite,
        onCheckedChange = { onToggle() },
        modifier = modifier,
    ) {
        AnimatedContent(
            targetState = isFavorite,
            transitionSpec = { (scaleIn(tween(200)) + fadeIn()) togetherWith fadeOut(tween(100)) },
            label = "favorite",
        ) { favorite ->
            Icon(
                imageVector = if (favorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = if (favorite) {
                    stringResource(R.string.favorite_remove, characterName)
                } else {
                    stringResource(R.string.favorite_add, characterName)
                },
                tint = if (favorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
