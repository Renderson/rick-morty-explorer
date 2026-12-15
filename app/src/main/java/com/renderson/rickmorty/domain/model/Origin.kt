package com.renderson.rickmorty.domain.model

/**
 * Referência a um local da série, usada tanto para a origem quanto para a localização atual.
 * [id] é nulo quando a API não informa o local (nome "unknown" e url vazia).
 */
data class Origin(
    val name: String,
    val id: Int?,
)
