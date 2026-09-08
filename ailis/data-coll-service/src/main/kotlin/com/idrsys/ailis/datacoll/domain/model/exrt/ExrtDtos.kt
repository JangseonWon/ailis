package com.idrsys.ailis.datacoll.domain.model.exrt

import java.math.BigDecimal
import java.time.LocalDate

/**
 * sales-service 환율 배치 등록 DTO
 *
 * API Endpoint: POST /api/inner/custs/exrt/batch
 * Request Body: List<ExrtSaveCommand>
 *
 * @property stndDt 기준일자 (yyyy-MM-dd)
 * @property crcyCd 통화코드 (USD, JPY, EUR)
 * @property stndExrt 기준 환율
 */
data class ExrtSaveCommand(
    val stndDt: LocalDate,
    val crcyCd: String,
    val stndExrt: BigDecimal
)
