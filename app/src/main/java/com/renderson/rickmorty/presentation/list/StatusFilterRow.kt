package com.renderson.rickmorty.presentation.list

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.renderson.rickmorty.R
import com.renderson.rickmorty.core.ui.theme.RickMortyTheme
import com.renderson.rickmorty.domain.model.CharacterStatus
import com.renderson.rickmorty.presentation.common.ThemePreviews
import com.renderson.rickmorty.presentation.common.components.StatusDot
import com.renderson.rickmorty.presentation.common.labelRes

/**
 * Seleção única de status: "Todos" + um chip por [CharacterStatus].
 * Rola na horizontal quando não cabe (fonte grande, telas estreitas).
 */
@Composable
fun StatusFilterRow(
    selected: CharacterStatus?,
    onSelect: (CharacterStatus?) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp),
) {
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .padding(contentPadding)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StatusChip(
            label = stringResource(R.string.filter_all),
            selected = selected == null,
            onClick = { onSelect(null) },
        )
        CharacterStatus.entries.forEach { status ->
            StatusChip(
                label = stringResource(status.labelRes),
                selected = selected == status,
                // Tocar no chip já selecionado volta para "Todos".
                onClick = { onSelect(if (selected == status) null else status) },
                leadingIcon = { StatusDot(status = status) },
            )
        }
    }
}

@Composable
private fun StatusChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = leadingIcon,
        // Lido como botão de opção: "Vivo, selecionado, 2 de 4".
        modifier = Modifier.semantics { role = Role.RadioButton },
    )
}

@ThemePreviews
@Composable
private fun StatusFilterRowPreview() {
    RickMortyTheme {
        Surface {
            StatusFilterRow(selected = CharacterStatus.ALIVE, onSelect = {})
        }
    }
}
