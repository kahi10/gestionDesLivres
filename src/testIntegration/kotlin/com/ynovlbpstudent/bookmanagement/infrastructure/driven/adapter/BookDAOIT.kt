package com.ynovlbpstudent.bookmanagement.infrastructure.driven.adapter

import com.ynovlbpstudent.bookmanagement.domain.model.Book
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.kotest.assertions.assertSoftly
import io.kotest.core.spec.style.FunSpec
import io.kotest.extensions.spring.SpringExtension
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.testcontainers.containers.PostgreSQLContainer
import java.sql.ResultSet

@SpringBootTest
@ActiveProfiles("testIntegration")
class BookDAOIT(
    private val bookDAO: BookDAO
) : FunSpec() {
    init {
        extension(SpringExtension)

        beforeTest {
            performQuery("DELETE FROM book")
        }

        test("get all books from db") {
            performQuery(
                """
               insert into book (title, author, reserved)
               values 
                   ('Hamlet', 'Shakespeare', false),
                   ('Les fleurs du mal', 'Beaudelaire', false),
                   ('Harry Potter', 'Rowling', true);
            """.trimIndent()
            )

            val res = bookDAO.getAllBooks()

            res.shouldContainExactlyInAnyOrder(
                Book("Hamlet", "Shakespeare", false),
                Book("Les fleurs du mal", "Beaudelaire", false),
                Book("Harry Potter", "Rowling", true)
            )
        }

        test("create book in db") {
            bookDAO.createBook(Book("Les misérables", "Victor Hugo"))

            val res = performQuery("SELECT * from book")

            res shouldHaveSize 1
            assertSoftly(res.first()) {
                this["id"].shouldNotBeNull().shouldBeInstanceOf<Int>()
                this["title"].shouldBe("Les misérables")
                this["author"].shouldBe("Victor Hugo")
                this["reserved"].shouldBe(false)
            }
        }

        test("reserve book in db should set reserved to true") {
            performQuery("insert into book (title, author, reserved) values ('Les misérables', 'Victor Hugo', false)")

            bookDAO.reserveBook("Les misérables")

            val res = performQuery("SELECT * from book WHERE title = 'Les misérables'")

            res shouldHaveSize 1
            assertSoftly(res.first()) {
                this["title"].shouldBe("Les misérables")
                this["reserved"].shouldBe(true)
            }
        }

        afterSpec {
            container.stop()
        }
    }

    companion object {
        private val container = PostgreSQLContainer<Nothing>("postgres:13-alpine").apply {
            withReuse(false)
        }

        init {
            System.setProperty("testcontainers.reuse.enable", "false")
            container.start()
            System.setProperty("spring.datasource.url", container.jdbcUrl)
            System.setProperty("spring.datasource.username", container.username)
            System.setProperty("spring.datasource.password", container.password)
        }

        private fun ResultSet.toList(): List<Map<String, Any>> {
            val md = this.metaData
            val columns = md.columnCount
            val rows: MutableList<Map<String, Any>> = ArrayList()
            while (this.next()) {
                val row: MutableMap<String, Any> = HashMap(columns)
                for (i in 1..columns) {
                    row[md.getColumnName(i)] = this.getObject(i)
                }
                rows.add(row)
            }
            return rows
        }

        fun performQuery(sql: String): List<Map<String, Any>> {
            val hikariConfig = HikariConfig()
            hikariConfig.setJdbcUrl(container.jdbcUrl)
            hikariConfig.username = container.username
            hikariConfig.password = container.password
            hikariConfig.setDriverClassName(container.driverClassName)

            val ds = HikariDataSource(hikariConfig)
            val statement = ds.connection.createStatement()
            statement.execute(sql)
            val resultSet = statement.resultSet
            return resultSet?.toList() ?: listOf()
        }
    }
}
