package com.idrsys.ailis.req.application.required.external

import com.idrsys.ailis.req.application.dto.query.LabsApiItem

interface LabsExternalApiPort {
    suspend fun fetchRequestData(startDt: String, endDt: String): List<LabsApiItem>
}
