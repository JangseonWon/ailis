package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportAttachmentPatchCommand
import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportReplaceCommand
import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportResultTextPatchCommand
import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportUpsertCommand
import com.idrsys.ailis.req.application.dto.response.TstReportResponse
import com.idrsys.ailis.req.application.usecase.TstReportInnerUseCase
import com.idrsys.ailis.req.shared.util.parseTstReqDtNo
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/api/inner/rbs/tst-reports")
@Tag(name = "TstReportInnerController", description = "검사결과 보고서 Inner API Controller (for ex-gateway LIMS)")
class TstReportInnerController(
    private val tstReportInnerUseCase: TstReportInnerUseCase
) {

    @Operation(summary = "검사결과 보고서 조회")
    @GetMapping("/{tstReqDtNo}/{tstCd}")
    suspend fun getReport(
        @PathVariable tstReqDtNo: String,
        @PathVariable tstCd: String
    ): TstReportResponse {
        val (tstReqDt, tstReqNo) = parseTstReqDtNo(tstReqDtNo)
        return tstReportInnerUseCase.getReport(tstReqDt, tstReqNo, tstCd)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "TstReport not found")
    }

    @Operation(summary = "검사결과 보고서 등록/수정 (upsert)")
    @PostMapping
    @ResponseStatus(HttpStatus.OK)
    suspend fun upsertReport(@RequestBody command: TstReportUpsertCommand): TstReportResponse {
        return tstReportInnerUseCase.upsertReport(command)
    }

    @Operation(summary = "검사결과 보고서 첨부파일 ID 업데이트")
    @PatchMapping("/{tstReqDtNo}/{tstCd}/attachment")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    suspend fun patchAttachment(
        @PathVariable tstReqDtNo: String,
        @PathVariable tstCd: String,
        @RequestBody command: TstReportAttachmentPatchCommand
    ) {
        val (tstReqDt, tstReqNo) = parseTstReqDtNo(tstReqDtNo)
        tstReportInnerUseCase.patchAttachment(tstReqDt, tstReqNo, tstCd, command)
    }

    @Operation(summary = "검사결과 보고서 결과 텍스트 업데이트")
    @PatchMapping("/{tstReqDtNo}/{tstCd}/result-text")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    suspend fun patchResultText(
        @PathVariable tstReqDtNo: String,
        @PathVariable tstCd: String,
        @RequestBody command: TstReportResultTextPatchCommand
    ) {
        val (tstReqDt, tstReqNo) = parseTstReqDtNo(tstReqDtNo)
        tstReportInnerUseCase.patchResultText(tstReqDt, tstReqNo, tstCd, command)
    }

    @Operation(summary = "검사결과 보고서 교체 (hst 스냅샷 + delete + insert, atomic)")
    @PostMapping("/{tstReqDtNo}/{tstCd}/replace")
    @ResponseStatus(HttpStatus.OK)
    suspend fun replaceReport(
        @PathVariable tstReqDtNo: String,
        @PathVariable tstCd: String,
        @RequestBody command: TstReportReplaceCommand
    ): TstReportResponse {
        val (tstReqDt, tstReqNo) = parseTstReqDtNo(tstReqDtNo)
        return tstReportInnerUseCase.replaceReport(tstReqDt, tstReqNo, tstCd, command)
    }

    @Operation(summary = "검사결과 보고서 삭제 (재전송용)")
    @DeleteMapping("/{tstReqDtNo}/{tstCd}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    suspend fun deleteReport(
        @PathVariable tstReqDtNo: String,
        @PathVariable tstCd: String
    ) {
        val (tstReqDt, tstReqNo) = parseTstReqDtNo(tstReqDtNo)
        tstReportInnerUseCase.deleteReport(tstReqDt, tstReqNo, tstCd)
    }

}
