package com.renderson.rickmorty.presentation.common

import com.renderson.rickmorty.domain.model.Character
import com.renderson.rickmorty.domain.model.CharacterStatus
import com.renderson.rickmorty.domain.model.Origin

/** Dados fixos para os `@Preview`s. */
internal val PreviewCharacters = listOf(
    Character(
        id = 1,
        name = "Rick Sanchez",
        status = CharacterStatus.ALIVE,
        species = "Human",
        type = "",
        gender = "Male",
        imageUrl = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
        origin = Origin("Earth (C-137)", 1),
        location = Origin("Citadel of Ricks", 3),
        episodeIds = (1..51).toList(),
    ),
    Character(
        id = 8,
        name = "Adjudicator Rick",
        status = CharacterStatus.DEAD,
        species = "Human",
        type = "",
        gender = "Male",
        imageUrl = "https://rickandmortyapi.com/api/character/avatar/8.jpeg",
        origin = Origin("unknown", null),
        location = Origin("Citadel of Ricks", 3),
        episodeIds = listOf(28),
    ),
    Character(
        id = 15,
        name = "Alien Rick",
        status = CharacterStatus.UNKNOWN,
        species = "Alien",
        type = "",
        gender = "Male",
        imageUrl = "https://rickandmortyapi.com/api/character/avatar/15.jpeg",
        origin = Origin("unknown", null),
        location = Origin("Citadel of Ricks", 3),
        episodeIds = listOf(10),
    ),
)
