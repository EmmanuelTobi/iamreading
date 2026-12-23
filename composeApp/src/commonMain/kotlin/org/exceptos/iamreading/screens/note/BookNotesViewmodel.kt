package org.exceptos.iamreading.screens.note

import dev.icerock.moko.mvvm.viewmodel.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.exceptos.iamreading.data.model.Book
import org.exceptos.iamreading.repo.BookRepository
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class BookNotesViewModel : ViewModel(), KoinComponent {
    private val bookRepository: BookRepository by inject()

    private val _book = MutableStateFlow<Book?>(null)
    val book: StateFlow<Book?> = _book.asStateFlow()

    fun loadBook(bookId: Int) {
        viewModelScope.launch {
            bookRepository.getBookById(bookId).collect { bookValue ->
                _book.value = bookValue
            }
        }
    }

    fun addBookNote(
        description: String,
        pageNumber: Int,
        noteImage: String = "",
        onSuccess: () -> Unit,
    ) {
        val currentBook = _book.value ?: return
        viewModelScope.launch {
            bookRepository.addBookNote(
                description = description,
                bookName = currentBook.title,
                noteFromPage = pageNumber,
                noteImage = noteImage,
            )
            onSuccess()
        }
    }
}
