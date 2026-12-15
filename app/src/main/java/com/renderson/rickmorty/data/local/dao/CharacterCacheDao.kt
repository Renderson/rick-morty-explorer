package com.renderson.rickmorty.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.renderson.rickmorty.data.local.entity.CachedCharacterEntity
import com.renderson.rickmorty.data.local.entity.CachedListEntity

/**
 * Cache das listas carregadas da API, para exibi-las sem rede.
 * Guarda as [keep] listas atualizadas mais recentemente; as demais são descartadas.
 */
@Dao
interface CharacterCacheDao {

    @Query("SELECT * FROM cached_lists WHERE list_key = :listKey")
    suspend fun getList(listKey: String): CachedListEntity?

    @Query("SELECT * FROM cached_characters WHERE list_key = :listKey ORDER BY position")
    suspend fun getCharacters(listKey: String): List<CachedCharacterEntity>

    /** Qualquer cópia do personagem (ele pode aparecer em várias listas). */
    @Query("SELECT * FROM cached_characters WHERE id = :id LIMIT 1")
    suspend fun findCharacter(id: Int): CachedCharacterEntity?

    /** Grava a primeira página, substituindo o que havia para a mesma lista. */
    @Transaction
    suspend fun replaceList(list: CachedListEntity, characters: List<CachedCharacterEntity>, keep: Int) {
        deleteCharacters(list.listKey)
        upsertList(list)
        insertCharacters(characters)
        deleteOldLists(keep)
        deleteOrphanCharacters()
    }

    /**
     * Acrescenta uma página ao fim de uma lista já em cache. Ignorada se a lista não estiver
     * no cache (a primeira página nunca foi gravada ou foi descartada).
     */
    @Transaction
    suspend fun appendPage(list: CachedListEntity, characters: List<CachedCharacterEntity>) {
        if (getList(list.listKey) == null) return
        val offset = countCharacters(list.listKey)
        upsertList(list)
        insertCharacters(characters.mapIndexed { index, item -> item.copy(position = offset + index) })
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertList(list: CachedListEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCharacters(characters: List<CachedCharacterEntity>)

    @Query("SELECT COUNT(*) FROM cached_characters WHERE list_key = :listKey")
    suspend fun countCharacters(listKey: String): Int

    @Query("DELETE FROM cached_characters WHERE list_key = :listKey")
    suspend fun deleteCharacters(listKey: String)

    @Query(
        "DELETE FROM cached_lists WHERE list_key NOT IN " +
            "(SELECT list_key FROM cached_lists ORDER BY updated_at DESC LIMIT :keep)",
    )
    suspend fun deleteOldLists(keep: Int)

    @Query("DELETE FROM cached_characters WHERE list_key NOT IN (SELECT list_key FROM cached_lists)")
    suspend fun deleteOrphanCharacters()
}
