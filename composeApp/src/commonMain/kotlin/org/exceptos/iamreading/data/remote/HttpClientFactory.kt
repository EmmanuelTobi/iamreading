package org.exceptos.iamreading.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

// The trailing slash matters: without it Ktor drops "api" when resolving relative paths.
private const val BASE_URL = "https://iamreading-core.onrender.com/api/"

// The server sleeps when idle and can take well over a minute to answer the first request.
private const val REQUEST_TIMEOUT_MS = 120_000L
private const val CONNECT_TIMEOUT_MS = 30_000L

fun createHttpClient(): HttpClient = HttpClient {
    expectSuccess = true

    install(ContentNegotiation) {
        json(Json {
            ignoreUnknownKeys = true
            isLenient = true
            coerceInputValues = true
        })
    }

    install(HttpTimeout) {
        requestTimeoutMillis = REQUEST_TIMEOUT_MS
        socketTimeoutMillis = REQUEST_TIMEOUT_MS
        connectTimeoutMillis = CONNECT_TIMEOUT_MS
    }

    defaultRequest {
        url(BASE_URL)
        contentType(ContentType.Application.Json)
    }
}
