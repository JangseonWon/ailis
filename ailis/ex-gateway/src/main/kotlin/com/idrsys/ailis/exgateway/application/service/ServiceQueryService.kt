package com.idrsys.ailis.exgateway.application.service

import com.idrsys.ailis.exgateway.application.dto.inner.InnerExtensionResponse
import com.idrsys.ailis.exgateway.application.dto.inner.InnerSampleTypeResponse
import com.idrsys.ailis.exgateway.application.dto.inner.InnerServiceSearchParam
import com.idrsys.ailis.exgateway.application.dto.request.ServiceSearchRequest
import com.idrsys.ailis.exgateway.application.dto.response.ServiceResponse
import com.idrsys.ailis.exgateway.application.required.external.SalesServicePort
import com.idrsys.ailis.exgateway.application.required.external.TstServicePort
import com.idrsys.ailis.exgateway.application.usecase.ServiceUseCase
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.toList
import org.springframework.stereotype.Service

@Service
class ServiceQueryService(
    private val salesServicePort: SalesServicePort,
    private val tstServicePort: TstServicePort,
) : ServiceUseCase {

    override suspend fun searchServices(custCd: String, request: ServiceSearchRequest): List<ServiceResponse> = coroutineScope {
        val param = InnerServiceSearchParam(
            userId = custCd,
            code = request.code,
            serial = request.serial,
            nameKr = request.nameKr,
            nameEn = request.nameEn
        )

        val innerResponses = salesServicePort.searchServices(param)

        // 1. 모든 검사 코드 수집
        val allServiceCodes = innerResponses.map { it.code }.distinct()

        // 2. 검사 코드들을 사용하여 확장 항목 상세 정보 일괄 조회
        val detailsMap = if (allServiceCodes.isNotEmpty()) {
            tstServicePort.findRefItemDetailByRefItemCode(allServiceCodes)
                ?.associateBy { it.tstCd } ?: emptyMap()
        } else {
            emptyMap()
        }

        // 2.1 검체 정보 조회
        val specimensMap = if (allServiceCodes.isNotEmpty()) {
            allServiceCodes.map { tstCd ->
                async { tstCd to tstServicePort.findSpecimenByTstCd(tstCd).toList() }
            }.awaitAll().toMap()
        } else {
            emptyMap()
        }

        // 3. 응답 매핑 시 정보 보강
        innerResponses.map { inner ->
            val enrichedExtensions = detailsMap[inner.code]?.refItems?.map { detail ->
                InnerExtensionResponse(
                    code = detail.refCd,
                    nameKr = detail.refNm,
                    nameEn = detail.refEngNm,
                    isRequired = detail.estlYn,
                    regex = detail.dataFormat
                )
            } ?: inner.extensions

            val enrichedSampleTypes = specimensMap[inner.code]?.map { specimen ->
                InnerSampleTypeResponse(
                    code = specimen.spcmCd,
                    serial = null,
                    nameKr = specimen.spcmNm ?: "",
                    nameEn = null
                )
            } ?: inner.sampleTypes

            ServiceResponse.from(
                inner.copy(
                    extensions = enrichedExtensions,
                    sampleTypes = enrichedSampleTypes
                )
            )
        }
    }
}
