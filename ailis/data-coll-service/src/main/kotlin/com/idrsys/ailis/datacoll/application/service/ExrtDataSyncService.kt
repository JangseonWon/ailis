package com.idrsys.ailis.datacoll.application.service

import com.idrsys.ailis.datacoll.application.required.external.ExrtPort
import com.idrsys.ailis.datacoll.application.required.external.SalesServicePort
import com.idrsys.ailis.datacoll.application.usecase.ExrtDataSyncUseCase
import com.idrsys.ailis.datacoll.domain.model.exrt.ExrtInfo
import com.idrsys.ailis.datacoll.domain.model.exrt.ExrtSaveCommand
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.flow.Flow
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * 환율 데이터 동기화 Service
 */
@Service
class ExrtDataSyncService(
    private val exrtPort: ExrtPort,
    private val salesServicePort: SalesServicePort
) : ExrtDataSyncUseCase {

    private val log = KotlinLogging.logger {}

    // 대상 통화 목록
    private val TARGET_CURRENCIES = setOf("USD", "JPY", "EUR")

    // ========================================
    // Reader: 환율 API 호출
    // ========================================

    override fun readExrtData(searchDate: String): Flow<ExrtInfo> {
        log.info { "환율 데이터 조회 시작: searchDate=$searchDate" }
        return exrtPort.fetchExrtData(searchDate)
    }

    // ========================================
    // Processor: 필터링 및 변환
    // ========================================

    override suspend fun processExrtData(rawExrtInfo: ExrtInfo, searchDate: String): ExrtSaveCommand? {
        // 1. curUnit에서 통화코드와 단위 크기 추출 (JPY(100) -> JPY, 100 / USD -> USD, 1)
        val currencyCode = rawExrtInfo.curUnit.split("(")[0]
        val unitSize = Regex("\\((\\d+)\\)")
            .find(rawExrtInfo.curUnit)
            ?.groupValues?.get(1)?.toBigDecimal() ?: BigDecimal.ONE

        // 2. result=1 (성공) 필터링
        if (rawExrtInfo.result != 1) {
            log.warn { "API 응답 실패: curUnit=${rawExrtInfo.curUnit}, result=${rawExrtInfo.result}" }
            return null  // skip
        }

        // 3. 대상 통화 필터링
        if (!TARGET_CURRENCIES.contains(currencyCode)) {
            log.debug { "대상 통화 아님: ${rawExrtInfo.curUnit} (정규화: $currencyCode)" }
            return null  // skip
        }

        // 4. dealBasR 파싱 (콤마 제거 → BigDecimal 변환 → 1단위 기준으로 정규화)
        return try {
            val stndExrt = rawExrtInfo.dealBasR
                .replace(",", "")
                .toBigDecimal()
                .divide(unitSize, 10, RoundingMode.HALF_UP)

            val stndDt = LocalDate.parse(searchDate, DateTimeFormatter.ofPattern("yyyyMMdd"))

            ExrtSaveCommand(
                stndDt = stndDt,
                crcyCd = "CRCY_$currencyCode",
                stndExrt = stndExrt
            )
        } catch (e: Exception) {
            log.error(e) {
                "환율 데이터 파싱 실패: curUnit=${rawExrtInfo.curUnit}, dealBasR=${rawExrtInfo.dealBasR}"
            }
            null  // skip
        }
    }

    // ========================================
    // Writer: sales-service API 호출
    // ========================================

    override suspend fun writeExrtData(chunk: List<ExrtSaveCommand>) {
        if (chunk.isEmpty()) {
            log.info { "저장할 환율 데이터 없음 (빈 청크)" }
            return
        }

        log.info { "환율 데이터 저장 시작: ${chunk.size}건" }
        salesServicePort.saveExrtBatch(chunk)
        log.info { "환율 데이터 저장 완료: ${chunk.size}건" }
    }
}
