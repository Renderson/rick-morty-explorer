package com.renderson.rickmorty.data.mapper

import com.renderson.rickmorty.data.local.entity.CachedCharacterEntity
import com.renderson.rickmorty.data.local.entity.CharacterSnapshot
import com.renderson.rickmorty.data.local.entity.FavoriteCharacterEntity
import com.renderson.rickmorty.domain.model.Character
import com.renderson.rickmorty.domain.model.CharacterStatus
import com.renderson.rickmorty.domain.model.Origin

fun Character.toSnapshot(): CharacterSnapshot = CharacterSnapshot(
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
)

fun CharacterSnapshot.toDomain(): Character = Character(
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

/** Personagens de uma página na ordem da API, a partir da posição 0 (o DAO ajusta ao acrescentar). */
fun List<Character>.toCachedEntities(listKey: String): List<CachedCharacterEntity> =
    mapIndexed { index, character ->
        CachedCharacterEntity(listKey = listKey, position = index, character = character.toSnapshot())
    }

fun CachedCharacterEntity.toDomain(): Character = character.toDomain()

/** O favorito guarda as mesmas colunas, numa tabela própria (criada antes do cache). */
fun FavoriteCharacterEntity.toSnapshot(): CharacterSnapshot = CharacterSnapshot(
    id = id,
    name = name,
    status = status,
    species = species,
    type = type,
    gender = gender,
    imageUrl = imageUrl,
    originName = originName,
    originId = originId,
    locationName = locationName,
    locationId = locationId,
    episodeIds = episodeIds,
)
