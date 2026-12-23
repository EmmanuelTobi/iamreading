package org.exceptos.iamreading.screens.book_details

import dev.icerock.moko.mvvm.viewmodel.ViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.toLocalDateTime
import org.exceptos.iamreading.data.model.Book
import org.exceptos.iamreading.data.model.BookNotes
import org.exceptos.iamreading.data.model.BookStatus
import org.exceptos.iamreading.repo.BookRepository
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import kotlin.math.roundToInt

class BookDetailsViewModel : ViewModel(), KoinComponent {
    private val bookRepository: BookRepository by inject()

    private val _book = MutableStateFlow<Book?>(null)
    val book: StateFlow<Book?> = _book.asStateFlow()

    private val _bookNotes = MutableStateFlow<List<BookNotes>>(emptyList())
    val bookNotes: StateFlow<List<BookNotes>> = _bookNotes.asStateFlow()

    private val _currentPage = MutableStateFlow(0)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()

    private val _averageReadingPace = MutableStateFlow("0 pages/day")
    val averageReadingPace: StateFlow<String> = _averageReadingPace.asStateFlow()

    private val _aiResponse = MutableStateFlow<String?>(null)
    val aiResponse: StateFlow<String?> = _aiResponse.asStateFlow()

    private var notesJob: Job? = null

    fun loadBook(id: Int) {
        viewModelScope.launch {
            bookRepository.getBookById(id).collect { bookValue ->
                _book.value = bookValue
                bookValue?.let { currentBook ->
                    _currentPage.value = currentBook.currentPage
                    updateReadingPace()
                    loadBookNotesForTitle(currentBook.title)
                }
            }
        }
    }

    fun updateBookStatus(status: BookStatus) {
        _book.value?.let { currentBook ->
            _book.value = currentBook.copy(status = status.name)
            updateReadingPace()
            viewModelScope.launch {
                bookRepository.updateBook(
                    id = currentBook.id,
                    title = currentBook.title,
                    author = currentBook.author,
                    description = currentBook.description,
                    imageUrl = currentBook.imageUrl,
                    status = status,
                    totalNotes = currentBook.totalNotes,
                    totalPages = currentBook.totalPages,
                    currentPage = currentBook.currentPage
                )
            }
        }
    }

    fun updateBook(
        title: String,
        author: String,
        description: String,
        status: BookStatus,
        totalPages: Int,
        currentPage: Int
    ) {
        val currentBook = _book.value ?: return
        val cleanTitle = title.trim()
        val cleanAuthor = author.trim()
        val cleanDescription = description.trim()
        val sanitizedTotalPages = maxOf(0, totalPages)
        val sanitizedCurrentPage = if (sanitizedTotalPages > 0) {
            currentPage.coerceIn(0, sanitizedTotalPages)
        } else {
            maxOf(0, currentPage)
        }

        _book.value = currentBook.copy(
            title = cleanTitle,
            author = cleanAuthor,
            description = cleanDescription,
            status = status.name,
            totalPages = sanitizedTotalPages,
            currentPage = sanitizedCurrentPage
        )
        _currentPage.value = sanitizedCurrentPage
        updateReadingPace()

        viewModelScope.launch {
            bookRepository.updateBook(
                id = currentBook.id,
                title = cleanTitle,
                author = cleanAuthor,
                description = cleanDescription,
                imageUrl = currentBook.imageUrl,
                status = status,
                totalNotes = currentBook.totalNotes,
                totalPages = sanitizedTotalPages,
                currentPage = sanitizedCurrentPage,
                previousTitle = currentBook.title
            )
            if (!cleanTitle.equals(currentBook.title.trim(), ignoreCase = true)) {
                loadBookNotesForTitle(cleanTitle)
            }
        }
    }

    fun deleteBook() {
        _book.value?.let { currentBook ->
            viewModelScope.launch {
                bookRepository.deleteBook(currentBook)
            }
        }
    }

    fun loadBookNotes() {
        val title = _book.value?.title
        if (title != null) {
            loadBookNotesForTitle(title)
        }
    }

    private fun loadBookNotesForTitle(title: String) {
        notesJob?.cancel()
        notesJob = viewModelScope.launch {
            bookRepository.getBookNotes(title.trim()).collect { notes ->
                _bookNotes.value = notes
                updateReadingPace()
            }
        }
    }

    private fun updateReadingPace() {
        val notes = _bookNotes.value
        val currPage = _currentPage.value
        val status = _book.value?.status
        _averageReadingPace.value = calculatePace(notes, currPage, status)
    }

    private fun calculatePace(
        notes: List<BookNotes>,
        currentPage: Int,
        status: String?
    ): String {
        val maxPageInNotes = notes.maxOfOrNull { it.noteFromPage } ?: 0
        val totalPagesRead = maxOf(currentPage, maxPageInNotes)

        if (totalPagesRead <= 0) return "0 pages/day"

        val noteInstants = notes.mapNotNull { note ->
            try {
                Instant.parse(note.dateAdded)
            } catch (_: Exception) {
                null
            }
        }.sorted()

        if (noteInstants.isEmpty()) {
            return "No dated logs yet"
        }

        val timeZone = TimeZone.currentSystemDefault()
        val firstDate = noteInstants.first().toLocalDateTime(timeZone).date
        val lastNoteDate = noteInstants.last().toLocalDateTime(timeZone).date
        val today = Clock.System.now().toLocalDateTime(timeZone).date

        val endDate = if (status == BookStatus.FINISHED.name) {
            lastNoteDate
        } else {
            maxOf(lastNoteDate, today)
        }

        val calendarDaysSpan = firstDate.daysUntil(endDate)
        val readingDays = maxOf(1, calendarDaysSpan + 1)

        val rawPace = totalPagesRead.toDouble() / readingDays
        val roundedPace = (rawPace * 10.0).roundToInt() / 10.0

        if (rawPace > 0.0 && roundedPace == 0.0) {
            return "< 0.1 pages/day"
        }

        val paceText = if (roundedPace % 1.0 == 0.0) {
            roundedPace.toInt().toString()
        } else {
            roundedPace.toString()
        }
        val unit = if (roundedPace == 1.0) "page/day" else "pages/day"

        return "$paceText $unit"
    }

    fun analyzeBookWithAI(question: String, analyzeNotes: Boolean = false) {
        viewModelScope.launch {
            val book = _book.value
            if (book != null) {
                val context = buildString {
                    append("Book Title: ${book.title}\n")
                    append("Author: ${book.author}\n")
                    append("Description: ${book.description}\n")
                    
                    if (analyzeNotes && _bookNotes.value.isNotEmpty()) {
                        append("\nReader's Notes:\n")
                        _bookNotes.value.forEach { note ->
                            append("- Page ${note.noteFromPage}: ${note.description}\n")
                        }
                    }
                }
                
                // TODO: Implement actual AI service integration
                // For now, return a mock response
                _aiResponse.value = generateMockAIResponse(question, analyzeNotes)
            }
        }
    }

    private fun generateMockAIResponse(question: String, includesNotes: Boolean): String {
        return if (includesNotes) {
            "Based on your notes and the book content, here's an analysis of the themes and key points you've highlighted..."
        } else {
            "Here's an analysis of the book's themes, characters, and overall message..."
        }
    }
}