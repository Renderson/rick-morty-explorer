package com.renderson.rickmorty.core.database

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.renderson.rickmorty.data.local.dao.CharacterCacheDao
import com.renderson.rickmorty.data.local.dao.FavoriteDao
import com.renderson.rickmorty.data.local.entity.CachedCharacterEntity
import com.renderson.rickmorty.data.local.entity.CachedListEntity
import com.renderson.rickmorty.data.local.entity.FavoriteCharacterEntity

@Database(
    entities = [FavoriteCharacterEntity::class, CachedListEntity::class, CachedCharacterEntity::class],
    version = 2,
    exportSchema = true,
    // v2: tabelas do cache offline. Só cria tabelas, então o Room gera a migração.
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun favoriteDao(): FavoriteDao

    abstract fun characterCacheDao(): CharacterCacheDao

    companion object {
        const val NAME = "rick_morty.db"
    }
}
