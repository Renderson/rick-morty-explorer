package com.renderson.rickmorty.presentation.common

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Box
import com.renderson.rickmorty.R
import com.renderson.rickmorty.core.ui.theme.StatusAlive
import com.renderson.rickmorty.core.ui.theme.StatusDead
import com.renderson.rickmorty.core.ui.theme.StatusUnknown
import com.renderson.rickmorty.domain.model.CharacterStatus

@get:StringRes
val CharacterStatus.labelRes: Int
    get() = when (this) {
        CharacterStatus.ALIVE -> R.string.status_alive
        CharacterStatus.DEAD -> R.string.status_dead
        CharacterStatus.UNKNOWN -> R.string.status_unknown
    }

val CharacterStatus.color: Color
    get() = when (this) {
        CharacterStatus.ALIVE -> StatusAlive
        CharacterStatus.DEAD -> StatusDead
        CharacterStatus.UNKNOWN -> StatusUnknown
    }

/** Bolinha colorida do status (decorativa: o texto do status acompanha). */
@Composable
fun StatusDot(status: CharacterStatus, modifier: Modifier = Modifier, size: Dp = 8.dp) {
    Box(
        modifier = modifier
            .size(size)
            .background(status.color, CircleShape),
    )
}
