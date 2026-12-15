package com.renderson.rickmorty.core.database

import org.junit.Assert.assertEquals
import org.junit.Test

class ConvertersTest {

    private val converters = Converters()

    @Test
    fun `lista de ids vira texto e volta`() {
        val ids = listOf(1, 28, 51)

        assertEquals("1,28,51", converters.fromIntList(ids))
        assertEquals(ids, converters.toIntList("1,28,51"))
    }

    @Test
    fun `lista vazia e texto invalido`() {
        assertEquals("", converters.fromIntList(emptyList()))
        assertEquals(emptyList<Int>(), converters.toIntList(""))
        assertEquals(listOf(3), converters.toIntList("a, 3 ,"))
    }
}
