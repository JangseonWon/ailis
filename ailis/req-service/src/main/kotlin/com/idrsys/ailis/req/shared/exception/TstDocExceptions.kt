package com.idrsys.ailis.req.shared.exception

import org.springframework.http.HttpStatus

/**
 * 검사의뢰 제출서류 도메인 예외.
 *
 * 기존 [UserDefinedException] 핸들러는 매핑되지 않은 errorCode 를 전부 422 로 내려서
 * 400 / 404 / 409 / 502 를 구분해야 하는 LIMS 연동 규격에 맞지 않는다.
 * 그래서 코드와 상태를 함께 들고 다니는 전용 예외를 둔다.
 *
 * 코드 체계는 설계안 6-4 와 동일하다.
 *   400 : DOC001~DOC005 (요청 오류)
 *   404 : DOC101~DOC103 (대상 없음)
 *   409 : DOC201       (실물과 불일치)
 *   502 : DOC301       (저장소 접근 실패)
 */
class TstDocException(
    val code: String,
    val status: HttpStatus,
    override val message: String
) : RuntimeException(message) {

    companion object {
        // --- 400 : 요청 오류 -------------------------------------------------------------
        fun invalidTstReqDtNo(value: String) = TstDocException(
            "DOC001", HttpStatus.BAD_REQUEST,
            "의뢰번호 형식이 올바르지 않습니다. (yyyyMMdd + 의뢰번호, 입력값: $value)"
        )

        fun invalidDocDivCd(value: String?) = TstDocException(
            "DOC002", HttpStatus.BAD_REQUEST,
            "등록되지 않은 서류구분코드입니다. (입력값: $value)"
        )

        fun bucketNotAllowed(value: String?) = TstDocException(
            "DOC003", HttpStatus.BAD_REQUEST,
            "허용되지 않은 버킷입니다. (입력값: $value)"
        )

        fun requiredFieldMissing(field: String) = TstDocException(
            "DOC004", HttpStatus.BAD_REQUEST,
            "필수 항목이 누락되었습니다. ($field)"
        )

        fun extensionNotAllowed(value: String?, allowed: Collection<String>) = TstDocException(
            "DOC004", HttpStatus.BAD_REQUEST,
            "허용되지 않은 파일 형식입니다. (입력값: $value, 허용: ${allowed.joinToString(", ")})"
        )

        fun objectKeyTooLong(length: Int, max: Int) = TstDocException(
            "DOC005", HttpStatus.BAD_REQUEST,
            "objectKey 길이가 허용치를 초과했습니다. ($length > $max)"
        )

        // --- 404 : 대상 없음 -------------------------------------------------------------
        fun requestNotFound(tstReqDtNo: String) = TstDocException(
            "DOC101", HttpStatus.NOT_FOUND,
            "해당 의뢰를 찾을 수 없습니다. ($tstReqDtNo)"
        )

        fun testItemNotFound(tstReqDtNo: String, tstCd: String) = TstDocException(
            "DOC102", HttpStatus.NOT_FOUND,
            "해당 검사항목을 찾을 수 없습니다. ($tstReqDtNo / $tstCd)"
        )

        fun objectNotFound(bucket: String, key: String) = TstDocException(
            "DOC103", HttpStatus.NOT_FOUND,
            "S3 객체를 찾을 수 없습니다. ($bucket / $key)"
        )

        fun documentNotFound(tstDocId: String) = TstDocException(
            "DOC103", HttpStatus.NOT_FOUND,
            "문서를 찾을 수 없습니다. ($tstDocId)"
        )

        // --- 409 : 실물과 불일치 ---------------------------------------------------------
        fun fileSizeMismatch(expected: Long, actual: Long) = TstDocException(
            "DOC201", HttpStatus.CONFLICT,
            "전달된 fileSize 가 S3 실물과 다릅니다. (payload: $expected, S3: $actual)"
        )

        fun objectTooLarge(actual: Long, max: Long) = TstDocException(
            "DOC201", HttpStatus.CONFLICT,
            "허용 최대 크기를 초과한 객체입니다. ($actual > $max)"
        )

        // --- 502 : 저장소 접근 실패 -------------------------------------------------------
        fun storageFailure(cause: Throwable?) = TstDocException(
            "DOC301", HttpStatus.BAD_GATEWAY,
            "문서 저장소 접근에 실패했습니다. (${cause?.message ?: "원인 미상"})"
        )

        // --- 422 : 원본은 있으나 이미지로 만들 수 없음 -------------------------------------
        /**
         * 스캔 이미지가 아닌 PDF(텍스트·벡터)이거나 예상 밖 인코딩인 경우.
         *
         * 서버 결함이 아니라 "이 문서는 이미지 뷰어로 못 본다"는 상태이므로 5xx 가 아니다.
         * 화면은 이 응답을 받으면 원본 다운로드로 안내한다.
         */
        fun imageExtractFailed(objKey: String) = TstDocException(
            "DOC401", HttpStatus.UNPROCESSABLE_ENTITY,
            "문서 이미지를 만들지 못했습니다. 원본 파일로 확인해 주세요. ($objKey)"
        )
    }
}

/**
 * 저장소 계층에서 던지는 저수준 예외.
 *
 * 어댑터가 SDK 예외를 그대로 위로 흘리지 않도록 감싸는 용도이며,
 * 서비스 계층에서 [TstDocException.storageFailure] 로 변환해 502 로 표면화한다.
 */
class DocumentStorageException(
    override val message: String,
    override val cause: Throwable? = null
) : RuntimeException(message, cause)

/**
 * PDF 에서 이미지 추출에 실패한 경우.
 *
 * 스캔 PDF 가 아니라 텍스트·벡터 PDF 이거나, 예상과 다른 필터로 인코딩된 경우 발생한다.
 * 화면은 이 경우 원본 PDF 다운로드로 폴백한다.
 */
class DocumentImageExtractException(
    override val message: String,
    override val cause: Throwable? = null
) : RuntimeException(message, cause)
