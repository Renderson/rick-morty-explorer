package com.renderson.rickmorty.data.remote.api

import com.renderson.rickmorty.data.remote.dto.CharacterDto
import com.renderson.rickmorty.data.remote.dto.CharacterPageDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/** Endpoints da Rick and Morty API usados pelo app. Parâmetros nulos são omitidos da query. */
interface RickAndMortyApi {

    @GET("character")
    suspend fun getCharacters(
        @Query("page") page: Int,
        @Query("name") name: String? = null,
        @Query("status") status: String? = null,
    ): CharacterPageDto

    @GET("character/{id}")
    suspend fun getCharacter(@Path("id") id: Int): CharacterDto
}
