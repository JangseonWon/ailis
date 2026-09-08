
package com.idrsys.ailis.base.application.dto.request.company

data class CompanyRegisterCommand(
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
    val useYn: Boolean
)

data class CompanyUpdateCommand(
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
    val useYn: Boolean
)
