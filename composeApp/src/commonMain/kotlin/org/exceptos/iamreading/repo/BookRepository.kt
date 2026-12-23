package org.exceptos.iamreading.repo

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.datetime.Clock.System
import org.exceptos.iamreading.data.dao.BookDao
import org.exceptos.iamreading.data.dao.BookNoteDao
import org.exceptos.iamreading.data.dao.StatsDao
import org.exceptos.iamreading.data.model.Book
import org.exceptos.iamreading.data.model.BookNotes
import org.exceptos.iamreading.data.model.BookStatus
import org.exceptos.iamreading.data.model.Stats

class BookRepository(
    private val bookDao: BookDao,
    private val statsDao: StatsDao,
    private val noteDao: BookNoteDao) {

    var bookStatus : BookStatus = BookStatus.CURRENTLY_READING

    fun getAllBooks(): Flow<List<Book>> = bookDao.getAllBooks()

    fun getBooksByStatus(status: String): Flow<List<Book>> =
        bookDao.getBooksByStatus(status)

    suspend fun getBookById(id: Int): Flow<Book?> = bookDao.getBookById(id)

    fun getBookStatByType(type: String) : Flow<Stats?> {
        return statsDao.getStatsByType(type)
    }

    suspend fun setBookStat(type: String) {
        val existingStats: Stats? = getBookStatByType(type).firstOrNull()

        if (existingStats == null) {
            println("Stat for type '$type' not found. Inserting new stat.")
            val newStat = Stats(
                statsType = type,
                statsCount = 1,
                lastUpdated = System.now().toString() // Use Clock.System
            )
            statsDao.insert(newStat)
        } else {

            println("Stat for type '$type' found. Updating count from ${existingStats.statsCount}.")

            val updatedCount = existingStats.statsCount + 1
            val newLastUpdated = System.now().toString()

            statsDao.updateStatsByType(
                type = type,
                value = updatedCount,
                lastUpdated = newLastUpdated
            )

        }

    }

    suspend fun insertBook(
        title: String,
        author: String,
        description: String,
        imageUrl: String?,
        status: String,
        totalPages: Int = 0,
        currentPage: Int = 0
    ) {

        val book = Book(
            title = title,
            author = author,
            description = description,
            imageUrl = imageUrl ?: "",
            status = status,
            totalNotes = 0,
            totalPages = totalPages,
            currentPage = currentPage
        )

        bookDao.insertBook(book)
    }

    suspend fun addBookNote(description: String, bookName: String, noteFromPage: Int, noteImage: String = "") {
        val cleanBookName = bookName.trim()
        val bookNote = BookNotes(
            description = description,
            bookName = cleanBookName,
            noteFromPage = noteFromPage,
            dateAdded = System.now().toString(),
            dateModified = System.now().toString(),
            noteImage = noteImage
        )
        noteDao.insertAll(bookNote)

        val book = bookDao.findByTitleDirect(cleanBookName)
        if (book != null) {
            val updatedCurrentPage = maxOf(book.currentPage, noteFromPage)
            bookDao.updateBook(
                id = book.id,
                title = book.title,
                author = book.author,
                description = book.description,
                imageUrl = book.imageUrl,
                status = book.status,
                totalNotes = book.totalNotes + 1,
                totalPages = book.totalPages,
                currentPage = updatedCurrentPage
            )
        }
    }

    fun getBookNotes(bookName: String): Flow<List<BookNotes>> {
        return noteDao.findByTitle(bookName.trim())
    }

    suspend fun getAllNotes(): List<BookNotes> = noteDao.getAll()

    suspend fun deleteBook(book: Book) = bookDao.deleteBook(book)

    suspend fun deleteAllBooks() = bookDao.deleteAllBooks()

    suspend fun updateBook(
        id: Int,
        title: String,
        author: String,
        description: String,
        imageUrl: String?,
        status: BookStatus,
        totalNotes: Int = 0,
        totalPages: Int = 0,
        currentPage: Int = 0,
        previousTitle: String? = null
    ) {
        val cleanTitle = title.trim()
        bookDao.updateBook(id, cleanTitle, author.trim(), description.trim(), imageUrl, status.name, totalNotes, totalPages, currentPage)
        val cleanPrevious = previousTitle?.trim()
        if (!cleanPrevious.isNullOrEmpty() && !cleanPrevious.equals(cleanTitle, ignoreCase = false)) {
            noteDao.updateBookName(cleanPrevious, cleanTitle)
        }
    }
}