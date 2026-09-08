package com.idrsys.ailis.req.shared.exception

import com.idrsys.web.exception.UserDefinedException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDateTime

@RestControllerAdvice
class CustomResponseStatusExceptionHandler {

    /**
     * ResponseStatusException (ServerWebInputException 포함) 발생 시
     * 예외에 설정된 상태 코드와 메시지를 최우선으로 반환합니다.
     */
    @ExceptionHandler(ResponseStatusException::class)
    fun handleResponseStatusException(e: ResponseStatusException): ResponseEntity<Map<String, Any>> {
        val status = e.statusCode
        val statusCode = status.value()
        
        val body = mapOf(
            "timestamp" to LocalDateTime.now().toString(),
            "status" to statusCode,
            "error" to (HttpStatus.resolve(statusCode)?.reasonPhrase ?: "Error"),
            "message" to (e.reason ?: e.message),
            "type" to "/errors/status-exception"
        )
        
        return ResponseEntity.status(status).body(body)
    }

    /**
     * 검사의뢰 제출서류(LIMS 문서 매핑) 예외.
     *
     * LIMS 연동 규격상 400 / 404 / 409 / 502 를 구분해야 하고, 응답에 오류코드(DOCxxx)가
     * 별도 필드로 있어야 LIMS 가 메시지 파싱 없이 분기할 수 있다.
     */
    @ExceptionHandler(TstDocException::class)
    fun handleTstDocException(e: TstDocException): ResponseEntity<Map<String, Any>> {
        val body = mapOf(
            "timestamp" to LocalDateTime.now().toString(),
            "status" to e.status.value(),
            "error" to e.status.reasonPhrase,
            "code" to e.code,
            "message" to e.message,
            "type" to "/errors/tst-doc"
        )

        return ResponseEntity.status(e.status).body(body)
    }

    @ExceptionHandler(UserDefinedException::class)
    fun handleUserDefinedException(e: UserDefinedException): ResponseEntity<Map<String, Any>> {
        val (status, message) = when (e.errorCode) {
            "NOT_FOUND" -> Pair(HttpStatus.NOT_FOUND, "Test request item not found")
            "INVALID_STATUS_CODE" -> Pair(HttpStatus.UNPROCESSABLE_ENTITY, "Invalid status code provided")
            else -> Pair(HttpStatus.UNPROCESSABLE_ENTITY, e.message ?: "Invalid request")
        }

        val body = mapOf(
            "timestamp" to LocalDateTime.now().toString(),
            "status" to status.value(),
            "error" to status.reasonPhrase,
            "message" to message,
            "type" to "/errors/user-defined"
        )

        return ResponseEntity.status(status).body(body)
    }
}
