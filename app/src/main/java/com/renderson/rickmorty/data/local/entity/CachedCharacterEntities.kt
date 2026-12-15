package com.renderson.rickmorty.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Uma lista já carregada da API (busca + filtro), identificada por [listKey].
 * Guarda o necessário para reexibi-la sem rede.
 */
@Entity(tableName = "cached_lists")
data class CachedListEntity(
    @PrimaryKey @ColumnInfo(name = "list_key") val listKey: String,
    @ColumnInfo(name = "next_page") val nextPage: Int?,
    @ColumnInfo(name = "total_count") val totalCount: Int,
    /** Última vez que a lista foi atualizada pela rede; define quais listas são descartadas. */
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)

/** Personagem de uma lista em cache, na posição em que a API o devolveu. */
@Entity(
    tableName = "cached_characters",
    primaryKeys = ["list_key", "position"],
    indices = [Index("id")],
)
data class CachedCharacterEntity(
    @ColumnInfo(name = "list_key") val listKey: String,
    val position: Int,
    @Embedded val character: CharacterSnapshot,
)

/** Colunas de um personagem, como exibido pela lista e pelo detalhe. */
data class CharacterSnapshot(
    val id: Int,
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
)
