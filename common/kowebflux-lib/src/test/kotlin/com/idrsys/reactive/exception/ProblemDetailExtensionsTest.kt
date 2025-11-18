package com.idrsys.reactive.exception

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.springframework.http.HttpStatus
import java.net.URI

class ProblemDetailExtensionsTest {

    @Test
    fun `createProblemDetail should set all required fields`() {
        // When
        val problemDetail = createProblemDetail(
            status = HttpStatus.BAD_REQUEST,
            title = "Test Error",
            detail = "This is a test error",
            errorCode = "TEST_ERROR"
        )

        // Then
        assertEquals(HttpStatus.BAD_REQUEST.value(), problemDetail.status)
        assertEquals("Test Error", problemDetail.title)
        assertEquals("This is a test error", problemDetail.detail)
        assertEquals("TEST_ERROR", problemDetail.properties?.get("errorCode"))
        assertEquals(URI.create("/errors/test-error"), problemDetail.type)
    }

    @Test
    fun `createProblemDetail should use custom type when provided`() {
        // When
        val customType = URI.create("/custom/error/path")
        val problemDetail = createProblemDetail(
            status = HttpStatus.NOT_FOUND,
            title = "Not Found",
            detail = "Resource not found",
            errorCode = "NOT_FOUND",
            type = customType
        )

        // Then
        assertEquals(customType, problemDetail.type)
    }

    @Test
    fun `withProperty should add custom property`() {
        // Given
        val problemDetail = createProblemDetail(
            HttpStatus.BAD_REQUEST,
            "Error",
            "Detail",
            "CODE"
        )

        // When
        problemDetail.withProperty("customField", "customValue")

        // Then
        assertEquals("customValue", problemDetail.properties?.get("customField"))
    }

    @Test
    fun `withProperty should ignore null values`() {
        // Given
        val problemDetail = createProblemDetail(
            HttpStatus.BAD_REQUEST,
            "Error",
            "Detail",
            "CODE"
        )

        // When
        problemDetail.withProperty("nullField", null)

        // Then
        assertFalse(problemDetail.properties?.containsKey("nullField") ?: false)
    }

    @Test
    fun `withProperties should add multiple properties`() {
        // Given
        val problemDetail = createProblemDetail(
            HttpStatus.BAD_REQUEST,
            "Error",
            "Detail",
            "CODE"
        )

        // When
        problemDetail.withProperties(
            mapOf(
                "field1" to "value1",
                "field2" to 123,
                "field3" to null
            )
        )

        // Then
        assertEquals("value1", problemDetail.properties?.get("field1"))
        assertEquals(123, problemDetail.properties?.get("field2"))
        assertFalse(problemDetail.properties?.containsKey("field3") ?: false)
    }

    @Test
    fun `withFieldErrors should add field errors map`() {
        // Given
        val problemDetail = createProblemDetail(
            HttpStatus.BAD_REQUEST,
            "Validation Error",
            "Validation failed",
            "VALIDATION"
        )

        val fieldErrors = mapOf(
            "name" to "Name is required",
            "email" to "Email is invalid"
        )

        // When
        problemDetail.withFieldErrors(fieldErrors)

        // Then
        @Suppress("UNCHECKED_CAST")
        val errors = problemDetail.properties?.get("fieldErrors") as? Map<String, String>
        assertNotNull(errors)
        assertEquals(2, errors?.size)
        assertEquals("Name is required", errors?.get("name"))
        assertEquals(2, problemDetail.properties?.get("errorCount"))
    }

    @Test
    fun `withFieldErrors should not add properties for empty map`() {
        // Given
        val problemDetail = createProblemDetail(
            HttpStatus.BAD_REQUEST,
            "Error",
            "Detail",
            "CODE"
        )

        // When
        problemDetail.withFieldErrors(emptyMap())

        // Then
        assertFalse(problemDetail.properties?.containsKey("fieldErrors") ?: false)
        assertFalse(problemDetail.properties?.containsKey("errorCount") ?: false)
    }

    @Test
    fun `withTrace should add exception information`() {
        // Given
        val problemDetail = createProblemDetail(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Error",
            "Detail",
            "CODE"
        )
        val exception = RuntimeException("Test exception")

        // When
        problemDetail.withTrace(exception, includeStackTrace = false)

        // Then
        assertEquals("RuntimeException", problemDetail.properties?.get("exceptionType"))
        assertEquals("Test exception", problemDetail.properties?.get("exceptionMessage"))
        assertFalse(problemDetail.properties?.containsKey("stackTrace") ?: false)
    }

    @Test
    fun `withTrace should include stack trace when requested`() {
        // Given
        val problemDetail = createProblemDetail(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Error",
            "Detail",
            "CODE"
        )
        val exception = RuntimeException("Test exception")

        // When
        problemDetail.withTrace(exception, includeStackTrace = true)

        // Then
        assertTrue(problemDetail.properties?.containsKey("stackTrace") ?: false)
        val stackTrace = problemDetail.properties?.get("stackTrace") as? String
        assertNotNull(stackTrace)
        assertTrue(stackTrace?.contains("at ") ?: false)
    }

    @Test
    fun `withTimestamp should add current timestamp`() {
        // Given
        val problemDetail = createProblemDetail(
            HttpStatus.BAD_REQUEST,
            "Error",
            "Detail",
            "CODE"
        )
        val before = System.currentTimeMillis()

        // When
        problemDetail.withTimestamp()

        // Then
        val timestamp = problemDetail.properties?.get("timestamp") as? Long
        assertNotNull(timestamp)
        assertTrue(timestamp!! >= before)
        assertTrue(timestamp <= System.currentTimeMillis())
    }

    @Test
    fun `withPath should add request path`() {
        // Given
        val problemDetail = createProblemDetail(
            HttpStatus.NOT_FOUND,
            "Not Found",
            "Resource not found",
            "NOT_FOUND"
        )

        // When
        problemDetail.withPath("/api/users/123")

        // Then
        assertEquals("/api/users/123", problemDetail.properties?.get("path"))
    }

    @Test
    fun `should chain multiple extension methods`() {
        // When
        val problemDetail = createProblemDetail(
            HttpStatus.BAD_REQUEST,
            "Validation Error",
            "Multiple validation errors",
            "VALIDATION"
        )
            .withFieldErrors(mapOf("name" to "Required"))
            .withProperty("requestId", "abc-123")
            .withTimestamp()
            .withPath("/api/users")

        // Then
        assertNotNull(problemDetail.properties?.get("fieldErrors"))
        assertEquals("abc-123", problemDetail.properties?.get("requestId"))
        assertNotNull(problemDetail.properties?.get("timestamp"))
        assertEquals("/api/users", problemDetail.properties?.get("path"))
    }
}
