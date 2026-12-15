package com.renderson.rickmorty.data.mapper

import com.renderson.rickmorty.data.remote.dto.CharacterDto
import com.renderson.rickmorty.data.remote.dto.CharacterPageDto
import com.renderson.rickmorty.data.remote.dto.LocationRefDto
import com.renderson.rickmorty.domain.model.Character
import com.renderson.rickmorty.domain.model.CharacterPage
import com.renderson.rickmorty.domain.model.CharacterStatus
import com.renderson.rickmorty.domain.model.Origin
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

fun CharacterPageDto.toDomain(): CharacterPage = CharacterPage(
    characters = results.map { it.toDomain() },
    nextPage = info.next.pageNumber(),
    totalCount = info.count,
)

fun CharacterDto.toDomain(): Character = Character(
    id = id,
    name = name,
    status = CharacterStatus.fromApi(status),
    species = species,
    type = type,
    gender = gender,
    imageUrl = image,
    origin = origin.toDomain(),
    location = location.toDomain(),
    episodeIds = episode.mapNotNull { it.trailingId() },
)

fun LocationRefDto.toDomain(): Origin = Origin(name = name, id = url.trailingId())

/** Extrai o número da página de uma URL como `.../character?page=2&name=rick`. */
internal fun String?.pageNumber(): Int? =
    this?.toHttpUrlOrNull()?.queryParameter("page")?.toIntOrNull()

/** Extrai o id do fim de uma URL de recurso, como `.../episode/28` → 28. */
internal fun String.trailingId(): Int? =
    trimEnd('/').substringAfterLast('/', missingDelimiterValue = "").toIntOrNull()
