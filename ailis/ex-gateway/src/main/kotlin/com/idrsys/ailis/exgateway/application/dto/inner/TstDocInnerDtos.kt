package com.idrsys.ailis.exgateway.application.dto.inner

import java.time.LocalDateTime

/**
 * LIMS -> ARIS 제출서류(의뢰서/동의서) 매핑 등록 요청.
 *
 * ex-gateway 는 이 본문을 검증하지 않고 req-service inner API 로 그대로 전달한다.
 * 서류구분코드 유효성, 버킷 화이트리스트, S3 실물 존재 확인 등은 req-service 가 담당한다.
 * 게이트웨이가 같은 검증을 중복 구현하면 규칙이 두 곳으로 갈라진다.
 */
data class TstDocCreateRequest(
    val mappedBy: String? = null,
    val mappedDtime: LocalDateTime? = null,
    val documents: List<TstDocItemRequest> = emptyList()
)

data class TstDocItemRequest(
    /** 서류구분코드 (TST_REQ_DOC). 10:동의서 / 20:의뢰서 / 12:통합문서 */
    val docDivCd: String,
    /** 검사코드. null 이면 의뢰 단위 서류 */
    val tstCd: String? = null,
    /** 동일 구분 내 연번. 미지정이면 ARIS 가 자동 부여 */
    val docSeq: Int? = null,
    val bucket: String,
    /** 버킷 내 전체 키. 선행 슬래시 없이 */
    val objectKey: String,
    /** null 이면 최신 버전 */
    val objectVersionId: String? = null,
    val orgFileName: String? = null,
    val fileExt: String? = null,
    val fileSize: Long? = null,
    val mimeType: String? = null
)

/**
 * 매핑 해제 요청.
 *
 * objectKeys 를 비우면 해당 의뢰의 모든 문서를 소프트 삭제한다.
 * LIMS 가 ARIS 내부 ID 를 보관하지 않아도 되도록 S3 키를 기준으로 지정한다.
 */
data class TstDocDeleteRequest(
    val unmappedBy: String? = null,
    val objectKeys: List<String>? = null
)

data class TstDocCreateInnerResponse(
    val tstReqDtNo: String,
    val results: List<TstDocCreateInnerResult> = emptyList()
)

data class TstDocCreateInnerResult(
    val docDivCd: String,
    val tstCd: String?,
    val docSeq: Int,
    val tstDocId: String,
    /** REGISTERED | ALREADY_REGISTERED */
    val status: String
)

data class TstDocDeleteInnerResponse(
    val tstReqDtNo: String,
    val deletedCount: Int,
    val deleted: List<TstDocDeleteInnerResult> = emptyList()
)

data class TstDocDeleteInnerResult(
    val tstDocId: String,
    val docDivCd: String,
    val tstCd: String?,
    val docSeq: Int,
    val objectKey: String
)

data class TstDocListInnerResponse(
    val tstReqDt: String?,
    val tstReqNo: Long?,
    val documents: List<TstDocInnerResponse> = emptyList()
)

data class TstDocInnerResponse(
    val tstDocId: String,
    val docDivCd: String,
    val docDivNm: String?,
    val tstCd: String?,
    val docSeq: Int,
    val orgFileName: String?,
    val fileExt: String?,
    val fileSize: Long?,
    val mapUser: String?,
    val mapDtime: LocalDateTime?,
    val createDtime: LocalDateTime?
)
