package com.renderson.rickmorty.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class CharacterStatusTest {

    @Test
    fun `converte valores da API ignorando caixa e espacos`() {
        assertEquals(CharacterStatus.ALIVE, CharacterStatus.fromApi("Alive"))
        assertEquals(CharacterStatus.DEAD, CharacterStatus.fromApi("dead"))
        assertEquals(CharacterStatus.UNKNOWN, CharacterStatus.fromApi(" unknown "))
    }

    @Test
    fun `valor inesperado ou nulo vira UNKNOWN`() {
        assertEquals(CharacterStatus.UNKNOWN, CharacterStatus.fromApi("zombie"))
        assertEquals(CharacterStatus.UNKNOWN, CharacterStatus.fromApi(""))
        assertEquals(CharacterStatus.UNKNOWN, CharacterStatus.fromApi(null))
    }
}
