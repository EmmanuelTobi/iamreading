package org.exceptos.iamreading.screens.profile

import dev.icerock.moko.mvvm.viewmodel.ViewModel
import io.ktor.client.plugins.ResponseException
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.io.IOException
import org.exceptos.iamreading.data.model.AuthResponse
import org.exceptos.iamreading.data.model.BookStatus
import org.exceptos.iamreading.handlers.ResultHandler
import org.exceptos.iamreading.repo.AuthRepository
import org.exceptos.iamreading.repo.BookRepository
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

data class UserProfile(
    val name: String,
    val email: String
)

private fun AuthResponse.toUserProfile() = UserProfile(name = fullname, email = email)

data class ReadingActivitySummary(
    val totalBooks: Int = 0,
    val currentlyReading: Int = 0,
    val wantToRead: Int = 0,
    val finished: Int = 0,
    val totalNotes: Int = 0,
    val totalPagesRead: Int = 0
)

sealed class CloudSyncStatus {
    object Idle : CloudSyncStatus()
    object Syncing : CloudSyncStatus()
    data class Synced(val timestamp: String) : CloudSyncStatus()
    data class Error(val message: String) : CloudSyncStatus()
}

private object UserSessionStore {
    val syncStatus = MutableStateFlow<CloudSyncStatus>(CloudSyncStatus.Idle)
}

class ProfileViewModel : ViewModel(), KoinComponent {
    private val bookRepository: BookRepository by inject()
    private val authRepository: AuthRepository by inject()

    val currentUser: StateFlow<UserProfile?> = authRepository.session
        .map { it?.toUserProfile() }
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            authRepository.session.value?.toUserProfile()
        )
    val syncStatus: StateFlow<CloudSyncStatus> = UserSessionStore.syncStatus.asStateFlow()

    private val _activitySummary = MutableStateFlow(ReadingActivitySummary())
    val activitySummary: StateFlow<ReadingActivitySummary> = _activitySummary.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _isAuthenticating = MutableStateFlow(false)
    val isAuthenticating: StateFlow<Boolean> = _isAuthenticating.asStateFlow()

    fun loadReadingActivity() {
        viewModelScope.launch {
            bookRepository.getAllBooks().collect { books ->
                val notesCount = bookRepository.getAllNotes().size
                _activitySummary.value = ReadingActivitySummary(
                    totalBooks = books.size,
                    currentlyReading = books.count { it.status == BookStatus.CURRENTLY_READING.name },
                    wantToRead = books.count { it.status == BookStatus.WANT_TO_READ.name },
                    finished = books.count { it.status == BookStatus.FINISHED.name },
                    totalNotes = notesCount,
                    totalPagesRead = books.sumOf { maxOf(0, it.currentPage) }
                )
            }
        }
    }

    fun clearError() {
        _authError.value = null
    }

    fun signIn(email: String, password: String) {
        val cleanEmail = email.trim()
        if (!isValidEmail(cleanEmail)) {
            _authError.value = "Please enter a valid email address."
            return
        }
        if (password.isBlank()) {
            _authError.value = "Please enter your password."
            return
        }

        authenticate(unauthorizedMessage = "Incorrect email or password.") {
            authRepository.login(cleanEmail, password)
        }
    }

    fun signUp(name: String, email: String, password: String) {
        val cleanName = name.trim()
        val cleanEmail = email.trim()
        if (cleanName.isBlank()) {
            _authError.value = "Please enter your full name."
            return
        }
        if (!isValidEmail(cleanEmail)) {
            _authError.value = "Please enter a valid email address."
            return
        }
        if (password.length < 6) {
            _authError.value = "Password must be at least 6 characters."
            return
        }

        authenticate(
            unauthorizedMessage = "We couldn't create your account. Please try again.") {
            authRepository.signUp(cleanName, cleanEmail, password)
            }
    }

    private fun authenticate(
        unauthorizedMessage: String,
        request: suspend () -> ResultHandler<AuthResponse>
    ) {
        if (_isAuthenticating.value) return
        _authError.value = null
        _isAuthenticating.value = true
        viewModelScope.launch {
            try {
                val result = request()
                if (result is ResultHandler.Error) {
                    _authError.value = authErrorMessage(result.exception, unauthorizedMessage)
                }
            } finally {
                _isAuthenticating.value = false
            }
        }
    }

    private fun authErrorMessage(exception: Exception, unauthorizedMessage: String): String =
        when (exception) {
            is ResponseException -> when (exception.response.status) {
                HttpStatusCode.Unauthorized -> unauthorizedMessage
                HttpStatusCode.Conflict -> "An account with this email already exists."
                HttpStatusCode.BadRequest -> "Please check your details and try again."
                else -> "Something went wrong on our side. Please try again later."
            }
            is IOException -> "Couldn't reach the server. Check your connection and try again."
            else -> exception.message?.takeIf { it.isNotBlank() } ?: "Something went wrong. Please try again."
        }

    fun signOut() {
        _authError.value = null
        authRepository.signOut()
        UserSessionStore.syncStatus.value = CloudSyncStatus.Idle
    }

    fun syncReadingActivity() {
        val summary = _activitySummary.value
        _authError.value = null
        UserSessionStore.syncStatus.value = CloudSyncStatus.Syncing
    }

    private fun isValidEmail(email: String): Boolean {
        val atIndex = email.indexOf('@')
        val dotIndex = email.lastIndexOf('.')
        return atIndex > 0 && dotIndex > atIndex + 1 && dotIndex < email.length - 1
    }
}
