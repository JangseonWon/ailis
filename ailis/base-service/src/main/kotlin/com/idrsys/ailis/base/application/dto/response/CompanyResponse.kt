
package com.idrsys.ailis.base.application.dto.response

import java.time.LocalDateTime

data class CompanyResponse(
    val compCd: Long,
    val compNm: String,
    val engCompNm: String?,
    val rprsNm: String?,
    val compDivCd: String?,
    val compTypeCd: String?,
    val bzseNm: String?,
    val bztpNm: String?,
    val telNo: String?,
    val faxNo: String?,
    val zipcd: String?,
    val addr1: String?,
    val addr2: String?,
    val engAddr1: String?,
    val engAddr2: String?,
    val bizrno: String?,
    val compLogoImgPath: String?,
    val hpUrl: String?,
    val useYn: Boolean,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)
