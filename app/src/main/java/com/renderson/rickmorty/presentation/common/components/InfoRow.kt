package com.renderson.rickmorty.presentation.common.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.Card
import com.renderson.rickmorty.core.ui.theme.RickMortyTheme
import com.renderson.rickmorty.presentation.common.ThemePreviews

/** Linha de informação com ícone, rótulo e valor (lidos juntos pelo TalkBack). */
@Composable
fun InfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp),
        )
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(text = value, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

/** Divisor alinhado ao texto das [InfoRow]s (pula a coluna do ícone). */
@Composable
fun InfoDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier = modifier.padding(start = 56.dp, end = 16.dp))
}

/** Cabeçalho de seção com ícone e título. */
@Composable
fun SectionHeader(icon: ImageVector, title: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(text = title, style = MaterialTheme.typography.titleSmall)
    }
}

@ThemePreviews
@Composable
private fun InfoRowPreview() {
    RickMortyTheme {
        Card {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                SectionHeader(icon = Icons.Outlined.Movie, title = "Aparece em 51 episódios", modifier = Modifier.padding(16.dp))
                InfoRow(icon = Icons.Outlined.Public, label = "Origem", value = "Earth (C-137)")
                InfoDivider()
                InfoRow(icon = Icons.Outlined.Public, label = "Localização atual", value = "Citadel of Ricks")
            }
        }
    }
}
