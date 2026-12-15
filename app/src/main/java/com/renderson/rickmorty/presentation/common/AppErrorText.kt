package com.renderson.rickmorty.presentation.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.renderson.rickmorty.R
import com.renderson.rickmorty.core.common.AppError

/** Mensagem amigável para cada tipo de erro. */
@Composable
fun AppError.message(): String = when (this) {
    AppError.Network -> stringResource(R.string.error_network)
    is AppError.Http -> when {
        isNotFound -> stringResource(R.string.error_not_found)
        isRateLimited -> stringResource(R.string.error_rate_limited)
        else -> stringResource(R.string.error_http, code)
    }
    is AppError.Unknown -> stringResource(R.string.error_unknown)
}
