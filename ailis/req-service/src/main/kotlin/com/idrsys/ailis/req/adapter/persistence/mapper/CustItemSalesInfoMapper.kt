package com.idrsys.ailis.req.adapter.persistence.mapper

import com.idrsys.ailis.req.application.dto.query.CustItemSalesInfo
import io.r2dbc.spi.Row
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

internal fun Row.toCustItemSalesInfo(): CustItemSalesInfo {
    return CustItemSalesInfo(
        tstItemId = this.get("tst_item_id", String::class.java) ?: "",
        tstReqDt = this.get("tst_req_dt", LocalDate::class.java)!!,
        tstReqNo = this.get("tst_req_no", Long::class.javaObjectType)!!,
        tstCd = this.get("tst_cd", String::class.java) ?: "",
        tstNm = this.get("tst_nm", String::class.java),
        tstLargeCateCd = this.get("tst_large_cate_cd", String::class.java),
        tstMediumCateCd = this.get("tst_medium_cate_cd", String::class.java),
        insuApplyCd = this.get("insu_apply_cd", String::class.java),
        demandCharge = this.get("demand_charge", BigDecimal::class.java),
        supval = this.get("supval", BigDecimal::class.java),
        addtax = this.get("addtax", BigDecimal::class.java),
        labsPrice = this.get("labs_price", BigDecimal::class.java),
        directAcctBar = this.get("direct_acct_bar", String::class.java),
        custCd = this.get("cust_cd", String::class.java),
        patNm = this.get("pat_nm", String::class.java),
        tstReqDivCd = this.get("tst_req_div_cd", String::class.java),
        limsTatDt = this.get("lims_tat_dt", LocalDate::class.java),
        limsRcvDtime = this.get("lims_rcv_dtime", LocalDateTime::class.java),
        rstShort = this.get("rst_short", String::class.java),
        rstTxt = this.get("rst_txt", String::class.java),
        atchGrupId = this.get("atch_grup_id", String::class.java),
        reqCanYn = this.get("req_can_yn", Boolean::class.javaObjectType),
    )
}
