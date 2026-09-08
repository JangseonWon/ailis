package com.idrsys.ailis.exgateway.application.required.external

import com.idrsys.ailis.exgateway.application.dto.inner.*
import java.time.LocalDate




/**
 * REQ Service Port - 의뢰 CRUD를 위한 외부 서비스 포트
 */
interface ReqServicePort {

    /**
     * 의뢰 등록
     * @param command 의뢰 등록 커맨드
     * @return 생성된 의뢰 정보
     */
    suspend fun createRequest(wrapper: SaveExternalRequestWrapper): ExternalRequestCommand?

    /**
     * 의뢰 단건 조회
     * @param labsServiceSerial 의료재단 검사 식별자
     * @param labsSampleSerial 의료재단 검체 식별자
     * @return 의뢰 정보 (없으면 null)
     */
    suspend fun getRequest(custCd: String, labsServiceSerial: String, labsSampleSerial: String): InnerRequestCommand?

    suspend fun getExternalRequest(custCd: String, labsServiceSerial: String, labsSampleSerial: String, tstCd: String? = null): ExternalRequestCommand?

    /**
     * 의뢰 검색
     * @param param 검색 조건
     * @return 의뢰 목록
     */
    suspend fun searchRequests(param: InnerRequestSearchParam): List<InnerRequestCommand?>

    /**
     * 의뢰 수정
     * @return 수정된 의뢰 정보
     */
    suspend fun updateRequest(wrapper: SaveExternalRequestWrapper): ExternalRequestCommand?

    /**
     * 의뢰 삭제
     * @param labsServiceSerial 의료재단 검사 식별자
     * @param labsSampleSerial 의료재단 검체 식별자
     * @return 삭제 성공 여부
     */
    suspend fun deleteRequest(custCd: String, labsServiceSerial: String, labsSampleSerial: String)

    // --- LIMS 결과 API ---

    /** 검사항목 의뢰상태 조회 */
    suspend fun getTstItemStatus(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): LimsInnerStatusResponse?

    /** 검사항목 의뢰상태 변경 */
    suspend fun updateTstItemStatus(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        command: LimsStatusUpdateCommand
    )

    /** 검사항목 TAT 변경 */
    suspend fun updateTstItemTat(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        command: LimsTatUpdateCommand
    )

    /** 리샘플(검체 재채취) 요청 upsert. 검증(사유코드·존재·취소)은 req-service가 하고 4xx/5xx를 그대로 돌려준다 */
    suspend fun upsertTstResample(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        command: LimsResampleUpsertCommand
    )

    /** 검사결과 보고서 조회 */
    suspend fun getLimsReport(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): LimsInnerReportResponse?

    /** 검사결과 보고서 upsert */
    suspend fun upsertLimsReport(command: LimsReportUpsertCommand): LimsInnerReportResponse

    /** 검사결과 보고서 첨부파일 업데이트 */
    suspend fun patchLimsReportAttachment(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        command: LimsReportAttachmentPatchCommand
    )

    /** 검사결과 보고서 결과 텍스트 업데이트 */
    suspend fun patchLimsReportResultText(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        command: LimsReportResultTextPatchCommand
    )

    /** 검사결과 보고서 삭제 (재전송용) */
    suspend fun deleteLimsReport(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String)

    /** 검사결과 보고서 replace (기존 row → hst 스냅샷 + delete + 신규 insert, atomic) */
    suspend fun replaceLimsReport(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        command: LimsReportReplaceCommand
    )

    /** BI 파일 결과 링크 저장 */
    suspend fun saveTstLinkRst(command: BiFileLinkSaveCommand)

    /** BI 파일 결과 링크 목록 조회 */
    suspend fun getTstLinkRstList(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): List<TstLinkRstInnerResponse>?

    /** 참고치 목록 조회 (ref_nm 포함) */
    suspend fun getRefItemList(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): List<RefItemInnerResponse>

    /** LABS 속성코드 기반 extensions 조회 */
    suspend fun getLabsExtensions(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String, custTstCd: String, custCd: String): List<RefItemInnerResponse>

    /** 직거래처 의뢰번호 조회 */
    suspend fun getCustTstReqNo(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): CustTstReqNoInnerResponse?

    /** 참고치 upsert (LIMS validation) */
    suspend fun upsertRefItems(tstReqDt: LocalDate, tstReqNo: Long, command: RefItemUpsertInnerCommand): RefItemUpsertInnerResponse

    /** 외부 I/F API 호출 이력 저장 */
    suspend fun saveExtApiLog(command: ExtApiLogSaveCommand)

    /** i-MED 문서 파일 스테이징 조회 (동일 세션의 기존 atch_grup_id 조회용) */
    suspend fun getImedFileStg(tstReqDtNo: String, transmissionId: String): ImedFileStgInnerResponse?

    /** i-MED 문서 파일 스테이징 저장 (upsert) */
    suspend fun saveImedFileStg(command: ImedFileStgSaveCommand)

    /** 제출서류(의뢰서/동의서) S3 매핑 등록 */
    suspend fun createTstDocMapping(
        tstReqDtNo: String,
        creator: String,
        request: TstDocCreateRequest
    ): TstDocCreateInnerResponse

    /** 제출서류(의뢰서/동의서) S3 매핑 해제 */
    suspend fun deleteTstDocMapping(
        tstReqDtNo: String,
        updater: String,
        request: TstDocDeleteRequest
    ): TstDocDeleteInnerResponse

    /** 제출서류(의뢰서/동의서) S3 매핑 현황 조회 */
    suspend fun getTstDocMappings(tstReqDtNo: String): TstDocListInnerResponse
}
