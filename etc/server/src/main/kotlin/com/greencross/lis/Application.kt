package com.greencross.lis

import com.greencross.lis.r2dbc.TestRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.SpringApplication
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.event.EventListener
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories
import org.springframework.scheduling.annotation.EnableAsync
import org.springframework.web.reactive.config.EnableWebFlux


@SpringBootApplication
@EnableAsync
@EnableWebFlux
@EnableR2dbcRepositories(basePackages = ["com.greencross.lis.r2dbc"])
open class Application  {
    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            SpringApplication.run(Application::class.java, *args)
        }
    }
    @Autowired private lateinit var testRepo: TestRepository
    @EventListener(ApplicationReadyEvent::class)
    fun doSomethingAfterStartup() {
        println(testRepo)
        val now = java.time.LocalDateTime.now()
        testRepo.findByCodeLike("%-N040")
            .filter { it.effectiveDate <= now }
            .filter { it.expiryDate == null || it.expiryDate > now }.single().subscribe {
            println(it)
        }
    }
}