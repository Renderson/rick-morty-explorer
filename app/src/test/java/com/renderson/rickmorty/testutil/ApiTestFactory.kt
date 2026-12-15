package com.renderson.rickmorty.testutil

import com.renderson.rickmorty.core.di.NetworkModule
import com.renderson.rickmorty.data.remote.api.RickAndMortyApi
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer

/** Cria a API real (mesmo Json/Retrofit da produção) apontando para o [MockWebServer]. */
fun MockWebServer.createApi(): RickAndMortyApi =
    NetworkModule.provideRickAndMortyApi(
        NetworkModule.provideRetrofit(
            okHttpClient = OkHttpClient(),
            json = NetworkModule.provideJson(),
            baseUrl = url("/").toString(),
        ),
    )

fun readResource(path: String): String =
    requireNotNull(object {}.javaClass.classLoader?.getResource(path)) { "Recurso não encontrado: $path" }
        .readText()

fun jsonResponse(resource: String, code: Int = 200): MockResponse =
    MockResponse()
        .setResponseCode(code)
        .setHeader("Content-Type", "application/json")
        .setBody(readResource(resource))
