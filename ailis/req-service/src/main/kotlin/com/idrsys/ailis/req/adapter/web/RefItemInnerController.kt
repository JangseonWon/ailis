package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.refItem.RefItemUpsertInnerCommand
import com.idrsys.ailis.req.application.dto.response.RefItemInnerResponse
import com.idrsys.ailis.req.application.dto.response.RefItemUpsertResponse
import com.idrsys.ailis.req.application.usecase.RefItemInnerUseCase
import com.idrsys.ailis.req.shared.util.parseTstReqDtNo
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/inner/rbs/ref-items")
@Tag(name = "RefItemInnerController", description = "참고치 Inner API Controller")
class RefItemInnerController(
    private val refItemInnerUseCase: RefItemInnerUseCase
) {

    @Operation(summary = "참고치 목록 조회 (검사명 포함)")
    @GetMapping("/{tstReqDtNo}/{tstCd}")
    suspend fun getRefItemList(
        @PathVariable tstReqDtNo: String,
        @PathVariable tstCd: String
    ): List<RefItemInnerResponse> {
        val (tstReqDt, tstReqNo) = parseTstReqDtNo(tstReqDtNo)
        return refItemInnerUseCase.getRefItemList(tstReqDt, tstReqNo, tstCd)
    }

    @Operation(summary = "LABS 속성코드 기반 extensions 조회")
    @GetMapping("/{tstReqDtNo}/{tstCd}/labs-extensions")
    suspend fun getLabsExtensions(
        @PathVariable tstReqDtNo: String,
        @PathVariable tstCd: String,
        @RequestParam custTstCd: String,
        @RequestParam custCd: String
    ): List<RefItemInnerResponse> {
        val (tstReqDt, tstReqNo) = parseTstReqDtNo(tstReqDtNo)
        return refItemInnerUseCase.getLabsExtensions(tstReqDt, tstReqNo, tstCd, custTstCd, custCd)
    }

    @Operation(summary = "참고치 upsert (LIMS → ex-gateway 경유)")
    @PutMapping("/{tstReqDtNo}")
    @ResponseStatus(HttpStatus.OK)
    suspend fun upsertRefItems(
        @PathVariable tstReqDtNo: String,
        @RequestBody command: RefItemUpsertInnerCommand
    ): RefItemUpsertResponse {
        val (tstReqDt, tstReqNo) = parseTstReqDtNo(tstReqDtNo)
        return refItemInnerUseCase.upsertRefItems(tstReqDt, tstReqNo, command)
    }
}
