package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.imedFileStg.ImedFileStgSaveCommand
import com.idrsys.ailis.req.application.dto.response.ImedFileStgResponse
import com.idrsys.ailis.req.application.usecase.ImedFileStgInnerUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/api/inner/imed/file-stg")
@Tag(name = "ImedFileStgInnerController", description = "i-MED 문서 스테이징 Inner API (for ex-gateway)")
class ImedFileStgInnerController(
    private val imedFileStgInnerUseCase: ImedFileStgInnerUseCase
) {

    @Operation(summary = "i-MED 문서 스테이징 조회 (세션 기준 - 동일 transmissionId+tstReqDtNo의 첫 번째 레코드)")
    @GetMapping("/{tstReqDtNo}/{transmissionId}")
    suspend fun findBySession(
        @PathVariable tstReqDtNo: String,
        @PathVariable transmissionId: String
    ): ImedFileStgResponse {
        return imedFileStgInnerUseCase.findBySession(tstReqDtNo, transmissionId)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "ImedFileStg not found")
    }

    @Operation(summary = "i-MED 문서 스테이징 저장 (upsert)")
    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    suspend fun save(@RequestBody command: ImedFileStgSaveCommand) {
        imedFileStgInnerUseCase.save(command)
    }
}
