package org.exceptos.iamreading.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import org.exceptos.iamreading.data.model.BookNotes

@Dao
interface BookNoteDao {
    @Query("SELECT * FROM book_notes")
    suspend fun getAll(): List<BookNotes>

    @Query("SELECT * FROM book_notes WHERE LOWER(bookName) = LOWER(:title) ORDER BY id DESC")
    fun findByTitle(title: String): Flow<List<BookNotes>>

    @Insert
    suspend fun insertAll(vararg bookNotes: BookNotes)

    @Delete
    suspend fun delete(bookNote: BookNotes)

    @Query("UPDATE book_notes SET bookName = :newTitle WHERE LOWER(bookName) = LOWER(:oldTitle)")
    suspend fun updateBookName(oldTitle: String, newTitle: String)

    @Query("DELETE FROM book_notes")
    suspend fun deleteAll()

}