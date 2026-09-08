package com.greencross.lis.r2dbc

import org.springframework.data.repository.reactive.ReactiveCrudRepository
import reactor.core.publisher.Flux

interface TestRepository : ReactiveCrudRepository<Test, String> {
    fun findByCodeLike(code: String): Flux<Test>
}