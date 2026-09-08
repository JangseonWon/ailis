package com.idrsys.ailis.base.application.dto.request.holyYear

import jakarta.validation.constraints.NotBlank

data class HolyYearImportCommand(
    @field:NotBlank
    val applyYear: String
)
