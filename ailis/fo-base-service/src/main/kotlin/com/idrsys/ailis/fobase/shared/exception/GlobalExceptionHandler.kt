package com.idrsys.ailis.fobase.shared.exception

import com.idrsys.reactive.upload.FileNotFoundException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(FileNotFoundException::class)
    fun handleFileNotFoundException(ex: FileNotFoundException): ResponseEntity<Map<String, String>> {
        val body = mapOf("message" to (ex.message ?: "파일이 존재하지 않습니다."))
        return ResponseEntity(body, HttpStatus.NOT_FOUND)
    }

    @ExceptionHandler(NotFoundException::class)
    fun handleNotFoundException(ex: NotFoundException): ResponseEntity<Map<String, String>> {
        val body = mapOf("message" to (ex.message ?: "리소스를 찾을 수 없습니다."))
        return ResponseEntity(body, HttpStatus.NOT_FOUND)
    }
}
