package com.idrsys.ailis.exgateway.application.dto.inner

import java.time.LocalDate

data class ExternalRequestSearchParam(
    val requestDateFrom: LocalDate?,
    val requestDateTo: LocalDate?,
    val reportDateFrom: LocalDate?,
    val reportDateTo: LocalDate?,
    val requestSerial: String?,
    val sampleSerial: String?,
    val reported: Boolean?
)