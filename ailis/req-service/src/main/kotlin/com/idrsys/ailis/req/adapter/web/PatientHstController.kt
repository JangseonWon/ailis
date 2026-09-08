package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.patient.PatientHstSearchParam
import com.idrsys.ailis.req.application.dto.response.PatientHstListResponse
import com.idrsys.ailis.req.application.usecase.PatientUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/rbs/patient-histories")
@Tag(name = "PatientHstController", description = "수진자 히스토리 Controller")
class PatientHstController(
    private val patientUseCase: PatientUseCase
) {
    @GetMapping
    @Operation(summary = "getPatientHstPage", description = "수진자 히스토리 목록")
    suspend fun getPatientHstPage(
        @ParameterObject @Parameter(hidden = true) searchParam: PatientHstSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<PatientHstListResponse> {
        return patientUseCase.getPatientHstPage(searchParam, pageable)
    }
}