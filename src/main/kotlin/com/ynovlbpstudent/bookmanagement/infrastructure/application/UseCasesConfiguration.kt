package com.ynovlbpstudent.bookmanagement.infrastructure.application

import com.ynovlbpstudent.bookmanagement.domain.usecase.BookUseCase
import com.ynovlbpstudent.bookmanagement.infrastructure.driven.adapter.BookDAO
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class UseCasesConfiguration {
    @Bean
    fun bookUseCase(bookDAO: BookDAO): BookUseCase {
        return BookUseCase(bookDAO)
    }
}