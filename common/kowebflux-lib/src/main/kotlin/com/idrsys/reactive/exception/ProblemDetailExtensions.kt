package com.idrsys.reactive.exception

import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import java.net.URI

/**
 * Extension functions for ProblemDetail to simplify creation and customization.
 *
 * These utilities follow RFC 9457 (Problem Details for HTTP APIs) standard.
 */

/**
 * Create a ProblemDetail with common fields pre-populated
 *
 * @param status HTTP status code
 * @param title Human-readable summary of the problem
 * @param detail Human-readable explanation specific to this occurrence
 * @param errorCode Application-specific error code
 * @param type URI reference that identifies the problem type (defaults to /errors/{errorCode})
 */
fun createProblemDetail(
    status: HttpStatus,
    title: String,
    detail: String,
    errorCode: String,
    type: URI? = null
): ProblemDetail {
    return ProblemDetail.forStatusAndDetail(status, detail).apply {
        this.title = title
        this.type = type ?: URI.create("/errors/${errorCode.lowercase().replace('_', '-')}")
        setProperty("errorCode", errorCode)
    }
}

/**
 * Add a custom property to ProblemDetail
 */
fun ProblemDetail.withProperty(key: String, value: Any?): ProblemDetail {
    if (value != null) {
        setProperty(key, value)
    }
    return this
}

/**
 * Add multiple custom properties to ProblemDetail
 */
fun ProblemDetail.withProperties(properties: Map<String, Any?>): ProblemDetail {
    properties.forEach { (key, value) ->
        if (value != null) {
            setProperty(key, value)
        }
    }
    return this
}

/**
 * Add field validation errors to ProblemDetail
 *
 * @param fieldErrors Map of field name to error message
 */
fun ProblemDetail.withFieldErrors(fieldErrors: Map<String, String>): ProblemDetail {
    if (fieldErrors.isNotEmpty()) {
        setProperty("fieldErrors", fieldErrors)
        setProperty("errorCount", fieldErrors.size)
    }
    return this
}

/**
 * Add trace information for debugging (use only in development/staging)
 *
 * @param exception The exception to extract trace from
 * @param includeStackTrace Whether to include full stack trace
 */
fun ProblemDetail.withTrace(
    exception: Exception,
    includeStackTrace: Boolean = false
): ProblemDetail {
    setProperty("exceptionType", exception.javaClass.simpleName)
    setProperty("exceptionMessage", exception.message)

    if (includeStackTrace) {
        val stackTrace = exception.stackTrace
            .take(10)  // Limit to first 10 frames
            .joinToString("\n") { "  at $it" }
        setProperty("stackTrace", stackTrace)
    }

    return this
}

/**
 * Set timestamp of when the error occurred
 */
fun ProblemDetail.withTimestamp(): ProblemDetail {
    setProperty("timestamp", System.currentTimeMillis())
    return this
}

/**
 * Add request path information
 */
fun ProblemDetail.withPath(path: String): ProblemDetail {
    setProperty("path", path)
    return this
}
