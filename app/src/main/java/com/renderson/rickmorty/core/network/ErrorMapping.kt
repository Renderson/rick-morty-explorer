package com.renderson.rickmorty.core.network

import com.renderson.rickmorty.core.common.AppError
import com.renderson.rickmorty.core.common.AppResult
import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

/** Traduz exceções de rede/IO para [AppError]. */
fun Throwable.toAppError(): AppError = when (this) {
    is HttpException -> AppError.Http(code())
    is IOException -> AppError.Network // sem conexão, DNS, timeout, conexão interrompida
    else -> AppError.Unknown(this)
}

/**
 * Executa [block] convertendo falhas em [AppResult.Failure].
 * [CancellationException] é relançada para não quebrar o cancelamento cooperativo de coroutines.
 */
suspend inline fun <T> safeCall(crossinline block: suspend () -> T): AppResult<T> =
    try {
        AppResult.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        AppResult.Failure(e.toAppError())
    }
