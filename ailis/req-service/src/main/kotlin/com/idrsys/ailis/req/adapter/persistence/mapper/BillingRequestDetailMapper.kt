package com.idrsys.ailis.req.adapter.persistence.mapper

import com.idrsys.ailis.req.application.dto.request.inner.BillingRequestDetail
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Mapper for converting R2DBC Row to BillingRequestDetail
 */
internal fun Map<String, Any>.toBillingRequestDetail(): BillingRequestDetail {
    val closingCd = (this["closing_cd"] as String)
    val stndPrice = (this["stnd_price"] as Number).let { BigDecimal(it.toString()) }
    val closingSpecialCharge = (this["closing_special_charge"] as? Number)?.let { BigDecimal(it.toString()) } ?: BigDecimal.ZERO
    val demamdCharge = (this["demand_charge"] as? Number)?.let { BigDecimal(it.toString()) } ?: BigDecimal.ZERO

    // 할인율 계산:
    //      마감 전에는 (기준수가 - 청구수가) / 기준수가 * 100
    //      마감 후에는 (기준수가 - 마감청구수가) / 기준수가 * 100
    val discountRate = if (stndPrice > BigDecimal.ZERO) {
        when (closingCd) {
            "CLCD_Y" -> {
                stndPrice.subtract(closingSpecialCharge)
                    .divide(stndPrice, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal(100))
                    .setScale(2, RoundingMode.HALF_UP)
            }
            "CLCD_N" -> {
                stndPrice.subtract(demamdCharge)
                    .divide(stndPrice, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal(100))
                    .setScale(2, RoundingMode.HALF_UP)

            }
            else -> {
                throw IllegalStateException("마감여부가 null입니다.")
            }
        }
    } else {
        BigDecimal.ZERO
    }


    return BillingRequestDetail(
        tstItemId = this["tst_item_id"] as? String,
        tstReqDt = this["tst_req_dt"] as LocalDate,
        tstReqNo = (this["tst_req_no"] as Number).toLong(),
        tstReqDivCd = this["tst_req_div_cd"] as? String,
        custCd = this["cust_cd"] as? String,
        patNm = this["pat_nm"] as? String,
        hospChartNo = this["hosp_chart_no"] as? String,
        tstMediumCateCd = this["tst_medium_cate_cd"] as? String,
        tstCd = this["tst_cd"] as String,
        tstNm = this["tst_nm"] as? String,
        stndPrice = stndPrice,
        supval = (this["supval"] as Number).let { BigDecimal(it.toString()) },
        addTax = (this["addtax"] as Number).let { BigDecimal(it.toString()) },
        demandCharge = demamdCharge,
        crcyCd = this["crcy_cd"] as? String,
        exrtPrice = (this["exrt_price"] as? Number)?.let { BigDecimal(it.toString()) },
        closingCd = closingCd,
        closingSupval = (this["closing_supval"] as? Number)?.let { BigDecimal(it.toString()) },
        closingAddtax = (this["closing_addtax"] as? Number)?.let { BigDecimal(it.toString()) },
        closingSpecialCharge = closingSpecialCharge,
        discountRate = discountRate,
        creator = this["creator"] as String,
        createDtime = this["create_dtime"] as LocalDateTime,
        closingMemo = this["closing_memo"] as? String
    )
}
