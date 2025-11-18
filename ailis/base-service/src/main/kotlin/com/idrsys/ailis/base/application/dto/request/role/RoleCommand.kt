package com.idrsys.ailis.base.application.dto.request.role

data class RoleRegisterCommand(
    val roleAuthMpgId: Long? = null,
    val roleCd: String,
    val roleDivCd: String? = null,
    val roleTypeCd: String,
    val authCdList: List<String>? = emptyList()
)