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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.renderson.rickmorty.R
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Surface
import com.renderson.rickmorty.core.ui.theme.RickMortyTheme
import com.renderson.rickmorty.presentation.common.ThemePreviews

/**
 * Coração de favorito. Para o TalkBack o rótulo é fixo ("Favoritar Rick Sanchez") e o estado
 * vem à parte ("Nos favoritos" / "Fora dos favoritos"), como num interruptor.
 */
@Composable
fun FavoriteButton(
    isFavorite: Boolean,
    onToggle: () -> Unit,
    characterName: String,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(R.string.favorite_label, characterName)
    val state = stringResource(if (isFavorite) R.string.favorite_state_on else R.string.favorite_state_off)
    IconToggleButton(
        checked = isFavorite,
        onCheckedChange = { onToggle() },
        modifier = modifier.semantics {
            contentDescription = label
            stateDescription = state
        },
    ) {
        AnimatedContent(
            targetState = isFavorite,
            transitionSpec = { (scaleIn(tween(200)) + fadeIn()) togetherWith fadeOut(tween(100)) },
            label = "favorite",
        ) { favorite ->
            Icon(
                imageVector = if (favorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = null,
                tint = if (favorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun FavoriteButtonPreview() {
    RickMortyTheme {
        Surface {
            Row {
                FavoriteButton(isFavorite = false, onToggle = {}, characterName = "Rick Sanchez")
                FavoriteButton(isFavorite = true, onToggle = {}, characterName = "Rick Sanchez")
            }
        }
    }
}
