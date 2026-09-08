package com.idrsys.ailis.base.adapter.web

import com.idrsys.ailis.base.adapter.repository.CtSyncControlRepositoryImpl
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/inner/ct-sync")
@Tag(name = "CtSyncControlInnerController", description = "CT 동기화 제어 내부 Controller")
class CtSyncControlInnerController(
    private val ctSyncControlRepository: CtSyncControlRepositoryImpl
) {

    @GetMapping("/enabled")
    @Operation(summary = "isCtSyncEnabled", description = "CT 동기화 활성화 여부 조회")
    suspend fun isEnabled(
        @RequestParam tableName: String,
        @RequestParam syncGroup: String
    ): Boolean {
        return ctSyncControlRepository.isEnabled(tableName, syncGroup)
    }
}
