package com.ynovlbpstudent.bookmanagement.domain.port

import com.ynovlbpstudent.bookmanagement.domain.model.Book

interface BookPort {
    fun getAllBooks(): List<Book>
    fun createBook(book: Book)
    fun reserveBook(name: String)
}
