package com.idrsys.ailis.base.application.dto.response

import com.idrsys.ailis.base.domain.enums.ResourceMethodEnum
import java.time.LocalDateTime

data class ResourceAuthorityResponse(
    val resourceUrl: String,
    val method: ResourceMethodEnum?,
    val depth: Int,
    val authorities: Set<String>
)

data class ResourceResponse(
    val resourceId: Long,
    val resourceNm: String,
    val resourceTypeCd: String,
    val path: String,
    val depth: Int? = null,
    val selector: String? = null,
    val method: String? = null,
    val authCd: String,
    val useYn: Boolean,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime,
)