package com.idrsys.reactive.exception

import com.idrsys.reactive.config.ReactiveExceptionAutoConfiguration
import com.idrsys.web.exception.UserDefinedException
import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.context.TestPropertySource
import org.springframework.test.web.reactive.server.WebTestClient
import org.springframework.web.bind.annotation.*

@WebFluxTest
@ContextConfiguration(classes = [ExceptionHandlerIntegrationTest.TestConfig::class])
@TestPropertySource(properties = [
    "comm-on.reactive.exception-handler.enabled=true"
])
class ExceptionHandlerIntegrationTest {

    @Autowired
    private lateinit var webTestClient: WebTestClient

    @Configuration
    @Import(ReactiveExceptionAutoConfiguration::class)
    class TestConfig {

        @Bean
        fun testController() = TestController()
    }

    @RestController
    class TestController {

        @GetMapping("/test/illegal-argument")
        suspend fun throwIllegalArgument(@RequestParam value: String): String {
            throw IllegalArgumentException("Invalid parameter: $value")
        }

        @GetMapping("/test/illegal-state")
        suspend fun throwIllegalState(): String {
            throw IllegalStateException("Application is not ready")
        }

        @GetMapping("/test/user-defined")
        suspend fun throwUserDefined(): String {
            throw UserDefinedException("CUSTOM_ERROR", "User defined error occurred")
        }

        @GetMapping("/test/generic")
        suspend fun throwGeneric(): String {
            throw RuntimeException("Unexpected runtime error")
        }

        @PostMapping("/test/users")
        suspend fun createUser(@Valid @RequestBody request: CreateUserRequest): ResponseEntity<CreateUserResponse> {
            return ResponseEntity.ok(CreateUserResponse("User created successfully"))
        }
    }

    data class CreateUserRequest(
        @field:NotBlank(message = "Name is required")
        val name: String,

        @field:Email(message = "Email must be valid")
        val email: String,

        @field:Min(value = 18, message = "Age must be at least 18")
        val age: Int
    )

    data class CreateUserResponse(
        val message: String
    )


    @Test
    fun `should return ProblemDetail for IllegalArgumentException`() {
        webTestClient
            .get()
            .uri("/test/illegal-argument?value=invalid")
            .exchange()
            .expectStatus().isBadRequest
            .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .expectBody()
            .consumeWith { response ->
                println("=== Response Status: ${response.status}")
                println("=== Response Headers: ${response.responseHeaders}")
                println("=== Response Body: ${response.responseBody?.let { String(it) }}")
            }
            .jsonPath("$.title").isEqualTo("Invalid Parameter")
            .jsonPath("$.status").isEqualTo(400)
            .jsonPath("$.detail").value<String> { it.contains("Invalid parameter") }
    }

    @Test
    fun `should return ProblemDetail for IllegalStateException`() {
        webTestClient
            .get()
            .uri("/test/illegal-state")
            .exchange()
            .expectStatus().is5xxServerError
            .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .expectBody()
            .consumeWith { response ->
                println("=== Response Status: ${response.status}")
                println("=== Response Headers: ${response.responseHeaders}")
                println("=== Response Body: ${response.responseBody?.let { String(it) }}")
            }
            .jsonPath("$.title").isEqualTo("Invalid State")
            .jsonPath("$.status").isEqualTo(500)
            .jsonPath("$.detail").isEqualTo("Application is not ready")
    }

    @Test
    fun `should return ProblemDetail for UserDefinedException`() {
        webTestClient
            .get()
            .uri("/test/user-defined")
            .exchange()
            .expectStatus().is5xxServerError
            .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .expectBody()
            .consumeWith { response ->
                println("=== Response Status: ${response.status}")
                println("=== Response Headers: ${response.responseHeaders}")
                println("=== Response Body: ${response.responseBody?.let { String(it) }}")
            }
            .jsonPath("$.title").isEqualTo("User Defined Error")
            .jsonPath("$.status").isEqualTo(500)
            .jsonPath("$.detail").isEqualTo("User defined error occurred")
            .jsonPath("$.errorCode").isEqualTo("CUSTOM_ERROR")
    }

    @Test
    fun `should return ProblemDetail for generic Exception`() {
        webTestClient
            .get()
            .uri("/test/generic")
            .exchange()
            .expectStatus().is5xxServerError
            .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .expectBody()
            .consumeWith { response ->
                println("=== Response Status: ${response.status}")
                println("=== Response Headers: ${response.responseHeaders}")
                println("=== Response Body: ${response.responseBody?.let { String(it) }}")
            }
            .jsonPath("$.title").isEqualTo("Internal Server Error")
            .jsonPath("$.status").isEqualTo(500)
            .jsonPath("$.detail").isEqualTo("An unexpected error occurred")
            .jsonPath("$.exceptionType").isEqualTo("RuntimeException")
    }

    @Test
    fun `should return ProblemDetail for NotBlank validation failure`() {
        val requestBody = """
            {
                "name": "",
                "email": "valid@example.com",
                "age": 20
            }
        """.trimIndent()

        webTestClient
            .post()
            .uri("/test/users")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(requestBody)
            .exchange()
            .expectStatus().isBadRequest
            .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .expectBody()
            .consumeWith { response ->
                println("=== Response Status: ${response.status}")
                println("=== Response Headers: ${response.responseHeaders}")
                println("=== Response Body: ${response.responseBody?.let { String(it) }}")
            }
            .jsonPath("$.title").isEqualTo("Validation Error")
            .jsonPath("$.status").isEqualTo(400)
            .jsonPath("$.detail").value<String> { it.contains("Name is required") }
    }

    @Test
    fun `should return ProblemDetail for Email validation failure`() {
        val requestBody = """
            {
                "name": "John Doe",
                "email": "invalid-email",
                "age": 20
            }
        """.trimIndent()

        webTestClient
            .post()
            .uri("/test/users")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(requestBody)
            .exchange()
            .expectStatus().isBadRequest
            .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .expectBody()
            .consumeWith { response ->
                println("=== Response Status: ${response.status}")
                println("=== Response Headers: ${response.responseHeaders}")
                println("=== Response Body: ${response.responseBody?.let { String(it) }}")
            }
            .jsonPath("$.title").isEqualTo("Validation Error")
            .jsonPath("$.status").isEqualTo(400)
            .jsonPath("$.detail").value<String> { it.contains("Email must be valid") }
    }

    @Test
    fun `should return ProblemDetail for Min validation failure`() {
        val requestBody = """
            {
                "name": "John Doe",
                "email": "john@example.com",
                "age": 15
            }
        """.trimIndent()

        webTestClient
            .post()
            .uri("/test/users")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(requestBody)
            .exchange()
            .expectStatus().isBadRequest
            .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .expectBody()
            .consumeWith { response ->
                println("=== Response Status: ${response.status}")
                println("=== Response Headers: ${response.responseHeaders}")
                println("=== Response Body: ${response.responseBody?.let { String(it) }}")
            }
            .jsonPath("$.title").isEqualTo("Validation Error")
            .jsonPath("$.status").isEqualTo(400)
            .jsonPath("$.detail").value<String> { it.contains("Age must be at least 18") }
    }

    @Test
    fun `should return ProblemDetail for multiple validation failures`() {
        val requestBody = """
            {
                "name": "",
                "email": "invalid-email",
                "age": 15
            }
        """.trimIndent()

        webTestClient
            .post()
            .uri("/test/users")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(requestBody)
            .exchange()
            .expectStatus().isBadRequest
            .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .expectBody()
            .consumeWith { response ->
                println("=== Response Status: ${response.status}")
                println("=== Response Headers: ${response.responseHeaders}")
                println("=== Response Body: ${response.responseBody?.let { String(it) }}")
            }
            .jsonPath("$.title").isEqualTo("Validation Error")
            .jsonPath("$.status").isEqualTo(400)
            .jsonPath("$.detail").value<String> { detail ->
                detail.contains("Name is required") ||
                detail.contains("Email must be valid") ||
                detail.contains("Age must be at least 18")
            }
    }

    @Test
    fun `should return ok string for validation success`() {
        val requestBody = """
            {
                "name": "Hong gil dong",
                "email": "test@test.com",
                "age": 20
            }
        """.trimIndent()

        webTestClient
            .post()
            .uri("/test/users")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(requestBody)
            .exchange()
            .expectStatus().isOk
            .expectHeader().contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .consumeWith { response ->
                println("=== Response Status: ${response.status}")
                println("=== Response Headers: ${response.responseHeaders}")
                println("=== Response Body: ${response.responseBody?.let { String(it) }}")
            }
            .jsonPath("$.message").isEqualTo("User created successfully")
    }
}
