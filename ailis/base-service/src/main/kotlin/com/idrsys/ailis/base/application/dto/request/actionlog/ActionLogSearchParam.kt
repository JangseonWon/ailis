package com.idrsys.ailis.base.application.dto.request.actionlog

import org.springdoc.core.annotations.ParameterObject

@ParameterObject
data class ActionLogSearchParam(
    val userNm: String? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val scrnNm: String? = null
)
