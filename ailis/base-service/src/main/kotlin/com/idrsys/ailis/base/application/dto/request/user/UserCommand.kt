package com.idrsys.ailis.base.application.dto.request.user

import com.idrsys.ailis.base.domain.enums.UserStatEnum
import java.time.LocalDate

data class UserRegisterCommand(
    val userId: String,
    val userNm: String,
    val deptCd: String? = null,
    val empNo: String? = null,
    val langTypeCd: String? = null,
    val natnCd: String? = null,
    val userEngNm: String? = null,
    val ofpoCd: String? = null,
    val jbpoCd: String? = null,
    val emailAddr: String? = null,
    val bzMoblPhno: String? = null,
    val moblPhno: String? = null,
    val offcTelNo: String? = null,
    val offcExtnTelNo: String? = null,
    val emplDivCd: String,
    val userStat: UserStatEnum,
    val pswd: String? = "test1234",
    val ecnyDt: LocalDate,
    val lcnyDt: LocalDate? = null,
    val basicRoleCd: String,
    val addRoleLst: String? = null,
    val remark: String? = null,
    val loginPossYn: Boolean,
    val useYn: Boolean? = true
)
data class UserUpdateCommand(
    val userNm: String,
    val deptCd: String?,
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
    val offcExtnTelNo: String?,
    val emplDivCd: String,
    val userStat: UserStatEnum,
    val pswd: String? = null,
    val ecnyDt: LocalDate,
    val lcnyDt: LocalDate?,
    val basicRoleCd: String,
    val addRoleLst: String?,
    val remark: String?,
    val loginPossYn: Boolean,
    val useYn: Boolean
)
