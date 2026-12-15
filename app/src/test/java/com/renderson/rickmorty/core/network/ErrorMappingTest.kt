package com.renderson.rickmorty.core.network

import com.renderson.rickmorty.core.common.AppError
import com.renderson.rickmorty.core.common.AppResult
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlin.coroutines.cancellation.CancellationException

class ErrorMappingTest {

    @Test
    fun `falhas de IO viram Network`() {
        assertEquals(AppError.Network, UnknownHostException("sem dns").toAppError())
        assertEquals(AppError.Network, SocketTimeoutException("timeout").toAppError())
        assertEquals(AppError.Network, IOException("conexao caiu").toAppError())
    }

    @Test
    fun `HttpException vira Http com o codigo`() {
        val error = httpException(503).toAppError()

        assertEquals(AppError.Http(503), error)
    }

    @Test
    fun `404 e identificado como nao encontrado`() {
        assertTrue((httpException(404).toAppError() as AppError.Http).isNotFound)
    }

    @Test
    fun `429 e identificado como limite de requisicoes`() {
        assertTrue((httpException(429).toAppError() as AppError.Http).isRateLimited)
    }

    @Test
    fun `outras excecoes viram Unknown preservando a causa`() {
        val cause = SerializationException("json invalido")

        val error = cause.toAppError()

        assertTrue(error is AppError.Unknown)
        assertSame(cause, (error as AppError.Unknown).cause)
    }

    @Test
    fun `safeCall envolve sucesso e falha`() = runTest {
        assertEquals(AppResult.Success(42), safeCall { 42 })
        assertEquals(AppResult.Failure(AppError.Network), safeCall<Int> { throw IOException() })
    }

    @Test(expected = CancellationException::class)
    fun `safeCall relanca CancellationException`() = runTest {
        safeCall<Int> { throw CancellationException("cancelado") }
    }

    private fun httpException(code: Int) =
        HttpException(Response.error<Any>(code, "".toResponseBody(null)))
}
