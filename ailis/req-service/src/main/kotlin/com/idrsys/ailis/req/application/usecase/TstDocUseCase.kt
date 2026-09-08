package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.tstDoc.TstDocCreateCommand
import com.idrsys.ailis.req.application.dto.request.tstDoc.TstDocDeleteCommand
import com.idrsys.ailis.req.application.dto.response.TstDocCreateResponse
import com.idrsys.ailis.req.application.dto.response.TstDocDeleteResponse
import com.idrsys.ailis.req.application.dto.response.TstDocDownloadResult
import com.idrsys.ailis.req.application.dto.response.TstDocImageResult
import com.idrsys.ailis.req.application.dto.response.TstDocListResponse
import com.idrsys.ailis.req.shared.vo.AuthenticationAdmin
import java.time.LocalDate

/**
 * 검사의뢰 제출서류(의뢰서/동의서) 유스케이스.
 *
 * 등록·삭제는 LIMS 만 호출한다(ex-gateway 경유, API Key 인증). ARIS 화면은 조회만 한다.
 *
 * 조회 메서드의 `auth` 는 nullable 이다.
 *   - BO 화면 호출: JWT 로 해석한 사용자를 넘긴다. RO_SLCP 역할이면 영업소 범위로 접근을 제한한다.
 *   - LIMS/내부 호출: null 을 넘긴다. ex-gateway 에서 이미 API Key 인증을 통과했고
 *     영업소 개념이 적용되지 않기 때문이다.
 */
interface TstDocUseCase {

    /** LIMS 매핑 등록. 같은 S3 객체 재등록은 에러가 아니라 멱등 응답으로 처리한다. */
    suspend fun createMapping(
        tstReqDtNo: String,
        command: TstDocCreateCommand,
        creator: String
    ): TstDocCreateResponse

    /** LIMS 매핑 해제. 대상이 0건이어도 에러가 아니다. */
    suspend fun deleteMapping(
        tstReqDtNo: String,
        command: TstDocDeleteCommand,
        updater: String
    ): TstDocDeleteResponse

    /** 의뢰 식별자 문자열(yyyyMMdd + 의뢰번호) 기준 조회. LIMS 확인용. */
    suspend fun getDocumentsByTstReqDtNo(tstReqDtNo: String): TstDocListResponse

    /** BO 화면용 조회. tstCd 를 주면 의뢰 단위 문서 + 해당 검사코드 문서만 반환한다. */
    suspend fun getDocuments(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String?,
        auth: AuthenticationAdmin?
    ): TstDocListResponse

    /** 뷰어용 이미지. PDF 안의 스캔 이미지를 추출해 반환한다. */
    suspend fun getDocumentImage(tstDocId: String, auth: AuthenticationAdmin?): TstDocImageResult

    /** 원본 파일 다운로드(스트리밍). 이미지 추출 실패 시 폴백 경로로도 쓴다. */
    suspend fun getDocumentDownload(tstDocId: String, auth: AuthenticationAdmin?): TstDocDownloadResult
}
