package com.renderson.rickmorty.data.local

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.renderson.rickmorty.core.database.AppDatabase
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Valida as migrações contra os schemas exportados em `app/schemas`. */
@RunWith(AndroidJUnit4::class)
class MigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java,
    )

    @Test
    fun migra1Para2PreservandoOsFavoritos() {
        helper.createDatabase(DB_NAME, 1).use { db ->
            db.insert(
                "favorite_characters",
                SQLiteDatabase.CONFLICT_REPLACE,
                ContentValues().apply {
                    put("id", 1)
                    put("name", "Rick Sanchez")
                    put("status", "ALIVE")
                    put("species", "Human")
                    put("type", "")
                    put("gender", "Male")
                    put("image_url", "https://rickandmortyapi.com/api/character/avatar/1.jpeg")
                    put("origin_name", "Earth (C-137)")
                    put("origin_id", 1)
                    put("location_name", "Citadel of Ricks")
                    put("location_id", 3)
                    put("episode_ids", "1,2,3")
                    put("added_at", 10L)
                },
            )
        }

        // Valida o schema da v2 após rodar a AutoMigration declarada no AppDatabase.
        helper.runMigrationsAndValidate(DB_NAME, 2, true).use { db ->
            db.query("SELECT name FROM favorite_characters WHERE id = 1").use { cursor ->
                cursor.moveToFirst()
                assertEquals("Rick Sanchez", cursor.getString(0))
            }
            db.query("SELECT COUNT(*) FROM cached_lists").use { cursor ->
                cursor.moveToFirst()
                assertEquals(0, cursor.getInt(0))
            }
        }
    }

    private companion object {
        const val DB_NAME = "migration-test"
    }
}
