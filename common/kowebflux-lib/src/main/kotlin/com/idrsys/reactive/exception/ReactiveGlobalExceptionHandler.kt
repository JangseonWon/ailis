package com.idrsys.reactive.exception

import com.idrsys.web.exception.UserDefinedException
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.bind.support.WebExchangeBindException
import java.net.URI

/**
 * Global Exception Handler for Spring WebFlux applications.
 *
 * This handler uses RFC 9457 (Problem Details for HTTP APIs) standard
 * to provide consistent, structured error responses.
 *
 * Registration Strategy:
 * - This class is located in `com.idrsys.reactive.exception` package
 * - Application services typically use `com.idrsys.ailis.*` packages
 * - Spring Boot's component scan only scans @SpringBootApplication package and sub-packages
 * - Therefore, this handler is NOT automatically registered via component scanning
 * - Must be explicitly enabled using @EnableReactiveExceptionHandler annotation
 * - ReactiveExceptionAutoConfiguration registers this bean when enabled
 *
 * Why @RestControllerAdvice is required:
 * - Spring's ExceptionHandlerExceptionResolver requires this annotation
 * - Without it, Spring cannot recognize @ExceptionHandler methods
 * - It marks this class as a global exception handler for controllers
 *
 * Package Isolation:
 * - Library package: com.idrsys.reactive.*
 * - Application package: com.idrsys.ailis.* (different root)
 * - No component scan overlap = controlled activation
 *
 * All handler methods are suspend functions to work seamlessly
 * with Kotlin Coroutines in reactive environments.
 */
@RestControllerAdvice
class ReactiveGlobalExceptionHandler {

    private val logger = LoggerFactory.getLogger(javaClass)

    /**
     * Handle IllegalArgumentException
     * Returns 400 BAD_REQUEST
     */
    @ExceptionHandler(IllegalArgumentException::class)
    suspend fun handleIllegalArgument(ex: IllegalArgumentException): ProblemDetail {
        logger.error("IllegalArgumentException occurred", ex)

        return ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST,
            ex.message ?: "Invalid argument provided"
        ).apply {
            title = "Invalid Parameter"
            type = URI.create("/errors/invalid-parameter")
        }
    }

    /**
     * Handle IllegalStateException
     * Returns 500 INTERNAL_SERVER_ERROR
     */
    @ExceptionHandler(IllegalStateException::class)
    suspend fun handleIllegalState(ex: IllegalStateException): ProblemDetail {
        logger.error("IllegalStateException occurred", ex)

        return ProblemDetail.forStatusAndDetail(
            HttpStatus.INTERNAL_SERVER_ERROR,
            ex.message ?: "Invalid state"
        ).apply {
            title = "Invalid State"
            type = URI.create("/errors/invalid-state")
        }
    }

    /**
     * Handle UserDefinedException from webmvc-lib
     * Returns 500 INTERNAL_SERVER_ERROR
     */
    @ExceptionHandler(UserDefinedException::class)
    suspend fun handleUserDefined(ex: UserDefinedException): ProblemDetail {
        logger.error("UserDefinedException occurred: ${ex.errorCode}", ex)

        return ProblemDetail.forStatusAndDetail(
            HttpStatus.INTERNAL_SERVER_ERROR,
            ex.message ?: "User defined error occurred"
        ).apply {
            title = "User Defined Error"
            type = URI.create("/errors/user-defined")
            if (ex.errorCode.isNotEmpty()) setProperty("errorCode", ex.errorCode ?: "USER_ERROR")
        }
    }

    /**
     * Handle WebExchangeBindException (WebFlux validation errors)
     * Returns 400 BAD_REQUEST with field-level validation details
     */
    @ExceptionHandler(WebExchangeBindException::class)
    suspend fun handleValidation(ex: WebExchangeBindException): ProblemDetail {
        logger.error("Validation error occurred", ex)

        val fieldErrors = ex.fieldErrors.associate {
            it.field to (it.defaultMessage ?: "Validation failed")
        }

        val globalErrors = ex.globalErrors.map {
            it.defaultMessage ?: "Validation failed"
        }

        return ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST,
            "Validation failed for one or more fields"
        ).apply {
            title = "Validation Error"
            type = URI.create("/errors/validation")
            setProperty("fieldErrors", fieldErrors)
            if (globalErrors.isNotEmpty()) {
                setProperty("globalErrors", globalErrors)
            }
        }
    }


    /**
     * Handle all other exceptions (catch-all)
     * Returns 500 INTERNAL_SERVER_ERROR
     */
    @ExceptionHandler(Exception::class)
    suspend fun handleGenericException(ex: Exception): ProblemDetail {
        logger.error("Unhandled exception occurred: ${ex.javaClass.simpleName}", ex)

        return ProblemDetail.forStatusAndDetail(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "An unexpected error occurred"
        ).apply {
            title = "Internal Server Error"
            type = URI.create("/errors/internal")
            setProperty("exceptionType", ex.javaClass.simpleName)
        }
    }
}
