package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.query.TstItemListInfo
import com.idrsys.ailis.req.application.dto.request.inner.BillingRequestDetail
import com.idrsys.ailis.req.application.dto.request.inner.BillingRequestSearchParam
import com.idrsys.ailis.req.application.dto.request.inner.TstItemClosingRequest
import com.idrsys.ailis.req.application.dto.request.inner.TstItemClosingReleaseRequest
import com.idrsys.ailis.req.application.dto.request.inner.TstItemClosingReleaseResponse
import com.idrsys.ailis.req.application.dto.request.inner.TstItemClosingResponse
import com.idrsys.ailis.req.application.dto.request.inner.ClosedDemandSearchParam
import com.idrsys.ailis.req.application.dto.request.inner.UnbilledDemandSearchParam
import com.idrsys.ailis.req.application.dto.request.inner.UnbilledDemandSummary
import com.idrsys.ailis.req.application.dto.query.LimsDraftItemInfo
import com.idrsys.ailis.req.application.dto.request.tstItem.LimsApplyBulkCommand
import com.idrsys.ailis.req.application.dto.request.tstItem.TstItemDeleteCommand
import com.idrsys.ailis.req.application.dto.request.tstItem.TstItemRetstCommand
import com.idrsys.ailis.req.application.dto.request.tstItem.TstItemSearchParam
import com.idrsys.ailis.req.application.dto.request.tstItem.UpdateTstItemClosingMemoCommand
import com.idrsys.ailis.req.application.dto.response.TestRequestExcelResponse
import com.idrsys.ailis.req.application.dto.response.TstItemListResponse
import com.idrsys.ailis.req.application.dto.response.TstItemResponse
import com.idrsys.ailis.req.application.dto.response.TstItemRetstResponse
import com.idrsys.ailis.req.application.dto.response.TstItemStatusResponse
import com.idrsys.ailis.req.application.dto.response.UpdateTstItemClosingMemoResponse
import com.idrsys.ailis.req.application.required.external.BaseServicePort
import com.idrsys.ailis.req.application.required.external.SalesServicePort
import com.idrsys.ailis.req.application.required.repository.patient.PatientCustomRepository
import com.idrsys.ailis.req.application.required.repository.patient.PatientHstRepository
import com.idrsys.ailis.req.application.required.repository.patient.PatientRepository
import com.idrsys.ailis.req.application.required.repository.spcm.SpcmCustomRepository
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemCustomRepository
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemHstRepository
import com.idrsys.ailis.req.application.required.repository.tstTrn.TstTrnRepository
import com.idrsys.ailis.req.application.usecase.TstItemUseCase
import com.idrsys.ailis.req.domain.model.PatientHst
import com.idrsys.ailis.req.domain.enums.HstCd
import com.idrsys.ailis.req.domain.model.TstItemHst
import com.idrsys.ailis.req.domain.model.TstTrn
import com.idrsys.ailis.req.shared.mapper.TstItemMapper
import com.idrsys.web.exception.UserDefinedException
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private const val LIMS_FINAL_STATUS = "RQST_F"

private fun computeGenomeRegNo(tstReqDt: LocalDate, tstReqNo: Long): String {
    val reqNoStr = tstReqNo.toString()
    if (reqNoStr.length > 7) return ""
    val datePart = tstReqDt.format(DateTimeFormatter.ofPattern("yyyyMMdd"))
    val officeCd = reqNoStr.take(3)
    val seq = reqNoStr.drop(3).padStart(4, '0')
    return "$datePart-$officeCd-$seq"
}

@Service
@Transactional(readOnly = false)
class TstItemService(
    private val tstItemCustomRepository: TstItemCustomRepository,
    private val spcmCustomRepository: SpcmCustomRepository,
    private val tstItemMapper: TstItemMapper,
    private val salesServiceClient: SalesServicePort,
    private val baseServiceClient: BaseServicePort,
    private val tstItemHstRepository: TstItemHstRepository,
    private val patientCustomRepository: PatientCustomRepository,
    private val patientRepository: PatientRepository,
    private val patientHstRepository: PatientHstRepository,
    private val tstTrnRepository: TstTrnRepository,
) : TstItemUseCase {

    // 검사의뢰등록, 검사의뢰조회 공통 inner 조회조건
    private suspend fun enrichSearchParamWithCustCds(
        searchParam: TstItemSearchParam,
    ): TstItemSearchParam? {
        var anyCustLookupActive = false
        var custCdsFromCust = emptyList<String>()
        var directAcctCdsFromCust = emptyList<String>()
        var directAcctCdsFromAutoComplete = emptyList<String>()
        var custCdsFromSalesPic = emptyList<String>()
        var creators = emptyList<String>()

        // 1. directAcct autocomplete (directAcctCdNm) - 직접거래처 자동완성
        if (!searchParam.directAcctCdNm.isNullOrBlank()) {
            directAcctCdsFromAutoComplete = (salesServiceClient.getDirectAcctAutoCompleteList(
                directAcctCdNm = searchParam.directAcctCdNm
            ) ?: emptyList()).mapNotNull { it.directAcctCd }.distinct()
        }

        // 2. sales custmst inner (custCdNm, deptCd/deptCds) - 재수탁거래처/영업소 필터
        val bzoffiCds: List<String?> = when {
            searchParam.deptCds.isNotEmpty() -> searchParam.deptCds
            !searchParam.deptCd.isNullOrBlank() -> listOf(searchParam.deptCd)
            else -> listOf(null)
        }
        if (!searchParam.custCdNm.isNullOrBlank() || bzoffiCds.any { !it.isNullOrBlank() }) {
            anyCustLookupActive = true
            val allCustResponses = bzoffiCds.flatMap { bzoffiCd ->
                salesServiceClient.getCustList(
                    custCdNm = searchParam.custCdNm,
                    bzoffiCd = bzoffiCd
                ) ?: emptyList()
            }
            custCdsFromCust = allCustResponses.mapNotNull { it.custCd }.distinct()
            directAcctCdsFromCust = allCustResponses.mapNotNull { it.directAcctCd }.distinct()
        }

        // 3. sales salsInfo inner (empUserId, empUserIdNm, salsTeamCd) - 영업담당자/팀 필터
        if (!searchParam.empUserId.isNullOrBlank() || !searchParam.empUserIdNm.isNullOrBlank()
            || !searchParam.salsTeamCd.isNullOrBlank()) {
            anyCustLookupActive = true
            val empUserIds = mutableListOf<String>()
            if (!searchParam.empUserIdNm.isNullOrBlank()) {
                val salsPicAutoCompleteResponses = salesServiceClient.getSalsPicAutoCompleteList(
                    empUserIdNm = searchParam.empUserIdNm
                ) ?: emptyList()
                empUserIds.addAll(salsPicAutoCompleteResponses.map { it.empUserId })
            }
            if (empUserIds.isNotEmpty() || !searchParam.empUserId.isNullOrBlank()
                || !searchParam.salsTeamCd.isNullOrBlank()) {
                val salsPicResponses = salesServiceClient.getSalsPicList(
                    empUserIds = empUserIds.distinct(),
                    empUserId = searchParam.empUserId,
                    salsTeamCd = searchParam.salsTeamCd
                ) ?: emptyList()
                custCdsFromSalesPic = salsPicResponses.mapNotNull { it.custCd }.distinct()
            }
        }

        // 4. custMst/salesPic 조건조회로 모은 custCds 취합, directAcct autocomplete + custMst 조건조회로 가져온 directAcctCds 취합
        val allCustCds = (custCdsFromCust + custCdsFromSalesPic).distinct()
        val allDirectAcctCds = (directAcctCdsFromAutoComplete + directAcctCdsFromCust).distinct()

        // 5. 등록자 자동완성 미선택 like 검색시 userAutoCompleteList 통해 creators 만듬
        if (!searchParam.creatorNm.isNullOrBlank()) {
            val userAutoCompleteResponses = baseServiceClient.getUserAutoCompleteList(
                creatorNm = searchParam.creatorNm
            ) ?: emptyList()
            creators = userAutoCompleteResponses.mapNotNull { it.userId }.distinct()
        }

        // 6. 조건이 하나라도 있으면 searchParam에 반영
        if (anyCustLookupActive && allCustCds.isEmpty()) return null
        return if (allCustCds.isEmpty() && allDirectAcctCds.isEmpty() && creators.isEmpty()) {
            searchParam
        } else {
            searchParam.copy(
                custCds = allCustCds,
                directAcctCds = allDirectAcctCds,
                creators = creators
            )
        }
    }

    private suspend fun fetchReqStatNameByCd(): Map<String, String> {
        val systemCodes = baseServiceClient.getChildrenSystemCodes(listOf("RQST")) ?: emptyMap()
        return systemCodes["RQST"]?.associate { it.cd to it.cdNm } ?: emptyMap()
    }

    private suspend fun fetchReqDivNameByCd(): Map<String, String> {
        val systemCodes = baseServiceClient.getChildrenSystemCodes(listOf("RQDV")) ?: emptyMap()
        return systemCodes["RQDV"]?.associate { it.cd to it.cdNm } ?: emptyMap()
    }

    private suspend fun fetchGenderNameByCd(): Map<String, String> {
        val systemCodes = baseServiceClient.getChildrenSystemCodes(listOf("GD")) ?: emptyMap()
        return systemCodes["GD"]?.associate { it.cd to it.cdNm } ?: emptyMap()
    }

    private suspend fun fetchAwbComNameByCd(): Map<String, String> {
        val systemCodes = baseServiceClient.getChildrenSystemCodes(listOf("FDCD")) ?: emptyMap()
        return systemCodes["FDCD"]?.associate { it.cd to it.cdNm } ?: emptyMap()
    }

    // 환자 목록에 고객/영업소 정보 치환
    private suspend fun enrichPatientsWithCustomerInfo(tstItems: List<TstItemListInfo>): List<TstItemListInfo> {
        if (tstItems.isEmpty()) return emptyList()

        val allCustCds = (tstItems.map { it.directAcctCd } + tstItems.map { it.custCd }).distinct()

        // 청크로 분할하여 GET URL 길이 제한 회피
        val custResponses = allCustCds
            .chunked(200)
            .flatMap { chunk -> salesServiceClient.getCustList(custCds = chunk) ?: emptyList() }

        val custMap = custResponses.associate { it.custCd to it.custNm }

        return tstItems.map { tstItem ->
            tstItem.copy(
                directAcctNm = custMap[tstItem.directAcctCd],
                custNm = custMap[tstItem.custCd],
            )
        }
    }

    @Transactional(readOnly = true)
    override suspend fun getTstItemPage(searchParam: TstItemSearchParam, pageable: Pageable): Page<TstItemListResponse> {
        val finalSearchParam = enrichSearchParamWithCustCds(searchParam)
            ?: return PageImpl(emptyList(), pageable, 0)

        // 전체 건수 조회
        val total = tstItemCustomRepository.countTstItems(finalSearchParam)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)

        // 페이징된 데이터 조회
        val tstItems = tstItemCustomRepository.findTstItems(finalSearchParam, pageable)
        val enrichedTstItems = enrichPatientsWithCustomerInfo(tstItems)
        val reqStatNameByCd = fetchReqStatNameByCd()
        val reqDivNameByCd = fetchReqDivNameByCd()
        val genderNameByCd = fetchGenderNameByCd()
        val awbComNameByCd = fetchAwbComNameByCd()

        // PageImpl 생성 후 반환
        return PageImpl(
            enrichedTstItems.map { item ->
                tstItemMapper.toListResponse(item).copy(
                    reqDivCd = item.reqDivCd?.let { reqDivNameByCd[it] ?: it },
                    reqStatNm = item.reqStatCd?.let { reqStatNameByCd[it] ?: it },
                    patGenderCd = item.patGenderCd?.let { genderNameByCd[it] ?: it },
                    awbComNm = item.awbCom?.let { awbComNameByCd[it] ?: it },
                    genomeRegNo = if (item.directAcctCd == "G010000") {
                        val bar = item.directAcctBar?.takeIf { it.length == 15 }
                        if (bar != null) {
                            val datePart = bar.take(8)
                            val numStr = bar.drop(8)
                            "${datePart}-${numStr.take(3)}-${numStr.drop(3).padStart(4, '0')}"
                        } else {
                            computeGenomeRegNo(item.tstReqDt, item.tstReqNo)
                        }
                    } else {
                        computeGenomeRegNo(item.tstReqDt, item.tstReqNo)
                    }
                )
            },
            pageable,
            total
        )
    }

    @Transactional(readOnly = true)
    override suspend fun getTstItemExcelList(searchParam: TstItemSearchParam): List<TestRequestExcelResponse> {
        val finalSearchParam = enrichSearchParamWithCustCds(searchParam)
            ?: return emptyList()
        val tstItems = tstItemCustomRepository.findTstItems(finalSearchParam, Pageable.unpaged())
        val enrichedTstItems = enrichPatientsWithCustomerInfo(tstItems)
        val reqStatNameByCd = fetchReqStatNameByCd()
        val reqDivNameByCd = fetchReqDivNameByCd()
        val genderNameByCd = fetchGenderNameByCd()
        val awbComNameByCd = fetchAwbComNameByCd()

        return enrichedTstItems.map { item ->
            val reqDivNm = item.reqDivCd?.let { reqDivNameByCd[it] ?: it }
            TestRequestExcelResponse(
                reqDivCd = reqDivNm,
                tstReqDt = item.tstReqDt,
                tstReqNo = item.tstReqNo.toString(),
                directAcctCd = item.directAcctCd,
                directAcctNm = item.directAcctNm,
                patNm = item.patNm,
                patAge = item.patAge,
                patGenderCd = item.patGenderCd?.let { genderNameByCd[it] ?: it },
                patBday = item.patBday,
                hospChartNo = item.hospChartNo,
                reqStatNm = item.reqStatCd?.let { reqStatNameByCd[it] ?: it },
                tstCd = item.tstCd,
                tstNm = item.tstNm,
                spcmNm = item.spcmNm,
                memo = item.memo,
                creator = item.creator,
                createDtime = item.createDtime,
                custNm = item.custNm,
                genomeRegNo = if (item.directAcctCd == "G010000") {
                    val bar = item.directAcctBar?.takeIf { it.length == 15 }
                    if (bar != null) {
                        val datePart = bar.take(8)
                        val numStr = bar.drop(8)
                        "${datePart}-${numStr.take(3)}-${numStr.drop(3).padStart(4, '0')}"
                    } else {
                        computeGenomeRegNo(item.tstReqDt, item.tstReqNo)
                    }
                } else {
                    computeGenomeRegNo(item.tstReqDt, item.tstReqNo)
                },
                tstTatDt = item.tstTatDt,
                agmtRegYn = if (item.agmtRegYn) "Y" else "N",
                reqRegYn = if (item.reqRegYn) "Y" else "N",
                limsRcvDtime = item.limsRcvDtime,
                limsTatDt = item.limsTatDt,
                awbComNm = item.awbCom?.let { awbComNameByCd[it] ?: it },
                awbNo = item.awbNo,
            )
        }
    }

    @Transactional(readOnly = true)
    override suspend fun getTstItemsByPatient(tstReqDt: LocalDate, tstReqNo: Long): List<TstItemResponse> {
        val items = tstItemCustomRepository.findTstItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
        return items.map { tstItemMapper.toResponse(it) }
    }

    override suspend fun deleteTstItemsAndSpcmsByTstReqDtAndTstReqNoAndTstCds(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        command: TstItemDeleteCommand,
        worker: String
    ) {
        // Extract tstCds from command
        val tstCds = command.tstItems.map { it.tstCd }
        // 1. 의뢰일자, 의뢰번호 검사항목 조회
        val allTstItems = tstItemCustomRepository.findTstItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)

        // 2. 선택한 검사만 취합
        val selectedItems = allTstItems.filter { it.tstCd in tstCds }

        // 3. 유효성 검사
        if (selectedItems.size != tstCds.size) {
            val foundCodes = selectedItems.map { it.tstCd }.toSet()
            val missingCodes = tstCds.filter { it !in foundCodes }
            throw UserDefinedException(
                "NOT_FOUND",
                "Test items not found: ${missingCodes.joinToString(", ")}"
            )
        }

        // 4. 유효성 검사
        val invalidItems = selectedItems.filter { it.tstReqStatCd != "RQST_W" }
        if (invalidItems.isNotEmpty()) {
            val invalidCodes = invalidItems.map { it.tstCd }.joinToString(", ")
            throw UserDefinedException(
                "INVALID_STATUS",
                "Test items with invalid status (must be RQST_W): $invalidCodes"
            )
        }

        // 5. spcmCd distinct
        val uniqueSpcmCds = selectedItems
            .mapNotNull { it.spcmCd }  // Filter out null spcmCd
            .distinct()

        // 6. 검체, 자식테이블, 우선 삭제 , in 절 삭제
        if (uniqueSpcmCds.isNotEmpty()) {
            spcmCustomRepository.deleteByTstReqDtAndTstReqNoAndSpcmCds(tstReqDt, tstReqNo, uniqueSpcmCds)
        }

        // 7. 검사항목 삭제, in 절 삭제
        tstItemCustomRepository.deleteByTstReqDtAndTstReqNoAndTstCds(tstReqDt, tstReqNo, tstCds)
    }

    // --- Unbilled Demand (Inner API) ---
    override fun getUnbilledDemandSummary(
        searchParam: UnbilledDemandSearchParam
    ): Flow<UnbilledDemandSummary> {
        return tstItemCustomRepository.findUnbilledDemandSummary(searchParam)
    }

    override fun getClosedDemandSummary(
        searchParam: ClosedDemandSearchParam
    ): Flow<UnbilledDemandSummary> {
        return tstItemCustomRepository.findClosedDemandSummary(searchParam)
    }

    // --- Billing Request (Inner API) ---
    override fun getBillingRequests(
        searchParam: BillingRequestSearchParam
    ): Flow<BillingRequestDetail> {
        return tstItemCustomRepository.findBillingRequests(searchParam)
    }

    override suspend fun getBillingRequestsPage(
        searchParam: BillingRequestSearchParam,
        pageable: Pageable
    ): Page<BillingRequestDetail> {
        val total = tstItemCustomRepository.countBillingRequests(searchParam)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)
        val list = tstItemCustomRepository.findBillingRequestsList(searchParam, pageable)
        return PageImpl(list, pageable, total)
    }

    // --- TstItem Closing (Inner API) ---
    @Transactional
    override suspend fun updateClosingInfo(
        request: TstItemClosingRequest,
        closingUser: String
    ): TstItemClosingResponse {
        val operationStart = LocalDateTime.now()

        val updatedCount = tstItemCustomRepository.bulkUpdateClosingInfo(
            custCds = request.custCds,
            startDt = request.startDt,
            endDt = request.endDt,
            exrtId = request.exrtId,
            stndExrt = request.stndExrt,
            closingMemo = request.closingMemo,
            closingUser = closingUser,
            tstReqDivCd = request.tstReqDivCd,
            crcyCd = request.crcyCd,
        )

        if (updatedCount > 0) {
            val now = LocalDateTime.now()
            val updatedItems = tstItemCustomRepository.findRecentlyClosedItems(
                custCds = request.custCds,
                startDt = request.startDt,
                endDt = request.endDt,
                closingUser = closingUser,
                since = operationStart
            )
            val hstList = updatedItems.map { item ->
                TstItemHst(
                    tstItemHstId = null,
                    hstCd = HstCd.MODIFY.code,
                    hstMemo = "청구 마감",
                    worker = closingUser,
                    workDtime = now,
                    limsApplyCd = item.limsApplyCd,
                    limsApplyDtime = item.limsApplyDtime,
                    tstTatDt = item.tstTatDt,
                    tstReqDt = item.tstReqDt,
                    tstReqNo = item.tstReqNo,
                    tstCd = item.tstCd,
                    tstReqPathCd = item.tstReqPathCd,
                    tstReqDivCd = item.tstReqDivCd,
                    tstReqStatCd = item.tstReqStatCd,
                    spcmCd = item.spcmCd,
                    emerYn = item.emerYn,
                    retstNum = item.retstNum,
                    tstStat1Cd = item.tstStat1Cd,
                    tstStat2Cd = item.tstStat2Cd,
                    tstRstTypeId = item.tstRstTypeId,
                    insurePrice = item.insurePrice,
                    stndPrice = item.stndPrice,
                    crcyCd = item.crcyCd,
                    demandCharge = item.demandCharge,
                    supval = item.supval,
                    addtax = item.addtax,
                    demandPriceUpdateYn = item.demandPriceUpdateYn,
                    demandPriceUpdateDtime = item.demandPriceUpdateDtime,
                    closingCd = item.closingCd,
                    closingDtime = item.closingDtime,
                    exrtId = item.exrtId,
                    closingDemandCharge = item.closingDemandCharge,
                    closingSupval = item.closingSupval,
                    closingAddtax = item.closingAddtax,
                    chargeChangeCd = item.chargeChangeCd,
                    closingMemo = item.closingMemo,
                    closingUser = item.closingUser,
                    creator = item.creator,
                    createDtime = item.createDtime,
                    updater = item.updater,
                    updateDtime = item.updateDtime,
                )
            }
            tstItemHstRepository.saveAll(hstList)
        }

        return TstItemClosingResponse(
            updatedCount = updatedCount,
        )
    }

    @Transactional
    override suspend fun releaseClosingInfo(
        request: TstItemClosingReleaseRequest,
        updater: String
    ): TstItemClosingReleaseResponse {
        val operationStart = LocalDateTime.now()
        val releasedCount = tstItemCustomRepository.bulkReleaseClosingInfo(
            custCds = request.custCds,
            startDt = request.startDt,
            endDt = request.endDt,
            updater = updater,
            tstReqDivCd = request.tstReqDivCd,
            crcyCd = request.crcyCd,
        )

        if (releasedCount > 0) {
            val now = LocalDateTime.now()
            val releasedItems = tstItemCustomRepository.findRecentlyReleasedItems(
                custCds = request.custCds,
                startDt = request.startDt,
                endDt = request.endDt,
                updater = updater,
                since = operationStart
            )
            val hstList = releasedItems.map { item ->
                TstItemHst(
                    tstItemHstId = null,
                    hstCd = HstCd.DELETE.code,
                    hstMemo = "청구 마감 해제",
                    worker = updater,
                    workDtime = now,
                    limsApplyCd = item.limsApplyCd,
                    limsApplyDtime = item.limsApplyDtime,
                    tstTatDt = item.tstTatDt,
                    tstReqDt = item.tstReqDt,
                    tstReqNo = item.tstReqNo,
                    tstCd = item.tstCd,
                    tstReqPathCd = item.tstReqPathCd,
                    tstReqDivCd = item.tstReqDivCd,
                    tstReqStatCd = item.tstReqStatCd,
                    spcmCd = item.spcmCd,
                    emerYn = item.emerYn,
                    retstNum = item.retstNum,
                    tstStat1Cd = item.tstStat1Cd,
                    tstStat2Cd = item.tstStat2Cd,
                    tstRstTypeId = item.tstRstTypeId,
                    insurePrice = item.insurePrice,
                    stndPrice = item.stndPrice,
                    crcyCd = item.crcyCd,
                    demandCharge = item.demandCharge,
                    supval = item.supval,
                    addtax = item.addtax,
                    demandPriceUpdateYn = item.demandPriceUpdateYn,
                    demandPriceUpdateDtime = item.demandPriceUpdateDtime,
                    closingCd = item.closingCd,
                    closingDtime = item.closingDtime,
                    exrtId = item.exrtId,
                    closingDemandCharge = item.closingDemandCharge,
                    closingSupval = item.closingSupval,
                    closingAddtax = item.closingAddtax,
                    chargeChangeCd = item.chargeChangeCd,
                    closingMemo = item.closingMemo,
                    closingUser = item.closingUser,
                    creator = item.creator,
                    createDtime = item.createDtime,
                    updater = item.updater,
                    updateDtime = item.updateDtime,
                )
            }
            tstItemHstRepository.saveAll(hstList)
        }

        return TstItemClosingReleaseResponse(
            releasedCount = releasedCount,
        )
    }

    // --- LIMS 상태 조회/변경 (Inner API) ---

    @Transactional(readOnly = true)
    override suspend fun getTstItemStatus(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): TstItemStatusResponse? {
        return tstItemCustomRepository.findTstItemStatusByKey(tstReqDt, tstReqNo, tstCd)
    }

    @Transactional
    override suspend fun updateTstItemStatus(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        statusCd: String,
        updater: String
    ) {
        // 1. statusCd 유효성 검증 (BASE_SCM.csy_system_code CATE_CD='RQST')
        val validCodes = baseServiceClient.getChildrenSystemCodes(listOf("RQST"))
            ?.get("RQST")?.map { it.cd } ?: emptyList()
        if (statusCd !in validCodes) {
            throw UserDefinedException("INVALID_STATUS_CODE", "유효하지 않은 상태 코드입니다: $statusCd")
        }

        // 2. 검사항목 조회
        val item = tstItemCustomRepository.findTstItemByKey(tstReqDt, tstReqNo, tstCd)
            ?: throw UserDefinedException("NOT_FOUND", "TstItem not found: $tstReqDt/$tstReqNo/$tstCd")

        // 3. 검사항목 상태 업데이트
        tstItemCustomRepository.updateTstItemStatusByKey(tstReqDt, tstReqNo, tstCd, statusCd, updater)

        val now = LocalDateTime.now()

        // 4. TstItemHst 저장 (모든 상태변경에 대해)
        val hst = TstItemHst(
                tstItemHstId = null,
                hstCd = HstCd.LIMS.code,
                hstMemo = "LIMS 상태변경",
                worker = updater,
                workDtime = now,
                limsApplyCd = "LACD_SEND",
                limsApplyDtime = null,
                tstTatDt = item.tstTatDt,
                tstReqDt = item.tstReqDt,
                tstReqNo = item.tstReqNo,
                tstCd = item.tstCd,
                tstReqPathCd = item.tstReqPathCd,
                tstReqDivCd = item.tstReqDivCd,
                tstReqStatCd = statusCd,
                spcmCd = item.spcmCd,
                emerYn = item.emerYn,
                retstNum = item.retstNum,
                tstStat1Cd = item.tstStat1Cd,
                tstStat2Cd = item.tstStat2Cd,
                tstRstTypeId = item.tstRstTypeId,
                insurePrice = item.insurePrice,
                stndPrice = item.stndPrice,
                crcyCd = item.crcyCd,
                demandCharge = item.demandCharge,
                supval = item.supval,
                addtax = item.addtax,
                demandPriceUpdateYn = item.demandPriceUpdateYn,
                demandPriceUpdateDtime = item.demandPriceUpdateDtime,
                closingCd = item.closingCd,
                closingDtime = item.closingDtime,
                exrtId = item.exrtId,
                closingDemandCharge = item.closingDemandCharge,
                closingSupval = item.closingSupval,
                closingAddtax = item.closingAddtax,
                chargeChangeCd = item.chargeChangeCd,
                closingMemo = item.closingMemo,
                closingUser = item.closingUser,
                creator = updater,
                createDtime = item.createDtime,
                updater = updater,
                updateDtime = item.updateDtime
        )
        tstItemHstRepository.save(hst)

        // 5. patient update + patientHst insert + TstTrn insert 여부 판단
        val shouldUpdatePatient = if (statusCd == LIMS_FINAL_STATUS) {
            // RQST_F인 경우: 해당 의뢰의 모든 검사항목이 RQST_F인지 확인
            val allItems = tstItemCustomRepository.findTstItemsByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
            allItems.all { it.tstReqStatCd == LIMS_FINAL_STATUS }
        } else {
            // non-RQST_F인 경우: 항상 patient update
            true
        }

        if (shouldUpdatePatient) {
            val patient = patientCustomRepository.findPatientEntityByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
                ?: throw UserDefinedException("NOT_FOUND", "Patient not found: $tstReqDt/$tstReqNo")

            patient.updateStatus(statusCd, updater)
            patientRepository.save(patient)

            val patientHst = PatientHst(
                patientHstId = null,
                hstCd = HstCd.LIMS.code,
                hstMemo = "LIMS 상태변경",
                worker = updater,
                workDtime = now,
                limsApplyCd = "LACD_SEND",
                limsApplyDtime = null,
                tstReqDt = patient.tstReqDt,
                tstReqNo = patient.tstReqNo,
                tstReqPathCd = patient.tstReqPathCd,
                tstReqDivCd = patient.tstReqDivCd,
                tstReqStatCd = statusCd,
                patNm = patient.patNm,
                patRrn1 = patient.patRrn1,
                patRrn2 = patient.patRrn2,
                patGenderCd = patient.patGenderCd,
                patBday = patient.patBday,
                patAge = patient.patAge,
                patEmail = patient.patEmail,
                directAcctCd = patient.directAcctCd,
                directAcctBar = patient.directAcctBar,
                custCd = patient.custCd,
                hospChartNo = patient.hospChartNo,
                memo = patient.memo,
                reportLanCd = patient.reportLanCd,
                remark = patient.remark,
                reqRegYn = patient.reqRegYn,
                agmtRegYn = patient.agmtRegYn,
                mediSbjtNm = patient.mediSbjtNm,
                drNm = patient.drNm,
                sikRoom = patient.sikRoom,
                spcmTakeDt = patient.spcmTakeDt,
                spcmCnt = patient.spcmCnt,
                useYn = patient.useYn,
                atchFileGrupId = patient.atchFileGrupId,
                creator = patient.creator,
                createDtime = patient.createDtime,
                updater = updater,
                updateDtime = patient.updateDtime
            )
            val savedPatientHst = patientHstRepository.save(patientHst)

            tstTrnRepository.save(
                TstTrn(
                    tstTrnId = null,
                    tstReqDt = tstReqDt,
                    tstReqNo = tstReqNo,
                    tstReqStatCd = statusCd,
                    patientHstId = savedPatientHst.patientHstId!!,
                    creator = updater,
                    createDtime = now
                )
            )
        }
    }

    // --- LIMS 배치 전송 (Inner API for data-coll-service) ---

    @Transactional(readOnly = true)
    override fun getLimsDraftItems(tstReqDt: LocalDate?): Flow<LimsDraftItemInfo> {
        return tstItemCustomRepository.findLimsDraftItems(tstReqDt)
    }

    @Transactional(readOnly = true)
    override fun getLimsDraftItemsByIds(tstItemIds: List<String>): Flow<LimsDraftItemInfo> {
        return tstItemCustomRepository.findLimsDraftItemsByIds(tstItemIds)
    }

    @Transactional
    override suspend fun bulkUpdateLimsApplyCd(command: LimsApplyBulkCommand, updater: String): Int {
        val count = tstItemCustomRepository.bulkUpdateLimsApplyCd(command, updater)

        val idToLimsApplyCd = command.updates.associate { it.tstItemId to it.limsApplyCd }
        val items = tstItemCustomRepository.findTstItemsByIds(command.updates.map { it.tstItemId })
        val now = LocalDateTime.now()

        val hsts = items.mapNotNull { item ->
            val limsApplyCd = idToLimsApplyCd[item.tstItemId] ?: return@mapNotNull null
            TstItemHst(
                tstItemHstId = null,
                hstCd = HstCd.LIMS.code,
                hstMemo = "LIMS 적용코드 변경",
                worker = updater,
                workDtime = now,
                limsApplyCd = limsApplyCd,
                limsApplyDtime = null,
                tstTatDt = item.tstTatDt,
                tstReqDt = item.tstReqDt,
                tstReqNo = item.tstReqNo,
                tstCd = item.tstCd,
                tstReqPathCd = item.tstReqPathCd,
                tstReqDivCd = item.tstReqDivCd,
                tstReqStatCd = item.tstReqStatCd,
                spcmCd = item.spcmCd,
                emerYn = item.emerYn,
                retstNum = item.retstNum,
                tstStat1Cd = item.tstStat1Cd,
                tstStat2Cd = item.tstStat2Cd,
                tstRstTypeId = item.tstRstTypeId,
                insurePrice = item.insurePrice,
                stndPrice = item.stndPrice,
                crcyCd = item.crcyCd,
                demandCharge = item.demandCharge,
                supval = item.supval,
                addtax = item.addtax,
                demandPriceUpdateYn = item.demandPriceUpdateYn,
                demandPriceUpdateDtime = item.demandPriceUpdateDtime,
                closingCd = item.closingCd,
                closingDtime = item.closingDtime,
                exrtId = item.exrtId,
                closingDemandCharge = item.closingDemandCharge,
                closingSupval = item.closingSupval,
                closingAddtax = item.closingAddtax,
                chargeChangeCd = item.chargeChangeCd,
                closingMemo = item.closingMemo,
                closingUser = item.closingUser,
                creator = item.creator,
                createDtime = item.createDtime,
                updater = updater,
                updateDtime = now
            )
        }

        tstItemHstRepository.saveAll(hsts)

        return count
    }

    @Transactional
    override suspend fun updateTstItemTat(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        tat: LocalDate,
        updater: String
    ){
        // 1. 검사항목 조회
        tstItemCustomRepository.findTstItemByKey(tstReqDt, tstReqNo, tstCd)
            ?: throw UserDefinedException("NOT_FOUND", "TstItem not found: $tstReqDt/$tstReqNo/$tstCd")

        // 2. 검사항목 상태 업데이트
        tstItemCustomRepository.updateTstItemTatByKey(tstReqDt, tstReqNo, tstCd, tat, updater)

        // 3. 업데이트 검사항목 조회
        val refreshedItem = tstItemCustomRepository.findTstItemByKey(tstReqDt, tstReqNo, tstCd)!!
        val now = LocalDateTime.now()

        // 4. TstItemHst 저장 (모든 상태변경에 대해)
        val hst = TstItemHst(
            tstItemHstId = null,
            hstCd = HstCd.LIMS.code,
            hstMemo = "LIMS TAT 변경",
            worker = updater,
            workDtime = now,
            limsApplyCd = "LACD_SEND",
            limsApplyDtime = null,
            tstTatDt = refreshedItem.tstTatDt,
            tstReqDt = refreshedItem.tstReqDt,
            tstReqNo = refreshedItem.tstReqNo,
            tstCd = refreshedItem.tstCd,
            tstReqPathCd = refreshedItem.tstReqPathCd,
            tstReqDivCd = refreshedItem.tstReqDivCd,
            tstReqStatCd = refreshedItem.tstReqStatCd,
            spcmCd = refreshedItem.spcmCd,
            emerYn = refreshedItem.emerYn,
            retstNum = refreshedItem.retstNum,
            tstStat1Cd = refreshedItem.tstStat1Cd,
            tstStat2Cd = refreshedItem.tstStat2Cd,
            tstRstTypeId = refreshedItem.tstRstTypeId,
            insurePrice = refreshedItem.insurePrice,
            stndPrice = refreshedItem.stndPrice,
            crcyCd = refreshedItem.crcyCd,
            demandCharge = refreshedItem.demandCharge,
            supval = refreshedItem.supval,
            addtax = refreshedItem.addtax,
            demandPriceUpdateYn = refreshedItem.demandPriceUpdateYn,
            demandPriceUpdateDtime = refreshedItem.demandPriceUpdateDtime,
            closingCd = refreshedItem.closingCd,
            closingDtime = refreshedItem.closingDtime,
            exrtId = refreshedItem.exrtId,
            closingDemandCharge = refreshedItem.closingDemandCharge,
            closingSupval = refreshedItem.closingSupval,
            closingAddtax = refreshedItem.closingAddtax,
            chargeChangeCd = refreshedItem.chargeChangeCd,
            closingMemo = refreshedItem.closingMemo,
            closingUser = refreshedItem.closingUser,
            creator = refreshedItem.creator,
            createDtime = refreshedItem.createDtime,
            updater = refreshedItem.updater,
            updateDtime = refreshedItem.updateDtime
        )
        tstItemHstRepository.save(hst)
    }

    @Transactional
    override suspend fun bulkUpdateRetstStatus(command: TstItemRetstCommand, worker: String): TstItemRetstResponse {
        if (command.tstItemIds.isEmpty()) return TstItemRetstResponse(0, emptyList())

        // 1. 대상 검사항목 조회
        val items = tstItemCustomRepository.findTstItemsByIds(command.tstItemIds)

        // 2. 재검 불가 항목 분리 (취소 또는 청구마감)
        val skipped = items.filter { it.tstReqStatCd == "RQST_C" || it.closingCd == "CLCD_Y" }
        val processable = items.filter { it.tstReqStatCd != "RQST_C" && it.closingCd != "CLCD_Y" }

        if (processable.isEmpty()) {
            return TstItemRetstResponse(0, skipped.map { it.tstCd })
        }

        // 3. 재검 상태 일괄 업데이트
        tstItemCustomRepository.bulkUpdateRetstStatus(processable.map { it.tstItemId }, worker)

        // 4. 이력 저장 (업데이트된 상태 반영 - DB 재조회 없이)
        val now = LocalDateTime.now()
        val hstList = processable.map { item ->
            TstItemHst(
                tstItemHstId = null,
                hstCd = HstCd.MODIFY.code,
                hstMemo = "재검 처리",
                worker = worker,
                workDtime = now,
                limsApplyCd = item.limsApplyCd,
                limsApplyDtime = item.limsApplyDtime,
                tstTatDt = item.tstTatDt,
                tstReqDt = item.tstReqDt,
                tstReqNo = item.tstReqNo,
                tstCd = item.tstCd,
                tstReqPathCd = item.tstReqPathCd,
                tstReqDivCd = item.tstReqDivCd,
                tstReqStatCd = "RQST_R",
                spcmCd = item.spcmCd,
                emerYn = item.emerYn,
                retstNum = item.retstNum + 1,
                tstStat1Cd = item.tstStat1Cd,
                tstStat2Cd = item.tstStat2Cd,
                tstRstTypeId = item.tstRstTypeId,
                insurePrice = item.insurePrice,
                stndPrice = item.stndPrice,
                crcyCd = item.crcyCd,
                demandCharge = item.demandCharge,
                supval = item.supval,
                addtax = item.addtax,
                demandPriceUpdateYn = item.demandPriceUpdateYn,
                demandPriceUpdateDtime = item.demandPriceUpdateDtime,
                closingCd = item.closingCd,
                closingDtime = item.closingDtime,
                exrtId = item.exrtId,
                closingDemandCharge = item.closingDemandCharge,
                closingSupval = item.closingSupval,
                closingAddtax = item.closingAddtax,
                chargeChangeCd = item.chargeChangeCd,
                closingMemo = item.closingMemo,
                closingUser = item.closingUser,
                creator = item.creator,
                createDtime = item.createDtime,
                updater = worker,
                updateDtime = now,
            )
        }
        tstItemHstRepository.saveAll(hstList)

        return TstItemRetstResponse(
            processedCount = processable.size,
            skippedTstCds = skipped.map { it.tstCd },
        )
    }

    @Transactional
    override suspend fun updateClosingMemo(
        tstItemId: String,
        command: UpdateTstItemClosingMemoCommand,
        updater: String
    ): UpdateTstItemClosingMemoResponse {
        val item = tstItemCustomRepository.findTstItemById(tstItemId)
            ?: throw UserDefinedException("TST_ITEM_NOT_FOUND", "검사항목을 찾을 수 없습니다: $tstItemId")

        tstItemCustomRepository.updateClosingMemoByTstItemId(tstItemId, command.closingMemo, updater)

        val now = LocalDateTime.now()
        tstItemHstRepository.save(
            TstItemHst(
                tstItemHstId = null,
                hstCd = HstCd.MODIFY.code,
                hstMemo = "마감 메모 수정",
                worker = updater,
                workDtime = now,
                limsApplyCd = item.limsApplyCd,
                limsApplyDtime = item.limsApplyDtime,
                tstTatDt = item.tstTatDt,
                tstReqDt = item.tstReqDt,
                tstReqNo = item.tstReqNo,
                tstCd = item.tstCd,
                tstReqPathCd = item.tstReqPathCd,
                tstReqDivCd = item.tstReqDivCd,
                tstReqStatCd = item.tstReqStatCd,
                spcmCd = item.spcmCd,
                emerYn = item.emerYn,
                retstNum = item.retstNum,
                tstStat1Cd = item.tstStat1Cd,
                tstStat2Cd = item.tstStat2Cd,
                tstRstTypeId = item.tstRstTypeId,
                insurePrice = item.insurePrice,
                stndPrice = item.stndPrice,
                crcyCd = item.crcyCd,
                demandCharge = item.demandCharge,
                supval = item.supval,
                addtax = item.addtax,
                demandPriceUpdateYn = item.demandPriceUpdateYn,
                demandPriceUpdateDtime = item.demandPriceUpdateDtime,
                closingCd = item.closingCd,
                closingDtime = item.closingDtime,
                exrtId = item.exrtId,
                closingDemandCharge = item.closingDemandCharge,
                closingSupval = item.closingSupval,
                closingAddtax = item.closingAddtax,
                chargeChangeCd = item.chargeChangeCd,
                closingMemo = command.closingMemo,
                closingUser = item.closingUser,
                creator = updater,
                createDtime = item.createDtime,
                updater = updater,
                updateDtime = now,
            )
        )

        return UpdateTstItemClosingMemoResponse(tstItemId = tstItemId, closingMemo = command.closingMemo)
    }

    override suspend fun countTstItemsByExrtId(exrtId: Long): Int {
        return tstItemCustomRepository.countByExrtId(exrtId)
    }

    override suspend fun countChargeMismatchItems(
        custCd: String,
        tstCd: String,
        startDt: java.time.LocalDate,
        endDt: java.time.LocalDate,
        currentCharge: java.math.BigDecimal
    ): Int {
        return tstItemCustomRepository.countChargeMismatchItems(custCd, tstCd, startDt, endDt, currentCharge)
    }

    @Transactional(readOnly = true)
    override suspend fun getChargeMismatchItems(
        searchParam: com.idrsys.ailis.req.application.dto.request.tstItem.ChargeMismatchSearchParam
    ): List<com.idrsys.ailis.req.application.dto.response.ChargeMismatchResponse> {
        // 1. 마감 전 + 취소 아닌 + 수동변경 아닌 후보 항목 조회
        val candidates = tstItemCustomRepository.findChargeMismatchCandidates(searchParam)
        if (candidates.isEmpty()) return emptyList()

        // 2. distinct (custCd, tstCd) 추출
        val custCds = candidates.map { it.custCd }.distinct()
        val tstCds = candidates.map { it.tstCd }.distinct()

        // 3. sales-service에서 현재 활성 수가 조회
        val activeCharges = try {
            salesServiceClient.getCustCharges(
                custCds = custCds,
                tstCds = tstCds,
                startDt = searchParam.startDt,
                endDt = searchParam.endDt
            ) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }

        // 4. (custCd, tstCd) → 활성 수가 맵 구성
        val chargeMap = activeCharges.associateBy { Pair(it.custCd, it.tstCd ?: "") }

        // 5. 후보 중 현재 수가와 다른 건만 필터링
        return candidates.mapNotNull { candidate ->
            val activeCharge = chargeMap[Pair(candidate.custCd, candidate.tstCd)] ?: return@mapNotNull null
            val newDemandCharge = java.math.BigDecimal.valueOf(activeCharge.specialCharge ?: return@mapNotNull null)
            val newSupval = java.math.BigDecimal.valueOf(activeCharge.supval ?: 0L)
            val newAddtax = java.math.BigDecimal.valueOf(activeCharge.addtax ?: 0L)

            // 금액이 같으면 제외
            if (candidate.demandCharge.compareTo(newDemandCharge) == 0) return@mapNotNull null

            com.idrsys.ailis.req.application.dto.response.ChargeMismatchResponse(
                tstItemId = candidate.tstItemId,
                tstReqDt = candidate.tstReqDt,
                tstReqNo = candidate.tstReqNo,
                tstCd = candidate.tstCd,
                tstNm = candidate.tstNm,
                custCd = candidate.custCd,
                currentDemandCharge = candidate.demandCharge,
                currentSupval = candidate.supval,
                currentAddtax = candidate.addtax,
                newDemandCharge = newDemandCharge,
                newSupval = newSupval,
                newAddtax = newAddtax
            )
        }
    }

    @Transactional
    override suspend fun recalcDemandCharges(
        command: com.idrsys.ailis.req.application.dto.request.tstItem.ChargeRecalcCommand,
        updater: String
    ): Int {
        if (command.items.isEmpty()) return 0

        // 1. 갱신 전 항목 조회 (히스토리 기록용)
        val tstItemIds = command.items.map { it.tstItemId }
        val itemsBefore = tstItemCustomRepository.findTstItemsByIds(tstItemIds)

        // 2. 일괄 갱신
        val updatedCount = tstItemCustomRepository.bulkUpdateDemandCharges(command.items, updater)

        // 3. 히스토리 기록
        val now = LocalDateTime.now()
        val hstList = itemsBefore.map { item ->
            val recalcItem = command.items.find { it.tstItemId == item.tstItemId }
            TstItemHst(
                tstItemHstId = null,
                hstCd = HstCd.MODIFY.code,
                hstMemo = "수가 재계산",
                worker = updater,
                workDtime = now,
                limsApplyCd = item.limsApplyCd,
                limsApplyDtime = item.limsApplyDtime,
                tstTatDt = item.tstTatDt,
                tstReqDt = item.tstReqDt,
                tstReqNo = item.tstReqNo,
                tstCd = item.tstCd,
                tstReqPathCd = item.tstReqPathCd,
                tstReqDivCd = item.tstReqDivCd,
                tstReqStatCd = item.tstReqStatCd,
                spcmCd = item.spcmCd,
                emerYn = item.emerYn,
                retstNum = item.retstNum,
                tstStat1Cd = item.tstStat1Cd,
                tstStat2Cd = item.tstStat2Cd,
                tstRstTypeId = item.tstRstTypeId,
                insurePrice = item.insurePrice,
                stndPrice = item.stndPrice,
                crcyCd = item.crcyCd,
                demandCharge = recalcItem?.demandCharge ?: item.demandCharge,
                supval = recalcItem?.supval ?: item.supval,
                addtax = recalcItem?.addtax ?: item.addtax,
                demandPriceUpdateYn = true,
                demandPriceUpdateDtime = now,
                closingCd = item.closingCd,
                closingDtime = item.closingDtime,
                exrtId = item.exrtId,
                closingDemandCharge = item.closingDemandCharge,
                closingSupval = item.closingSupval,
                closingAddtax = item.closingAddtax,
                chargeChangeCd = item.chargeChangeCd,
                closingMemo = item.closingMemo,
                closingUser = item.closingUser,
                creator = item.creator,
                createDtime = item.createDtime,
                updater = updater,
                updateDtime = now,
            )
        }
        tstItemHstRepository.saveAll(hstList)

        return updatedCount
    }
}
