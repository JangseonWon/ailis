package com.idrsys.ailis.req.application.dto.response

import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Create 결과 상태.
 *
 * 같은 S3 객체를 다시 등록해도 에러가 아니라 ALREADY_REGISTERED 로 200 을 돌려준다.
 * LIMS 가 우리 상태를 조회해 분기하지 않고 "일단 재시도"만 하면 되게 하려는 의도다.
 */
enum class TstDocRegisterStatus {
    REGISTERED,
    ALREADY_REGISTERED
}

data class TstDocCreateResponse(
    val tstReqDtNo: String,
    val results: List<TstDocCreateResult>
)

data class TstDocCreateResult(
    val docDivCd: String,
    val tstCd: String?,
    val docSeq: Int,
    val tstDocId: String,
    val status: TstDocRegisterStatus
)

data class TstDocDeleteResponse(
    val tstReqDtNo: String,
    val deletedCount: Int,
    val deleted: List<TstDocDeleteResult>
)

data class TstDocDeleteResult(
    val tstDocId: String,
    val docDivCd: String,
    val tstCd: String?,
    val docSeq: Int,
    val objectKey: String
)

/**
 * BO 화면·LIMS 확인용 문서 목록 응답.
 *
 * S3 좌표(bucket / versionId)는 담지 않는다. 이미지·다운로드는 tstDocId 로만 접근한다.
 */
data class TstDocListResponse(
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val documents: List<TstDocResponse>
)

data class TstDocResponse(
    val tstDocId: String,
    val docDivCd: String,
    /** 시스템코드(TST_REQ_DOC)로 치환한 서류구분명. 치환 실패 시 코드값을 그대로 넣는다. */
    val docDivNm: String?,
    val tstCd: String?,
    val docSeq: Int,
    val orgFileName: String?,
    val fileExt: String?,
    val fileSize: Long?,
    val mapUser: String?,
    val mapDtime: LocalDateTime?,
    val createDtime: LocalDateTime
)
