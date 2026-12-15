package com.renderson.rickmorty.presentation.common

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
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
