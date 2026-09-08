package com.idrsys.ailis.exgateway.adapter.web

import com.idrsys.ailis.exgateway.application.dto.inner.RefItemUpsertInnerCommand
import com.idrsys.ailis.exgateway.application.dto.inner.RefItemUpsertInnerItem
import com.idrsys.ailis.exgateway.application.dto.inner.RefItemUpsertInnerResponse
import com.idrsys.ailis.exgateway.application.dto.request.LimsValidationUpsertCommand
import com.idrsys.ailis.exgateway.application.required.external.ReqServicePort
import com.idrsys.ailis.exgateway.infrastructure.security.ApiKeyAuthenticationFilter
import com.idrsys.ailis.exgateway.shared.util.TstReqDtNoParser
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ServerWebExchange

@RestController
@RequestMapping("/api/lims/validations")
@Tag(name = "LimsValidationController", description = "LIMS 추가등록정보(참고치) Upsert API")
class LimsValidationController(
    private val reqServicePort: ReqServicePort
) {

    @Operation(summary = "추가등록정보 upsert")
    @PutMapping(
        "/{tstReqDtNo}",
        consumes = [MediaType.APPLICATION_JSON_VALUE]
    )
    @ResponseStatus(HttpStatus.OK)
    suspend fun upsertValidations(
        @PathVariable tstReqDtNo: String,
        @RequestBody command: LimsValidationUpsertCommand,
        exchange: ServerWebExchange
    ): RefItemUpsertInnerResponse {
        val (tstReqDt, tstReqNo) = TstReqDtNoParser.parse(tstReqDtNo)
        val clientInfo = exchange.attributes[ApiKeyAuthenticationFilter.CLIENT_INFO_ATTRIBUTE]
            as? ApiKeyAuthenticationFilter.ClientInfo
        val updater = clientInfo?.organizationSerial ?: "LIMS"

        val innerCommand = RefItemUpsertInnerCommand(
            items = command.items.map { RefItemUpsertInnerItem(refCd = it.refCd, refCont = it.refCont) },
            updater = updater
        )
        return reqServicePort.upsertRefItems(tstReqDt, tstReqNo, innerCommand)
    }
}
