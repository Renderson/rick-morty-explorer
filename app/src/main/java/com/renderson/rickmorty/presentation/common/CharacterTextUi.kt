package com.renderson.rickmorty.presentation.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.renderson.rickmorty.R

/** Traduz os gêneros conhecidos da API; valores novos aparecem como vieram. */
@Composable
fun genderLabel(apiValue: String): String = when (apiValue.trim().lowercase()) {
    "female" -> stringResource(R.string.gender_female)
    "male" -> stringResource(R.string.gender_male)
    "genderless" -> stringResource(R.string.gender_genderless)
    "unknown", "" -> stringResource(R.string.value_unknown)
    else -> apiValue
}

/** A API usa "unknown" para locais e campos não informados. */
@Composable
fun placeLabel(apiValue: String): String =
    if (apiValue.isBlank() || apiValue.equals("unknown", ignoreCase = true)) {
        stringResource(R.string.value_unknown)
    } else {
        apiValue
    }
