package com.idrsys.reactive.upload

/**
 * 파일 업로드 관련 기본 예외 클래스
 */
open class UploadException(
    message: String,
    cause: Throwable? = null
) : RuntimeException(message, cause)

/**
 * 파일 업로드 실패 예외
 */
class FileUploadException(
    message: String,
    cause: Throwable? = null
) : UploadException(message, cause)

/**
 * 파일 삭제 실패 예외
 */
class FileDeleteException(
    message: String,
    cause: Throwable? = null
) : UploadException(message, cause)

/**
 * 파일을 찾을 수 없음 예외
 */
class FileNotFoundException(
    message: String,
    cause: Throwable? = null
) : UploadException(message, cause)

/**
 * 파일 읽기 실패 예외
 */
class FileReadException(
    message: String,
    cause: Throwable? = null
) : UploadException(message, cause)

/**
 * 유효하지 않은 파일 예외
 * (예: 빈 파일, 잘못된 형식 등)
 */
class InvalidFileException(
    message: String,
    cause: Throwable? = null
) : UploadException(message, cause)
