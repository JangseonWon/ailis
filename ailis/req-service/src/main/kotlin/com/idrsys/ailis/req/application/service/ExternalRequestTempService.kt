package com.idrsys.ailis.req.application.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.req.application.dto.payload.Extensions
import com.idrsys.ailis.req.application.dto.payload.SaveExternalRequestWrapper
import com.idrsys.ailis.req.application.dto.payload.SaveRequestByExternalRequestId
import com.idrsys.ailis.req.application.dto.query.ExternalRequestListInfo
import com.idrsys.ailis.req.application.dto.query.TstItemWithPatientInfo
import com.idrsys.ailis.req.application.dto.request.linkInfo.ApiRequestSearchParam
import com.idrsys.ailis.req.application.dto.request.linkInfo.ExternalRequestSearchParam
import com.idrsys.ailis.req.application.dto.request.tstRequest.RefItemSaveCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.SpcmSaveCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.TstItemSaveCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.TstRequestSaveCommand
import com.idrsys.ailis.req.application.dto.query.TstReportInfo
import com.idrsys.ailis.req.application.dto.response.*
import com.idrsys.ailis.req.application.dto.response.ExternalRequestExcelResponse
import com.idrsys.ailis.req.application.required.external.BaseServicePort
import com.idrsys.ailis.req.application.required.external.SalesServicePort
import com.idrsys.ailis.req.application.required.external.TstServicePort
import com.idrsys.ailis.req.application.required.repository.externalRequest.ExternalRequestCustomRepository
import com.idrsys.ailis.req.application.required.repository.reqNoMst.ReqNoMstRepository
import com.idrsys.ailis.req.application.required.repository.externalRequest.ExternalRequestHstRepository
import com.idrsys.ailis.req.application.required.repository.externalRequest.ExternalRequestRefCustomRepository
import com.idrsys.ailis.req.application.required.repository.externalRequest.ExternalRequestRepository
import com.idrsys.ailis.req.application.required.repository.refItem.RefItemCustomRepository
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemCustomRepository
import com.idrsys.ailis.req.application.required.repository.tstReport.TstReportInnerRepository
import com.idrsys.ailis.req.application.usecase.ExternalRequestTempUseCase
import com.idrsys.ailis.req.application.usecase.TstRequestUseCase
import com.idrsys.ailis.req.domain.model.ExternalRequestInfo
import com.idrsys.ailis.req.domain.model.ExternalRequestInfoHst
import com.idrsys.ailis.req.shared.mapper.ExternalRequestInfoMapper
import com.idrsys.web.exception.UserDefinedException
import io.r2dbc.postgresql.codec.Json
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Period
import java.time.format.DateTimeFormatter

@Service
class ExternalRequestTempService(
    private val externalRequestRepository: ExternalRequestRepository,
    private val externalRequestHstRepository: ExternalRequestHstRepository,
    private val externalRequestCustomRepository: ExternalRequestCustomRepository,
    private val externalRequestRefCustomRepository: ExternalRequestRefCustomRepository,
    private val tstItemCustomRepository: TstItemCustomRepository,
    private val refItemCustomRepository: RefItemCustomRepository,
    private val tstReportInnerRepository: TstReportInnerRepository,
    private val salesServiceClient: SalesServicePort,
    private val baseServicePort: BaseServicePort,
    private val reqNoMstRepository: ReqNoMstRepository,
    private val tstServiceClient: TstServicePort,
    private val externalRequestInfoMapper: ExternalRequestInfoMapper,
    private val tstRequestUseCase: TstRequestUseCase,
    private val om: ObjectMapper
) : ExternalRequestTempUseCase {
    override suspend fun getExternalRequestPage(searchParam: ExternalRequestSearchParam, pageable: Pageable): Page<ExternalRequestResponse> {
        val total = externalRequestCustomRepository.countExternalRequestInfos(searchParam)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)

        val externalRequestInfos = externalRequestCustomRepository.findExternalRequestInfos(searchParam, pageable)
        val enrichedWithCustomer = enrichRequestWithCustomerInfo(externalRequestInfos)
        val enrichedWithTestItem = enrichRequestWithTestItemInfo(enrichedWithCustomer)
        val enrichedWithCodeNames = enrichRequestWithCodeNames(enrichedWithTestItem)

        return PageImpl(
            enrichedWithCodeNames.map(externalRequestInfoMapper::toListResponse),
            pageable,
            total
        )
    }

    override suspend fun getExternalRequestExcelList(searchParam: ExternalRequestSearchParam): List<ExternalRequestExcelResponse> {
        val externalRequestInfos = externalRequestCustomRepository.findExternalRequestInfosAll(searchParam)
        val enrichedWithCustomer = enrichRequestWithCustomerInfo(externalRequestInfos)
        val enrichedWithTestItem = enrichRequestWithTestItemInfo(enrichedWithCustomer)
        val enrichedWithCodeNames = enrichRequestWithCodeNames(enrichedWithTestItem)

        return enrichedWithCodeNames.map { info ->
            ExternalRequestExcelResponse(
                directAcctCd = info.directAcctCd,
                directAcctNm = info.directAcctNm,
                custNm = info.custNm,
                tstCd = info.tstCd,
                custTstCd = info.custTstCd,
                tstReqDt = info.tstReqDt,
                rgstNm = info.rgstNm,
                tstReqNo = info.tstReqNo,
                spcmCd = info.spcmCd,
                spcmNm = info.spcmNm,
                patNm = info.patNm,
                hospChartNo = info.hospChartNo,
                patAge = info.patAge,
                patGenderNm = info.patGenderNm,
                mediSbjtNm = info.mediSbjtNm,
                drNm = info.drNm,
                sikRoom = info.sikRoom,
                registDtime = info.registDtime,
                createDtime = info.createDtime,
            )
        }
    }

    @Transactional
    override suspend fun saveExternalRequest(externalRequest: SaveExternalRequestWrapper): ExternalRequestResponse {
        val existing = externalRequestCustomRepository.findExternalRequestDetail(
            externalRequest.requestCommand.custCd,
            externalRequest.requestCommand.custTstCd,
            externalRequest.requestCommand.custTstReqNo
        )
        if (existing != null) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "중복된 의뢰가 있습니다.")
        }

        val custInfo = salesServiceClient.getCustList(custCds = listOf(externalRequest.requestCommand.custCd))
            ?.firstOrNull()
            ?: throw UserDefinedException("CUST_NOT_FOUND", "고객(${externalRequest.requestCommand.custCd})을 찾을 수 없습니다.")
        val bzoffiCd = custInfo.bzoffiCd
            ?: throw UserDefinedException("BZOFFI_CD_NOT_FOUND", "고객(${externalRequest.requestCommand.custCd})의 영업소코드를 찾을 수 없습니다.")
        val dept = baseServicePort.findDepartmentById(bzoffiCd)
            ?: throw UserDefinedException("DEPT_NOT_FOUND", "부서($bzoffiCd)를 찾을 수 없습니다.")
        val branchBcd = dept.branchBcd
            ?: throw UserDefinedException("BRANCH_BCD_NOT_FOUND", "부서($bzoffiCd)의 영업소 3자리 코드를 찾을 수 없습니다.")

        val ctSyncEnabled = baseServicePort.isCtSyncEnabled("LabRegInfo", "MED_FOUND")

        val resolvedCommand = if (externalRequest.type == "other") {
            // 같은 거래처(custCd) + 같은 검체(custTstReqNo) 기존 row 조회 → tst_req_no 재사용
            // (다른 검사코드로 추가 의뢰가 오는 경우 동일 의뢰번호 묶음으로 처리)
            val existingSample = externalRequestCustomRepository.findLatestByCustCdAndCustTstReqNo(
                externalRequest.requestCommand.custCd,
                externalRequest.requestCommand.custTstReqNo
            )
            val (tstReqDt, tstReqNo) = if (existingSample != null) {
                existingSample.tstReqDt to existingSample.tstReqNo
            } else if (ctSyncEnabled) {
                // CT MIG 진행 중: 채번 스킵, CT MIG가 rbs_patient 반영 시 ASIS 채번으로 업데이트
                LocalDate.now() to 0L
            } else {
                val dt = LocalDate.now()
                dt to reqNoMstRepository.getNextTstReqNo(dt, branchBcd)
            }
            externalRequest.requestCommand.copy(
                tstReqDt = tstReqDt,
                tstReqNo = tstReqNo
            )
        } else {
            if (ctSyncEnabled) {
                externalRequest.requestCommand.copy(tstReqNo = 0)
            } else {
                val tstReqDt = externalRequest.requestCommand.tstReqDt
                val tstReqNo = reqNoMstRepository.getNextTstReqNo(tstReqDt, "171")
                externalRequest.requestCommand.copy(tstReqNo = tstReqNo)
            }
        }

        val jsonString = om.writeValueAsString(externalRequest.rawRequest)
        val rawBodyString = Json.of(jsonString)

        val entityToSave = ExternalRequestInfo.create(
            resolvedCommand,
            rawBodyString,
            externalRequest.userId
        ).apply { setNew() }

        val savedEntity = externalRequestRepository.save(entityToSave)

        val entityHst = ExternalRequestInfoHst.create(
            resolvedCommand.copy(apiReqStgId = savedEntity.apiReqStgId),
            rawBodyString
        )

        externalRequestHstRepository.save(entityHst)

        val extensions = externalRequest.extensions.orEmpty()
        validateExtensionRefCds(extensions)
        externalRequestRefCustomRepository.saveExtensions(
            custCd = savedEntity.custCd,
            custTstReqNo = savedEntity.custTstReqNo,
            extensions = extensions
        )

        return externalRequestInfoMapper.toInfoResponse(savedEntity)
    }

    @Transactional
    override suspend fun saveAndRegisterExternalRequest(externalRequest: SaveExternalRequestWrapper): ExternalRequestResponse {
        val savedTemp = saveExternalRequest(externalRequest)

        // CT MIG 진행 중: stg만 저장, rbs_patient/rbs_tst_item/rbs_spcm 등록 스킵
        val ctSyncEnabled = baseServicePort.isCtSyncEnabled("LabRegInfo", "MED_FOUND")
        if (ctSyncEnabled) {
            return savedTemp
        }

        val registerResult = saveRequestByExternalRequest(
            SaveRequestByExternalRequestId(apiRequestIds = listOf(savedTemp.apiReqStgId)),
            externalRequest.userId
        )

        return registerResult.first()
    }

    @Transactional
    override suspend fun saveRequestByExternalRequest(stgIds: SaveRequestByExternalRequestId, adminId: String): List<ExternalRequestResponse> {
        val stgEntities = externalRequestCustomRepository.findExternalRequestByIds(stgIds.apiRequestIds)
        if (stgEntities.isEmpty()) {
            throw ResponseStatusException(HttpStatus.NOT_FOUND, "등록할 데이터를 찾을 수 없습니다.")
        }

        val results = mutableListOf<ExternalRequestResponse>()

        for (stgEntity in stgEntities) {
            val extensions = externalRequestRefCustomRepository.findExtensions(stgEntity.custCd, stgEntity.custTstReqNo)

            val rawJson = stgEntity.rawReqBody?.let {
                if (it is String) om.readTree(it)
                else om.valueToTree(it)
            }

            val saveCommand = TstRequestSaveCommand(
                custCd = stgEntity.custCd,
                directAcctCd = stgEntity.directAcctCd,
                directAcctBar = stgEntity.custTstReqNo,
                tstReqDt = stgEntity.tstReqDt,
                tstReqNo = stgEntity.tstReqNo % 10000000,
                tstReqPathCd = "RITP_API",
                tstReqDivCd = "RQDV_NR",
                tstReqStatCd = "RQST_S",
                patNm = stgEntity.patNm,
                patGenderCd = stgEntity.patGenderCd,
                patBday = stgEntity.patBday,
                patAge = stgEntity.patAge
                    ?: stgEntity.patBday?.let { Period.between(it, LocalDate.now()).years },
                patRrn1 = stgEntity.patBday?.format(DateTimeFormatter.ofPattern("yyMMdd")),
                hospChartNo = stgEntity.hospChartNo,
                memo = stgEntity.memo,
                reportLanCd = "LG_KO",
                mediSbjtNm = stgEntity.mediSbjtNm,
                drNm = stgEntity.drNm,
                sikRoom = stgEntity.sikRoom,
                spcmTakeDt = stgEntity.spcmTakeDt,
                spcmCnt = rawJson?.at("/sample/count")?.asInt() ?: 1,
                tstItems = listOf(TstItemSaveCommand(tstCd = stgEntity.tstCd, spcmCd = stgEntity.spcmCd)),
                specimens = listOf(SpcmSaveCommand(
                    spcmNo = 1,
                    spcmCd = stgEntity.spcmCd,
                    spcmStatCd = "SPCM_ST_S00",
                    spcmTakeDt = stgEntity.spcmTakeDt
                )),
                refItems = extensions.map { RefItemSaveCommand(refCd = it.refCd, refCont = it.refCont) },
                hstCd = "HST_C",
                hstMemo = "연동검사의뢰등록"
            )

            tstRequestUseCase.saveTstRequest(saveCommand, adminId)

            val now = LocalDateTime.now()
            externalRequestCustomRepository.updateRegistrationStatus(
                stgEntity.apiReqStgId!!,
                now
            )

            stgEntity.markAsCompleted(now)
            results.add(externalRequestInfoMapper.toInfoResponse(stgEntity))
        }

        return results
    }

    @Transactional
    override suspend fun updateExternalRequest(externalRequest: SaveExternalRequestWrapper): ExternalRequestResponse {
        val info = externalRequestCustomRepository.findExternalRequestData(
            externalRequest.userId,
            externalRequest.requestCommand.custTstCd,
            externalRequest.requestCommand.custTstReqNo
        ) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "수정 대상 의뢰를 찾을 수 없습니다 192")

        val jsonString = om.writeValueAsString(externalRequest.rawRequest)
        val rawBodyString = Json.of(jsonString)

        info.update(externalRequest.requestCommand, rawBodyString)

        val savedEntity = externalRequestRepository.save(info)

        val entityHst = ExternalRequestInfoHst.create(
            externalRequest.requestCommand.copy(
                apiReqStgId = savedEntity.apiReqStgId,
                createDtime = externalRequest.requestCommand.createDtime ?: savedEntity.createDtime
            ),
            rawBodyString
        )

        externalRequestHstRepository.save(entityHst)

        val extensions = externalRequest.extensions.orEmpty()
        validateExtensionRefCds(extensions)
        externalRequestRefCustomRepository.saveExtensions(
            custCd = savedEntity.custCd,
            custTstReqNo = savedEntity.custTstReqNo,
            extensions = extensions
        )

        return externalRequestInfoMapper.toInfoResponse(savedEntity)
    }

    @Transactional
    override suspend fun updateAndRegisterExternalRequest(
        externalRequest: SaveExternalRequestWrapper
    ): ExternalRequestResponse {
        val updatedTemp = updateExternalRequest(externalRequest)

        // CT MIG 진행 중: stg만 업데이트, rbs_patient/rbs_tst_item/rbs_spcm 등록 스킵
        val ctSyncEnabled = baseServicePort.isCtSyncEnabled("LabRegInfo", "MED_FOUND")
        if (ctSyncEnabled) {
            return updatedTemp
        }

        // ★ 마감 체크: 해당 의뢰에 마감된 아이템이 있으면 amend 프로세스로 분기
        val tstReqDt = updatedTemp.tstReqDt
        val tstReqNo = updatedTemp.tstReqNo
        if (tstReqNo > 0) {
            val isClosed = tstItemCustomRepository
                .findTstItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
                .any { it.closingCd == "CLCD_Y" }

            if (isClosed) {
                // 의뢰 미변경, stg만 반영됨. amend 처리는 Controller orchestrator에서 커밋 후 수행.
                return updatedTemp
            }
        }

        externalRequestCustomRepository.updateRegistrationStatus(
            updatedTemp.apiReqStgId,
            LocalDateTime.now()
        )

        val registerResult = saveRequestByExternalRequest(
            SaveRequestByExternalRequestId(apiRequestIds = listOf(updatedTemp.apiReqStgId)),
            externalRequest.userId
        )

        return registerResult.first()
    }

    @Transactional
    override suspend fun deleteExternalRequest(custCd: String, custTstCd: String, custTstReqNo: String) {
        val info = externalRequestCustomRepository.findExternalRequestDetail(custCd, custTstCd, custTstReqNo)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "취소 대상 의뢰를 찾을 수 없습니다")

        // stg가 실제 등록(rbs_patient)된 경우에만 취소 처리
        if (info.registDtime != null) {
            tstRequestUseCase.cancelTstRequest(info.tstReqDt, info.tstReqNo, "API")
        }

        // stg 취소 표시
        externalRequestCustomRepository.updateReqCanYn(custCd, custTstCd, custTstReqNo)
    }

    override suspend fun getExternalRequestDetail(custCd: String, tstCd: String, custTstReqNo: String): RequestResponse {
        val exInfo = externalRequestCustomRepository.findExternalRequestDataByTstCd(custCd, tstCd, custTstReqNo)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "의뢰를 찾을 수 없습니다.")

        val tstReqDt = exInfo.tstReqDt
        val tstReqNo = exInfo.tstReqNo

        val info = tstItemCustomRepository.findWithPatientByTstCdAndTstReqNo(custCd, tstCd, tstReqDt, tstReqNo)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "의뢰를 찾을 수 없습니다.")

        val extensions = refItemCustomRepository.findRefItemsByTstReqDtAndTstReqNo(info.tstReqDt, info.tstReqNo)
        val report = tstReportInnerRepository.findByKey(info.tstReqDt, info.tstReqNo, info.tstCd)

        return toRequestResponse(info, extensions, report)
    }

    @Transactional
    override suspend fun getExternalRequestData(custCd: String, custTstCd: String, custTstReqNo: String, tstCd: String?): ExternalRequestResponse? {
        val info = externalRequestCustomRepository.findExternalRequestData(custCd, custTstCd, custTstReqNo)
        if (info != null) {
            return externalRequestInfoMapper.toInfoResponse(info)
        }

        // stg 미존재 시 rbs_patient + rbs_tst_item 으로 fallback
        if (tstCd == null) return null

        val patientInfo = externalRequestCustomRepository.findPatientWithTstItem(custCd, custTstReqNo, tstCd)
            ?: return null

        val now = LocalDateTime.now()
        val newStg = ExternalRequestInfo(
            directAcctCd = patientInfo.directAcctCd,
            custCd = patientInfo.custCd ?: custCd,
            custNm = patientInfo.custCd ?: custCd,
            tstReqDt = patientInfo.tstReqDt,
            tstReqNo = patientInfo.tstReqNo,
            custTstReqNo = patientInfo.directAcctBar ?: custTstReqNo,
            patNm = patientInfo.patNm ?: "",
            hospChartNo = patientInfo.hospChartNo,
            mediSbjtNm = patientInfo.mediSbjtNm,
            sikRoom = patientInfo.sikRoom,
            drNm = patientInfo.drNm,
            memo = patientInfo.memo,
            patGenderCd = patientInfo.patGenderCd,
            patAge = patientInfo.patAge,
            patBday = patientInfo.patBday,
            tstCd = patientInfo.tstCd,
            custTstCd = custTstCd,
            spcmCd = patientInfo.spcmCd ?: "",
            spcmTakeDt = patientInfo.spcmTakeDt?.toLocalDate(),
            registDtime = now,
            createDtime = now,
            updateDtime = now,
            rgstCd = "RGST_CM",
        )
        newStg.setNew()

        val savedStg = externalRequestRepository.save(newStg)
        return externalRequestInfoMapper.toInfoResponse(savedStg)
    }

    override suspend fun getExternalRequestDetailList(searchParam: ApiRequestSearchParam): List<RequestResponse> {
        val infos = tstItemCustomRepository.findWithPatientByApiSearchParam(searchParam)
        if (infos.isEmpty()) return emptyList()

        val refItemsByKey = infos.map { it.tstReqDt to it.tstReqNo }
            .distinct()
            .chunked(BULK_LOOKUP_CHUNK_SIZE)
            .flatMap { refItemCustomRepository.findRefItemsByTstReqDtAndTstReqNoPairs(it) }
            .groupBy { it.tstReqDt to it.tstReqNo }

        val reportByKey = infos.map { Triple(it.tstReqDt, it.tstReqNo, it.tstCd) }
            .distinct()
            .chunked(BULK_LOOKUP_CHUNK_SIZE)
            .flatMap { tstReportInnerRepository.findByKeys(it) }
            .associateBy { Triple(it.tstReqDt, it.tstReqNo, it.tstCd) }

        return infos.map { info ->
            val extensions = refItemsByKey[info.tstReqDt to info.tstReqNo] ?: emptyList()
            val report = reportByKey[Triple(info.tstReqDt, info.tstReqNo, info.tstCd)]
            toRequestResponse(info, extensions, report)
        }
    }

    override suspend fun getExternalRequestByCustCd(custCd: String): Int {
        return externalRequestCustomRepository.countExternalRequestByCustCd(custCd)
    }

    override suspend fun getCustTstReqNo(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): Triple<String?, String?, String?>? {
        return externalRequestCustomRepository.findCustTstReqNo(tstReqDt, tstReqNo, tstCd)
    }

    private fun toRequestResponse(
        info: TstItemWithPatientInfo,
        extensions: List<com.idrsys.ailis.req.application.dto.query.RefItemInfo>,
        report: TstReportInfo? = null
    ): RequestResponse {
        val tstReqDtNo = info.tstReqDt.format(DateTimeFormatter.ofPattern("yyyyMMdd")) +
                info.tstReqNo.toString().padStart(7, '0')
        val pdfPath = if (report?.atchGrupId != null) {
            "/samples/$tstReqDtNo/services/${info.tstCd}/files/$tstReqDtNo.pdf"
        } else null

        return RequestResponse(
            id = info.tstItemId,
            department = info.mediSbjtNm?.takeIf { it.isNotBlank() },
            ward = info.sikRoom?.takeIf { it.isNotBlank() },
            physician = info.drNm?.takeIf { it.isNotBlank() },
            memo = info.memo?.takeIf { it.isNotBlank() },
            createAt = info.createDtime,
            organization = RequestOrganizationResponse(
                serial = info.custCd,
                name = null  // 필요 시 salesServiceClient 호출로 enrichment 가능
            ),
            patient = RequestPatientResponse(
                serial = info.hospChartNo,
                name = info.patNm ?: "",
                sex = info.patGenderCd?.toGenderCode(),
                birth = info.patBday,
                age = info.patAge
            ),
            service = RequestServiceResponse(
                code = info.tstCd,
                serial = info.tstCd,
                nameKr = info.tstNm.takeIf { it.isNotBlank() }
            ),
            sample = RequestSampleResponse(
                serial = info.tstReqNo.toString(),
                count = info.spcmCnt,
                samplingOn = info.spcmTakeDt,
                age = null
            ),
            extensions = extensions.map {
                RequestExtensionResponse(
                    code = it.refCd,
                    nameKr = it.refNm.takeIf { nm -> nm.isNotBlank() },
                    value = it.refCont.takeIf { cont -> cont.isNotBlank() }
                )
            },
            requestAt = info.createDtime,
            reportAt = report?.limsRcvDtime,
            completeAt = report?.deliveryDtime,
            pdf = pdfPath
        )
    }

    private suspend fun enrichRequestWithCodeNames(requestsInfo: List<ExternalRequestListInfo>): List<ExternalRequestListInfo> {
        if (requestsInfo.isEmpty()) return emptyList()

        val codeMap = baseServicePort.getChildrenSystemCodes(listOf("RGST", "GD")) ?: emptyMap()
        val rgstMap = codeMap["RGST"]?.associate { it.cd to it.cdNm } ?: emptyMap()
        val genderMap = codeMap["GD"]?.associate { it.cd to it.cdNm } ?: emptyMap()

        return requestsInfo.map { info ->
            info.copy(
                rgstNm = rgstMap[info.rgstCd],
                patGenderNm = info.patGenderCd?.let { genderMap[it] },
            )
        }
    }

    private suspend fun enrichRequestWithCustomerInfo(requestsInfo: List<ExternalRequestListInfo>): List<ExternalRequestListInfo> {
        if (requestsInfo.isEmpty()) return emptyList()

        val allCustCds = (requestsInfo.map { it.directAcctCd } + requestsInfo.map { it.custCd }).distinct()

        val custResponses = if (allCustCds.isNotEmpty()) {
            salesServiceClient.getCustList(custCds = allCustCds) ?: emptyList()
        } else {
            emptyList()
        }

        val custMap = custResponses.associate { it.custCd to it.custNm }

        return requestsInfo.map { requestInfo ->
            requestInfo.copy(
                directAcctNm = custMap[requestInfo.directAcctCd]
            )
        }
    }

    private suspend fun enrichRequestWithTestItemInfo(requestsInfo: List<ExternalRequestListInfo>): List<ExternalRequestListInfo> {
        if (requestsInfo.isEmpty()) return emptyList()

        val allTstCds = requestsInfo.map { it.tstCd }.distinct()

        val tstResponses = if (allTstCds.isNotEmpty()) {
            tstServiceClient.getSpecimensByTstCds(tstCds = allTstCds) ?: emptyList()
        } else {
            emptyList()
        }

        val tstMap = tstResponses.flatMap { response ->
            response.specimens.map { specimen ->
                (response.tstCd to specimen.spcmCd) to specimen.spcmNm
            }
        }.toMap()

        return requestsInfo.map { requestInfo ->
            requestInfo.copy(
                spcmNm = tstMap[requestInfo.tstCd to requestInfo.spcmCd] ?: requestInfo.spcmNm,
            )
        }
    }

    private suspend fun validateExtensionRefCds(extensions: List<Extensions>) {
        val refCds = extensions.mapNotNull { it.refCd }.distinct()
        if (refCds.isEmpty()) return
        val validRefCds = tstServiceClient.getRefValidationInfoByRefCds(refCds)
            ?.map { it.refCd }?.toSet() ?: return
        val invalidRefCds = refCds.filter { it !in validRefCds }
        if (invalidRefCds.isNotEmpty()) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "유효하지 않은 참조항목 코드: ${invalidRefCds.joinToString()}")
        }
    }

    private fun String.toGenderCode(): String =
        when (this) {
            "GD_M" -> "M"
            "GD_FM" -> "F"
            else -> this
        }

    companion object {
        private const val BULK_LOOKUP_CHUNK_SIZE = 500
    }
}
