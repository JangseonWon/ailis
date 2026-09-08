package com.idrsys.ailis.req.application.dto.request.tstDoc

import java.time.LocalDateTime

/**
 * LIMS 가 의뢰와 S3 파일을 매핑할 때 호출하는 Create 커맨드.
 *
 * 의뢰서 2장 + 동의서 1장처럼 여러 건을 한 번에 보낼 수 있도록 documents 배열로 받는다.
 * 의뢰 식별자(tstReqDtNo)는 경로 변수로 받으므로 본문에 없다.
 */
data class TstDocCreateCommand(
    /** LIMS 에서 매핑을 수행한 사용자. 감사 추적용이며 없어도 등록은 가능하다. */
    val mappedBy: String? = null,
    val mappedDtime: LocalDateTime? = null,
    val documents: List<TstDocItemCommand> = emptyList()
)

/**
 * 매핑 대상 문서 1건.
 *
 * fileExt / fileSize / mimeType 를 LIMS 가 주지 않으면 S3 HeadObject 결과로 채운다.
 * 그래서 필수가 아니다.
 */
data class TstDocItemCommand(
    /** 서류구분코드 (TST_REQ_DOC). 10:동의서 / 20:의뢰서 / 12:통합문서 */
    val docDivCd: String,

    /** 검사코드. null 이면 의뢰 단위 서류로 저장한다. */
    val tstCd: String? = null,

    /** 동일 구분 내 연번. 미지정이면 기존 최대값 + 1 로 자동 부여한다. */
    val docSeq: Int? = null,

    val bucket: String,

    /** 버킷 내 전체 키. 선행 슬래시 없이 받는다. */
    val objectKey: String,

    /** null 이면 최신 버전을 가리킨다. */
    val objectVersionId: String? = null,

    /** 화면 표시·다운로드용 파일명. 미지정이면 objectKey 의 마지막 세그먼트를 쓴다. */
    val orgFileName: String? = null,

    val fileExt: String? = null,
    val fileSize: Long? = null,
    val mimeType: String? = null
)

/**
 * LIMS 가 매핑을 해제할 때 호출하는 Delete 커맨드.
 *
 * objectKeys 를 지정하면 해당 객체만, 비우면 그 의뢰의 모든 문서를 소프트 삭제한다.
 * 우리 내부 ID(tstDocId)를 LIMS 가 보관하지 않아도 되도록 S3 키를 기준으로 삼는다.
 */
data class TstDocDeleteCommand(
    val unmappedBy: String? = null,
    val objectKeys: List<String>? = null
)
