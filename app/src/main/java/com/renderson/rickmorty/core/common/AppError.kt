package com.renderson.rickmorty.core.common

/** Erros conhecidos pelas camadas de domínio e apresentação, independentes da biblioteca de rede. */
sealed interface AppError {
    /** Sem conexão, DNS ou timeout. */
    data object Network : AppError

    /** Resposta HTTP de erro (4xx/5xx). */
    data class Http(val code: Int) : AppError {
        val isNotFound: Boolean get() = code == 404
    }

    /** Qualquer outra falha (ex.: resposta inválida). */
    data class Unknown(val cause: Throwable? = null) : AppError
}
