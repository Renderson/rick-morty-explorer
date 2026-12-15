package com.renderson.rickmorty.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.renderson.rickmorty.data.local.entity.FavoriteCharacterEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    /** Favoritos do mais recente para o mais antigo. */
    @Query("SELECT * FROM favorite_characters ORDER BY added_at DESC")
    fun observeAll(): Flow<List<FavoriteCharacterEntity>>

    @Query("SELECT id FROM favorite_characters")
    fun observeIds(): Flow<List<Int>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_characters WHERE id = :id)")
    fun observeIsFavorite(id: Int): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_characters WHERE id = :id)")
    suspend fun isFavorite(id: Int): Boolean

    @Query("SELECT * FROM favorite_characters WHERE id = :id")
    suspend fun getById(id: Int): FavoriteCharacterEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: FavoriteCharacterEntity)

    @Query("DELETE FROM favorite_characters WHERE id = :id")
    suspend fun delete(id: Int)

    /**
     * Alterna o favorito numa única transação: toques rápidos repetidos não intercalam
     * "consultar" e "gravar". Retorna `true` se o personagem passou a ser favorito.
     */
    @Transaction
    suspend fun toggle(entity: FavoriteCharacterEntity): Boolean =
        if (isFavorite(entity.id)) {
            delete(entity.id)
            false
        } else {
            upsert(entity)
            true
        }
}
