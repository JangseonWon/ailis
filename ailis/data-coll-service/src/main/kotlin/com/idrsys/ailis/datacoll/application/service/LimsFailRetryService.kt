package com.idrsys.ailis.datacoll.application.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.datacoll.application.required.external.LimsPort
import com.idrsys.ailis.datacoll.application.required.external.ReqLimsServicePort
import com.idrsys.ailis.datacoll.application.required.external.SalesServicePort
import com.idrsys.ailis.datacoll.application.usecase.LimsFailRetryUseCase
import com.idrsys.ailis.datacoll.domain.model.lims.LimsApplyItem
import com.idrsys.ailis.datacoll.domain.model.lims.LimsApplyUpdateCommand
import com.idrsys.ailis.datacoll.domain.model.lims.LimsDraftItemInfo
import com.idrsys.ailis.datacoll.domain.model.lims.LimsFailLogSaveCommand
import com.idrsys.ailis.datacoll.domain.model.lims.LimsFailRetryItem
import com.idrsys.ailis.datacoll.domain.model.lims.LimsRequestCommand
import com.idrsys.ailis.datacoll.domain.model.lims.LimsRequestDto
import com.idrsys.ailis.datacoll.domain.model.lims.LimsResampleOrigin
import com.idrsys.ailis.datacoll.domain.model.lims.LimsRetryResult
import com.idrsys.ailis.datacoll.domain.model.lims.RequestInfoDto
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClientResponseException
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@Service
class LimsFailRetryService(
    private val reqLimsServicePort: ReqLimsServicePort,
    private val limsPort: LimsPort,
    private val salesServicePort: SalesServicePort,
    private val objectMapper: ObjectMapper
) : LimsFailRetryUseCase {

    private val log = KotlinLogging.logger {}
    private val dateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    override suspend fun retryLimsRequests(items: List<LimsFailRetryItem>): LimsRetryResult {
        if (items.isEmpty()) return LimsRetryResult(success = true, errorResponse = null, httpStatus = null)

        val tstItemIds = items.map { it.tstItemId }

        // 1. 최신 DB 데이터 조회
        val draftItems = reqLimsServicePort.getLimsDraftItemsByIds(tstItemIds)
        if (draftItems.isEmpty()) {
            log.warn { "재전송 대상 검사항목 조회 결과 없음: $tstItemIds" }
            return LimsRetryResult(success = false, errorResponse = "조회된 검사항목 없음", httpStatus = null)
        }

        // 2. LimsRequestCommand 빌드 (수기 재전송: 필수 필드 누락 무시)
        val commands = draftItems.map { item ->
            val dto = toDto(item, custNm = null)
            LimsRequestCommand(tstItemId = item.tstItemId, dto = dto, directAcctCd = item.directAcctCd)
        }

        // 3. customer_code / customer_name enrichment (거래처 구분에 따른 분기)
        val allCustCds = (commands.map { it.dto.customer_code } + commands.mapNotNull { it.directAcctCd }).distinct()
        val custDivInfoMap = try {
            salesServicePort.getCustDivInfoMap(allCustCds)
        } catch (e: Exception) {
            log.warn(e) { "sales-service custDivInfo 조회 실패, 빈 맵 사용" }
            emptyMap()
        }
        val enrichedCommands = commands.map { cmd ->
            val custCd = cmd.dto.customer_code // 원본 custCd
            val divInfo = custDivInfoMap[custCd]
            if (divInfo?.custDivCd == "CSDV_RA" && cmd.directAcctCd != null) {
                // 재수탁거래처: customer_code → directAcctCd, customer_code2 → custCd
                val directAcctInfo = custDivInfoMap[cmd.directAcctCd]
                cmd.copy(dto = cmd.dto.copy(
                    customer_code = cmd.directAcctCd,
                    customer_name = directAcctInfo?.custNm,
                    customer_code2 = custCd,
                    customer_name2 = divInfo.custNm
                ))
            } else {
                // 직거래처: customer_code → custCd (그대로)
                cmd.copy(dto = cmd.dto.copy(
                    customer_name = divInfo?.custNm
                ))
            }
        }

        val allIds = enrichedCommands.map { it.tstItemId }
        val allDtos = enrichedCommands.map { it.dto }

        // 4. LIMS 전송 (필수 필드 누락 여부와 무관하게 전체 전송)
        return try {
            log.info { "LIMS 재전송 payload:\n${objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(allDtos)}" }
            limsPort.sendRequests(allDtos)
            log.info { "LIMS 재전송 성공: ${allIds.size}건" }

            updateLimsApplyCdQuietly(allIds, "LACD_SEND")
            LimsRetryResult(success = true, errorResponse = null, httpStatus = null)
        } catch (e: Exception) {
            val errorBody = (e as? WebClientResponseException)?.responseBodyAsString
            val httpStatus = (e as? WebClientResponseException)?.statusCode?.value()
            log.error(e) { "LIMS 재전송 실패 [${httpStatus}]: $errorBody" }

            val failLogs = enrichedCommands.map { cmd ->
                LimsFailLogSaveCommand(
                    tstItemId = cmd.tstItemId,
                    tstReqDt = LocalDate.parse(cmd.dto.date_request),
                    tstReqNo = cmd.dto.sample % 10_000_000L,
                    tstCd = cmd.dto.service,
                    sendJson = objectMapper.writeValueAsString(cmd.dto),
                    errorResponse = errorBody,
                    httpStatus = httpStatus,
                    nullFields = null
                )
            }
            saveFailLogsQuietly(failLogs)
            updateLimsApplyCdQuietly(allIds, "LACD_FAIL")

            LimsRetryResult(success = false, errorResponse = errorBody, httpStatus = httpStatus)
        }
    }

    private fun toDto(item: LimsDraftItemInfo, custNm: String?): LimsRequestDto {
        val sampleNo = buildSampleNo(item.tstReqDt, item.tstReqNo)
        val barcode = buildBarcode(item.tstReqDt, item.tstReqNo, item.custCd, item.directAcctBar)
        val tat = item.limsTatDt?.let { ChronoUnit.DAYS.between(item.tstReqDt, it).toInt() }
        // 리샘플 판정과 원 의뢰번호는 한 값에서 파생한다. 빈 값 TA0093 행은 리샘플로 보지 않는다 (LimsResampleOrigin 참고)
        val resampleOrigin = LimsResampleOrigin.resolve(item.refItems)
        val requestInfo = item.refItems.map { RequestInfoDto(code = it.refCd, value = it.refCont, desc = null) }

        return LimsRequestDto(
            sample = sampleNo,
            service = item.tstCd,
            date_request = item.tstReqDt.format(dateFormatter),
            date_start = item.tstReqDt.format(dateFormatter),
            date_due = item.limsTatDt?.format(dateFormatter),
            date_sampling = item.spcmTakeDt?.format(dateFormatter),
            customer_code = item.custCd,
            customer_name = custNm?.ifBlank { null },
            birth = item.patBday?.format(dateFormatter),
            sample_type = item.spcmNm?.ifBlank { null },
            sex = mapGenderCd(item.patGenderCd),
            mrn = item.hospChartNo?.ifBlank { null },
            age = item.patAge,
            tat = tat,
            barcode = barcode,
            resample = resampleOrigin != null,
            service_name = item.tstNm?.ifBlank { null },
            patient_name = item.patNm?.ifBlank { null },
            customer_dept_name = item.mediSbjtNm?.ifBlank { null },
            ward = item.sikRoom?.ifBlank { null },
            physician = item.drNm?.ifBlank { null },
            remark = item.remark?.ifBlank { null },
            request_info = requestInfo,
            info = item.memo?.ifBlank { null },
            resample_origin = resampleOrigin
        )
    }

    private fun buildSampleNo(tstReqDt: LocalDate, tstReqNo: Long): Long {
        val datePart = tstReqDt.format(DateTimeFormatter.ofPattern("yyyyMMdd"))
        val noPart = tstReqNo.toString().padStart(7, '0')
        return "$datePart$noPart".toLong()
    }

    private fun buildBarcode(tstReqDt: LocalDate, tstReqNo: Long, custCd: String, directAcctBar: String?): String {
        val dayOfYear = (tstReqDt.dayOfYear - 1).toString().padStart(4, '0')
        val noPart = if (custCd == "G010000") {
            directAcctBar!!.takeLast(7)
        } else {
            tstReqNo.toString().padStart(7, '0')
        }
        return "$dayOfYear$noPart"
    }

    private fun mapGenderCd(patGenderCd: String?): String? = when (patGenderCd) {
        "GD_M" -> "M"
        "GD_FM" -> "F"
        else -> null
    }

    private suspend fun saveFailLogsQuietly(failLogs: List<LimsFailLogSaveCommand>) {
        try {
            reqLimsServicePort.saveLimsFailLogs(failLogs)
        } catch (e: Exception) {
            log.error(e) { "LIMS fail log 저장 실패: ${failLogs.size}건" }
        }
    }

    private suspend fun updateLimsApplyCdQuietly(tstItemIds: List<String>, applyCd: String) {
        try {
            reqLimsServicePort.bulkUpdateLimsApplyCd(
                LimsApplyUpdateCommand(tstItemIds.map { LimsApplyItem(it, applyCd) })
            )
        } catch (e: Exception) {
            log.error(e) { "$applyCd 업데이트 실패: ${tstItemIds.size}건" }
        }
    }
}
