package com.idrsys.ailis.base.adapter.web

import com.idrsys.ailis.base.application.dto.request.smsEmailTmplMgmt.SmsEmailTmplMgmtCommand
import com.idrsys.ailis.base.application.dto.request.smsEmailTmplMgmt.SmsEmailTmplMgmtSearchParam
import com.idrsys.ailis.base.application.dto.request.smsEmailTmplMgmt.SmsEmailTmplMgmtUpdateCommand
import com.idrsys.ailis.base.application.dto.response.SmsEmailTmplMgmtResponse
import com.idrsys.ailis.base.application.usecase.SmsEmailTmplMgmtUseCase
import com.idrsys.ailis.base.domain.model.SmsEmailTmplMgmt
import com.idrsys.ailis.base.shared.vo.AuthenticationAdmin
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/templates")
@Tag(name = "SmsEmailTmplMgmtController", description = "SMS 이메일 템플릿 Controller" )
class SmsEmailTmplMgmtController(
    private val smsEmailTmplMgmtUseCase: SmsEmailTmplMgmtUseCase
) {
    @GetMapping
    @Operation(summary = "findAll", description = "SMS 이메일 템플릿 목록 조회")
    suspend fun findAllSmsEmailTmplMgmt(
        @ParameterObject param: SmsEmailTmplMgmtSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<SmsEmailTmplMgmtResponse> {
        return smsEmailTmplMgmtUseCase.findAll(param,pageable)
    }

    @GetMapping("/{templateId}")
    @Operation(summary = "findById", description = "SMS 이메일 템플릿 상세 조회")
    suspend fun findSmsEmailTmplMgmtById(@PathVariable templateId: Long): SmsEmailTmplMgmtResponse {
        return smsEmailTmplMgmtUseCase.findById(templateId)
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "registerSmsEmailTmplMgmt", description = "SMS 이메일 템플릿 등록")
    suspend fun registerSmsEmailTmplMgmt(
        @RequestBody command: SmsEmailTmplMgmtCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): SmsEmailTmplMgmt {
        return smsEmailTmplMgmtUseCase.registerSmsEmailTmplMgmt(command, auth.adminId)
    }

    @PutMapping("/{templateId}")
    @Operation(summary = "updateSmsEmailTmplMgmt", description = "SMS 이메일 템플릿 수정")
    suspend fun updateSmsEmailTmplMgmt(
        @PathVariable templateId: Long,
        @RequestBody command: SmsEmailTmplMgmtUpdateCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): SmsEmailTmplMgmt {
        return smsEmailTmplMgmtUseCase.updateSmsEmailTmplMgmt(templateId, command, auth.adminId)
    }

    @DeleteMapping("/{templateId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "deleteSmsEmailTmplMgmt", description = "SMS 이메일 템플릿 삭제")
    suspend fun deleteSmsEmailTmplMgmt(
        @PathVariable templateId: Long,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ) {
        smsEmailTmplMgmtUseCase.deleteSmsEmailTmplMgmt(templateId, auth.adminId)
    }
}
