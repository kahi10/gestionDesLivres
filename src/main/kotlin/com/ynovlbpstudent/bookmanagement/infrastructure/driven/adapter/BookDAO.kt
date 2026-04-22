package com.ynovlbpstudent.bookmanagement.infrastructure.driven.adapter

import com.ynovlbpstudent.bookmanagement.domain.model.Book
import com.ynovlbpstudent.bookmanagement.domain.port.BookPort
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Service

@Service
class BookDAO(private val namedParameterJdbcTemplate: NamedParameterJdbcTemplate): BookPort {
    override fun getAllBooks(): List<Book> {
        return namedParameterJdbcTemplate
            .query("SELECT * FROM BOOK", MapSqlParameterSource()) { rs, _ ->
                Book(
                    name = rs.getString("title"),
                    author = rs.getString("author"),
                    reserved = rs.getBoolean("reserved")
                )
            }
    }

    override fun createBook(book: Book) {
        namedParameterJdbcTemplate
            .update("INSERT INTO BOOK (title, author, reserved) values (:title, :author, false)", mapOf(
                "title" to book.name,
                "author" to book.author
            ))
    }

    override fun reserveBook(name: String) {
        namedParameterJdbcTemplate
            .update("UPDATE BOOK SET reserved = true WHERE title = :title", mapOf(
                "title" to name
            ))
    }
}
