package com.idrsys.ailis.fotst.adapter.web

import com.idrsys.ailis.fotst.application.dto.query.ExcelReqInfoRowInfo
import com.idrsys.ailis.fotst.application.dto.request.excelReqInfo.ExcelReqInfoRegisterAllCommand
import com.idrsys.ailis.fotst.application.dto.request.excelReqInfo.ExcelReqInfoRegisterCommand
import com.idrsys.ailis.fotst.application.dto.request.excelReqInfo.ExcelReqInfoRevalidateCommand
import com.idrsys.ailis.fotst.application.dto.request.excelReqInfo.ExcelReqInfoSearchParam
import com.idrsys.ailis.fotst.application.dto.response.ExcelInfoResponse
import com.idrsys.ailis.fotst.application.dto.response.ExcelRegisterAllResponse
import com.idrsys.ailis.fotst.application.dto.response.ExcelReqInfoListResponse
import com.idrsys.ailis.fotst.application.dto.response.ExcelReqInfoRevalidateResponse
import com.idrsys.ailis.fotst.application.dto.response.TstRequestSaveResponse
import com.idrsys.ailis.fotst.application.usecase.ExcelReqInfoUseCase
import com.idrsys.ailis.fotst.shared.vo.AuthenticationAdmin
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import kotlinx.coroutines.flow.Flow
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

@RestController
@RequestMapping("/api/req/rbs/excel-req-info")
@Tag(name = "ExcelReqInfoController", description = "엑셀 접수 정보 Controller")
class ExcelReqInfoController(
    private val excelReqInfoUseCase: ExcelReqInfoUseCase
) {
    @GetMapping
    @Operation(summary = "getExcelReqInfoPage", description = "엑셀 접수 정보 관리 목록")
    suspend fun getExcelReqInfoList(
        @ParameterObject @Parameter(hidden = true) searchParam: ExcelReqInfoSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<ExcelReqInfoListResponse> {
        return excelReqInfoUseCase.getExcelReqInfoPage(searchParam, pageable)
    }

    @GetMapping("/files")
    @Operation(summary = "getFilesByCustCd", description = "고객코드로 파일 목록 조회")
    fun getFilesByCustCd(
        @RequestParam custCd: String,
        @RequestParam(required = false) reqCreateYn: Boolean?,
        @RequestParam(required = false) fromDt: LocalDate?,
        @RequestParam(required = false) toDt: LocalDate?
    ): Flow<ExcelInfoResponse> {
        return excelReqInfoUseCase.getFilesByCustCd(custCd, reqCreateYn, fromDt, toDt)
    }

    @GetMapping("/file/{excelInfoId}")
    @Operation(summary = "getRowsByExcelInfoId", description = "엑셀 파일 ID로 행 목록 조회")
    suspend fun getRowsByExcelInfoId(
        @PathVariable excelInfoId: String
    ): List<ExcelReqInfoRowInfo> {
        return excelReqInfoUseCase.getRowsByExcelInfoId(excelInfoId)
    }

    @PostMapping("/register")
    @Operation(summary = "registerExcelRequest", description = "엑셀 의뢰 등록 (확정)")
    suspend fun registerExcelRequest(
        @Valid @RequestBody command: ExcelReqInfoRegisterCommand,
        @RequestHeader("X-Frgn-Acct-Yn", defaultValue = "false") @Parameter(hidden = true) frgnAcctYn: Boolean,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): TstRequestSaveResponse {
        return excelReqInfoUseCase.registerExcelRequest(command, auth.userId, frgnAcctYn)
    }

    @PostMapping("/register-all")
    @Operation(summary = "registerAllExcelRequests", description = "엑셀 파일 전체 행 의뢰 일괄 등록 (의뢰대기)")
    suspend fun registerAllExcelRequests(
        @Valid @RequestBody command: ExcelReqInfoRegisterAllCommand,
        @RequestHeader("X-Auth-CustCd") @Parameter(hidden = true) custCd: String,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): ExcelRegisterAllResponse {
        return excelReqInfoUseCase.registerAllExcelRequests(command, directAcctCd = custCd, creator = auth.userId)
    }

    @PostMapping("/revalidate")
    @Operation(summary = "revalidateRows", description = "수정된 엑셀 행 재검증 및 저장")
    suspend fun revalidateRows(
        @Valid @RequestBody command: ExcelReqInfoRevalidateCommand,
        @RequestHeader("X-Frgn-Acct-Yn", defaultValue = "false") @Parameter(hidden = true) frgnAcctYn: Boolean,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): ExcelReqInfoRevalidateResponse {
        return excelReqInfoUseCase.revalidateRows(command, auth.userId, frgnAcctYn)
    }
}
