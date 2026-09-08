package com.idrsys.ailis.exgateway.application.service

import com.idrsys.ailis.exgateway.application.dto.inner.*
import com.idrsys.ailis.exgateway.application.dto.request.OrganizationCommand
import com.idrsys.ailis.exgateway.application.dto.request.OrganizationSearchParam
import com.idrsys.ailis.exgateway.application.dto.response.OrganizationResponse
import com.idrsys.ailis.exgateway.application.required.external.BaseServicePort
import com.idrsys.ailis.exgateway.application.required.external.SalesServicePort
import com.idrsys.ailis.exgateway.application.usecase.OrganizationUseCase
import com.idrsys.ailis.exgateway.infrastructure.security.ApiKeyAuthenticationFilter
import com.idrsys.ailis.exgateway.shared.exception.BadRequestException
import com.idrsys.ailis.exgateway.shared.exception.InternalServerException
import com.idrsys.ailis.exgateway.shared.exception.NotFoundException
import org.springframework.stereotype.Service

@Service
class OrganizationService(
    private val salesServicePort: SalesServicePort,
    private val baseServicePort: BaseServicePort
) : OrganizationUseCase {

    override suspend fun createOrganization(
        clientInfo: ApiKeyAuthenticationFilter.ClientInfo,
        labsOrganizationSerial: String,
        command: OrganizationCommand
    ): OrganizationResponse {
        // 영업소 조회 (branch_code → cco_dept.bzoffi_cd)
        val dept = command.branchCode?.let { branchCode ->
            baseServicePort.findDepartmentByBzoffiCd(branchCode)
                ?: throw NotFoundException("영업소를 찾을 수 없습니다: $branchCode")
        }

        val innerOrgCommand = CustRegisterWrapper(
            authId = clientInfo.organizationSerial,
            command = CustCreateCommand(
                custCd = "L0${labsOrganizationSerial}",
                custNm = command.name,
                rprsCustYn = true,
                custDivCd = "CSDV_RA",
                directAcctCd = "G010000",
                frgnAcctYn = false,
                studyProjCustYn = false,
                natnCd = "UN_KOR",
                useLangCd = "LG_KO",
                crcyCd = "CRCY_KRW",
                custStatCd = "CSST_N",
                reqPossYn = true,
                custTypeCd = "CSTP_H",
                billPublYn = false,
                billAutoPublTargetYn = false,
                addtaxInclYn = false,
                taxDivCd = "TXDV_TE",
                rprsAcctBillCombPublYn = true,
                gccStmtMethodCd = "CSMT_AT",
                spcmPickupMethodCd = "SPUM_PUCE",
                invcEmailRecpYn = false,
                outamtWritingYn = false,
                sotOutputYn = false,
                sotOutputQnty = 0,
                rstNtcnRecpYn = false,
                reqDivCd = "RQDV_NR",
                bzoffiCd = dept?.deptCd,
                branchCd = dept?.upDeptCd,
                careInstNo = command.nursingNumber,
                bizrno = command.registrationNumber,
                bzse = command.type,
                gcAcctPicId = command.employeeId,
                gcAcctPicNm = command.employeeName,
                gcAcctPicTelno = command.employeePhone
            )
        )

        val org = salesServicePort.createOrganization(innerOrgCommand)
            ?: throw InternalServerException("Failed to create organization")

        return OrganizationResponse.from(org, dept)
    }

    override suspend fun getOrganization(labsOrganizationSerial: String): OrganizationResponse {
        val serial = "L0${labsOrganizationSerial}"
        val result = salesServicePort.getOrganization(serial)

        return OrganizationResponse.from(result)
    }

    override suspend fun searchOrganizations(authId: String, param: OrganizationSearchParam): List<OrganizationResponse> {
        if (
            param.serial.isNullOrBlank() &&
            param.name.isNullOrBlank() &&
            param.registrationNumber.isNullOrBlank() &&
            param.nursingNumber.isNullOrBlank() &&
            param.branchCode.isNullOrBlank() &&
            param.branchName.isNullOrBlank() &&
            param.employeeId.isNullOrBlank() &&
            param.employeeName.isNullOrBlank() &&
            param.employeePhone.isNullOrBlank() &&
            param.type.isNullOrBlank()
        ) {
            throw BadRequestException("검색 조건이 최소 1개 이상 필요합니다.")
        }

        val cust = salesServicePort.getCustDetail(authId)
            ?: throw NotFoundException("고객 정보를 찾을 수 없습니다.")

        val innerParam = InnerOrganizationSearchParam(
            directAcctCd = cust.custCd,
            serial = param.serial?.let { "L0$it" },
            name = param.name,
            registrationNumber = param.registrationNumber,
            nursingNumber = param.nursingNumber,
            branchCode = param.branchCode,
            branchName = param.branchName,
            employeeId = param.employeeId,
            employeeName = param.employeeName,
            employeePhone = param.employeePhone,
            type = param.type
        )

        val results = salesServicePort.searchOrganizations(innerParam)
        return results.map { OrganizationResponse.from(it) }
    }

    override suspend fun deleteOrganization(labsOrganizationSerial: String) {
        return salesServicePort.deleteOrganization("L0${labsOrganizationSerial}")
    }
}
