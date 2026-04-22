package com.ynovlbpstudent.bookmanagement.infrastructure.driving.web.dto

import com.ynovlbpstudent.bookmanagement.domain.model.Book

data class BookDTO(val name: String, val author: String, val reserved: Boolean = false) {
    fun toDomain(): Book {
        return Book(
            name = this.name,
            author = this.author
        )
    }
}

fun Book.toDto() = BookDTO(
    name = this.name,
    author = this.author,
    reserved = this.reserved
)
