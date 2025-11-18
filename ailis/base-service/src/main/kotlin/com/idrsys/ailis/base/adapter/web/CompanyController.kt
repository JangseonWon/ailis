
package com.idrsys.ailis.base.adapter.web

import com.idrsys.ailis.base.application.dto.request.company.CompanyRegisterCommand
import com.idrsys.ailis.base.application.dto.request.company.CompanySearchParam
import com.idrsys.ailis.base.application.dto.request.company.CompanyUpdateCommand
import com.idrsys.ailis.base.application.dto.response.CompanyResponse
import com.idrsys.ailis.base.application.usecase.CompanyUseCase
import com.idrsys.ailis.base.shared.vo.AuthenticationAdmin
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springdoc.core.annotations.ParameterObject
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/companys")
@Tag(name = "CompanyController", description = "회사 Controller")
class CompanyController(
    private val companyUseCase: CompanyUseCase
) {

    @GetMapping
    @Operation(summary = "getCompanies", description = "회사 목록 조회")
    fun getCompanies(
        @ParameterObject param: CompanySearchParam
    ): Flow<CompanyResponse> {
        return companyUseCase.getCompanies(param)
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "registerCompany", description = "회사 등록")
    suspend fun registerCompany(
        @RequestBody command: CompanyRegisterCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): CompanyResponse {
        return companyUseCase.registerCompany(command, auth.adminId)
    }

    @PutMapping("/{compCd}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "updateCompany", description = "회사 수정")
    suspend fun updateCompany(
        @PathVariable compCd: Long,
        @RequestBody command: CompanyUpdateCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): CompanyResponse {
        return companyUseCase.updateCompany(compCd, command, auth.adminId)
    }
}
