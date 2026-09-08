package com.idrsys.ailis.fobase.application.dto.request.user

data class UserSearchParam(
    val q: String? = null,
    val userId: String? = null,
    val userNm: String? = null,
    val emailAddr: String? = null,
    val moblPhno: String? = null,
    val deptCd: String? = null,
    val deptNm: String? = null,
    val deptCds: List<String>? = null,
    val basicRoleCd: String? = null,
    val useYn: Boolean? = null
)
