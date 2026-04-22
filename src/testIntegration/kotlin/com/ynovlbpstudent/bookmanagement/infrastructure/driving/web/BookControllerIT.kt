package com.ynovlbpstudent.bookmanagement.infrastructure.driving.web

import com.ynovlbpstudent.bookmanagement.domain.model.Book
import com.ynovlbpstudent.bookmanagement.domain.usecase.BookUseCase
import com.ninjasquad.springmockk.MockkBean
import io.kotest.core.spec.style.FunSpec
import io.kotest.extensions.spring.SpringExtension
import io.mockk.every
import io.mockk.justRun
import io.mockk.verify
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.http.MediaType.APPLICATION_JSON
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post

@WebMvcTest
class BookControllerIT(
    @MockkBean private val bookUseCase: BookUseCase,
    private val mockMvc: MockMvc
) : FunSpec({
    extension(SpringExtension)

    test("rest route get books") {
        // GIVEN
        every { bookUseCase.getAllBooks() } returns listOf(Book("A", "B", false))

        // WHEN
        mockMvc.get("/books")
            //THEN
            .andExpect {
                status { isOk() }
                content { content { APPLICATION_JSON } }
                content {
                    json(
                        // language=json
                        """
                        [
                          {
                            "name": "A",
                            "author": "B",
                            "reserved": false
                          }
                        ]
                        """.trimIndent()
                    )
                }
            }
    }

    test("rest route get books should show reserved true when book is reserved") {
        // GIVEN
        every { bookUseCase.getAllBooks() } returns listOf(Book("A", "B", true))

        // WHEN
        mockMvc.get("/books")
            //THEN
            .andExpect {
                status { isOk() }
                content {
                    json(
                        // language=json
                        """
                        [
                          {
                            "name": "A",
                            "author": "B",
                            "reserved": true
                          }
                        ]
                        """.trimIndent()
                    )
                }
            }
    }

    test("rest route post book") {
        justRun { bookUseCase.addBook(any()) }

        mockMvc.post("/books") {
            // language=json
            content = """
                {
                  "name": "Les misérables",
                  "author": "Victor Hugo"
                }
            """.trimIndent()
            contentType = APPLICATION_JSON
            accept = APPLICATION_JSON
        }.andExpect {
            status { isCreated() }
        }

        val expected = Book(
            name = "Les misérables",
            author = "Victor Hugo"
        )

        verify(exactly = 1) { bookUseCase.addBook(expected) }
    }

    test("rest route post book should return 400 when body is not good") {
        justRun { bookUseCase.addBook(any()) }

        mockMvc.post("/books") {
            // language=json
            content = """
                {
                  "title": "Les misérables",
                  "author": "Victor Hugo"
                }
            """.trimIndent()
            contentType = APPLICATION_JSON
            accept = APPLICATION_JSON
        }.andExpect {
            status { isBadRequest() }
        }

        verify(exactly = 0) { bookUseCase.addBook(any()) }
    }

    test("rest route post reserve book should return 200") {
        justRun { bookUseCase.reserveBook(any()) }

        mockMvc.post("/books/Les misérables/reserve") {
            contentType = APPLICATION_JSON
        }.andExpect {
            status { isOk() }
        }

        verify(exactly = 1) { bookUseCase.reserveBook("Les misérables") }
    }

    test("rest route post reserve book should return 409 when book is already reserved") {
        every { bookUseCase.reserveBook(any()) } throws IllegalStateException("Book Les misérables is already reserved")

        mockMvc.post("/books/Les misérables/reserve") {
            contentType = APPLICATION_JSON
        }.andExpect {
            status { isConflict() }
        }
    }

    test("rest route post reserve book should return 404 when book does not exist") {
        every { bookUseCase.reserveBook(any()) } throws IllegalArgumentException("Book Les misérables not found")

        mockMvc.post("/books/Les misérables/reserve") {
            contentType = APPLICATION_JSON
        }.andExpect {
            status { isNotFound() }
        }
    }
})
