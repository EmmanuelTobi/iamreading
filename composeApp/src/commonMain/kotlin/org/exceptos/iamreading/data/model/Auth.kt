package org.exceptos.iamreading.data.model

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class SignUpRequest(
    val fullname: String,
    val email: String,
    val password: String
)

@Serializable
data class AuthResponse(
    val id: String = "",
    val email: String = "",
    val fullname: String = "",
    val token: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)
