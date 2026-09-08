package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.patient.PatientBatchLookupKey
import com.idrsys.ailis.req.application.dto.request.patient.PatientDocumentSearchParam
import com.idrsys.ailis.req.application.dto.request.patient.PatientFileGroupUpdateCommand
import com.idrsys.ailis.req.application.dto.request.patient.PatientSearchParam
import com.idrsys.ailis.req.application.dto.request.patient.PatientUpdateCommand
import com.idrsys.ailis.req.application.dto.response.PatientBatchLookupResult
import com.idrsys.ailis.req.application.dto.response.PatientDetailResponse
import com.idrsys.ailis.req.application.dto.response.PatientDocumentStatusResponse
import com.idrsys.ailis.req.application.dto.response.PatientFileGroupUpdateResponse
import com.idrsys.ailis.req.application.dto.response.PatientListResponse
import com.idrsys.ailis.req.application.usecase.PatientUseCase
import com.idrsys.ailis.req.shared.vo.AuthenticationAdmin
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/rbs/patients")
@Tag(name = "PatientController", description = "수진자 Controller")
class PatientController(
    private val patientUseCase: PatientUseCase
) {
    @GetMapping
    @Operation(summary = "getPatientPage", description = "접수 검사의뢰 수진자 페이징 목록")
    suspend fun getPatientPage(
        @ParameterObject @Parameter(hidden = true) searchParam: PatientSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): Page<PatientListResponse> {
        return patientUseCase.getPatientPage(searchParam, pageable, auth)
    }

    // 미사용
    @GetMapping("/list")
    @Operation(summary = "getPatientList", description = "접수 검사의뢰 수진자 전체 목록")
    suspend fun getPatientList(
        @ParameterObject @Parameter(hidden = true) searchParam: PatientSearchParam,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): List<PatientListResponse> {
        return patientUseCase.getPatientList(searchParam, auth)
    }

    @GetMapping("/{patientId}")
    @Operation(summary = "getPatientDetail", description = "수진자 상세 조회")
    suspend fun getPatientDetail(
        @PathVariable patientId: String
    ): PatientDetailResponse {
        return patientUseCase.getPatientDetail(patientId)
    }

    @PutMapping("/{patientId}")
    @Operation(summary = "updatePatient", description = "수진자 정보 수정")
    suspend fun updatePatient(
        @PathVariable patientId: String,
        @RequestBody command: PatientUpdateCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): String {
        return patientUseCase.updatePatient(patientId, command, auth.adminId)
    }

    // 미사용
    @PatchMapping("/file-group/{patientId}")
    @Operation(summary = "updatePatientFileGroup", description = "수진자 파일그룹 업데이트")
    suspend fun updatePatientFileGroup(
        @PathVariable patientId: String,
        @RequestBody command: PatientFileGroupUpdateCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): PatientFileGroupUpdateResponse {
        val updatedPatientId = patientUseCase.updatePatientFileGroup(patientId, command.fileGroupId, auth.adminId, command.reqRegYn, command.agmtRegYn)
        return PatientFileGroupUpdateResponse(updatedPatientId)
    }

    @PostMapping("/batch-lookup")
    @Operation(summary = "batchLookupPatients", description = "일괄 업로드용 수진자 조회")
    suspend fun batchLookupPatients(
        @RequestBody keys: List<PatientBatchLookupKey>
    ): List<PatientBatchLookupResult> {
        return patientUseCase.batchLookupPatients(keys)
    }

    @GetMapping("/document-status")
    @Operation(summary = "getPatientDocumentStatusPage", description = "수진자 동의서/의뢰서 목록 조회")
    suspend fun getPatientDocumentStatusPage(
        @ParameterObject @Parameter(hidden = true) searchParam: PatientDocumentSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): Page<PatientDocumentStatusResponse> {
        return patientUseCase.getPatientDocumentStatusPage(searchParam, pageable, auth)
    }
}