package com.renderson.rickmorty.data.mapper

import com.renderson.rickmorty.data.local.entity.FavoriteCharacterEntity
import com.renderson.rickmorty.domain.model.Character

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

fun FavoriteCharacterEntity.toDomain(): Character = toSnapshot().toDomain()
