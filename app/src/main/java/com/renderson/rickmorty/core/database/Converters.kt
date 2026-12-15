package com.renderson.rickmorty.core.database

import androidx.room.TypeConverter

/** Converte listas de ids para texto ("1,2,28") e vice-versa. */
class Converters {

    @TypeConverter
    fun fromIntList(value: List<Int>): String = value.joinToString(separator = ",")

    @TypeConverter
    fun toIntList(value: String): List<Int> =
        if (value.isBlank()) emptyList() else value.split(",").mapNotNull { it.trim().toIntOrNull() }
}
