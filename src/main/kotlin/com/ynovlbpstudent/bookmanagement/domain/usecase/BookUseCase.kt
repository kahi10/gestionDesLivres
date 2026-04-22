package com.ynovlbpstudent.bookmanagement.domain.usecase

import com.ynovlbpstudent.bookmanagement.domain.model.Book
import com.ynovlbpstudent.bookmanagement.domain.port.BookPort

class BookUseCase(
    private val bookPort: BookPort
) {
    fun getAllBooks(): List<Book> {
        return bookPort.getAllBooks().sortedBy {
            it.name.lowercase()
        }
    }

    fun addBook(book: Book) {
        bookPort.createBook(book)
    }

    fun reserveBook(name: String) {
        val books = bookPort.getAllBooks()
        val book = books.find { it.name == name }
            ?: throw IllegalArgumentException("Book $name not found")

        if (book.reserved) {
            throw IllegalStateException("Book $name is already reserved")
        }

        bookPort.reserveBook(name)
    }
}
