package com.idrsys.ailis.exgateway.adapter.web

import com.idrsys.ailis.exgateway.application.dto.request.LimsResampleCommand
import com.idrsys.ailis.exgateway.application.dto.request.LimsStatusChangeCommand
import com.idrsys.ailis.exgateway.application.dto.request.LimsTatChangeCommand
import com.idrsys.ailis.exgateway.application.usecase.LimsReportUseCase
import com.idrsys.ailis.exgateway.application.usecase.LimsResampleUseCase
import com.idrsys.ailis.exgateway.infrastructure.security.ApiKeyAuthenticationFilter
import com.idrsys.ailis.exgateway.shared.exception.BadRequestException
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import com.idrsys.ailis.exgateway.application.dto.response.LimsStatusResponse
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ServerWebExchange

@RestController
@RequestMapping("/api/lims/items")
@Tag(name = "LimsItemController", description = "LIMS 검사항목 상태변경 API")
class LimsItemController(
    private val limsReportUseCase: LimsReportUseCase,
    private val limsResampleUseCase: LimsResampleUseCase
) {

    @Operation(summary = "검사항목 상태 조회")
    @GetMapping("/{tstReqDtNo}/{tstCd}/status")
    suspend fun getStatus(
        @PathVariable tstReqDtNo: String,
        @PathVariable tstCd: String
    ): LimsStatusResponse = limsReportUseCase.getStatus(tstReqDtNo, tstCd)

    @Operation(summary = "검사항목 상태 변경")
    @PatchMapping(
        "/{tstReqDtNo}/{tstCd}/status",
        consumes = [MediaType.APPLICATION_JSON_VALUE]
    )
    @ResponseStatus(HttpStatus.NO_CONTENT)
    suspend fun changeStatus(
        @PathVariable tstReqDtNo: String,
        @PathVariable tstCd: String,
        @RequestBody command: LimsStatusChangeCommand,
        exchange: ServerWebExchange
    ) {
        if (command.statusCd.isBlank()) throw BadRequestException("statusCd는 필수값입니다.")
        val clientInfo = exchange.attributes[ApiKeyAuthenticationFilter.CLIENT_INFO_ATTRIBUTE]
            as? ApiKeyAuthenticationFilter.ClientInfo
        val updater = clientInfo?.organizationSerial ?: "LIMS"
        limsReportUseCase.changeStatus(tstReqDtNo, tstCd, command, updater)
    }

    @Operation(summary = "검사항목 TAT 변경")
    @PatchMapping(
        "/{tstReqDtNo}/{tstCd}/tat",
        consumes = [MediaType.APPLICATION_JSON_VALUE]
    )
    @ResponseStatus(HttpStatus.NO_CONTENT)
    suspend fun changeTat(
        @PathVariable tstReqDtNo: String,
        @PathVariable tstCd: String,
        @RequestBody command: LimsTatChangeCommand,
        exchange: ServerWebExchange
    ) {
        val clientInfo = exchange.attributes[ApiKeyAuthenticationFilter.CLIENT_INFO_ATTRIBUTE]
                as? ApiKeyAuthenticationFilter.ClientInfo
        val updater = clientInfo?.organizationSerial ?: "LIMS"
        limsReportUseCase.changeTat(tstReqDtNo, tstCd, command, updater)
    }

    @Operation(
        summary = "리샘플(검체 재채취) 요청 등록",
        description = """
            LIMS가 검체 재채취가 필요하다고 판단한 검사항목을 ARIS에 기록한다.
            - 같은 키(tstReqDtNo, tstCd)로 다시 보내면 사유코드·요청일시를 덮어쓴다 (멱등, 재전송 안전)
            - memo(선택, 최대 500자)는 값이 오면 덮어쓰고 없거나 공백이면 기존 값을 유지한다
            - 원 검사항목의 상태는 바뀌지 않는다. 재의뢰는 ARIS 화면에서 사용자가 진행한다
            - 400: resampleCd 무효(RSMP 코드 아님) / 검사항목 없음 / 취소된 검사항목 / memo 500자 초과
        """
    )
    @PutMapping(
        "/{tstReqDtNo}/{tstCd}/resample",
        consumes = [MediaType.APPLICATION_JSON_VALUE]
    )
    @ResponseStatus(HttpStatus.NO_CONTENT)
    suspend fun requestResample(
        @PathVariable tstReqDtNo: String,
        @PathVariable tstCd: String,
        @RequestBody command: LimsResampleCommand,
        exchange: ServerWebExchange
    ) {
        if (command.resampleCd.isBlank()) throw BadRequestException("resampleCd는 필수값입니다.")
        val clientInfo = exchange.attributes[ApiKeyAuthenticationFilter.CLIENT_INFO_ATTRIBUTE]
            as? ApiKeyAuthenticationFilter.ClientInfo
        val updater = clientInfo?.organizationSerial ?: "LIMS"
        limsResampleUseCase.requestResample(tstReqDtNo, tstCd, command, updater)
    }

}
