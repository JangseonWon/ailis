package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.tstDoc.TstDocCreateCommand
import com.idrsys.ailis.req.application.dto.request.tstDoc.TstDocDeleteCommand
import com.idrsys.ailis.req.application.dto.response.TstDocCreateResponse
import com.idrsys.ailis.req.application.dto.response.TstDocDeleteResponse
import com.idrsys.ailis.req.application.dto.response.TstDocListResponse
import com.idrsys.ailis.req.application.usecase.TstDocUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

/**
 * 검사의뢰 제출서류 Inner API (for ex-gateway).
 *
 * LIMS 가 의뢰와 S3 파일을 매핑/해제할 때 ex-gateway 를 거쳐 이 엔드포인트를 호출한다.
 * API Key 인증은 ex-gateway 의 ApiKeyAuthenticationFilter 가 담당하므로 여기서는 다루지 않는다.
 *
 * JWT 를 요구하지 않는다. 클러스터 내부에서만 호출되는 경로다.
 */
@RestController
@RequestMapping("/api/inner/tst-docs")
@Tag(name = "TstDocInnerController", description = "검사의뢰 제출서류(의뢰서/동의서) S3 매핑 Inner API")
class TstDocInnerController(
    private val tstDocUseCase: TstDocUseCase
) {

    @Operation(
        summary = "S3 문서 매핑 등록",
        description = "LIMS 가 의뢰와 S3 객체를 매핑할 때 호출한다. 같은 객체 재등록은 멱등 처리된다."
    )
    @PostMapping("/{tstReqDtNo}")
    suspend fun createMapping(
        @PathVariable tstReqDtNo: String,
        @RequestBody command: TstDocCreateCommand,
        @RequestParam(name = "creator", required = false, defaultValue = "LIMS") creator: String
    ): TstDocCreateResponse {
        return tstDocUseCase.createMapping(tstReqDtNo, command, creator)
    }

    @Operation(
        summary = "S3 문서 매핑 해제",
        description = "objectKeys 를 비우면 해당 의뢰의 모든 문서를 소프트 삭제한다. 대상 0건도 정상 응답이다."
    )
    @DeleteMapping("/{tstReqDtNo}")
    suspend fun deleteMapping(
        @PathVariable tstReqDtNo: String,
        @RequestBody(required = false) command: TstDocDeleteCommand?,
        @RequestParam(name = "updater", required = false, defaultValue = "LIMS") updater: String
    ): TstDocDeleteResponse {
        return tstDocUseCase.deleteMapping(tstReqDtNo, command ?: TstDocDeleteCommand(), updater)
    }

    @Operation(
        summary = "S3 문서 매핑 현황 조회",
        description = "LIMS 가 재전송 필요 여부를 판단할 때 사용한다."
    )
    @GetMapping("/{tstReqDtNo}")
    suspend fun getMappings(
        @PathVariable tstReqDtNo: String
    ): TstDocListResponse {
        return tstDocUseCase.getDocumentsByTstReqDtNo(tstReqDtNo)
    }
}
