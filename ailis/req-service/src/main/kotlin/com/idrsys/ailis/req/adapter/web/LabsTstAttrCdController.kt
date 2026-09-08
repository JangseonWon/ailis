package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.response.LabsTstAttrCdSyncResponse
import com.idrsys.ailis.req.application.service.LabsTstAttrCdService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/rbs/labs-tst-attr-cd")
@Tag(name = "LabsTstAttrCdController", description = "LABS 검사 속성코드 동기화")
class LabsTstAttrCdController(
    private val labsTstAttrCdService: LabsTstAttrCdService
) {

    @PostMapping("/sync")
    @Operation(summary = "GenomeCodeList 동기화", description = "Labs GenomeCodeList API 호출 후 bts_labs_tst_attr_cd 테이블에 동기화")
    suspend fun sync(): LabsTstAttrCdSyncResponse {
        return labsTstAttrCdService.sync()
    }
}
