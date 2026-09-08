package com.idrsys.ailis.base.application.dto.request.userlog

import org.springdoc.core.annotations.ParameterObject

@ParameterObject
data class LoginLogSearchParam(
    val startDate: String? = null,
    val endDate: String? = null,
    val userNm: String? = null
)
