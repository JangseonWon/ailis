package com.idrsys.ailis.base.application.dto.request.sms

import org.springdoc.core.annotations.ParameterObject

@ParameterObject
data class SmsLogSearchParam(
    val patNm: String? = null,
    val custNm: String? = null,
    val smsMsg: String? = null,
    val sendSuccYn: Boolean? = null,
    val startDate: String? = null,
    val endDate: String? = null,
)
