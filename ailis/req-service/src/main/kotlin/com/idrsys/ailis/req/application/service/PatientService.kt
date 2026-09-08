package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.query.PatientDocumentStatusInfo
import com.idrsys.ailis.req.application.dto.query.PatientHstListInfo
import com.idrsys.ailis.req.application.dto.query.PatientListInfo
import com.idrsys.ailis.req.application.dto.request.patient.PatientBatchLookupKey
import com.idrsys.ailis.req.application.dto.request.patient.PatientDocumentSearchParam
import com.idrsys.ailis.req.application.dto.request.patient.PatientHstSearchParam
import com.idrsys.ailis.req.application.dto.request.patient.PatientSearchParam
import com.idrsys.ailis.req.application.dto.request.patient.PatientUpdateCommand
import com.idrsys.ailis.req.application.dto.response.PatientBatchLookupResult
import com.idrsys.ailis.req.application.dto.response.PatientDetailResponse
import com.idrsys.ailis.req.application.dto.response.PatientDocumentFileDto
import com.idrsys.ailis.req.application.dto.response.PatientDocumentStatusResponse
import com.idrsys.ailis.req.application.dto.response.PatientHstListResponse
import com.idrsys.ailis.req.application.dto.response.PatientListResponse
import com.idrsys.ailis.req.application.required.external.BaseServicePort
import com.idrsys.ailis.req.application.required.external.SalesServicePort
import com.idrsys.ailis.req.application.required.repository.patient.PatientCustomRepository
import com.idrsys.ailis.req.application.required.repository.tstDoc.TstDocCustomRepository
import com.idrsys.ailis.req.application.required.repository.patient.PatientHstCustomRepository
import com.idrsys.ailis.req.application.required.repository.patient.PatientRepository
import com.idrsys.ailis.req.application.usecase.PatientUseCase
import com.idrsys.ailis.req.shared.mapper.PatientHstMapper
import com.idrsys.ailis.req.shared.vo.AuthenticationAdmin
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import com.idrsys.ailis.req.domain.enums.TstDocDivision
import com.idrsys.ailis.req.shared.mapper.PatientMapper
import java.time.LocalDate
import java.time.format.DateTimeFormatter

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
class PatientService(
    private val patientCustomRepository: PatientCustomRepository,
    private val patientHstCustomRepository: PatientHstCustomRepository,
    private val patientRepository: PatientRepository,
    private val baseServiceClient: BaseServicePort,
    private val salesServiceClient: SalesServicePort,
    private val patientMapper: PatientMapper,
    private val patientHstMapper: PatientHstMapper,
    private val tstDocCustomRepository: TstDocCustomRepository
) : PatientUseCase {

    // RO_SLCP 역할을 가진 사용자는 본인의 영업소(deptCd)로 강제 필터링
    private suspend fun applyRoleBasedFilter(searchParam: PatientSearchParam, auth: AuthenticationAdmin): PatientSearchParam {
        if (!auth.roleCodes.contains("RO_SLCP")) return searchParam
        val userDeptCd = baseServiceClient.getUser(auth.adminId)?.deptCd ?: return searchParam
        return searchParam.copy(deptCd = userDeptCd)
    }

    // 검사의뢰조회 화면에서 "고객" 필터로 특정 고객(custCd) 하나를 선택했을 때,
    // 그 고객의 cust_div_cd(고객구분코드)에 따라 조회 범위를 다르게 적용한다.
    //  - CSDV_DA(직접거래처): 선택한 고객 자신이 직접거래처이므로, 그 밑에서 같은 직접거래처를 쓰는
    //    재수탁거래처(하위 병원)까지 모두 포함해서 넓게 조회해야 하므로 direct_acct_cd 조건으로 전환한다.
    //  - CSDV_RA(재수탁거래처): 선택한 고객이 다른 직접거래처에 속한 하위 고객이므로, 같은 직접거래처를
    //    쓰는 다른 병원의 데이터가 섞이지 않도록 cust_cd 조건 그대로 좁게 조회한다.
    private suspend fun resolveCustCdSearchScope(searchParam: PatientSearchParam): PatientSearchParam {
        val selectedCustCd = searchParam.custCd?.takeIf { it.isNotBlank() } ?: return searchParam

        val selectedCust = salesServiceClient.getCustList(custCds = listOf(selectedCustCd))
            ?.firstOrNull { it.custCd == selectedCustCd }
            ?: return searchParam

        return if (selectedCust.custDivCd == "CSDV_DA") {
            searchParam.copy(custCd = null, directAcctCd = selectedCustCd)
        } else {
            searchParam
        }
    }

    // 검사의뢰등록, 검사의뢰조회 공통 inner 조회조건
    private suspend fun enrichSearchParamWithCustCds(
        searchParamInput: PatientSearchParam,
    ): PatientSearchParam {
        val searchParam = resolveCustCdSearchScope(searchParamInput)
        var custCdsFromCust = emptyList<String>()
        var directAcctCdsFromCust = emptyList<String>()
        var directAcctCdsFromAutoComplete = emptyList<String>()
        var custCdsFromSalesPic = emptyList<String>()
        var creators = emptyList<String>()
        // 1. directAcct autocomplete (directAcctCdNm) - 2-step like sales rep search
        if (!searchParam.directAcctCdNm.isNullOrBlank()) {
            directAcctCdsFromAutoComplete = (salesServiceClient.getDirectAcctAutoCompleteList(
                directAcctCdNm = searchParam.directAcctCdNm
            ) ?: emptyList()).mapNotNull { it.directAcctCd }.distinct()
        }

        // 2. sales custmst inner (custCdNm, deptCd) - lightweight ID-only call
        // deptCd 단독 조건(영업소만 선택, 고객 미지정)은 "그 영업소 소속 고객 전체"로 조회범위를 넓히기 위한
        // 목적이다. 하지만 검사의뢰조회 화면의 "고객" 필터로 이미 특정 고객(custCd)이나 직접거래처
        // (directAcctCd, resolveCustCdSearchScope에서 세팅됨)가 명시적으로 선택된 상태라면, 그 자체로
        // 조회범위가 이미 확정된 것이므로 deptCd 기준의 고객목록으로 다시 AND 제약을 걸면 안 된다.
        // (걸면 선택한 직접거래처/고객이 다른 영업소 소속 재수탁거래처를 가진 경우 그 데이터가 누락됨)
        val hasExplicitCustSelection = !searchParam.custCd.isNullOrBlank() || !searchParam.directAcctCd.isNullOrBlank()
        if (!searchParam.custCdNm.isNullOrBlank() || (!searchParam.deptCd.isNullOrBlank() && !hasExplicitCustSelection)) {
            val custIdResponses = salesServiceClient.getCustList(
                custCdNm = searchParam.custCdNm,
                bzoffiCd = searchParam.deptCd
            ) ?: emptyList()
            custCdsFromCust = custIdResponses.mapNotNull { it.custCd }
            directAcctCdsFromCust = custIdResponses.mapNotNull { it.directAcctCd }
        }

        // 3. sales salsInfo inner (empUserId, empUserIdNm)
        if (!searchParam.empUserId.isNullOrBlank() || !searchParam.empUserIdNm.isNullOrBlank()) {
            val empUserIds = mutableListOf<String>()

            // Step 1: 영업담당자 자동완성 미선택 like 검색시 empUserIds autoCompleteList 통해 empUserIds 만듬
            if (!searchParam.empUserIdNm.isNullOrBlank()) {
                val salsPicAutoCompleteResponses = salesServiceClient.getSalsPicAutoCompleteList(
                    empUserIdNm = searchParam.empUserIdNm
                ) ?: emptyList()
                empUserIds.addAll(salsPicAutoCompleteResponses.map { it.empUserId })
            }

            // 해당 영업담당자들의 custCds 취합
            if (empUserIds.isNotEmpty()) {
                val salsPicResponses = salesServiceClient.getSalsPicList(
                    empUserIds = empUserIds.distinct(),  // IN query
                    empUserId = searchParam.empUserId   // eq query
                ) ?: emptyList()
                custCdsFromSalesPic = salsPicResponses.mapNotNull { it.custCd }.distinct()
            }
        }

        // 4. custMst 조건조회 salsPic 조건조회로 모은 custCds 취합, directAcct autocomplete + custMst 조건조회로 가져온 directAcctCds 취합
        val allCustCds = (custCdsFromCust + custCdsFromSalesPic).distinct()
        val allDirectAcctCds = (directAcctCdsFromAutoComplete + directAcctCdsFromCust).distinct()

        // 5: 등록자 자동완성 미선택 like 검색시 userAutoCompleteList 통해 creators 만듬
        if (!searchParam.creatorNm.isNullOrBlank()) {
            val userAutoCompleteResponses = baseServiceClient.getUserAutoCompleteList(
                creatorNm = searchParam.creatorNm
            ) ?: emptyList()
            creators = userAutoCompleteResponses.mapNotNull { it.userId }.distinct()
        }

        // 6. 조건이 하나라도 있으면 searchParam에 반영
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

    // 환자 목록에 고객/영업소 정보 치환
    private suspend fun enrichPatientsWithCustomerInfo(patients: List<PatientListInfo>): List<PatientListInfo> {
        if (patients.isEmpty()) return emptyList()

        // 환자 테이블 directAcctCd,custCd unique list
        val allCustCds = (patients.map { it.directAcctCd } + patients.map { it.custCd }).distinct()

        // 조회된 unique 값들의 nm 치환용으로 재호출
        val custResponses = if (allCustCds.isNotEmpty()) {
            salesServiceClient.getCustList(custCds = allCustCds) ?: emptyList()
        } else {
            emptyList()
        }

        // sals-service cust_mst custCd-custNm 맵핑
        val custMap = custResponses.associate { it.custCd to it.custNm }

        // sals-service cust_mst bzoffiCd list 추출
        val bzoffiCds = custResponses.mapNotNull { it.bzoffiCd }.distinct()

        // base-service deptCd-deptNm 맵핑
        val bzoffiMap = if (bzoffiCds.isNotEmpty()) {
            baseServiceClient.getDepartmentsByIds(bzoffiCds)
                ?.associate { it.deptCd to it.deptNm }  // Map: bzoffiCd -> bzoffiNm (deptNm)
                ?: emptyMap()
        } else {
            emptyMap()
        }

        // sals-service cust_mst cust_cd - bzoffiCd 맵핑
        val custBzoffiMap = custResponses.associate { it.custCd to it.bzoffiCd }

        // directAcctCd -> directAcctNm, custCd -> custNm, and bzoffiCd -> bzoffiNm 치환
        return patients.map { patient ->
            val bzoffiCd = custBzoffiMap[patient.custCd]
            patient.copy(
                directAcctNm = custMap[patient.directAcctCd],
                custNm = custMap[patient.custCd],
                bzoffiCd = bzoffiCd,
                bzoffiNm = bzoffiCd?.let { bzoffiMap[it] }
            )
        }
    }

    private suspend fun enrichPatientDocumentStatusWithCustInfo(
        patients: List<PatientDocumentStatusInfo>
    ): List<PatientDocumentStatusInfo> {
        if (patients.isEmpty()) return emptyList()

        // 환자 테이블 directAcctCd,custCd unique list
        val allCustCds = (patients.map { it.directAcctCd } + patients.map { it.custCd }).distinct()

        // 조회된 unique 값들의 nm 치환용으로 재호출
        val custResponses = if (allCustCds.isNotEmpty()) {
            salesServiceClient.getCustList(custCds = allCustCds) ?: emptyList()
        } else {
            emptyList()
        }

        // sals-service cust_mst custCd-custNm 맵핑
        val custMap = custResponses.associate { it.custCd to it.custNm }

        // sals-service cust_mst bzoffiCd list 추출
        val bzoffiCds = custResponses.mapNotNull { it.bzoffiCd }.distinct()

        // base-service deptCd-deptNm 맵핑
        val bzoffiMap = if (bzoffiCds.isNotEmpty()) {
            baseServiceClient.getDepartmentsByIds(bzoffiCds)
                ?.associate { it.deptCd to it.deptNm }  // Map: bzoffiCd -> bzoffiNm (deptNm)
                ?: emptyMap()
        } else {
            emptyMap()
        }

        // sals-service cust_mst cust_cd - bzoffiCd 맵핑
        val custBzoffiMap = custResponses.associate { it.custCd to it.bzoffiCd }

        // directAcctCd -> directAcctNm, custCd -> custNm, and bzoffiCd -> bzoffiNm 치환
        return patients.map { patient ->
            val bzoffiCd = custBzoffiMap[patient.custCd]
            patient.copy(
                directAcctNm = custMap[patient.directAcctCd],
                custNm = custMap[patient.custCd],
                bzoffiCd = bzoffiCd,
                bzoffiNm = bzoffiCd?.let { bzoffiMap[it] }
            )
        }
    }

    @Transactional(readOnly = true)
    override suspend fun getPatientList(searchParam: PatientSearchParam, auth: AuthenticationAdmin): List<PatientListResponse> {
        val roleFilteredParam = applyRoleBasedFilter(searchParam, auth)
        val finalSearchParam = enrichSearchParamWithCustCds(roleFilteredParam)
        val patients = patientCustomRepository.findPatients(finalSearchParam)
        val enrichedPatients = enrichPatientsWithCustomerInfo(patients)
        val systemCodeMaps = fetchSystemCodeMaps()
        return enrichedPatients.map { patient ->
            patientMapper.toListResponse(patient.copy(
                tstReqStatNm = patient.tstReqStatCd?.let { systemCodeMaps.tstReqStatNameByCd[it] ?: it }
            ))
        }
    }

    @Transactional(readOnly = true)
    override suspend fun getPatientPage(
        searchParam: PatientSearchParam,
        pageable: Pageable,
        auth: AuthenticationAdmin
    ): Page<PatientListResponse> {
        val roleFilteredParam = applyRoleBasedFilter(searchParam, auth)
        val finalSearchParam = enrichSearchParamWithCustCds(roleFilteredParam)

        // 전체 건수 조회
        val total = patientCustomRepository.countPatients(finalSearchParam)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)

        // 페이징된 데이터 조회
        val patients = patientCustomRepository.findPatients(finalSearchParam, pageable)
        val enrichedPatients = enrichPatientsWithCustomerInfo(patients)
        val systemCodeMaps = fetchSystemCodeMaps()

        // PageImpl 생성 후 반환
        return PageImpl(
            enrichedPatients.map { patient ->
                patientMapper.toListResponse(patient.copy(
                    tstReqStatNm = patient.tstReqStatCd?.let { systemCodeMaps.tstReqStatNameByCd[it] ?: it }
                ))
            },
            pageable,
            total
        )
    }

    @Transactional(readOnly = true)
    override suspend fun getPatientDetail(patientId: String): PatientDetailResponse {
        val patientDetail = patientCustomRepository.findPatientDetailById(patientId)
            ?: throw IllegalArgumentException("Patient not found: $patientId")
        return patientMapper.toDetailResponse(patientDetail)
    }

    override suspend fun updatePatient(
        patientId: String,
        command: PatientUpdateCommand,
        updater: String
    ): String {
        val patient = patientRepository.findById(patientId)
            ?: throw IllegalArgumentException("Patient not found: $patientId")
        patient.update(command, updater)
        patientRepository.save(patient)
        return patientId
    }

    override suspend fun updatePatientFileGroup(
        patientId: String,
        fileGroupId: String?,
        updater: String,
        reqRegYn: Boolean?,
        agmtRegYn: Boolean?,
    ): String {
        val patient = patientRepository.findById(patientId)
            ?: throw IllegalArgumentException("Patient not found: $patientId")
        patient.updateAtchFileGrupId(fileGroupId, updater, reqRegYn, agmtRegYn)
        patientRepository.save(patient)
        return patientId
    }

    @Transactional(readOnly = true)
    override suspend fun getPatientDocumentStatusPage(
        searchParam: PatientDocumentSearchParam,
        pageable: Pageable,
        auth: AuthenticationAdmin
    ): Page<PatientDocumentStatusResponse> {
        val filteredParam = if (auth.roleCodes.contains("RO_SLCP")) {
            val userDeptCd = baseServiceClient.getUser(auth.adminId)?.deptCd
            if (userDeptCd != null) {
                val custCds = salesServiceClient.getCustList(bzoffiCd = userDeptCd)
                    ?.mapNotNull { it.custCd } ?: emptyList()
                searchParam.copy(custCds = custCds)
            } else searchParam
        } else searchParam
        val total = patientCustomRepository.countPatientDocumentStatus(filteredParam)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)

        val patients = patientCustomRepository.findPatientDocumentStatus(filteredParam, pageable)
        val enrichedPatients = enrichPatientDocumentStatusWithCustInfo(patients)

        // 의뢰서/동의서는 더 이상 csy_atch_file(온프레미스 첨부파일)에서 가져오지 않는다.
        // 보관 주체가 LIMS(S3) 로 넘어갔고, ARIS 는 tst_scm.rbs_tst_doc 매핑만 보관한다.
        //
        // 의뢰마다 조회하면 N+1 이 되므로 (의뢰일자, 의뢰번호) 쌍으로 한 번에 가져온다.
        val tstReqPairs = enrichedPatients.mapNotNull { patient ->
            val tstReqDt = patient.tstReqDt?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            val tstReqNo = patient.tstReqNo?.toLongOrNull()
            if (tstReqDt != null && tstReqNo != null) tstReqDt to tstReqNo else null
        }.distinct()

        val docsByRequest = tstDocCustomRepository.findByTstReqPairs(tstReqPairs)
            .groupBy { it.tstReqDt to it.tstReqNo }

        val responses = enrichedPatients.map { patient ->
            val response = patientMapper.toPatientDocumentStatusResponse(patient)

            val tstReqDt = patient.tstReqDt?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            val tstReqNo = patient.tstReqNo?.toLongOrNull()
            val docs = if (tstReqDt != null && tstReqNo != null) {
                docsByRequest[tstReqDt to tstReqNo] ?: emptyList()
            } else {
                emptyList()
            }

            // 등록여부도 rbs_patient 플래그가 아니라 실제 매핑 존재로 판정한다.
            // 통합문서(TST_REQ_DOC_12)는 의뢰서·동의서 양쪽에 모두 포함된다.
            val docDivCodes = docs.map { it.docDivCd }.toSet()

            response.copy(
                reqRegYn = docDivCodes.any { it in TstDocDivision.requestFormCodes },
                agmtRegYn = docDivCodes.any { it in TstDocDivision.consentFormCodes },
                genomeRegNo = if (tstReqDt != null && tstReqNo != null) {
                    if (patient.directAcctCd == "G010000") {
                        val bar = patient.directAcctBar?.takeIf { it.length == 15 }
                        if (bar != null) {
                            val datePart = bar.take(8)
                            val numStr = bar.drop(8)
                            "${datePart}-${numStr.take(3)}-${numStr.drop(3).padStart(4, '0')}"
                        } else {
                            computeGenomeRegNo(tstReqDt, tstReqNo)
                        }
                    } else {
                        computeGenomeRegNo(tstReqDt, tstReqNo)
                    }
                } else null,
                files = docs.map {
                    PatientDocumentFileDto(
                        tstDocId = it.tstDocId,
                        docDivCd = it.docDivCd,
                        docSeq = it.docSeq,
                        orgFileName = it.orgFileNm ?: it.objKey.substringAfterLast('/')
                    )
                }
            )
        }

        return PageImpl(
            responses,
            pageable,
            total
        )
    }

    // Hst

    @Transactional(readOnly = true)
    override suspend fun getPatientHstPage(
        searchParam: PatientHstSearchParam,
        pageable: Pageable
    ): Page<PatientHstListResponse> {

        // 전체 건수 조회
        val total = patientHstCustomRepository.countPatientHsts(searchParam)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)

        // 페이징된 데이터 조회
        val patientHsts = patientHstCustomRepository.findPatientHsts(searchParam, pageable)
        val enrichedPatientHsts = enrichPatientHstsWithCustomerInfo(patientHsts)

        // PageImpl 생성 후 반환
        return PageImpl(
            enrichedPatientHsts.map(patientHstMapper::toHstListResponse),
            pageable,
            total
        )
    }

    private suspend fun enrichPatientHstsWithCustomerInfo(patientHsts: List<PatientHstListInfo>): List<PatientHstListInfo> {
        if (patientHsts.isEmpty()) return emptyList()

        // 환자 테이블 directAcctCd,custCd unique list
        val allCustCds = (patientHsts.map { it.directAcctCd } + patientHsts.mapNotNull { it.custCd }).distinct()

        // 조회된 unique 값들의 nm 치환용으로 재호출
        val custResponses = if (allCustCds.isNotEmpty()) {
            salesServiceClient.getCustList(custCds = allCustCds) ?: emptyList()
        } else {
            emptyList()
        }

        // sals-service cust_mst custCd-custNm 맵핑
        val custMap = custResponses.associate { it.custCd to it.custNm }

        // directAcctCd -> directAcctNm, custCd -> custNm
        return patientHsts.map { patientHst ->
            patientHst.copy(
                directAcctNm = custMap[patientHst.directAcctCd],
                custNm = patientHst.custCd?.let { custMap[it] },
            )
        }
    }

    private suspend fun fetchSystemCodeMaps(): SystemCodeMaps {
        val systemCodes = baseServiceClient.getChildrenSystemCodes(listOf("RQST")) ?: emptyMap()
        val tstReqStatNameByCd = systemCodes["RQST"]?.associate { it.cd to it.cdNm } ?: emptyMap()
        return SystemCodeMaps(tstReqStatNameByCd)
    }

    @Transactional(readOnly = true)
    override suspend fun batchLookupPatients(keys: List<PatientBatchLookupKey>): List<PatientBatchLookupResult> {
        if (keys.isEmpty()) return emptyList()
        val pairs = keys.map { Pair(it.tstReqDt, it.tstReqNo) }
        val patients = patientCustomRepository.findPatientsByTstReqDtAndTstReqNoPairs(pairs)
        return patients.map { PatientBatchLookupResult(it.tstReqDt, it.tstReqNo, it.patientId, it.atchFileGrupId) }
    }

    data class SystemCodeMaps(
        val tstReqStatNameByCd: Map<String, String>
    )

}