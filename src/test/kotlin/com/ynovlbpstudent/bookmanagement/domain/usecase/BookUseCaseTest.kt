package com.ynovlbpstudent.bookmanagement.domain.usecase

import com.ynovlbpstudent.bookmanagement.domain.model.Book
import com.ynovlbpstudent.bookmanagement.domain.port.BookPort
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.mockk.clearMocks
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify

class BookUseCaseTest : FunSpec({

    val bookPort = mockk<BookPort>()
    val bookUseCase = BookUseCase(bookPort)

    beforeTest {
        clearMocks(bookPort)
    }

    test("get all books should returns all books sorted by name") {
        every { bookPort.getAllBooks() } returns listOf(
            Book("Les Misérables", "Victor Hugo"),
            Book("Hamlet", "William Shakespeare")
        )

        val res = bookUseCase.getAllBooks()

        res.shouldContainExactly(
            Book("Hamlet", "William Shakespeare"),
            Book("Les Misérables", "Victor Hugo")
        )
    }

    test("add book") {
        justRun { bookPort.createBook(any()) }

        val book = Book("Les Misérables", "Victor Hugo")

        bookUseCase.addBook(book)

        verify(exactly = 1) { bookPort.createBook(book) }
    }

    test("reserve book should call port when book exists and is not reserved") {
        every { bookPort.getAllBooks() } returns listOf(
            Book("Les Misérables", "Victor Hugo", reserved = false)
        )
        justRun { bookPort.reserveBook(any()) }

        bookUseCase.reserveBook("Les Misérables")

        verify(exactly = 1) { bookPort.reserveBook("Les Misérables") }
    }

    test("reserve book should throw IllegalStateException when book is already reserved") {
        every { bookPort.getAllBooks() } returns listOf(
            Book("Les Misérables", "Victor Hugo", reserved = true)
        )
        justRun { bookPort.reserveBook(any()) }

        val exception = shouldThrow<IllegalStateException> {
            bookUseCase.reserveBook("Les Misérables")
        }

        exception.message shouldBe "Book Les Misérables is already reserved"
        verify(exactly = 0) { bookPort.reserveBook(any()) }
    }

    test("reserve book should throw IllegalArgumentException when book does not exist") {
        every { bookPort.getAllBooks() } returns listOf(
            Book("Hamlet", "Shakespeare", reserved = false)
        )
        justRun { bookPort.reserveBook(any()) }

        val exception = shouldThrow<IllegalArgumentException> {
            bookUseCase.reserveBook("Les Misérables")
        }

        exception.message shouldBe "Book Les Misérables not found"
        verify(exactly = 0) { bookPort.reserveBook(any()) }
    }
})
