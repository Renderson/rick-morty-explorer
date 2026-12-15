package com.renderson.rickmorty.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Resposta paginada de `GET /character`. */
@Serializable
data class CharacterPageDto(
    @SerialName("info") val info: PageInfoDto,
    @SerialName("results") val results: List<CharacterDto> = emptyList(),
) {
    companion object {
        /** Página sem resultados (a API responde 404 quando a busca não encontra nada). */
        val EMPTY = CharacterPageDto(
            info = PageInfoDto(count = 0, pages = 0, next = null, prev = null),
            results = emptyList(),
        )
    }
}

@Serializable
data class PageInfoDto(
    @SerialName("count") val count: Int,
    @SerialName("pages") val pages: Int,
    @SerialName("next") val next: String? = null,
    @SerialName("prev") val prev: String? = null,
)

@Serializable
data class CharacterDto(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String,
    @SerialName("status") val status: String,
    @SerialName("species") val species: String,
    @SerialName("type") val type: String = "",
    @SerialName("gender") val gender: String,
    @SerialName("origin") val origin: LocationRefDto,
    @SerialName("location") val location: LocationRefDto,
    @SerialName("image") val image: String,
    @SerialName("episode") val episode: List<String> = emptyList(),
    @SerialName("url") val url: String = "",
    @SerialName("created") val created: String = "",
)

/** Referência a um local (origem ou localização atual); `url` vem vazia quando é "unknown". */
@Serializable
data class LocationRefDto(
    @SerialName("name") val name: String,
    @SerialName("url") val url: String = "",
)
