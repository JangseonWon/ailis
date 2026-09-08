package com.idrsys.ailis.req.application.dto.response.inner

import java.time.LocalDate
import java.time.LocalDateTime

data class BaseUserResponse(
    val userId: String,
    val userNm: String,
    val deptCd: String?,
    val dept: BaseDepartmentResponse?,
    val empNo: String?,
    val langTypeCd: String?,
    val natnCd: String?,
    val userEngNm: String?,
    val ofpoCd: String?,
    val jbpoCd: String?,
    val emailAddr: String?,
    val bzMoblPhno: String?,
    val moblPhno: String?,
    val offcTelNo: String?,
    val emplDivCd: String,
    val userStat: String,
    val lastLoginDtime: LocalDateTime?,
    val ecnyDt: LocalDate,
    val lcnyDt: LocalDate?,
    val basicRoleCd: String,
    val addRoleLst: String?,
    val remark: String?,
    val loginPossYn: Boolean,
    val useYn: Boolean
)

// 사용자 자동완성 (내부 서비스용)
data class BaseUserAutoCompleteResponse(
    val userId: String?,
    val userNm: String?
)
