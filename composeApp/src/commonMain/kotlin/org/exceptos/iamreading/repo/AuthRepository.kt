package org.exceptos.iamreading.repo

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.exceptos.iamreading.data.model.AuthResponse
import org.exceptos.iamreading.data.model.LoginRequest
import org.exceptos.iamreading.data.model.SignUpRequest
import org.exceptos.iamreading.data.remote.AuthApi
import org.exceptos.iamreading.handlers.ResultHandler

class AuthRepository(private val authApi: AuthApi) {

    // Held in memory only, so the user is signed out when the app process ends.
    private val _session = MutableStateFlow<AuthResponse?>(null)
    val session: StateFlow<AuthResponse?> = _session.asStateFlow()

    suspend fun login(email: String, password: String): ResultHandler<AuthResponse> =
        authenticate { authApi.login(LoginRequest(email, password)) }

    suspend fun signUp(
        fullname: String,
        email: String,
        password: String
    ): ResultHandler<AuthResponse> = try {

        val response = authApi.signUp(SignUpRequest(fullname, email, password))
        val finalResponse = try {
            authApi.login(LoginRequest(email, password))
        } catch (_: Exception) {
            response
        }

        _session.value = finalResponse
        ResultHandler.Success(finalResponse)

    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        ResultHandler.Error(e)
    }

    fun signOut() {
        _session.value = null
    }

    private suspend fun authenticate(
        request: suspend () -> AuthResponse
    ): ResultHandler<AuthResponse> = try {

        val response = request()

        _session.value = response
        ResultHandler.Success(response)

    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        ResultHandler.Error(e)
    }
}
