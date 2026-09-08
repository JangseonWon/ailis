package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.tstRequest.RefItemAddCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.RefItemDeleteCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.TstRequestSaveCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.TstRequestSearchParam
import com.idrsys.ailis.req.application.dto.request.tstResample.ResampleOrderCommand
import com.idrsys.ailis.req.application.dto.response.RefItemResponse
import com.idrsys.ailis.req.application.dto.response.TstRequestDetailResponse
import com.idrsys.ailis.req.application.dto.response.TstRequestSaveResponse
import com.idrsys.ailis.req.application.usecase.ResampleOrderUseCase
import com.idrsys.ailis.req.application.usecase.TstRequestUseCase
import com.idrsys.ailis.req.shared.vo.AuthenticationAdmin
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import java.time.LocalDate

@RestController
@RequestMapping("/api/rbs/requests")
@Tag(name = "Request Controller", description = "의뢰 Controller")
class TstRequestController(
    private val requestUseCase: TstRequestUseCase,
    private val resampleOrderUseCase: ResampleOrderUseCase,
) {
    @PutMapping
    @Operation(summary = "접수 검사의뢰 저장", description = """
            접수 검사의뢰 저장 (수진자 + 검체 + 검사항목 + 참조항목 + 히스토리)
            - tstReqStatCd, hstCd, hstMemo: 프론트에서 보낸 값
            - 모든 저장 요청에서 히스토리 자동 생성 (RQST_W 제외)
        """
    )
    suspend fun saveTstRequest(
        @Valid @RequestBody command: TstRequestSaveCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): TstRequestSaveResponse {
        return requestUseCase.saveTstRequest(command, auth.adminId)
    }

    @PostMapping("/resample")
    @Operation(summary = "createResampleOrder", description = """
            리샘플 재의뢰 생성 (BO [리샘플 의뢰] 팝업)
            - 원 의뢰(src*)의 변하지 않는 정보는 서버가 복사, 의뢰번호는 자동 채번
            - TA0093(1차접수번호) = 원 의뢰 15자리 접수번호를 서버가 강제 주입
            - 400: 원 의뢰/항목 없음, 리샘플 요청 없음, 이미 재의뢰됨
        """
    )
    suspend fun createResampleOrder(
        @Valid @RequestBody command: ResampleOrderCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): TstRequestSaveResponse {
        return resampleOrderUseCase.createResampleOrder(command, auth.adminId)
    }

    @GetMapping("/validation/{tstReqDt}/{tstReqNo}")
    @Operation(summary = "checkDuplicateRequestCd", description = "의뢰 코드 중복 체크")
    suspend fun checkDuplicateRequestCd(
        @PathVariable tstReqDt: LocalDate,
        @PathVariable tstReqNo: Long
    ): Boolean {
        return requestUseCase.isRequestCdExists(tstReqDt, tstReqNo)
    }

    @GetMapping("/{tstReqDt}/{tstReqNo}")
    @Operation(summary = "getRequestDetail", description = "접수 검사의뢰 조회")
    suspend fun findTstRequestByTstReqDtAndTstReqNo(
        @PathVariable tstReqDt: LocalDate,
        @PathVariable tstReqNo: Long
    ): TstRequestDetailResponse {
        return requestUseCase.findTstRequestByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
    }

    // 미사용
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "deleteTstRequests", description = "접수 검사의뢰 삭제")
    suspend fun deleteTstRequests(
        @RequestBody searchParams: List<TstRequestSearchParam>,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ) {
        return requestUseCase.deleteTstRequests(searchParams, auth.adminId)
    }

    @GetMapping("/{tstReqDt}/{tstReqNo}/ref-items")
    @Operation(summary = "getRefItems", description = "접수 검사의뢰 참조정보 조회")
    suspend fun findRefItemsByTstReqDtAndTstReqNo(
        @PathVariable tstReqDt: LocalDate,
        @PathVariable tstReqNo: Long
    ): List<RefItemResponse> {
        return requestUseCase.findRefItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
    }

    @PostMapping("/{tstReqDt}/{tstReqNo}/ref-items")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "addRefItems", description = "접수 검사의뢰 참조정보 추가/수정")
    suspend fun addRefItems(
        @PathVariable tstReqDt: LocalDate,
        @PathVariable tstReqNo: Long,
        @Valid @RequestBody command: RefItemAddCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ) {
        return requestUseCase.addRefItems(tstReqDt, tstReqNo, command, auth.adminId)
    }

    @DeleteMapping("/{tstReqDt}/{tstReqNo}/ref-items")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "deleteRefItems", description = "접수 검사의뢰 참조정보 삭제")
    suspend fun deleteRefItems(
        @PathVariable tstReqDt: LocalDate,
        @PathVariable tstReqNo: Long,
        @Valid @RequestBody command: RefItemDeleteCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ) {
        return requestUseCase.deleteRefItems(tstReqDt, tstReqNo, command, auth.adminId)
    }
}
