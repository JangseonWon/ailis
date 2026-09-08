package com.idrsys.ailis.base.adapter.web

import com.idrsys.ailis.base.application.dto.response.BzValResponse
import com.idrsys.ailis.base.application.usecase.BzValUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/inner/bz-vals")
@Tag(name = "BzValInnerController", description = "업무기준데이터 내부 Controller")
class BzValInnerController(
    private val bzValUseCase: BzValUseCase
) {

    @GetMapping("/category/{cateCd}")
    @Operation(summary = "getBzValsByCateCd", description = "분류코드별 업무기준데이터 조회 (내부 API)")
    fun getBzValsByCateCd(
        @PathVariable cateCd: String
    ): Flow<BzValResponse> {
        return bzValUseCase.getBzValByCateCd(cateCd).map { bzVal ->
            BzValResponse(
                bzValId = bzVal.bzValId ?: "",
                cateCd = bzVal.cateCd,
                itemVal01 = bzVal.itemVal01,
                itemVal02 = bzVal.itemVal02,
                itemVal03 = bzVal.itemVal03,
                itemVal04 = bzVal.itemVal04,
                itemVal05 = bzVal.itemVal05,
                itemVal06 = bzVal.itemVal06,
                itemVal07 = bzVal.itemVal07,
                itemVal08 = bzVal.itemVal08,
                itemVal09 = bzVal.itemVal09,
                itemVal10 = bzVal.itemVal10,
                useYn = bzVal.useYn,
                creator = bzVal.creator,
                createDtime = bzVal.createDtime,
                updater = bzVal.updater,
                updateDtime = bzVal.updateDtime
            )
        }
    }
}
