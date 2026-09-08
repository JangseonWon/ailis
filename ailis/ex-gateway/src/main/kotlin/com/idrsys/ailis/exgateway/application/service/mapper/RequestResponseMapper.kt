package com.idrsys.ailis.exgateway.application.service.mapper

import com.idrsys.ailis.exgateway.application.dto.inner.*
import com.idrsys.ailis.exgateway.application.dto.request.RequestCommand
import com.idrsys.ailis.exgateway.application.dto.response.*
import com.idrsys.ailis.exgateway.shared.exception.InternalServerException
import org.springframework.stereotype.Component
import java.time.LocalDateTime

@Component
class RequestResponseMapper {

    suspend fun toResponse(
        innerExReq: ExternalRequestCommand,
        innerTstItm: TestItemResponse,
        innerRefItm: List<TestItemRefResponse>?,
        organization: InnerOrganizationResponse,
        command: RequestCommand
    ): RequestResponse {
        val refItemMap = innerRefItm?.associateBy { it.refCd } ?: emptyMap()

        return RequestResponse(
            id = innerExReq.apiReqStgId
                ?: throw InternalServerException("의뢰 생성 응답에 ID가 없습니다."),
            department = innerExReq.mediSbjtNm,
            ward = innerExReq.sikRoom,
            physician = innerExReq.drNm,
            genomePrice = command.genomePrice,
            labsPrice = command.labsPrice,
            memo = innerExReq.memo,
            createAt = innerExReq.createDtime ?: LocalDateTime.now(),
            organization = RequestOrganizationResponse.from(organization, command),
            patient = RequestPatientResponse(
                serial = innerExReq.hospChartNo,
                name = innerExReq.patNm,
                sex = innerExReq.patGenderCd?.removeGenderPrefix(),
                birth = innerExReq.patBday,
                age = innerExReq.patAge
            ),
            service = RequestServiceResponse(
                code = innerTstItm.tstCd,
                serial = innerExReq.custTstCd,
                nameKr = innerTstItm.tstNm
            ),
            sample = RequestSampleResponse(
                serial = innerExReq.custTstReqNo,
                count = command.sample.count,
                samplingOn = innerExReq.spcmTakeDt
            ),
            extensions = command.extensions?.takeIf { it.isNotEmpty() }?.map {
                RequestExtensionResponse(
                    code = it.code,
                    nameKr = refItemMap[it.code]?.refNm,
                    value = it.value
                )
            }
        )
    }

    /**
     * 목록 조회용 매퍼
     */
    fun toListResponse(inner: InnerRequestCommand): RequestResponse {
        return RequestResponse(
            id = inner.id,
            department = inner.department,
            ward = inner.ward,
            physician = inner.physician,
            genomePrice = inner.genomePrice,
            labsPrice = inner.labsPrice,
            memo = inner.memo,
            createAt = inner.createAt,
            organization = RequestOrganizationResponse(
                serial = inner.organization.serial,
                name = inner.organization.name,
                registrationNumber = inner.organization.registrationNumber,
                nursingNumber = inner.organization.nursingNumber,
                branchCode = inner.organization.branchCode,
                branchName = inner.organization.branchName,
                employeeId = inner.organization.employeeId,
                employeeName = inner.organization.employeeName,
                employeePhone = inner.organization.employeePhone,
                createAt = inner.organization.createAt
            ),
            patient = RequestPatientResponse(
                serial = inner.patient.serial,
                name = inner.patient.name,
                sex = inner.patient.sex?.removeGenderPrefix(),
                birth = inner.patient.birth,
                age = inner.patient.age
            ),
            service = RequestServiceResponse(
                code = inner.service.code,
                serial = inner.service.serial,
                nameKr = inner.service.nameKr
            ),
            sample = RequestSampleResponse(
                serial = inner.sample.serial,
                count = inner.sample.count,
                samplingOn = inner.sample.samplingOn,
            ),
            extensions = inner.extensions?.map {
                RequestExtensionResponse(
                    code = it.code,
                    nameKr = it.nameKr,
                    nameEn = it.nameEn,
                    value = it.value
                )
            }
        )
    }

    /**
     * 상세 조회용 매퍼
     */
    suspend fun toDetailResponse(
        inner: InnerRequestCommand,
        innerTstItm: TestItemResponse,
        innerRefItm: List<TestItemRefResponse>?,
        organization: InnerOrganizationResponse,
    ): RequestResponse {
        val refItemMap = innerRefItm?.associateBy { it.refCd } ?: emptyMap()

        return RequestResponse(
            id = inner.id,
            department = inner.department,
            ward = inner.ward,
            physician = inner.physician,
            genomePrice = inner.genomePrice,
            labsPrice = inner.labsPrice,
            memo = inner.memo,
            createAt = inner.createAt,
            organization = RequestOrganizationResponse.fromInner(organization, inner),
            patient = RequestPatientResponse(
                serial = inner.patient.serial,
                name = inner.patient.name,
                sex = inner.patient.sex?.removeGenderPrefix(),
                birth = inner.patient.birth,
                age = inner.patient.age
            ),
            service = RequestServiceResponse(
                code = inner.service.code,
                serial = inner.service.serial,
                nameKr = innerTstItm.tstNm
            ),
            sample = RequestSampleResponse(
                serial = inner.sample.serial,
                count = inner.sample.count,
                samplingOn = inner.sample.samplingOn,
            ),
            extensions = inner.extensions?.map {
                RequestExtensionResponse(
                    code = it.code,
                    nameKr = refItemMap[it.code]?.refNm ?: it.nameKr,
                    nameEn = refItemMap[it.code]?.refEngNm ?: it.nameEn,
                    value = it.value
                )
            }
        )
    }

    private fun String.removeGenderPrefix(): String =
        when (this) {
            "GD_M" -> "M"
            "GD_FM" -> "F"
            else -> this
        }
}
