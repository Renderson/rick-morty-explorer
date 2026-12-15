package com.renderson.rickmorty.testutil

import com.renderson.rickmorty.data.remote.dto.CharacterDto
import com.renderson.rickmorty.data.remote.dto.CharacterPageDto
import com.renderson.rickmorty.data.remote.dto.LocationRefDto
import com.renderson.rickmorty.data.remote.dto.PageInfoDto

fun characterDto(
    id: Int = 1,
    name: String = "Rick Sanchez",
    status: String = "Alive",
    origin: LocationRefDto = LocationRefDto("Earth (C-137)", "https://rickandmortyapi.com/api/location/1"),
    location: LocationRefDto = LocationRefDto("Citadel of Ricks", "https://rickandmortyapi.com/api/location/3"),
    episode: List<String> = listOf(
        "https://rickandmortyapi.com/api/episode/1",
        "https://rickandmortyapi.com/api/episode/28",
    ),
) = CharacterDto(
    id = id,
    name = name,
    status = status,
    species = "Human",
    type = "",
    gender = "Male",
    origin = origin,
    location = location,
    image = "https://rickandmortyapi.com/api/character/avatar/$id.jpeg",
    episode = episode,
    url = "https://rickandmortyapi.com/api/character/$id",
    created = "2017-11-04T18:48:46.250Z",
)

fun characterPageDto(
    results: List<CharacterDto> = listOf(characterDto()),
    next: String? = "https://rickandmortyapi.com/api/character?page=2",
    count: Int = 826,
) = CharacterPageDto(
    info = PageInfoDto(count = count, pages = 42, next = next, prev = null),
    results = results,
)
