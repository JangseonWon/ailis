package com.idrsys.ailis.exgateway.shared.exception

import org.springframework.http.HttpStatus

sealed class GcgnException(
    val status: HttpStatus,
    override val message: String
) : RuntimeException(message)

class UnauthorizedException(message: String = "Unauthorized") :
    GcgnException(HttpStatus.UNAUTHORIZED, message)

class BadRequestException(message: String = "Bad Request") :
    GcgnException(HttpStatus.BAD_REQUEST, message)

class NotFoundException(message: String = "Not Found") :
    GcgnException(HttpStatus.NOT_FOUND, message)

class ConflictException(message: String = "Conflict") :
    GcgnException(HttpStatus.CONFLICT, message)

class InternalServerException(message: String = "Internal Server Error") :
    GcgnException(HttpStatus.INTERNAL_SERVER_ERROR, message)

class ExternalServiceException(status: HttpStatus, message: String) :
    GcgnException(status, message)

class GatewayTimeoutException(message: String = "Gateway Timeout") :
    GcgnException(HttpStatus.GATEWAY_TIMEOUT, message)

class LimsBlockedException(message: String = "Invalid request status.") :
    GcgnException(HttpStatus.CONFLICT, message)

class LimsNoRegisteredResultsException(tstReqDtNo: String = "", tstCd: String = "") :
    GcgnException(
        HttpStatus.NOT_FOUND,
        if (tstReqDtNo.isNotBlank()) "[$tstReqDtNo/$tstCd] 등록된 검사결과가 없습니다."
        else "등록된 검사결과가 없습니다."
    )

class AlreadyDownloadedException(message: String = "This report has already been downloaded.") :
    GcgnException(HttpStatus.NOT_ACCEPTABLE, message)

/**
 * req-service 의 제출서류(의뢰서/동의서) 오류를 LIMS 에게 그대로 전달하기 위한 예외.
 *
 * 일반 [ExternalServiceException] 으로 감싸면 응답 code 가 BAD_REQUEST 같은 일반 값으로 덮여
 * LIMS 가 DOC001 / DOC103 같은 세부 코드로 분기할 수 없다.
 * 그래서 원본 코드를 들고 다니는 전용 예외를 두고 전용 핸들러에서 그대로 내려준다.
 */
class TstDocRelayException(
    status: HttpStatus,
    val docCode: String?,
    message: String
) : GcgnException(status, message)
