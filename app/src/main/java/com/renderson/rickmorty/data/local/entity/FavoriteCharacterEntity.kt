package com.renderson.rickmorty.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Snapshot de um personagem favoritado: guarda tudo que a lista e o detalhe exibem,
 * para a tela de favoritos funcionar sem rede.
 */
@Entity(tableName = "favorite_characters")
data class FavoriteCharacterEntity(
    @PrimaryKey val id: Int,
    val name: String,
    /** Nome do enum `CharacterStatus`. */
    val status: String,
    val species: String,
    val type: String,
    val gender: String,
    @ColumnInfo(name = "image_url") val imageUrl: String,
    @ColumnInfo(name = "origin_name") val originName: String,
    @ColumnInfo(name = "origin_id") val originId: Int?,
    @ColumnInfo(name = "location_name") val locationName: String,
    @ColumnInfo(name = "location_id") val locationId: Int?,
    @ColumnInfo(name = "episode_ids") val episodeIds: List<Int>,
    /** Momento em que foi favoritado (epoch millis); define a ordem da tela de favoritos. */
    @ColumnInfo(name = "added_at") val addedAt: Long,
)
