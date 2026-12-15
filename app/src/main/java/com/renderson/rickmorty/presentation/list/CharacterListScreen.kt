package com.renderson.rickmorty.presentation.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.renderson.rickmorty.R
import com.renderson.rickmorty.core.ui.theme.RickMortyTheme

/** Placeholder da lista; a implementação real (ViewModel, paginação e busca) vem na Etapa 5. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterListScreen(
    onCharacterClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(R.string.title_characters)) }) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.placeholder_list),
                style = MaterialTheme.typography.bodyLarge,
            )
            Button(onClick = { onCharacterClick(SAMPLE_CHARACTER_ID) }) {
                Text(stringResource(R.string.placeholder_open_sample_detail))
            }
        }
    }
}

private const val SAMPLE_CHARACTER_ID = 1

@Preview(showBackground = true)
@Composable
private fun CharacterListScreenPreview() {
    RickMortyTheme { CharacterListScreen(onCharacterClick = {}) }
}
