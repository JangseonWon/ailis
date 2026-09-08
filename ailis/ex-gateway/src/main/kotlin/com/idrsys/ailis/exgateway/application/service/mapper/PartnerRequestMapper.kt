package com.idrsys.ailis.exgateway.application.service.mapper

import com.idrsys.ailis.exgateway.application.dto.inner.*
import com.idrsys.ailis.exgateway.application.dto.request.ExtensionValueBySeverance
import com.idrsys.ailis.exgateway.application.dto.request.RequestCommandBySeverance
import com.idrsys.ailis.exgateway.application.dto.response.ExtensionInfoBySeverance
import com.idrsys.ailis.exgateway.application.dto.response.PatientInfoBySeverance
import com.idrsys.ailis.exgateway.application.dto.response.RequestResponseBySeverance
import com.idrsys.ailis.exgateway.application.dto.response.SampleInfoBySeverance
import com.idrsys.ailis.exgateway.shared.exception.InternalServerException
import org.springframework.stereotype.Component

@Component
class PartnerRequestMapper {
    /**
     * 신촌세브란스 연동용 응답 매퍼
     */
    suspend fun toResponse(
        innerExReq: ExternalRequestCommand,
        innerTstItm: TestItemResponse,
        innerRefItm: List<TestItemRefResponse>?,
        command: RequestCommandBySeverance
    ): RequestResponseBySeverance {
        return RequestResponseBySeverance(
            id = innerExReq.apiReqStgId
                ?: throw InternalServerException("의뢰 생성 응답에 ID가 없습니다."),
            serial = innerExReq.custTstCd,
            sample = SampleInfoBySeverance(
                serial = innerExReq.custTstReqNo,
                patient = PatientInfoBySeverance(
                    serial = innerExReq.hospChartNo,
                    sex = innerExReq.patGenderCd?.removeGenderPrefix(),
                    name = innerExReq.patNm,
                    birthYear = innerExReq.patBday?.year,
                    birthMonth = innerExReq.patBday?.monthValue,
                    birthDay = innerExReq.patBday?.dayOfMonth,
                    department = innerExReq.mediSbjtNm,
                    ward = innerExReq.sikRoom,
                    physician = innerExReq.drNm
                ),
                type = innerExReq.spcmCd,
                age = innerExReq.patAge,
                sampling = innerExReq.spcmTakeDt,
                id = innerExReq.tstReqNo
            ),
            extensions = command.extensions?.map {
                ExtensionInfoBySeverance(
                    id = it.id,
                    value = it.value
                )
            }
        )
    }

    /**
     * 신촌세브란스 연동용 Extensions 변환
     */
    fun toInnerExtensionsFromSeverance(extensions: List<ExtensionValueBySeverance>?): List<InnerRequestExtensions>? {
        return extensions?.map {
            InnerRequestExtensions(
                refCd = it.id,
                refCont = it.value
            )
        }
    }

    private fun String.removeGenderPrefix(): String =
        when (this) {
            "GD_M" -> "M"
            "GD_FM" -> "F"
            else -> this
        }
}