package com.idrsys.ailis.fosales.application.dto.inner

data class HpLoginUserAuthInfoResponse(
    val userId: String,
    val custCd: String,
    val custNm: String,
    val loginNm: String,
    val passwd: String,
    val loginFailNum: Int,
    val enabled: Boolean,
    val roleCodes: List<String> = emptyList(),
    val authorities: List<String> = listOf("ROLE_USER"),
    val frgnAcctYn: Boolean = false,
    val natnCd: String = "",
    val useLangCd: String = "",
    val crcyCd: String = "",
    val spcmPickupMethodCd: String = "",
    val reqPossTstLimitYn: Boolean = false,
    val excelReqProcCd: String = "ERPC_RV",
)
