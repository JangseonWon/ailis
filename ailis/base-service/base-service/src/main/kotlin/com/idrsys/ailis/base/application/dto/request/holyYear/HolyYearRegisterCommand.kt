package com.idrsys.ailis.base.application.dto.request.holyYear

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.LocalDate

data class HolyYearRegisterCommand(
    @field:NotBlank
    val holyNm: String,
    @field:NotNull
    val holyDt: LocalDate,
    @field:NotBlank
    val applyYear: String,
    val useYn: Boolean = true
)
