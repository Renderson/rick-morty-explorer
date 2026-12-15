package com.renderson.rickmorty.core.common

/** Fonte de tempo injetável (facilita testes determinísticos). */
fun interface Clock {
    fun now(): Long
}
