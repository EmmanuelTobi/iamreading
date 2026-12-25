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
import org.exceptos.iamreading.utils.PersistHandler

private const val SESSION_KEY = "session"

class AuthRepository(
    private val authApi: AuthApi,
    private val persist: PersistHandler
) {

    private val _session = MutableStateFlow(persist.load<AuthResponse>(SESSION_KEY))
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

        startSession(finalResponse)
        ResultHandler.Success(finalResponse)

    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        ResultHandler.Error(e)
    }

    fun signOut() {
        persist.remove(SESSION_KEY)
        _session.value = null
    }

    private fun startSession(user: AuthResponse) {
        persist.save(SESSION_KEY, user)
        _session.value = user
    }

    private suspend fun authenticate(
        request: suspend () -> AuthResponse
    ): ResultHandler<AuthResponse> = try {

        val response = request()

        startSession(response)
        ResultHandler.Success(response)

    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        ResultHandler.Error(e)
    }
}
