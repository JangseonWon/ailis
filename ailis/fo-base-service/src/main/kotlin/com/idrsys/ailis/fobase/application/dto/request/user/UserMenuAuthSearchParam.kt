package com.idrsys.ailis.fobase.application.dto.request.user

import org.springdoc.core.annotations.ParameterObject
import io.swagger.v3.oas.annotations.Parameter

@ParameterObject
data class UserMenuAuthSearchParam(
    @Parameter(description = "사용자명", example = "홍길동")
    val userNm: String? = null,
    @Parameter(description = "메뉴명", example = "메뉴1")
    val menuNm: String? = null
)
