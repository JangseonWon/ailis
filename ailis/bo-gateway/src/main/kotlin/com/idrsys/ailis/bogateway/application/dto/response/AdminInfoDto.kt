package com.idrsys.ailis.bogateway.application.dto.response

data class AdminInfoDto(
    val adminId: String,
    val email: String?,
    val adminName: String,
    val deptCd: String?,
    val deptNm: String?,
    val roleCodes: List<String> = emptyList(),
    val authorities: List<String> = emptyList()
)
