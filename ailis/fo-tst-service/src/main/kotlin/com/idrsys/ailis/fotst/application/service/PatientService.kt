package com.idrsys.ailis.fotst.application.service

import com.idrsys.ailis.fotst.application.dto.query.PatientDocumentStatusInfo
import com.idrsys.ailis.fotst.application.dto.query.PatientListInfo
import com.idrsys.ailis.fotst.application.dto.request.patient.PatientDocumentSearchParam
import com.idrsys.ailis.fotst.application.dto.request.patient.PatientSearchParam
import com.idrsys.ailis.fotst.application.dto.request.patient.PatientUpdateCommand
import com.idrsys.ailis.fotst.application.dto.response.PatientDetailResponse
import com.idrsys.ailis.fotst.application.dto.response.PatientDocumentFileDto
import com.idrsys.ailis.fotst.application.dto.response.PatientDocumentStatusResponse
import com.idrsys.ailis.fotst.application.dto.response.PatientListResponse
import com.idrsys.ailis.fotst.application.required.external.BaseServicePort
import com.idrsys.ailis.fotst.application.required.external.SalesServicePort
import com.idrsys.ailis.fotst.application.required.repository.patient.PatientCustomRepository
import com.idrsys.ailis.fotst.application.required.repository.patient.PatientRepository
import com.idrsys.ailis.fotst.application.usecase.PatientUseCase
import com.idrsys.ailis.fotst.shared.mapper.PatientMapper
import com.idrsys.ailis.fotst.shared.vo.AuthenticationAdmin
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = false)
class PatientService(
    private val patientCustomRepository: PatientCustomRepository,
    private val patientRepository: PatientRepository,
    private val baseServiceClient: BaseServicePort,
    private val salesServiceClient: SalesServicePort,
    private val patientMapper: PatientMapper
) : PatientUseCase {

    private suspend fun applyRoleBasedFilter(searchParam: PatientSearchParam, auth: AuthenticationAdmin): PatientSearchParam {
        if (!auth.roleCodes.contains("RO_SLCP")) return searchParam
        val userDeptCd = baseServiceClient.getUser(auth.userId)?.deptCd ?: return searchParam
        return searchParam.copy(deptCd = userDeptCd)
    }

    private suspend fun enrichSearchParamWithCustCds(searchParam: PatientSearchParam): PatientSearchParam {
        var custCdsFromCust = emptyList<String>()
        var directAcctCdsFromCust = emptyList<String>()
        var directAcctCdsFromAutoComplete = emptyList<String>()
        var custCdsFromSalesPic = emptyList<String>()
        var creators = emptyList<String>()

        if (!searchParam.directAcctCdNm.isNullOrBlank()) {
            directAcctCdsFromAutoComplete = (salesServiceClient.getDirectAcctAutoCompleteList(
                directAcctCdNm = searchParam.directAcctCdNm
            ) ?: emptyList()).mapNotNull { it.directAcctCd }.distinct()
        }

        if (!searchParam.custCdNm.isNullOrBlank() || !searchParam.deptCd.isNullOrBlank()) {
            val custIdResponses = salesServiceClient.getCustList(
                custCdNm = searchParam.custCdNm,
                bzoffiCd = searchParam.deptCd
            ) ?: emptyList()
            custCdsFromCust = custIdResponses.mapNotNull { it.custCd }
            directAcctCdsFromCust = custIdResponses.mapNotNull { it.directAcctCd }
        }

        if (!searchParam.empUserId.isNullOrBlank() || !searchParam.empUserIdNm.isNullOrBlank()) {
            val empUserIds = mutableListOf<String>()

            if (!searchParam.empUserIdNm.isNullOrBlank()) {
                val salsPicAutoCompleteResponses = salesServiceClient.getSalsPicAutoCompleteList(
                    empUserIdNm = searchParam.empUserIdNm
                ) ?: emptyList()
                empUserIds.addAll(salsPicAutoCompleteResponses.map { it.empUserId })
            }

            if (empUserIds.isNotEmpty()) {
                val salsPicResponses = salesServiceClient.getSalsPicList(
                    empUserIds = empUserIds.distinct(),
                    empUserId = searchParam.empUserId
                ) ?: emptyList()
                custCdsFromSalesPic = salsPicResponses.mapNotNull { it.custCd }.distinct()
            }
        }

        val allCustCds = (custCdsFromCust + custCdsFromSalesPic).distinct()
        val allDirectAcctCds = (directAcctCdsFromAutoComplete + directAcctCdsFromCust).distinct()

        if (!searchParam.creatorNm.isNullOrBlank()) {
            val userAutoCompleteResponses = baseServiceClient.getUserAutoCompleteList(
                creatorNm = searchParam.creatorNm
            ) ?: emptyList()
            creators = userAutoCompleteResponses.mapNotNull { it.userId }.distinct()
        }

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

    private suspend fun enrichPatientsWithCustomerInfo(patients: List<PatientListInfo>): List<PatientListInfo> {
        if (patients.isEmpty()) return emptyList()

        val allCustCds = (patients.map { it.directAcctCd } + patients.map { it.custCd }).distinct()

        val custResponses = if (allCustCds.isNotEmpty()) {
            salesServiceClient.getCustList(custCds = allCustCds) ?: emptyList()
        } else {
            emptyList()
        }

        val custMap = custResponses.associate { it.custCd to it.custNm }
        val bzoffiCds = custResponses.mapNotNull { it.bzoffiCd }.distinct()

        val bzoffiMap = if (bzoffiCds.isNotEmpty()) {
            baseServiceClient.getDepartmentsByIds(bzoffiCds)
                ?.associate { it.deptCd to it.deptNm }
                ?: emptyMap()
        } else {
            emptyMap()
        }

        val custBzoffiMap = custResponses.associate { it.custCd to it.bzoffiCd }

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

        val allCustCds = (patients.map { it.directAcctCd } + patients.map { it.custCd }).distinct()

        val custResponses = if (allCustCds.isNotEmpty()) {
            salesServiceClient.getCustList(custCds = allCustCds) ?: emptyList()
        } else {
            emptyList()
        }

        val custMap = custResponses.associate { it.custCd to it.custNm }
        val bzoffiCds = custResponses.mapNotNull { it.bzoffiCd }.distinct()

        val bzoffiMap = if (bzoffiCds.isNotEmpty()) {
            baseServiceClient.getDepartmentsByIds(bzoffiCds)
                ?.associate { it.deptCd to it.deptNm }
                ?: emptyMap()
        } else {
            emptyMap()
        }

        val custBzoffiMap = custResponses.associate { it.custCd to it.bzoffiCd }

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
        return enrichedPatients.map(patientMapper::toListResponse)
    }

    @Transactional(readOnly = true)
    override suspend fun getPatientPage(
        searchParam: PatientSearchParam,
        pageable: Pageable,
        auth: AuthenticationAdmin
    ): Page<PatientListResponse> {
        val roleFilteredParam = applyRoleBasedFilter(searchParam, auth)
        val finalSearchParam = enrichSearchParamWithCustCds(roleFilteredParam)

        val total = patientCustomRepository.countPatients(finalSearchParam)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)

        val patients = patientCustomRepository.findPatients(finalSearchParam, pageable)
        val enrichedPatients = enrichPatientsWithCustomerInfo(patients)

        return PageImpl(enrichedPatients.map(patientMapper::toListResponse), pageable, total)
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
        updater: String
    ): String {
        val patient = patientRepository.findById(patientId)
            ?: throw IllegalArgumentException("Patient not found: $patientId")
        patient.updateAtchFileGrupId(fileGroupId, updater)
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
            val userDeptCd = baseServiceClient.getUser(auth.userId)?.deptCd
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

        val fileGroupIds = enrichedPatients.mapNotNull { it.atchFileGrupId }
        val fileGroups = if (fileGroupIds.isNotEmpty()) {
            baseServiceClient.getAttachedFilesByGroupList(fileGroupIds) ?: emptyList()
        } else {
            emptyList()
        }
        val fileGroupMap = fileGroups.associate { it.atchFileGrupId to it.files }

        val responses = enrichedPatients.map { patient ->
            val response = patientMapper.toPatientDocumentStatusResponse(patient)
            val files = fileGroupMap[patient.atchFileGrupId]
            response.copy(files = files?.map { PatientDocumentFileDto(it.atchFileId, it.addInfoCd) } ?: emptyList())
        }

        return PageImpl(responses, pageable, total)
    }
}
