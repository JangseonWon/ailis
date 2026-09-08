package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.excelInfo.ExcelInfoDeleteCommand
import com.idrsys.ailis.req.application.dto.request.excelInfo.ExcelInfoSearchParam
import com.idrsys.ailis.req.application.dto.request.excelInfo.ExcelProcessUploadCommand
import com.idrsys.ailis.req.application.dto.response.ExcelInfoDeleteResponse
import com.idrsys.ailis.req.application.dto.response.ExcelInfoListResponse
import com.idrsys.ailis.req.application.dto.response.ExcelProcessUploadResponse
import com.idrsys.ailis.req.application.usecase.ExcelInfoUseCase
import com.idrsys.ailis.req.shared.vo.AuthenticationAdmin
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import com.idrsys.web.annotation.JwtAuthorization

@RestController
@RequestMapping("/api/rbs/excel-info")
@Tag(name = "ExcelInfoController", description = "엑셀정보 Controller")
class ExcelInfoController(
    private val excelInfoUseCase: ExcelInfoUseCase
) {
    @GetMapping
    @Operation(summary = "getExcelInfoPage", description = "엑셀정보 관리 목록")
    suspend fun getExcelInfoList(
        @ParameterObject @Parameter(hidden = true) searchParam: ExcelInfoSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<ExcelInfoListResponse> {
        return excelInfoUseCase.getExcelInfoPage(searchParam, pageable)
    }

    @PostMapping("/process-upload")
    @Operation(summary = "processUpload", description = "엑셀 파일 업로드 및 파싱 처리")
    suspend fun processUpload(
        @RequestBody command: ExcelProcessUploadCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): ExcelProcessUploadResponse {
        return excelInfoUseCase.processUpload(command, auth.adminId)
    }

    @PostMapping("/delete")
    @Operation(summary = "deleteExcelInfos", description = "엑셀 정보 및 파일 삭제")
    suspend fun deleteExcelInfos(
        @RequestBody command: ExcelInfoDeleteCommand
    ): ExcelInfoDeleteResponse {
        return excelInfoUseCase.deleteExcelInfos(command)
    }
}
