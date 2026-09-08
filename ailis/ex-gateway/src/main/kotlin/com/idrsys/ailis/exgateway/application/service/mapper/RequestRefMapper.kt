package com.idrsys.ailis.exgateway.application.service.mapper

import com.idrsys.ailis.exgateway.application.dto.inner.InnerRequestExtensions
import com.idrsys.ailis.exgateway.application.dto.request.ExtensionValue
import com.idrsys.ailis.exgateway.application.dto.request.ExtensionValueBySeverance
import org.springframework.stereotype.Component

@Component
class RequestRefMapper {

    /**
     * 외부 요청의 Extensions를 내부 저장용 Extensions로 변환
     */
    fun toInnerExtensions(extensions: List<ExtensionValue>?): List<InnerRequestExtensions>? {
        return extensions?.map {
            InnerRequestExtensions(
                refCd = it.code,
                refCont = it.value
            )
        }
    }
}
