package com.renderson.rickmorty.data.mapper

import com.renderson.rickmorty.data.local.entity.FavoriteCharacterEntity
import com.renderson.rickmorty.domain.model.Character
import com.renderson.rickmorty.domain.model.CharacterStatus
import com.renderson.rickmorty.domain.model.Origin

fun Character.toFavoriteEntity(addedAt: Long): FavoriteCharacterEntity = FavoriteCharacterEntity(
    id = id,
    name = name,
    status = status.name,
    species = species,
    type = type,
    gender = gender,
    imageUrl = imageUrl,
    originName = origin.name,
    originId = origin.id,
    locationName = location.name,
    locationId = location.id,
    episodeIds = episodeIds,
    addedAt = addedAt,
)

fun FavoriteCharacterEntity.toDomain(): Character = Character(
    id = id,
    name = name,
    status = CharacterStatus.entries.firstOrNull { it.name == status } ?: CharacterStatus.UNKNOWN,
    species = species,
    type = type,
    gender = gender,
    imageUrl = imageUrl,
    origin = Origin(name = originName, id = originId),
    location = Origin(name = locationName, id = locationId),
    episodeIds = episodeIds,
)
