package com.idrsys.reactive.exception

import com.idrsys.web.exception.UserDefinedException
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.springframework.http.HttpStatus

class ReactiveGlobalExceptionHandlerTest {

    private val handler = ReactiveGlobalExceptionHandler()

    @Test
    fun `should handle IllegalArgumentException with 400 status`() = runTest {
        // Given
        val exception = IllegalArgumentException("Invalid input parameter")

        // When
        val result = handler.handleIllegalArgument(exception)

        // Then
        assertEquals(HttpStatus.BAD_REQUEST.value(), result.status)
        assertEquals("Invalid Parameter", result.title)
        assertEquals("Invalid input parameter", result.detail)
    }

    @Test
    fun `should handle IllegalStateException with 500 status`() = runTest {
        // Given
        val exception = IllegalStateException("Invalid application state")

        // When
        val result = handler.handleIllegalState(exception)

        // Then
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), result.status)
        assertEquals("Invalid State", result.title)
        assertEquals("Invalid application state", result.detail)
    }

    @Test
    fun `should handle UserDefinedException with custom error code`() = runTest {
        // Given
        val exception = UserDefinedException("CUSTOM_ERR", "Custom error occurred")

        // When
        val result = handler.handleUserDefined(exception)

        // Then
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), result.status)
        assertEquals("User Defined Error", result.title)
        assertEquals("Custom error occurred", result.detail)
        assertEquals("CUSTOM_ERR", result.properties?.get("errorCode"))
    }


    @Test
    fun `should handle generic Exception with 500 status`() = runTest {
        // Given
        val exception = RuntimeException("Unexpected error")

        // When
        val result = handler.handleGenericException(exception)

        // Then
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), result.status)
        assertEquals("Internal Server Error", result.title)
        assertEquals("An unexpected error occurred", result.detail)
        assertEquals("RuntimeException", result.properties?.get("exceptionType"))
    }

    // Test data class
    data class TestData(val name: String, val email: String = "")
}
