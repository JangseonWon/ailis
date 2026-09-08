package com.idrsys.ailis.req.application.required.repository.amtChg

import com.idrsys.ailis.req.application.dto.query.AmtChgInfo
import com.idrsys.ailis.req.application.dto.request.amtChg.AmtChgSearchParam
import org.springframework.data.domain.Pageable

interface AmtChgCustomRepository {
    /**
     * 검사코드로 검사명 조회 (useYn 무관)
     */
    suspend fun findTstNmByTstCd(tstCd: String): String?

    /**
     * 시검/취소 목록 조회
     * @param searchParam 검색 조건
     * @param pageable 페이징 정보
     * @param userId 사용자 ID (myApproval 필터용)
     * @param myApprovalInfoNos 내 결재 필터용 appr_info_no 목록 (myApproval=true일 때 사용)
     */
    suspend fun findAmtChgList(
        searchParam: AmtChgSearchParam,
        pageable: Pageable,
        userId: String? = null,
        myApprovalInfoNos: List<Long>? = null
    ): List<AmtChgInfo>

    /**
     * 시검/취소 목록 카운트
     * @param searchParam 검색 조건
     * @param userId 사용자 ID (myApproval 필터용)
     * @param myApprovalInfoNos 내 결재 필터용 appr_info_no 목록 (myApproval=true일 때 사용)
     */
    suspend fun countAmtChgs(
        searchParam: AmtChgSearchParam,
        userId: String? = null,
        myApprovalInfoNos: List<Long>? = null
    ): Long

    /**
     * 결재 요청: LAST_T -> LAST_I 상태 변경 (CAS 적용)
     */
    suspend fun updateToInProgressWithCAS(
        amtChgId: String,
        apprInfoNo: Long,
        currApprSeq: Int,
        apprSubmsEmpNo: String,
        apprLvlCd: String,
        updater: String
    ): Long?

    /**
     * 삭제 (CAS 적용)
     * @param amtChgId 시검/취소 ID
     * @param lastApprStatCd 현재 상태 (LAST_T 또는 LAST_I)
     * @return 삭제된 행 수 (0이면 동시성 충돌)
     */
    suspend fun deleteWithCAS(
        amtChgId: String,
        lastApprStatCd: String
    ): Long?

    /**
     * 결재 순번 증가 (다음 결재자로 이동) - CAS 적용
     * @param amtChgId 시검/취소 ID
     * @param currentSeq 현재 결재 순번
     * @param newSeq 새 결재 순번
     * @param updater 수정자
     * @return 업데이트된 행 수 (0이면 동시성 충돌)
     */
    suspend fun incrementApprSeqWithCAS(
        amtChgId: String,
        currentSeq: Int,
        newSeq: Int,
        updater: String
    ): Long?

    /**
     * 결재 완료 처리 (LAST_I → LAST_C) - CAS 적용
     * @param amtChgId 시검/취소 ID
     * @param currentSeq 현재 결재 순번
     * @param updater 수정자
     * @return 업데이트된 행 수 (0이면 동시성 충돌)
     */
    suspend fun completeApprovalWithCAS(
        amtChgId: String,
        currentSeq: Int,
        updater: String
    ): Long?
}
