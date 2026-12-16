package com.renderson.rickmorty.presentation.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.renderson.rickmorty.domain.model.CharacterStatus
import com.renderson.rickmorty.presentation.common.color
import com.renderson.rickmorty.presentation.common.labelRes
import androidx.compose.foundation.layout.Column
import com.renderson.rickmorty.core.ui.theme.RickMortyTheme
import com.renderson.rickmorty.presentation.common.ThemePreviews

/** Bolinha colorida do status (decorativa: o texto do status sempre acompanha). */
@Composable
fun StatusDot(
    modifier: Modifier = Modifier,
    status: CharacterStatus,
    size: Dp = 8.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .background(status.color, CircleShape),
    )
}

/** Linha "● Vivo · Human": status com texto complementar opcional, para listas. */
@Composable
fun StatusLabel(
    modifier: Modifier = Modifier,
    status: CharacterStatus,
    supportingText: String? = null,
) {
    val label = stringResource(status.labelRes)
    val text = if (supportingText.isNullOrBlank()) label else "$label · $supportingText"
    Row(
        // Lido como "Vivo, Human" (sem o separador visual).
        modifier = modifier.clearAndSetSemantics {
            contentDescription = if (supportingText.isNullOrBlank()) label else "$label, $supportingText"
        },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        StatusDot(status = status)
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Status em destaque (pílula), para o detalhe. */
@Composable
fun StatusBadge(status: CharacterStatus, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StatusDot(status = status, size = 10.dp)
            Text(text = stringResource(status.labelRes), style = MaterialTheme.typography.labelLarge)
        }
    }
}

@ThemePreviews
@Composable
private fun StatusIndicatorsPreview() {
    RickMortyTheme {
        Surface {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CharacterStatus.entries.forEach { status ->
                    StatusLabel(status = status, supportingText = "Human")
                    StatusBadge(status = status)
                }
            }
        }
    }
}
