package org.exceptos.iamreading.screens.profile

import dev.icerock.moko.mvvm.viewmodel.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.exceptos.iamreading.data.model.BookStatus
import org.exceptos.iamreading.repo.BookRepository
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

data class UserProfile(
    val name: String,
    val email: String
)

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
    val currentUser = MutableStateFlow<UserProfile?>(null)
    val syncStatus = MutableStateFlow<CloudSyncStatus>(CloudSyncStatus.Idle)
}

class ProfileViewModel : ViewModel(), KoinComponent {
    private val bookRepository: BookRepository by inject()

    val currentUser: StateFlow<UserProfile?> = UserSessionStore.currentUser.asStateFlow()
    val syncStatus: StateFlow<CloudSyncStatus> = UserSessionStore.syncStatus.asStateFlow()

    private val _activitySummary = MutableStateFlow(ReadingActivitySummary())
    val activitySummary: StateFlow<ReadingActivitySummary> = _activitySummary.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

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

    fun signIn(email: String, password: String): Boolean {
        val cleanEmail = email.trim()
        if (!isValidEmail(cleanEmail)) {
            _authError.value = "Please enter a valid email address."
            return false
        }
        if (password.isBlank()) {
            _authError.value = "Please enter your password."
            return false
        }

        val displayName = cleanEmail
            .substringBefore('@')
            .replace('.', ' ')
            .replace('_', ' ')
            .split(' ')
            .filter { it.isNotBlank() }
            .joinToString(" ") { part ->
                part.replaceFirstChar { it.uppercase() }
            }
            .ifBlank { "Reader" }

        _authError.value = null
        UserSessionStore.currentUser.value = UserProfile(
            name = displayName,
            email = cleanEmail
        )
        UserSessionStore.syncStatus.value = CloudSyncStatus.Idle
        return true
    }

    fun signUp(name: String, email: String, password: String): Boolean {
        val cleanName = name.trim()
        val cleanEmail = email.trim()
        if (cleanName.isBlank()) {
            _authError.value = "Please enter your full name."
            return false
        }
        if (!isValidEmail(cleanEmail)) {
            _authError.value = "Please enter a valid email address."
            return false
        }
        if (password.length < 6) {
            _authError.value = "Password must be at least 6 characters."
            return false
        }

        _authError.value = null
        UserSessionStore.currentUser.value = UserProfile(
            name = cleanName,
            email = cleanEmail
        )
        UserSessionStore.syncStatus.value = CloudSyncStatus.Idle
        return true
    }

    fun signOut() {
        _authError.value = null
        UserSessionStore.currentUser.value = null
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
