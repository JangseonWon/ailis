package com.idrsys.ailis.req.application.dto.request.tstItem

import com.idrsys.ailis.req.application.dto.query.TstItemDeleteInfo
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import java.math.BigDecimal
import java.time.LocalDateTime

data class TstItemRegisterCommand(
    @field:NotBlank
    val tstCd: String,
    val spcmCd: String? = null
)

data class TstItemUpdateCommand(
    val tstReqPathCd: String? = null,
    val tstReqDivCd: String? = null,
    val tstReqStatCd: String? = null,
    val spcmCd: String? = null,
    val emerYn: Boolean,
    val retstNum: Int,
    val tstStat1Cd: String,
    val tstStat2Cd: String,
    val tstRstTypeId: String,
    val insurePrice: BigDecimal,
    val stndPrice: BigDecimal,
    val crcyCd: String,
    val demandCharge: BigDecimal,
    val supval: BigDecimal,
    val addtax: BigDecimal,
    val demandPriceUpdateYn: Boolean,
    val demandPriceUpdateDtime: LocalDateTime? = null,
    val closingCd: String? = null,
    val closingDtime: LocalDateTime? = null,
    val exrtId: Long? = null,
    val closingDemandCharge: BigDecimal? = null,
    val closingSupval: BigDecimal? = null,
    val closingAddtax: BigDecimal? = null,
    val chargeChangeCd: String? = null,
    val closingMemo: String? = null,
    val closingUser: String? = null
)

data class TstItemDeleteCommand(
    @field:NotEmpty(message = "tstItems cannot be empty")
    val tstItems: List<TstItemDeleteInfo>
)

data class TstItemRetstCommand(
    @field:NotEmpty(message = "tstItemIds cannot be empty")
    val tstItemIds: List<String>
)
