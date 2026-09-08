package com.idrsys.ailis.exgateway.application.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.idrsys.ailis.exgateway.adapter.web.PartnerRequestController.Companion.REQUEST_MEDIA_TYPE_V1_JSON
import com.idrsys.ailis.exgateway.adapter.web.PartnerRequestController.Companion.REQUEST_MEDIA_TYPE_V2_JSON
import com.idrsys.ailis.exgateway.application.dto.inner.*
import com.idrsys.ailis.exgateway.application.dto.request.RequestCommandBySeverance
import com.idrsys.ailis.exgateway.application.dto.response.*
import com.idrsys.ailis.exgateway.application.required.external.BaseServicePort
import com.idrsys.ailis.exgateway.application.required.external.ReqServicePort
import com.idrsys.ailis.exgateway.application.required.external.SalesServicePort
import com.idrsys.ailis.exgateway.application.required.external.TstServicePort
import com.idrsys.ailis.exgateway.application.service.mapper.PartnerRequestMapper
import com.idrsys.ailis.exgateway.application.usecase.PartnerRequestUseCase
import com.idrsys.ailis.exgateway.domain.enums.AttachedFileType
import com.idrsys.ailis.exgateway.domain.enums.RequestStatusEnum
import com.idrsys.ailis.exgateway.infrastructure.security.ApiKeyAuthenticationFilter
import com.idrsys.ailis.exgateway.shared.exception.*
import com.idrsys.ailis.exgateway.shared.util.TstReqDtNoParser
import com.idrsys.web.exception.UserDefinedException
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.toList
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

private val logger = KotlinLogging.logger {}

@Service
class PartnerRequestService (
    private val baseServicePort: BaseServicePort,
    private val reqServicePort: ReqServicePort,
    private val salesServicePort: SalesServicePort,
    private val tstServicePort: TstServicePort,
    private val partnerRequestMapper: PartnerRequestMapper,
    private val objectMapper: ObjectMapper
) : PartnerRequestUseCase{

    override suspend fun createRequest(
        acceptHeader: String,
        clientInfo: ApiKeyAuthenticationFilter.ClientInfo,
        sampleSerial: String,
        requestSerial: String,
        rawBody: String
    ): RequestResponseBySeverance {
        return when {
            acceptHeader.contains(REQUEST_MEDIA_TYPE_V1_JSON) -> {
                val command = objectMapper.readValue<RequestCommandBySeverance>(rawBody)
                createRequestV1(clientInfo, sampleSerial, requestSerial, command, rawBody)
            }
            acceptHeader.contains(REQUEST_MEDIA_TYPE_V2_JSON) -> {
                val command = objectMapper.readValue<RequestCommandBySeverance>(rawBody)
                createRequestV2(clientInfo, sampleSerial, requestSerial, command, rawBody)
            }
            else -> throw UserDefinedException("지원하지 않는 요청 버전입니다.")
        }
    }

    private suspend fun createRequestV1(
        clientInfo: ApiKeyAuthenticationFilter.ClientInfo,
        sampleSerial: String,
        requestSerial: String,
        command: RequestCommandBySeverance,
        rawBody: String
    ): RequestResponseBySeverance {
        val serviceSerial = command.service
            ?: throw BadRequestException("서비스 코드(service)가 필요합니다.")
        val custDetail = findCustomer(clientInfo.organizationSerial)
        val salesCustInfo = findTestMapping(custDetail.custCd, serviceSerial)
            ?: throw NotFoundException("서비스 시리얼에 대한 매핑 정보를 찾을 수 없습니다.")
        val testAggregate = loadTestAggregate(salesCustInfo.tstCd!!)
        val requestCommand = buildExternalRequestCommand(
            custDetail, salesCustInfo, testAggregate, sampleSerial, command, RequestStatusEnum.COMPLETED.code
        ).copy(custTstCd = requestSerial)
        val innerExtensions = command.extensions?.let { partnerRequestMapper.toInnerExtensionsFromSeverance(it) }
        val result = upsertRequest(requestCommand, innerExtensions, rawBody, custDetail.custCd)
        return partnerRequestMapper.toResponse(result, testAggregate.tstCdDetail, testAggregate.refDetail, command)
    }

    private suspend fun createRequestV2(
        clientInfo: ApiKeyAuthenticationFilter.ClientInfo,
        sampleSerial: String,
        requestSerial: String,
        command: RequestCommandBySeverance,
        rawBody: String
    ): RequestResponseBySeverance {
        val custDetail = findCustomer(clientInfo.organizationSerial)
        val salesCustInfo = findTestMapping(custDetail.custCd, requestSerial)
            ?: throw NotFoundException("서비스 시리얼에 대한 매핑 정보를 찾을 수 없습니다.")
        val testAggregate = loadTestAggregate(salesCustInfo.tstCd!!)
        val requestCommand = buildExternalRequestCommand(
            custDetail, salesCustInfo, testAggregate, sampleSerial, command, RequestStatusEnum.COMPLETED.code
        )
        val innerExtensions = command.extensions?.let { partnerRequestMapper.toInnerExtensionsFromSeverance(it) }
        val result = upsertRequest(requestCommand, innerExtensions, rawBody, custDetail.custCd)
        return partnerRequestMapper.toResponse(result, testAggregate.tstCdDetail, testAggregate.refDetail, command)
    }

    override suspend fun searchRequests(custCd: String, param: ExternalRequestSearchParam): List<RequestSearchResponseBySeverance?> {
        val from = param.requestDateFrom ?: param.reportDateFrom
            ?: throw BadRequestException("조회 시작일은 필수입니다.")
        val to = param.requestDateTo ?: param.reportDateTo
            ?: throw BadRequestException("조회 종료일은 필수입니다.")

        if (from.isAfter(to)) throw BadRequestException("조회 시작일은 종료일보다 이전이어야 합니다.")

        val daysBetween = ChronoUnit.DAYS.between(from, to)
        if (daysBetween > 7) throw BadRequestException("조회 기간은 최대 7일을 초과할 수 없습니다.")

        val searchParam = InnerRequestSearchParam(
            requestDataFrom = from,
            requestDataTo = to,
            sample = param.sampleSerial?.let { SampleSearch(serial = it) },
            service = param.requestSerial?.let { ServiceSearch(serial = it) },
            custCd = custCd
        )

        val result = reqServicePort.searchRequests(searchParam)

        return result.map { cmd ->
            cmd?.let {
                RequestSearchResponseBySeverance(
                    id = it.id,
                    serial = it.service.serial,
                    sample = SampleInfoBySeverance(
                        serial = it.sample.serial,
                        patient = PatientInfoBySeverance(
                            serial = it.patient.serial,
                            sex = it.patient.sex?.fromGenderCode(),
                            name = it.patient.name,
                            birthYear = it.patient.birth?.year,
                            birthMonth = it.patient.birth?.monthValue,
                            birthDay = it.patient.birth?.dayOfMonth,
                            department = it.department,
                            ward = it.ward,
                            physician = it.physician
                        ),
                        type = it.sample.type?.serial,
                        age = it.sample.age,
                        sampling = it.sample.samplingOn,
                        id = it.sample.serial.toLongOrNull() ?: 0L
                    ),
                    extensions = it.extensions
                        ?.filter { ext -> ext.value != null }
                        ?.map { ext -> ExtensionInfoBySeverance(id = ext.code, value = ext.value!!) }
                        ?.takeIf { exts -> exts.isNotEmpty() },
                    requestAt = it.createAt,
                    reportAt = it.reportAt,
                    completeAt = it.completeAt,
                    pdf = if (it.completeAt != null) null else it.pdf
                )
            }
        }
    }

    override suspend fun deleteRequest(custCd: String, sampleSerial: String, requestSerial: String) {
        throw ResponseStatusException(HttpStatus.NOT_ACCEPTABLE, "진행 중 의뢰로 삭제가 불가능합니다.")
    }

    override suspend fun searchServices(custCd: String): List<PartnerServiceResponse> {
        val services = salesServicePort.searchServices(InnerServiceSearchParam(userId = custCd))
        return coroutineScope {
            services.map { service ->
                async {
                    val specimens = tstServicePort.findSpecimenByTstCd(service.code).toList()
                    val refItems = tstServicePort.findRefItemByTstCd(service.code)?.toList() ?: emptyList()
                    PartnerServiceResponse(
                        id = service.code,
                        serial = service.serial,
                        name = service.nameKr,
                        sampleTypes = specimens.map { spcm ->
                            PartnerSampleTypeResponse(
                                id = spcm.spcmCd,
                                serial = null,
                                name = spcm.spcmNm ?: spcm.spcmCd
                            )
                        },
                        extensions = refItems.takeIf { it.isNotEmpty() }?.map { ref ->
                            PartnerExtensionResponse(
                                id = ref.refCd,
                                description = ref.refNm,
                                required = ref.estlYn,
                                regex = null
                            )
                        }
                    )
                }
            }.awaitAll()
        }
    }

    override suspend fun downloadReport(custCd: String, sample: String, service: String, file: String): Pair<String, ByteArray> {
        val (tstReqDt, tstReqNo) = TstReqDtNoParser.parse(sample)

        val report = reqServicePort.getLimsReport(tstReqDt, tstReqNo, service)
            ?: throw NotFoundException("의뢰 결과를 찾을 수 없습니다.")

        if (report.deliveryYn) {
            throw AlreadyDownloadedException("이미 다운로드된 결과지입니다.")
        }

        val grupId = report.atchGrupId
            ?: throw NotFoundException("결과 파일 그룹이 존재하지 않습니다.")
        val fileInfo = baseServicePort.getFileByGroupIdAndType(grupId, AttachedFileType.LIMS_PDF)
            ?: throw NotFoundException("결과 PDF 파일을 찾을 수 없습니다.")

        return baseServicePort.downloadFile(fileInfo.attachedFileId)
    }

    private suspend fun findCustomer(custCd: String) =
        salesServicePort.getCustDetail(custCd)
            ?: throw NotFoundException("Customer not found for ID: $custCd")


    private suspend fun findTestMapping(custCd: String, labsServiceSerial: String) =
        salesServicePort.getTstCdByCustTstCd(custCd, labsServiceSerial)
            ?.takeIf { !it.tstCd.isNullOrBlank() && !it.custTstCd.isNullOrBlank() }

    private suspend fun loadTestAggregate(tstCd: String): TestAggregate {

        val tstCdDetail = tstServicePort.findTstItem(tstCd)
            ?: throw NotFoundException("Test item not found: $tstCd")

        val refDetail = tstServicePort.findRefItemByTstCd(tstCd)
            ?.toList()
            ?: throw NotFoundException("Test item not found: $tstCd")

        val spcmCd = tstServicePort.findSpecimenByTstCd(tstCd)
            .firstOrNull()
            ?.spcmCd
            ?: throw NotFoundException("Specimen not found for test: $tstCd")

        return TestAggregate(
            tstCdDetail = tstCdDetail,
            refDetail = refDetail,
            spcmCd = spcmCd
        )
    }

    private fun buildExternalRequestCommand(
        custDetail: CustResponse,
        salesCustInfo: SalesCustTstCdResponse,
        testAggregate: TestAggregate,
        labsSampleSerial: String,
        request: RequestCommandBySeverance,
        rgst: String,
    ): ExternalRequestCommand {
        val patBday = if (request.sample.patient.birthYear != null &&
            request.sample.patient.birthMonth != null &&
            request.sample.patient.birthDay != null
        ) {
            try {
                LocalDate.of(
                    request.sample.patient.birthYear,
                    request.sample.patient.birthMonth,
                    request.sample.patient.birthDay
                )
            } catch (e: Exception) {
                throw BadRequestException(
                    "유효하지 않은 생년월일입니다: ${request.sample.patient.birthYear}-${request.sample.patient.birthMonth}-${request.sample.patient.birthDay}"
                )
            }
        } else {
            null
        }

        return ExternalRequestCommand(
            apiReqStgId = null,
            directAcctCd = custDetail.directAcctCd,
            directAcctNm = custDetail.directAcctNm,
            custCd = custDetail.custCd,
            custNm = custDetail.custNm,
            bizrno = custDetail.bizrno,
            careInstNo = custDetail.careInstNo,
            tstReqDt = LocalDate.now(),
            tstReqNo = labsSampleSerial.toLongOrNull()
                ?: throw BadRequestException("샘플 시리얼은 숫자여야 합니다: $labsSampleSerial"),
            custTstReqNo = labsSampleSerial,
            custTstReqNoShort = null,
            patNm = request.sample.patient.name,
            hospChartNo = request.sample.patient.serial,
            mediSbjtNm = request.sample.patient.department,
            sikRoom = request.sample.patient.ward,
            drNm = request.sample.patient.physician,
            memo = null,
            patGenderCd = request.sample.patient.sex.toGenderCode(),
            patAge = request.sample.age,
            patBday = patBday,
            tstCd = salesCustInfo.tstCd!!,
            custTstCd = salesCustInfo.custTstCd!!,
            spcmCd = testAggregate.spcmCd,
            spcmTakeDt = request.sample.sampling,
            registDtime = null,
            createDtime = LocalDateTime.now(),
            rgstCd = rgst
        )
    }

    private suspend fun upsertRequest(
        command: ExternalRequestCommand,
        extensions: List<InnerRequestExtensions>?,
        rawBody: String,
        userId: String
    ): ExternalRequestCommand {
        val wrapper = SaveExternalRequestWrapper(
            requestCommand = command,
            rawRequest = objectMapper.readTree(rawBody),
            userId = userId,
            type = "other",
            extensions = extensions
        )
        return try {
            reqServicePort.createRequest(wrapper) ?: throw InternalServerException("Failed to create request")
        } catch (e: ExternalServiceException) {
            if (e.status == HttpStatus.CONFLICT) {
                reqServicePort.updateRequest(wrapper) ?: throw InternalServerException("Failed to update request")
            } else {
                throw e
            }
        }
    }

    private fun String.toGenderCode(): String =
        when (this) {
            "M" -> "GD_M"
            "F" -> "GD_FM"
            else -> this
        }

    private fun String.fromGenderCode(): String =
        when (this) {
            "GD_M" -> "M"
            "GD_FM" -> "F"
            else -> this
        }
}
