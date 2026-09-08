package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.tstRequest.RefItemAddCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.RefItemDeleteCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.TstRequestSearchParam
import com.idrsys.ailis.req.application.dto.request.tstRequest.TstRequestSaveCommand
import com.idrsys.ailis.req.application.dto.response.RefItemResponse
import com.idrsys.ailis.req.application.dto.response.TstRequestDetailResponse
import com.idrsys.ailis.req.application.dto.response.TstRequestSaveResponse
import java.time.LocalDate

interface TstRequestUseCase {
    suspend fun saveTstRequest(
        command: TstRequestSaveCommand,
        creator: String
    ): TstRequestSaveResponse

    // 의뢰일자 , 의뢰번호 중복 조회
    suspend fun isRequestCdExists(tstReqDt: LocalDate, tstReqNo: Long): Boolean

    // 의뢰일자 , 의뢰번호 조회
    suspend fun findTstRequestByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): TstRequestDetailResponse

    // 의뢰일자, 의뢰번호 리스트 조건으로 "의뢰일자, 의뢰번호" 일괄 삭제
    suspend fun deleteTstRequests(searchParams: List<TstRequestSearchParam>, worker: String)

    // 의뢰일자, 의뢰번호 : 참조항목 조회
    suspend fun findRefItemsByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): List<RefItemResponse>

    // 의뢰일자, 의뢰번호 : 참조항목 추가/수정
    suspend fun addRefItems(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        command: RefItemAddCommand,
        creator: String
    )

    // 의뢰일자, 의뢰번호 : 참조항목 삭제
    suspend fun deleteRefItems(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        command: RefItemDeleteCommand,
        worker: String
    )

    // 연동 의뢰 취소 (논리 삭제: 상태 → RQST_C, 이력 HST_D)
    suspend fun cancelTstRequest(tstReqDt: LocalDate, tstReqNo: Long, worker: String)
}