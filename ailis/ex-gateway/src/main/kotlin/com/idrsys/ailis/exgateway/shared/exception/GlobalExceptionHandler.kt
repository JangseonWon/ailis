package com.idrsys.ailis.exgateway.shared.exception

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.core.JsonParseException
import com.fasterxml.jackson.databind.JsonMappingException
import com.fasterxml.jackson.databind.exc.MismatchedInputException
import com.idrsys.ailis.exgateway.infrastructure.config.LimsProperties
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.server.reactive.ServerHttpRequest
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.server.ResponseStatusException
import org.springframework.web.server.ServerWebInputException
import java.util.*

private val logger = KotlinLogging.logger {}

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
class GlobalExceptionHandler(
    private val limsProperties: LimsProperties
) {

    @JsonInclude(JsonInclude.Include.NON_NULL)
    data class ErrorResponse(
        val status: Int,
        val path: String,
        val error: String,
        val code: String? = null,
        val fieldErrors: List<FieldError>? = null,
        val traceId: String
    )

    data class FieldError(
        val field: String,
        val message: String
    )

    enum class ErrorCode {
        BAD_REQUEST,
        NOT_FOUND,
        CONFLICT,
        UNPROCESSABLE_ENTITY,
        INTERNAL_SERVER_ERROR
    }

    private fun isLimsBypass(path: String) =
        limsProperties.bypassMode && path.startsWith("/api/lims")

    @ExceptionHandler(ServerWebInputException::class)
    fun handleServerWebInputException(
        ex: ServerWebInputException,
        request: ServerHttpRequest
    ): ResponseEntity<ErrorResponse> {
        val traceId = UUID.randomUUID().toString()
        val path = request.path.value()
        if (isLimsBypass(path)) {
            logger.warn { "[LIMS bypass] Suppressing ServerWebInputException for $path: ${ex.message}" }
            return ResponseEntity.ok().build()
        }
        logger.error(ex) { "Error on ${request.method} $path traceId=$traceId" }

        val cause = findCause<JsonMappingException>(ex)
        val (field, message, code) = when (cause) {
            is MismatchedInputException -> Triple(
                extractJsonPath(cause),
                "Missing required field or mismatched type",
                ErrorCode.BAD_REQUEST
            )
            is JsonMappingException -> Triple(
                extractJsonPath(cause),
                "JSON mapping error",
                ErrorCode.BAD_REQUEST
            )
            else -> {
                val jp = findCause<JsonParseException>(ex)
                if (jp != null) Triple(null, "Malformed JSON", ErrorCode.BAD_REQUEST)
                else Triple(null, "JSON decoding error", ErrorCode.BAD_REQUEST)
            }
        }

        val fieldErrors = field?.let { listOf(FieldError(it, message)) }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
            .body(
                ErrorResponse(
                    status = 400,
                    path = path,
                    error = message,
                    code = code.name,
                    fieldErrors = fieldErrors,
                    traceId = traceId
                )
            )
    }

    /**
     * 제출서류(의뢰서/동의서) 매핑 오류 전달.
     *
     * req-service 가 내려준 DOCxxx 코드를 그대로 LIMS 에게 전달한다.
     * [GcgnException] 일반 핸들러보다 이 핸들러가 더 구체적이므로 Spring 이 이쪽을 선택한다.
     */
    @ExceptionHandler(TstDocRelayException::class)
    fun handleTstDocRelayException(
        ex: TstDocRelayException,
        request: ServerHttpRequest
    ): ResponseEntity<ErrorResponse> {
        val traceId = UUID.randomUUID().toString()
        val path = request.path.value()

        if (ex.status.is5xxServerError) {
            logger.error(ex) { "TstDocRelayException on ${request.method} $path code=${ex.docCode} traceId=$traceId" }
        } else {
            logger.warn { "TstDocRelayException on ${request.method} $path code=${ex.docCode}: ${ex.message} traceId=$traceId" }
        }

        return ResponseEntity.status(ex.status)
            .header(
                org.springframework.http.HttpHeaders.CONTENT_TYPE,
                org.springframework.http.MediaType.APPLICATION_JSON_VALUE
            )
            .body(
                ErrorResponse(
                    status = ex.status.value(),
                    path = path,
                    error = ex.message,
                    code = ex.docCode ?: mapToErrorCode(ex).name,
                    traceId = traceId
                )
            )
    }

    @ExceptionHandler(GcgnException::class)
    fun handleGcgnException(
        ex: GcgnException,
        request: ServerHttpRequest
    ): ResponseEntity<ErrorResponse> {
        val traceId = UUID.randomUUID().toString()
        val path = request.path.value()
        if (isLimsBypass(path)) {
            logger.warn { "[LIMS bypass] Suppressing GcgnException for $path: ${ex.message}" }
            return ResponseEntity.ok().build()
        }
        if (ex.status.is5xxServerError) {
            logger.error(ex) { "GcgnException on ${request.method} $path: ${ex.message} traceId=$traceId" }
        } else {
            logger.warn { "GcgnException on ${request.method} $path: ${ex.message} traceId=$traceId" }
        }

        val status = ex.status
        val error = if (status == HttpStatus.INTERNAL_SERVER_ERROR) {
            "Please contact Genome"
        } else {
            ex.message
        }

        return ResponseEntity.status(status)
            .header(org.springframework.http.HttpHeaders.CONTENT_TYPE, org.springframework.http.MediaType.APPLICATION_JSON_VALUE)
            .body(
                ErrorResponse(
                    status = status.value(),
                    path = path,
                    error = error,
                    code = mapToErrorCode(ex).name,
                    traceId = traceId
                )
            )
    }

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgumentException(
        ex: IllegalArgumentException,
        request: ServerHttpRequest
    ): ResponseEntity<ErrorResponse> {
        val traceId = UUID.randomUUID().toString()
        val path = request.path.value()
        if (isLimsBypass(path)) {
            logger.warn { "[LIMS bypass] Suppressing IllegalArgumentException for $path: ${ex.message}" }
            return ResponseEntity.ok().build()
        }
        logger.warn { "IllegalArgumentException on ${request.method} $path: ${ex.message} traceId=$traceId" }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
            .body(
                ErrorResponse(
                    status = 400,
                    path = path,
                    error = ex.message ?: "Invalid request parameter",
                    code = ErrorCode.BAD_REQUEST.name,
                    traceId = traceId
                )
            )
    }

    @ExceptionHandler(ResponseStatusException::class)
    fun handleResponseStatusException(
        ex: ResponseStatusException,
        request: ServerHttpRequest
    ): ResponseEntity<ErrorResponse> {
        val traceId = UUID.randomUUID().toString()
        val path = request.path.value()
        if (isLimsBypass(path)) {
            logger.warn { "[LIMS bypass] Suppressing ResponseStatusException for $path: ${ex.reason}" }
            return ResponseEntity.ok().build()
        }
        val status = HttpStatus.resolve(ex.statusCode.value()) ?: HttpStatus.BAD_REQUEST
        logger.warn { "ResponseStatusException on ${request.method} $path: ${ex.reason} traceId=$traceId" }

        return ResponseEntity.status(status).body(
            ErrorResponse(
                status = status.value(),
                path = path,
                error = ex.reason ?: status.reasonPhrase,
                code = mapStatusToErrorCode(status).name,
                traceId = traceId
            )
        )
    }

    @ExceptionHandler(Exception::class)
    fun handleException(
        ex: Exception,
        request: ServerHttpRequest
    ): ResponseEntity<ErrorResponse> {
        val traceId = UUID.randomUUID().toString()
        val path = request.path.value()
        if (isLimsBypass(path)) {
            logger.warn { "[LIMS bypass] Suppressing exception for $path: ${ex.javaClass.simpleName}: ${ex.message}" }
            return ResponseEntity.ok().build()
        }
        logger.error(ex) { "Unhandled exception on ${request.method} $path traceId=$traceId" }

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
            .body(
                ErrorResponse(
                    status = 500,
                    path = path,
                    error = "Please contact Genome",
                    code = ErrorCode.INTERNAL_SERVER_ERROR.name,
                    traceId = traceId
                )
            )
    }

    private fun mapStatusToErrorCode(status: HttpStatus): ErrorCode {
        return when {
            status == HttpStatus.NOT_FOUND -> ErrorCode.NOT_FOUND
            status == HttpStatus.CONFLICT -> ErrorCode.CONFLICT
            status == HttpStatus.BAD_REQUEST -> ErrorCode.BAD_REQUEST
            status == HttpStatus.UNPROCESSABLE_ENTITY -> ErrorCode.UNPROCESSABLE_ENTITY
            status.is4xxClientError -> ErrorCode.BAD_REQUEST
            else -> ErrorCode.INTERNAL_SERVER_ERROR
        }
    }

    private fun mapToErrorCode(ex: GcgnException): ErrorCode {
        return when (ex) {
            is NotFoundException -> ErrorCode.NOT_FOUND
            is ConflictException -> ErrorCode.CONFLICT
            is InternalServerException -> ErrorCode.INTERNAL_SERVER_ERROR
            is ExternalServiceException -> {
                mapStatusToErrorCode(ex.status)
            }
            else -> ErrorCode.BAD_REQUEST
        }
    }

    private inline fun <reified T : Throwable> findCause(throwable: Throwable): T? {
        var cause: Throwable? = throwable
        while (cause != null) {
            if (cause is T) return cause
            cause = cause.cause
        }
        return null
    }

    private fun extractJsonPath(ex: JsonMappingException): String? {
        return ex.path.joinToString(".") { it.fieldName ?: "[${it.index}]" }.takeIf { it.isNotEmpty() }
    }
}
