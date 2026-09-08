package com.idrsys.ailis.exgateway.application.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.exgateway.application.dto.inner.*
import com.idrsys.ailis.exgateway.application.dto.request.RequestCommand
import com.idrsys.ailis.exgateway.application.dto.response.RequestResponse
import com.idrsys.ailis.exgateway.application.required.external.ReqServicePort
import com.idrsys.ailis.exgateway.application.required.external.SalesServicePort
import com.idrsys.ailis.exgateway.application.required.external.TstServicePort
import com.idrsys.ailis.exgateway.application.service.mapper.RequestRefMapper
import com.idrsys.ailis.exgateway.application.service.mapper.RequestResponseMapper
import com.idrsys.ailis.exgateway.application.usecase.RequestUseCase
import com.idrsys.ailis.exgateway.domain.enums.RequestStatusEnum
import com.idrsys.ailis.exgateway.infrastructure.security.ApiKeyAuthenticationFilter
import com.idrsys.ailis.exgateway.shared.exception.BadRequestException
import com.idrsys.ailis.exgateway.shared.exception.InternalServerException
import com.idrsys.ailis.exgateway.shared.exception.NotFoundException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.toList
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

private val logger = io.github.oshai.kotlinlogging.KotlinLogging.logger {}

@Service
class RequestService(
    private val reqServicePort: ReqServicePort,
    private val salesServicePort: SalesServicePort,
    private val tstServicePort: TstServicePort,
    private val requestResponseMapper: RequestResponseMapper,
    private val requestRefMapper: RequestRefMapper,
    private val objectMapper: ObjectMapper
) : RequestUseCase {

    override suspend fun createRequest(
        clientInfo: ApiKeyAuthenticationFilter.ClientInfo,
        labsServiceSerial: String,
        labsSampleSerial: String,
        request: RequestCommand,
        rawBody: String
    ): RequestResponse {
        val custCd = "L0${request.organization.serial}"
        // 고객 조회
        val custDetail = findCustomer(custCd)

        // 고객 검사 코드 매핑 조회
        val salesCustInfo = findTestMapping(clientInfo.organizationSerial, labsServiceSerial)

        val tstCd = salesCustInfo.tstCd
            ?: throw NotFoundException("존재 하지 않는 검사 식별자 입니다.")

        val existingRequest = reqServicePort.getRequest(custCd, tstCd, labsSampleSerial)
        if (existingRequest != null) {
            logger.info { "중복 의뢰 PUT 요청 — 기존 데이터 반환: $labsServiceSerial/$labsSampleSerial" }
            val organization = enrichOrganization(custCd)
            val testAggregate = loadTestAggregate(tstCd)
            return requestResponseMapper.toDetailResponse(
                existingRequest,
                testAggregate.tstCdDetail,
                testAggregate.refDetail,
                organization
            ).let { response ->
                response.copy(
                    service = response.service.copy(
                        code = salesCustInfo.tstCd,
                        serial = salesCustInfo.custTstCd ?: response.service.serial
                    )
                )
            }
        }

        // 검사 관련 정보 조회
        val testAggregate = loadTestAggregate(tstCd)

        // 확장 코드 검증
        validateExtensions(request.extensions, testAggregate.refDetail)

        // 영업소 관련 정보 조회
        val organization = enrichOrganization(custCd)

        val requestCommand = buildExternalRequestCommand(
            custDetail,
            salesCustInfo,
            testAggregate,
            labsSampleSerial,
            request,
            RequestStatusEnum.COMPLETED.code
        )

        val innerExtensions = buildList {
            addAll(requestRefMapper.toInnerExtensions(request.extensions) ?: emptyList())
            val prevSampleSerial = request.sample.retest?.prevSampleSerial
            if (!prevSampleSerial.isNullOrBlank()) {
                add(InnerRequestExtensions(refCd = "TA0095", refCont = prevSampleSerial))
            }
        }.ifEmpty { null }
        val directAcctCd = custDetail.directAcctCd
            ?: throw BadRequestException("고객의 직접거래처코드가 없습니다.")
        val result = saveRequest(requestCommand, innerExtensions, rawBody, directAcctCd)

        return requestResponseMapper.toResponse(
            result,
            testAggregate.tstCdDetail,
            testAggregate.refDetail,
            organization,
            request
        )
    }

    override suspend fun updateRequest(
        custCd: String,
        labsServiceSerial: String,
        labsSampleSerial: String,
        request: RequestCommand,
        rawBody: String
    ): RequestResponse {
        val custDetail = findCustomer(custCd)

        val salesCustInfo = findTestMapping(custCd, labsServiceSerial)
        val tstCd = salesCustInfo.tstCd
            ?: throw NotFoundException("존재 하지 않는 검사 식별자 입니다.")

        val existing = reqServicePort.getExternalRequest(custCd, labsServiceSerial, labsSampleSerial, tstCd)
            ?: throw NotFoundException("의뢰가 존재하지 않습니다: $labsServiceSerial/$labsSampleSerial")

        val mergedRaw = mergeRawRequest(existing.rawRequest, rawBody)

        val testAggregate = loadTestAggregate(tstCd)

        // 확장 코드 검증
        validateExtensions(request.extensions, testAggregate.refDetail)

        val requestCommand = buildExternalRequestCommand(
            custDetail,
            salesCustInfo,
            testAggregate,
            labsSampleSerial,
            request,
            RequestStatusEnum.COMPLETED.code
        )

        val innerExtensions = requestRefMapper.toInnerExtensions(request.extensions)

        val result = reqServicePort.updateRequest(
            SaveExternalRequestWrapper(
                requestCommand = requestCommand,
                rawRequest = mergedRaw,
                userId = custCd,
                type = "labs",
                extensions = innerExtensions
            )
        ) ?: throw InternalServerException("Failed to update request")

        val organization = enrichOrganization("L0${request.organization.serial}")

        return requestResponseMapper.toResponse(
            result,
            testAggregate.tstCdDetail,
            testAggregate.refDetail,
            organization,
            request
        )
    }

    private fun mergeRawRequest(existingRaw: Any?, newRawBody: String): com.fasterxml.jackson.databind.JsonNode {
        val newNode = objectMapper.readTree(newRawBody)
        if (existingRaw == null) return newNode

        val existingNode = objectMapper.valueToTree<com.fasterxml.jackson.databind.JsonNode>(existingRaw)
        
        if (existingNode.isObject && newNode.isObject) {
            val mergedNode = existingNode.deepCopy<com.fasterxml.jackson.databind.node.ObjectNode>()
            newNode.properties().forEach { (key, value) ->
                mergedNode.set<com.fasterxml.jackson.databind.JsonNode>(key, value)
            }
            return mergedNode
        }
        return newNode
    }

    override suspend fun getRequest(
        clientInfo: ApiKeyAuthenticationFilter.ClientInfo,
        labsServiceSerial: String,
        labsSampleSerial: String
    ): RequestResponse {
        // 고객 검사 코드 매핑 조회
        val salesCustInfo = findTestMapping(clientInfo.organizationSerial, labsServiceSerial)

        // 검사 관련 정보 조회
        val testAggregate = loadTestAggregate(salesCustInfo.tstCd!!)

        val result = reqServicePort.getRequest(clientInfo.organizationSerial, salesCustInfo.tstCd, labsSampleSerial)
            ?: throw NotFoundException("의뢰가 존재하지 않습니다: $labsServiceSerial/$labsSampleSerial")

        // 기관 조회
        val organization = enrichOrganization(result.organization.serial)

        return requestResponseMapper.toDetailResponse(
            result,
            testAggregate.tstCdDetail,
            testAggregate.refDetail,
            organization
        ).let { response ->
            response.copy(
                service = response.service.copy(
                    code = salesCustInfo.tstCd,
                    serial = salesCustInfo.custTstCd ?: response.service.serial
                )
            )
        }
    }

    override suspend fun searchRequests(param: InnerRequestSearchParam): List<RequestResponse?> {
        val daysBetween = ChronoUnit.DAYS.between(param.requestDataFrom, param.requestDataTo)

        if (daysBetween < 0) {
            throw BadRequestException("조회 시작일은 종료일보다 이전이어야 합니다.")
        }

        if (daysBetween > 14) {
            throw BadRequestException("조회 기간은 최대 2주일(14일)을 초과할 수 없습니다.")
        }

        val result = reqServicePort.searchRequests(param)

        val responses = result.map { it?.let { requestResponseMapper.toListResponse(it) } }

        // tst_cd → cust_tst_cd 매핑 조회
        val serviceMappings = salesServicePort.searchServices(
            InnerServiceSearchParam(userId = param.custCd!!)
        ).associate { it.code to it.serial }

        // 추출된 모든 확장 코드 수집
        val allExtensionCodes = responses.flatMap { resp ->
            resp?.extensions?.map { it.code } ?: emptyList()
        }.distinct()

        // 확장 코드 정보 일괄 조회
        val refItems = if (allExtensionCodes.isNotEmpty()) {
            tstServicePort.findRefItemByRefItemCode(allExtensionCodes)
                ?.associateBy { it.refCd } ?: emptyMap()
        } else {
            emptyMap()
        }

        // 모든 조직 시리얼 수집 및 정보 조회 (병렬 처리)
        val allOrgSerials = responses.mapNotNull { it?.organization?.serial }.distinct()
        val organizations = coroutineScope {
            allOrgSerials.map { serial ->
                async {
                    try {
                        serial to enrichOrganization(serial)
                    } catch (e: Exception) {
                        logger.warn(e) { "기관 조회 실패: $serial" }
                        null
                    }
                }
            }.awaitAll().filterNotNull().toMap()
        }

        return responses.map { resp ->
            val orgInfo = organizations[resp?.organization?.serial]
            resp?.copy(
                organization = orgInfo?.let {
                    resp.organization.copy(
                        name = it.name,
                        registrationNumber = it.registrationNumber,
                        nursingNumber = it.nursingNumber,
                        branchCode = it.branchCode,
                        branchName = it.branchName,
                        createAt = it.createAt
                    )
                } ?: resp.organization,
                service = resp.service.copy(
                    serial = serviceMappings[resp.service.code] ?: resp.service.serial
                ),
                extensions = resp.extensions?.map { ext ->
                    val refItem = refItems[ext.code]
                    ext.copy(
                        nameKr = refItem?.refNm ?: ext.nameKr,
                        nameEn = refItem?.refEngNm ?: ext.nameEn
                    )
                }
            )
        }
    }

    override suspend fun deleteRequest(custCd: String, labsServiceSerial: String, labsSampleSerial: String) {
        // 의뢰 취소 비활성 — Labs 취소 요청을 수신하되, 실제 취소 처리하지 않음 (ALIS 동일 정책)
        // API 접근 로그는 ExtApiAccessLogFilter에서 자동 기록됨
        logger.info { "의뢰 취소 요청 수신 (비활성): custCd=$custCd, labsServiceSerial=$labsServiceSerial, labsSampleSerial=$labsSampleSerial" }
        // reqServicePort.deleteRequest(custCd, labsServiceSerial, labsSampleSerial)
    }

    private suspend fun findCustomer(custCd: String) =
        salesServicePort.getCustDetail(custCd)
            ?: throw NotFoundException("고객 정보를 찾을 수 없습니다.")


    private suspend fun findTestMapping(custCd: String, labsServiceSerial: String) =
        salesServicePort.getTstCdByCustTstCd(custCd, labsServiceSerial)
            ?.takeIf { !it.tstCd.isNullOrBlank() && !it.custTstCd.isNullOrBlank() }
            ?: throw NotFoundException("서비스 시리얼에 대한 매핑 정보를 찾을 수 없습니다.")

    private suspend fun loadTestAggregate(tstCd: String): TestAggregate {

        val tstCdDetail = tstServicePort.findTstItem(tstCd)
            ?: throw NotFoundException("검사 항목을 찾을 수 없습니다.")

        val refDetail = tstServicePort.findRefItemByTstCd(tstCd)
            ?.toList()
            ?: throw NotFoundException("검사 항목의 참조 정보를 찾을 수 없습니다.")

        val spcmCd = tstServicePort.findSpecimenByTstCd(tstCd)
            .firstOrNull()
            ?.spcmCd
            ?: throw NotFoundException("검사에 해당하는 검체를 찾을 수 없습니다.")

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
        request: RequestCommand,
        rgst: String,
    ): ExternalRequestCommand {
        if (labsSampleSerial.length < 9) {
            throw BadRequestException("의뢰 번호 형식이 올바르지 않습니다: $labsSampleSerial (최소 9자 필요)")
        }
        val tstReqDt = try {
            LocalDate.parse(labsSampleSerial.substring(0, 8), DateTimeFormatter.ofPattern("yyyyMMdd"))
        } catch (e: Exception) {
            throw BadRequestException("의뢰 번호의 날짜 형식이 올바르지 않습니다: ${labsSampleSerial.substring(0, 8)}")
        }
        val tstReqNo = labsSampleSerial.substring(8).toLongOrNull()
            ?: throw BadRequestException("의뢰 번호의 일련번호가 숫자가 아닙니다: ${labsSampleSerial.substring(8)}")

        return ExternalRequestCommand(
            apiReqStgId = null,
            directAcctCd = custDetail.directAcctCd,
            directAcctNm = custDetail.directAcctNm,
            custCd = custDetail.custCd,
            custNm = custDetail.custNm,
            bizrno = custDetail.bizrno,
            careInstNo = custDetail.careInstNo,
            tstReqDt = tstReqDt,
            tstReqNo = tstReqNo,
            custTstReqNo = labsSampleSerial,
            custTstReqNoShort = null,
            patNm = request.patient.name,
            hospChartNo = request.patient.serial,
            mediSbjtNm = request.department,
            sikRoom = request.ward,
            drNm = request.physician,
            memo = request.memo,
            patGenderCd = request.patient.sex?.toGenderCode(),
            patAge = request.patient.age,
            patBday = request.patient.birth,
            tstCd = salesCustInfo.tstCd!!,
            custTstCd = salesCustInfo.custTstCd!!,
            spcmCd = testAggregate.spcmCd,
            spcmTakeDt = request.sample.samplingOn,
            registDtime = null,
            createDtime = LocalDateTime.now(),
            rgstCd = rgst,
            rawRequest = null,
            genomePrice = request.genomePrice,
            labsPrice = request.labsPrice
        )
    }

    private suspend fun saveRequest(
        command: ExternalRequestCommand,
        extensions: List<InnerRequestExtensions>?,
        rawBody: String,
        userId: String
    ) =
        reqServicePort.createRequest(
            SaveExternalRequestWrapper(
                requestCommand = command,
                rawRequest = objectMapper.readTree(rawBody),
                userId = userId,
                type = "labs",
                extensions = extensions
            )
        ) ?: throw InternalServerException("Failed to create request")



    private suspend fun enrichOrganization(serial: String) =
        salesServicePort.getOrganization(serial)

    private fun String.toGenderCode(): String =
        when (this) {
            "M" -> "GD_M"
            "F" -> "GD_FM"
            else -> this
        }

    private fun validateExtensions(
        extensions: List<com.idrsys.ailis.exgateway.application.dto.request.ExtensionValue>?,
        refDetail: List<TestItemRefResponse>
    ) {
        if (extensions.isNullOrEmpty()) return

        val validCodes = refDetail.map { it.refCd }.toSet()
        extensions.forEach { ext ->
            if (ext.code !in validCodes) {
                throw BadRequestException("존재하지 않는 확장 코드 입니다: ${ext.code}")
            }
        }
    }
}
