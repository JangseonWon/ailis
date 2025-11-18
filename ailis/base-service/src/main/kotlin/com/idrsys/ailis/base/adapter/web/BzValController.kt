package com.idrsys.ailis.base.adapter.web

import com.idrsys.ailis.base.application.dto.request.bzval.BzValCreateCommand
import com.idrsys.ailis.base.application.dto.request.bzval.BzValSearchParam
import com.idrsys.ailis.base.application.dto.request.bzval.BzValUpdateCommand
import com.idrsys.ailis.base.application.dto.response.BzValResponse
import com.idrsys.ailis.base.application.usecase.BzValUseCase
import com.idrsys.ailis.base.domain.model.BzVal
import com.idrsys.ailis.base.shared.vo.AuthenticationAdmin
import com.idrsys.web.annotation.JwtAuthorization
import com.idrsys.web.annotation.SearchDtoParam
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.enums.ParameterIn
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/bz-vals")
@Tag(name = "BzValController", description = "업무기준데이터 Controller")
class BzValController(
    private val bzValUseCase: BzValUseCase
) {

    @GetMapping
    @Operation(summary = "getBzValList", description = "업무기준데이터 목록 조회")
    @Parameter(name = "page", description = "페이지번호(0부터 시작)", `in` = ParameterIn.QUERY, schema = Schema(type = "integer"))
    @Parameter(name = "size", description = "페이징 사이즈", `in` = ParameterIn.QUERY, schema = Schema(type = "integer"))
    @Parameter(name = "sort", description = "정렬 (예: bzValId,asc)", `in` = ParameterIn.QUERY, schema = Schema(type = "string"))
    suspend fun getBzValList(
        @ParameterObject searchParam: BzValSearchParam,
        @PageableDefault(page = 0, size = 20) pageable: Pageable
    ): Page<BzValResponse> {
        return bzValUseCase.getBzValList(searchParam, pageable)
    }

    @GetMapping("/{bzValId}")
    @Operation(summary = "getBzValById", description = "업무기준데이터 단건 조회")
    suspend fun getBzValById(
        @PathVariable bzValId: String
    ): BzVal? {
        return bzValUseCase.getBzValById(bzValId)
    }

    @GetMapping("/category/{cateCd}")
    @Operation(summary = "getBzValByCateCd", description = "분류코드별 업무기준데이터 조회")
    suspend fun getBzValByCateCd(
        @PathVariable cateCd: String
    ): Flow<BzVal> {
        return bzValUseCase.getBzValByCateCd(cateCd)
    }

    @GetMapping("/count")
    @Operation(summary = "countBzVal", description = "업무기준데이터 개수 조회")
    suspend fun countBzVal(
        @SearchDtoParam @Parameter(hidden = true) searchParam: BzValSearchParam
    ): Long {
        return bzValUseCase.countBzVal(searchParam)
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "createBzVal", description = "업무기준데이터 생성")
    suspend fun createBzVal(
        @RequestBody command: BzValCreateCommand,
        @JwtAuthorization auth: AuthenticationAdmin
    ): BzVal {
        return bzValUseCase.createBzVal(command, auth.adminId)
    }

    @PutMapping("/{bzValId}")
    @Operation(summary = "updateBzVal", description = "업무기준데이터 수정")
    suspend fun updateBzVal(
        @PathVariable bzValId: String,
        @RequestBody command: BzValUpdateCommand,
        @JwtAuthorization auth: AuthenticationAdmin
    ): BzVal {
        return bzValUseCase.updateBzVal(bzValId, command, auth.adminId)
    }

    @DeleteMapping("/{bzValId}")
    @Operation(summary = "deleteBzVal", description = "업무기준데이터 삭제")
    suspend fun deleteBzVal(
        @PathVariable bzValId: String,
        @JwtAuthorization auth: AuthenticationAdmin
    ): Boolean {
        return bzValUseCase.deleteBzVal(bzValId, auth.adminId)
    }
}
