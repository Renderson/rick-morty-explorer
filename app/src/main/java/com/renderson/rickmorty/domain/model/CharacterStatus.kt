package com.renderson.rickmorty.domain.model

/** Status de vida do personagem. [apiValue] é o valor aceito pelo filtro `status` da API. */
enum class CharacterStatus(val apiValue: String) {
    ALIVE("alive"),
    DEAD("dead"),
    UNKNOWN("unknown"),
    ;

    companion object {
        /** Converte o valor recebido da API; qualquer valor inesperado vira [UNKNOWN]. */
        fun fromApi(value: String?): CharacterStatus =
            entries.firstOrNull { it.apiValue.equals(value?.trim(), ignoreCase = true) } ?: UNKNOWN
    }
}
