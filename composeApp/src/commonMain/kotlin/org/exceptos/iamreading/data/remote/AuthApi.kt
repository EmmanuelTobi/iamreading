package org.exceptos.iamreading.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import org.exceptos.iamreading.data.model.AuthResponse
import org.exceptos.iamreading.data.model.LoginRequest
import org.exceptos.iamreading.data.model.SignUpRequest

class AuthApi(private val client: HttpClient) {

    suspend fun login(request: LoginRequest): AuthResponse =
        client.post("user/login") { setBody(request) }.body()

    suspend fun signUp(request: SignUpRequest): AuthResponse =
        client.post("user/create") { setBody(request) }.body()
}
