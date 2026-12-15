package com.renderson.rickmorty.domain.model

data class Character(
    val id: Int,
    val name: String,
    val status: CharacterStatus,
    val species: String,
    /** Subespécie/variação; vazio quando a API não informa. */
    val type: String,
    val gender: String,
    val imageUrl: String,
    val origin: Origin,
    val location: Origin,
    /** Números dos episódios em que o personagem aparece. */
    val episodeIds: List<Int>,
)
