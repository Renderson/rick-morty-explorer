package com.renderson.rickmorty.presentation.navigation

import kotlinx.serialization.Serializable

/** Rotas type-safe do Navigation Compose (serializadas com kotlinx.serialization). */
sealed interface Route {
    @Serializable
    data object CharacterList : Route

    @Serializable
    data object Favorites : Route

    @Serializable
    data class CharacterDetail(val characterId: Int) : Route
}
