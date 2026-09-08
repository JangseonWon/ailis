package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.tstResample.TstResampleUpsertCommand
import com.idrsys.ailis.req.application.dto.response.TstResampleResponse
import com.idrsys.ailis.req.application.usecase.TstResampleInnerUseCase
import com.idrsys.ailis.req.shared.util.parseTstReqDtNo
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/inner/rbs/tst-resamples")
@Tag(name = "TstResampleInnerController", description = "리샘플(검체 재채취) 요청 Inner API Controller (for ex-gateway LIMS)")
class TstResampleInnerController(
    private val tstResampleInnerUseCase: TstResampleInnerUseCase
) {

    @Operation(summary = "리샘플 요청 조회")
    @GetMapping("/{tstReqDtNo}/{tstCd}")
    suspend fun getResample(
        @PathVariable tstReqDtNo: String,
        @PathVariable tstCd: String
    ): ResponseEntity<TstResampleResponse> {
        val (tstReqDt, tstReqNo) = parseTstReqDtNo(tstReqDtNo)
        val response = tstResampleInnerUseCase.getResample(tstReqDt, tstReqNo, tstCd)
        return if (response != null) ResponseEntity.ok(response) else ResponseEntity.notFound().build()
    }

    @Operation(
        summary = "리샘플 요청 등록/갱신 (upsert)",
        description = """
            LIMS가 검체 재채취를 요청한 검사항목을 기록한다. 같은 키로 재수신하면 덮어쓴다 (멱등).
            - 원 검사항목의 상태는 바꾸지 않는다
            - tbs_tst_report 행이 없으면 키만으로 생성한다 (BO/FO 결과 목록 노출 보장)
            - 400: 사유코드 무효 / 검사항목 없음 / 취소된 검사항목, 500: 사유코드 목록 조회 실패
        """
    )
    @PutMapping("/{tstReqDtNo}/{tstCd}")
    suspend fun upsertResample(
        @PathVariable tstReqDtNo: String,
        @PathVariable tstCd: String,
        @RequestBody command: TstResampleUpsertCommand
    ): TstResampleResponse {
        val (tstReqDt, tstReqNo) = parseTstReqDtNo(tstReqDtNo)
        return tstResampleInnerUseCase.upsertResample(tstReqDt, tstReqNo, tstCd, command)
    }
}
